package com.example.smartstock.domain.license

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LicenseState(
    val isActivated: Boolean,
    val remainingDays: Long,
    val expirationTimestamp: Long,
    val currentCycle: Int,
    val usedCodesCountInCycle: Int,
    val lastUsedCode: String,
    val isMasterActive: Boolean
)

class CloudLicenseManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("smartstock_license_prefs", Context.MODE_PRIVATE)

    companion object {
        const val TOTAL_CODES = 5000
        const val MASTER_KEY = "27081998@Ars"
        const val CONTACT_WHATSAPP = "+243 977811446"
        const val WHATSAPP_URL = "https://wa.me/243977811446"
        const val CONCEPTEUR_NAME = "Arsène KAPEND A KALEND"

        private const val PREF_CYCLE = "pref_current_cycle"
        private const val PREF_USED_CODES = "pref_used_codes"
        private const val PREF_EXPIRATION = "pref_expiration_timestamp"
        private const val PREF_LAST_CODE = "pref_last_code"
        private const val PREF_IS_MASTER = "pref_is_master"

        /**
         * Deterministically generate the key for index i (1 to 5000)
         * STK-0001-K243 to STK-5000-X243
         */
        fun generateCode(index: Int): String {
            require(index in 1..TOTAL_CODES) { "Index doit être entre 1 et $TOTAL_CODES" }
            val letter = ('A'.code + ((index * 7 + 3) % 26)).toChar()
            return String.format("STK-%04d-%c243", index, letter)
        }

        /**
         * Validate format and verify deterministic checksum
         */
        fun validateCodeFormat(input: String): Int? {
            val trimmed = input.trim().uppercase()
            val regex = Regex("^STK-(\\d{4})-([A-Z])243$")
            val match = regex.find(trimmed) ?: return null
            val num = match.groupValues[1].toIntOrNull() ?: return null
            val charGiven = match.groupValues[2][0]

            if (num !in 1..TOTAL_CODES) return null
            val expectedChar = ('A'.code + ((num * 7 + 3) % 26)).toChar()
            return if (charGiven == expectedChar) num else null
        }
    }

    private val _licenseState = MutableStateFlow(computeCurrentState())
    val licenseState: StateFlow<LicenseState> = _licenseState.asStateFlow()

    init {
        // Initial grace period of 30 days on very first install
        if (!prefs.contains(PREF_EXPIRATION)) {
            val firstInstallGrace = System.currentTimeMillis() + (30L * 24 * 3600 * 1000)
            prefs.edit()
                .putLong(PREF_EXPIRATION, firstInstallGrace)
                .putInt(PREF_CYCLE, 1)
                .putStringSet(PREF_USED_CODES, emptySet())
                .apply()
        }
        refreshState()
    }

    private fun computeCurrentState(): LicenseState {
        val expiration = prefs.getLong(PREF_EXPIRATION, 0L)
        val now = System.currentTimeMillis()
        val isMaster = prefs.getBoolean(PREF_IS_MASTER, false)
        val cycle = prefs.getInt(PREF_CYCLE, 1)
        val usedCodes = prefs.getStringSet(PREF_USED_CODES, emptySet()) ?: emptySet()
        val lastCode = prefs.getString(PREF_LAST_CODE, "") ?: ""

        val remainingMillis = expiration - now
        val remainingDays = if (remainingMillis > 0) remainingMillis / (24 * 3600 * 1000) else 0L
        val isActivated = isMaster || remainingMillis > 0

        return LicenseState(
            isActivated = isActivated,
            remainingDays = remainingDays,
            expirationTimestamp = expiration,
            currentCycle = cycle,
            usedCodesCountInCycle = usedCodes.size,
            lastUsedCode = lastCode,
            isMasterActive = isMaster
        )
    }

    fun refreshState() {
        _licenseState.value = computeCurrentState()
    }

    sealed class ActivationResult {
        data class Success(val message: String, val newExpirationDate: Long, val currentCycle: Int) : ActivationResult()
        data class Error(val message: String) : ActivationResult()
    }

    /**
     * Ring buffer / Circular rotation activation logic
     */
    fun activateWithCode(inputCode: String): ActivationResult {
        val clean = inputCode.trim()

        // 1. Master Bypass Code (Arsène KAPEND)
        if (clean == MASTER_KEY) {
            val oneYearExtension = System.currentTimeMillis() + (365L * 24 * 3600 * 1000)
            prefs.edit()
                .putBoolean(PREF_IS_MASTER, true)
                .putLong(PREF_EXPIRATION, oneYearExtension)
                .putString(PREF_LAST_CODE, "MASTER-BYPASS")
                .apply()
            refreshState()
            return ActivationResult.Success(
                message = "Accès Concepteur Arsène KAPEND validé avec succès (Licence Illimitée).",
                newExpirationDate = oneYearExtension,
                currentCycle = prefs.getInt(PREF_CYCLE, 1)
            )
        }

        // 2. Format & Checksum Verification
        val index = validateCodeFormat(clean)
            ?: return ActivationResult.Error("Code d'activation invalide. Veuillez vérifier le format (Ex: STK-0001-K243).")

        val canonicalCode = generateCode(index)
        val currentCycle = prefs.getInt(PREF_CYCLE, 1)
        val usedCodes = prefs.getStringSet(PREF_USED_CODES, emptySet())?.toMutableSet() ?: mutableSetOf()

        // 3. Local Invalidation check for current active cycle
        if (usedCodes.contains(canonicalCode)) {
            return ActivationResult.Error(
                "Ce code ($canonicalCode) a déjà été consommé dans le Cycle actif $currentCycle.\n" +
                        "Contactez Arsène KAPEND sur WhatsApp au $CONTACT_WHATSAPP pour obtenir un nouveau code."
            )
        }

        // 4. Mark code as used in current cycle
        usedCodes.add(canonicalCode)

        // 5. Calculate new expiration (+30 days)
        val now = System.currentTimeMillis()
        val currentExp = prefs.getLong(PREF_EXPIRATION, now)
        val baseTime = if (currentExp > now) currentExp else now
        val thirtyDaysMillis = 30L * 24 * 3600 * 1000
        val newExpiration = baseTime + thirtyDaysMillis

        val editor = prefs.edit()
        editor.putLong(PREF_EXPIRATION, newExpiration)
        editor.putString(PREF_LAST_CODE, canonicalCode)

        // 6. Circular Rotation Ring Buffer:
        // When 5,000th code is reached or all 5,000 codes consumed, rotate to next cycle
        var nextCycle = currentCycle
        var cycleResetMsg = ""
        if (usedCodes.size >= TOTAL_CODES || index == TOTAL_CODES) {
            nextCycle = currentCycle + 1
            editor.putInt(PREF_CYCLE, nextCycle)
            editor.putStringSet(PREF_USED_CODES, emptySet())
            cycleResetMsg = "\n[Cycle $currentCycle achevé ! Bascule automatique au Cycle $nextCycle]."
        } else {
            editor.putStringSet(PREF_USED_CODES, usedCodes)
        }

        editor.apply()
        refreshState()

        return ActivationResult.Success(
            message = "Application SmartStock activée avec succès pour 30 jours supplémentaires ! (Code validé: $canonicalCode)$cycleResetMsg",
            newExpirationDate = newExpiration,
            currentCycle = nextCycle
        )
    }
}
