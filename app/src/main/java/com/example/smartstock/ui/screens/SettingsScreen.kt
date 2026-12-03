package com.example.smartstock.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartstock.data.model.ShopProfile
import com.example.smartstock.domain.license.LicenseState
import com.example.smartstock.ui.theme.BluePrimary
import com.example.smartstock.ui.theme.RedDanger
import com.example.smartstock.ui.theme.TealGreen

@Composable
fun SettingsScreen(
    shopProfile: ShopProfile?,
    licenseState: LicenseState,
    language: String,
    onBack: () -> Unit = {},
    onLanguageChange: (String) -> Unit,
    onUpdateProfile: (ShopProfile) -> Unit,
    onOpenLicenseDialog: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onResetData: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showResetConfirmDialog by remember { mutableStateOf(false) }

    var nomBoutique by remember(shopProfile) { mutableStateOf(shopProfile?.nomBoutique ?: "") }
    var nomGerant by remember(shopProfile) { mutableStateOf(shopProfile?.nomGerant ?: "") }
    var telephone by remember(shopProfile) { mutableStateOf(shopProfile?.telephoneBoutique ?: "") }
    var adresse by remember(shopProfile) { mutableStateOf(shopProfile?.adresseBoutique ?: "") }
    var tauxStr by remember(shopProfile) { mutableStateOf((shopProfile?.tauxUsdCdf ?: 2850.0).toInt().toString()) }

    // Currency Calculator State
    var calcUsd by remember { mutableStateOf("10") }
    var calcCdf by remember { mutableStateOf("") }
    val currentRate = tauxStr.toDoubleOrNull() ?: 2850.0

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = RedDanger)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Weka Data Zote Kuwa Tupu" else "Remise à Zéro des Données",
                        fontWeight = FontWeight.Bold,
                        color = RedDanger
                    )
                }
            },
            text = {
                Text(
                    text = if (language == "SW") "Je, una uhakika unataka kufuta bidhaa zote, mauzo, madeni na fedha ili kuanza upya na stoo tupu? Data zote zitafutwa kabisa."
                    else "Êtes-vous sûr de vouloir vider l'ensemble du stock, des ventes, du carnet de dettes et des finances ? L'application redeviendra totalement vierge prête pour votre propre saisie de données."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetData()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
                    modifier = Modifier.testTag("confirm_reset_data_button")
                ) {
                    Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == "SW") "Ndio, Futa Yote" else "Oui, Tout Remettre à Zéro", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showResetConfirmDialog = false },
                    modifier = Modifier.testTag("dismiss_reset_data_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (language == "SW") "Rudi / Ghairi" else "Retour / Annuler")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("settings_screen")
    ) {
        // Top Header with Return Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = if (language == "SW") "Mipangilio ya Programu" else "Paramètres & Sécurité",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. Language Switcher Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "SW") "Chagua Lugha (Langue)" else "Langue de l'application",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = language == "FR",
                        onClick = { onLanguageChange("FR") },
                        label = { Text("Français (RDC)") },
                        leadingIcon = { if (language == "FR") Icon(Icons.Default.Check, contentDescription = null) },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = language == "SW",
                        onClick = { onLanguageChange("SW") },
                        label = { Text("Kiswahili (Kolwezi)") },
                        leadingIcon = { if (language == "SW") Icon(Icons.Default.Check, contentDescription = null) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Currency Converter Calculator
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "SW") "Kikokotoo cha Sarafu (USD <-> CDF)" else "Calculatrice de Devises (USD <-> CDF)",
                    fontWeight = FontWeight.Bold,
                    color = TealGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = calcUsd,
                        onValueChange = {
                            calcUsd = it
                            val usd = it.toDoubleOrNull() ?: 0.0
                            calcCdf = String.format("%,.0f", usd * currentRate)
                        },
                        label = { Text("Montant USD ($)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("=", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = if (calcCdf.isEmpty()) String.format("%,.0f", (calcUsd.toDoubleOrNull() ?: 0.0) * currentRate) else calcCdf,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Équivalent CDF (FC)") },
                        modifier = Modifier.weight(1.3f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. License & Ring Buffer Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "SW") "Usalama na Leseni ya SmartStock" else "Sécurité & Système 5 000 Clés (Ring Buffer)",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Statut : ${if (licenseState.isActivated) "ACTIVE (${licenseState.remainingDays} jours)" else "EXPIRÉE"}",
                    fontWeight = FontWeight.Bold,
                    color = if (licenseState.isActivated) TealGreen else Color(0xFFC62828)
                )
                Text(
                    text = "Cycle Actuel : Cycle ${licenseState.currentCycle} (Rotation Circulaire)\n" +
                            "Codes Consommés dans ce cycle : ${licenseState.usedCodesCountInCycle} sur 5 000",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenLicenseDialog,
                        modifier = Modifier.weight(1f).testTag("activate_code_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (language == "SW") "Weka Msimbo" else "Entrer un Code")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            val url = "https://wa.me/243977811446?text=Bonjour%20Ars%C3%A8ne%20KAPEND,%20j%27utilise%20SmartStock"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = TealGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", color = TealGreen)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Shop Profile Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (language == "SW") "Maelezo ya Duka lako" else "Coordonnées de la Boutique",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = nomBoutique,
                    onValueChange = { nomBoutique = it },
                    label = { Text("Nom de la Boutique") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_shop_name"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nomGerant,
                    onValueChange = { nomGerant = it },
                    label = { Text("Nom du Gérant") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_manager_name"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = telephone,
                    onValueChange = { telephone = it },
                    label = { Text("Téléphone (+243...)") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_phone"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = adresse,
                    onValueChange = { adresse = it },
                    label = { Text("Adresse à Kolwezi") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_address"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = tauxStr,
                    onValueChange = { tauxStr = it },
                    label = { Text("Taux de change (1$ en Francs Congolais)") },
                    modifier = Modifier.fillMaxWidth().testTag("settings_exchange_rate"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val rateVal = tauxStr.toDoubleOrNull() ?: 2850.0
                        val updated = (shopProfile ?: ShopProfile()).copy(
                            nomBoutique = nomBoutique,
                            nomGerant = nomGerant,
                            telephoneBoutique = telephone,
                            adresseBoutique = adresse,
                            tauxUsdCdf = rateVal
                        )
                        onUpdateProfile(updated)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_shop_settings"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealGreen)
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == "SW") "Hifadhi Mabadiliko" else "Enregistrer les modifications")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Reset Data Card (Stock et Valeurs vierges)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null, tint = RedDanger)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == "SW") "Kuweka Stoo na Thamani Kuwa Tupu" else "Réinitialisation & Données Vierges",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (language == "SW") "Futa rekodi zote (bidhaa, mauzo, madeni) ili uweze kuandika data zako mwenyewe kuanzia sifuri."
                    else "Permet d'effacer tous les articles, ventes, dettes et finances afin de démarrer avec un stock et des valeurs entièrement vierges.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("trigger_reset_data_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RedDanger)
                ) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, tint = RedDanger)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == "SW") "Weka Programu Kuwa Tupu (Vierge)" else "Vider le Stock & Remettre à Zéro",
                        fontWeight = FontWeight.Bold,
                        color = RedDanger
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 6. About Concepteur Navigation Button
        OutlinedButton(
            onClick = onNavigateToAbout,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("navigate_about_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = BluePrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "À Propos du Concepteur (Arsène KAPEND A KALEND)",
                fontWeight = FontWeight.Bold,
                color = BluePrimary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
