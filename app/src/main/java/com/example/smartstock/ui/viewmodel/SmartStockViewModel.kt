package com.example.smartstock.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartstock.data.db.AppDatabase
import com.example.smartstock.data.model.*
import com.example.smartstock.data.repository.SmartStockRepository
import com.example.smartstock.domain.license.CloudLicenseManager
import com.example.smartstock.domain.pdf.FinancialPdfGenerator
import com.example.smartstock.domain.pdf.StockMovementPdfGenerator
import com.example.smartstock.domain.receipt.ReceiptGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ScreenTab {
    DASHBOARD,
    SALES,
    STOCK,
    STOCK_MOVEMENT,
    DEBTS,
    FINANCES,
    SETTINGS,
    ABOUT
}

class SmartStockViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = SmartStockRepository(db)
    val licenseManager = CloudLicenseManager(application)

    // Current Navigation Tab
    private val _currentTab = MutableStateFlow(ScreenTab.DASHBOARD)
    val currentTab: StateFlow<ScreenTab> = _currentTab.asStateFlow()

    // Language Toggle: "FR" (Français) / "SW" (Kiswahili)
    private val _language = MutableStateFlow("FR")
    val language: StateFlow<String> = _language.asStateFlow()

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    fun selectTab(tab: ScreenTab) {
        _currentTab.value = tab
    }

    // License State
    val licenseState: StateFlow<com.example.smartstock.domain.license.LicenseState> = licenseManager.licenseState

    // Room DB StateFlows
    val shopProfile: StateFlow<ShopProfile?> = repository.shopProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val produits: StateFlow<List<ProduitEntity>> = repository.allProduits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ventes: StateFlow<List<VenteEntity>> = repository.allVentes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDebts: StateFlow<List<VenteEntity>> = repository.activeDebts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val depenses: StateFlow<List<DepenseEntity>> = repository.allDepenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pertes: StateFlow<List<PerteStockEntity>> = repository.allPertes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val remboursements: StateFlow<List<RemboursementEntity>> = repository.allRemboursements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mouvements: StateFlow<List<MouvementStockEntity>> = repository.allMouvements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clotures: StateFlow<List<ClotureSemaineEntity>> = repository.allClotures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Feedback message (Snackbars / Toasts)
    private val _userFeedback = MutableStateFlow<String?>(null)
    val userFeedback: StateFlow<String?> = _userFeedback.asStateFlow()

    fun clearFeedback() {
        _userFeedback.value = null
    }

    fun showFeedback(msg: String) {
        _userFeedback.value = msg
    }

    // Currency Conversion Utility
    fun convertUsdToCdf(usd: Double, rate: Double): Double = usd * rate
    fun convertCdfToUsd(cdf: Double, rate: Double): Double = if (rate > 0) cdf / rate else 0.0

    // Vente POS
    fun enregistrerVente(
        produit: ProduitEntity,
        quantite: Int,
        typeVente: String,
        clientId: Long?,
        montantPaye: Double,
        onSuccess: (VenteEntity) -> Unit
    ) {
        if (quantite <= 0) {
            showFeedback(if (_language.value == "SW") "Tafadhali chagua kiasi halali" else "Veuillez saisir une quantité valide")
            return
        }
        if (produit.quantiteStock < quantite) {
            showFeedback(if (_language.value == "SW") "Bidhaa haitoshi dukani!" else "Stock insuffisant en magasin!")
            return
        }

        viewModelScope.launch {
            val totalFc = produit.prixVente * quantite
            val statutDette = when {
                typeVente == "CASH" -> "PAYE"
                montantPaye >= totalFc -> "SOLDE"
                else -> "EN_COURS"
            }

            val vente = VenteEntity(
                produitId = produit.id,
                clientId = clientId,
                quantite = quantite,
                totalFc = totalFc,
                typeVente = typeVente,
                timestamp = System.currentTimeMillis(),
                statutDette = statutDette,
                montantPaye = if (typeVente == "CASH") totalFc else montantPaye
            )

            val venteId = repository.insertVente(vente)
            val savedVente = vente.copy(id = venteId)

            repository.insertAuditLog("Vente effectuée : ${produit.nom} x $quantite ($typeVente)")
            showFeedback(if (_language.value == "SW") "Mauzo yamehifadhiwa vyema!" else "Vente enregistrée avec succès!")
            onSuccess(savedVente)
        }
    }

    // Vente à crédit avec nouveau client direct
    fun enregistrerVenteCreditDirect(
        produit: ProduitEntity,
        quantite: Int,
        nomClient: String,
        telephone: String,
        acompte: Double,
        onSuccess: (VenteEntity) -> Unit
    ) {
        viewModelScope.launch {
            val clientId = repository.insertClient(
                ClientEntity(
                    nom = nomClient.ifBlank { "Client Débiteur" },
                    telephone = telephone,
                    adresse = "",
                    plafondCredit = 500000.0
                )
            )
            enregistrerVente(produit, quantite, "CREDIT", clientId, acompte, onSuccess)
        }
    }

    // CRUD Produits
    fun ajouterProduit(nom: String, barcode: String, prixAchat: Double, prixVente: Double, quantite: Int, devise: String, categorie: String) {
        viewModelScope.launch {
            repository.insertProduit(
                ProduitEntity(
                    nom = nom,
                    codeBarre = barcode,
                    prixAchat = prixAchat,
                    prixVente = prixVente,
                    quantiteStock = quantite,
                    devise = devise,
                    categorie = categorie
                )
            )
            repository.insertAuditLog("Nouveau produit ajouté : $nom")
            showFeedback(if (_language.value == "SW") "Bidhaa mpya imeongezwa!" else "Produit ajouté au stock !")
        }
    }

    fun modifierProduit(produit: ProduitEntity) {
        viewModelScope.launch {
            repository.updateProduit(produit)
            repository.insertAuditLog("Modification produit : ${produit.nom}")
            showFeedback(if (_language.value == "SW") "Bidhaa imesasishwa!" else "Produit modifié avec succès !")
        }
    }

    fun supprimerProduit(produit: ProduitEntity) {
        viewModelScope.launch {
            repository.deleteProduit(produit)
            repository.insertAuditLog("Suppression produit : ${produit.nom}")
            showFeedback(if (_language.value == "SW") "Bidhaa imefutwa!" else "Produit supprimé du catalogue.")
        }
    }

    // CRUD Clients
    fun ajouterClient(nom: String, telephone: String, adresse: String, plafond: Double) {
        viewModelScope.launch {
            repository.insertClient(
                ClientEntity(
                    nom = nom,
                    telephone = telephone,
                    adresse = adresse,
                    plafondCredit = plafond
                )
            )
            repository.insertAuditLog("Nouveau client enregistré : $nom")
            showFeedback(if (_language.value == "SW") "Mteja mpya ameandikishwa!" else "Client enregistré avec succès !")
        }
    }

    // Carnet de Dettes (Madeni) & Remboursements
    fun enregistrerRemboursement(vente: VenteEntity, montant: Double, note: String) {
        if (montant <= 0) return
        viewModelScope.launch {
            repository.recordDebtRepayment(vente, montant, note)
            repository.insertAuditLog("Remboursement dette #${vente.id} : String.format(%,.0f FC, montant)")
            showFeedback(if (_language.value == "SW") "Malipo ya deni yamepokelewa!" else "Remboursement enregistré avec succès !")
        }
    }

    // Dépenses
    fun ajouterDepense(titre: String, montantFc: Double, categorie: String, note: String) {
        viewModelScope.launch {
            repository.insertDepense(
                DepenseEntity(
                    titre = titre,
                    montantFc = montantFc,
                    categorie = categorie,
                    note = note
                )
            )
            repository.insertAuditLog("Dépense enregistrée : $titre ($montantFc FC)")
            showFeedback(if (_language.value == "SW") "Gharama imehifadhiwa!" else "Dépense enregistrée !")
        }
    }

    fun supprimerDepense(depense: DepenseEntity) {
        viewModelScope.launch {
            repository.deleteDepense(depense)
            showFeedback(if (_language.value == "SW") "Gharama imefutwa!" else "Dépense supprimée.")
        }
    }

    // Pertes de Stock
    fun enregistrerPerteStock(produitId: Long, quantite: Int, motif: String) {
        viewModelScope.launch {
            repository.insertPerte(
                PerteStockEntity(
                    produitId = produitId,
                    quantitePerdue = quantite,
                    motif = motif
                )
            )
            repository.insertAuditLog("Perte enregistrée : Produit #$produitId, Qté: $quantite, Motif: $motif")
            showFeedback(if (_language.value == "SW") "Upotevu wa bidhaa umehifadhiwa!" else "Perte de stock enregistrée !")
        }
    }

    // Profil Boutique
    fun updateShopProfile(profile: ShopProfile) {
        viewModelScope.launch {
            repository.updateShopProfile(profile)
            showFeedback(if (_language.value == "SW") "Wasifu wa duka umesasishwa!" else "Paramètres de la boutique mis à jour !")
        }
    }

    // Remise à zéro complète (Stock et Valeurs vierges)
    fun reinitialiserDonnees(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearAllData()
            showFeedback(if (_language.value == "SW") "Data zote zimewekwa upya kuwa tupu!" else "Base réinitialisée : stock et valeurs entièrement vierges !")
            onDone()
        }
    }

    // License Activation
    fun activateLicense(code: String): CloudLicenseManager.ActivationResult {
        val result = licenseManager.activateWithCode(code)
        when (result) {
            is CloudLicenseManager.ActivationResult.Success -> {
                showFeedback(result.message)
                viewModelScope.launch {
                    repository.insertAuditLog("Activation licence : ${result.message}")
                }
            }
            is CloudLicenseManager.ActivationResult.Error -> {
                showFeedback(result.message)
            }
        }
        return result
    }

    // PDF Financial Report Generation
    fun generateFinancialReportPdf(): File {
        val prof = shopProfile.value ?: ShopProfile()
        val allV = ventes.value
        val allD = depenses.value
        val stockVal = produits.value.sumOf { it.prixVente * it.quantiteStock }
        return FinancialPdfGenerator.generateFinancialReportPdf(
            context = getApplication(),
            profile = prof,
            ventes = allV,
            depenses = allD,
            stockValueFc = stockVal
        )
    }

    // Receipt Generation
    fun createReceiptBitmap(vente: VenteEntity, produit: ProduitEntity?, clientName: String?): Bitmap {
        val prof = shopProfile.value ?: ShopProfile()
        return ReceiptGenerator.createReceiptBitmap(prof, vente, produit, clientName)
    }

    // ==========================================
    // MOUVEMENT DE STOCK & CLÔTURE DE SEMAINE
    // ==========================================

    fun getStartOfWeekTimestamp(): Long {
        val cal = Calendar.getInstance(Locale.FRANCE).apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun calculerMouvementsSemaine(): List<ItemMouvementSemaine> {
        val startOfWeek = getStartOfWeekTimestamp()
        val allProds = produits.value
        val allVentesList = ventes.value.filter { it.timestamp >= startOfWeek }
        val allMouvementsList = mouvements.value.filter { it.timestamp >= startOfWeek }

        val dayFormatter = SimpleDateFormat("EEEE", Locale.FRANCE)

        return allProds.map { prod ->
            // Ventes de la semaine pour ce produit
            val prodVentes = allVentesList.filter { it.produitId == prod.id }
            val qteVendue = prodVentes.sumOf { it.quantite }

            // Entrées de stock de la semaine
            val prodEntrees = allMouvementsList.filter { it.produitId == prod.id && it.typeMouvement == "ENTREE" }
            val qteEntree = prodEntrees.sumOf { it.quantite }

            // Décomposition des ventes par jour (Lundi, Mardi, Mercredi, etc.)
            val ventesParJour = mutableMapOf<String, Int>()
            for (v in prodVentes) {
                val day = dayFormatter.format(Date(v.timestamp)).replaceFirstChar { it.uppercase() }
                ventesParJour[day] = (ventesParJour[day] ?: 0) + v.quantite
            }

            val qteRestante = prod.quantiteStock
            val stockDebut = maxOf(qteRestante + qteVendue - qteEntree, qteEntree)
            val prixVenteFc = prod.prixVente
            val argentVenduFc = qteVendue * prixVenteFc
            val valeurResteFc = qteRestante * prixVenteFc

            ItemMouvementSemaine(
                produitId = prod.id,
                code = prod.codeBarre.ifBlank { "${prod.id}" },
                nom = prod.nom,
                stockDebut = stockDebut,
                quantiteEntree = qteEntree,
                quantiteVendue = qteVendue,
                quantiteRestante = qteRestante,
                prixVenteFc = prixVenteFc,
                argentVenduFc = argentVenduFc,
                valeurResteFc = valeurResteFc,
                ventesParJour = ventesParJour
            )
        }
    }

    fun enregistrerEntreeStock(
        produitId: Long,
        code: String,
        nom: String,
        quantite: Int,
        prixVente: Double,
        prixAchat: Double = 0.0,
        motif: String = "Achat Marché",
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.enregistrerEntreeStock(
                produitId = produitId,
                codeArticle = code,
                nomArticle = nom,
                quantite = quantite,
                prixVenteFc = prixVente,
                prixAchatFc = prixAchat,
                motif = motif
            )
            val msg = if (_language.value == "SW") "Bidhaa imeingizwa: +$quantite kwa '$nom' (Msimbo: $code)!"
            else "Stock approvisionné : +$quantite pour '$nom' (Code: $code) !"
            showFeedback(msg)
            onDone()
        }
    }

    fun effectuerClotureSemaine(
        titre: String? = null,
        notes: String = "",
        onDone: (ClotureSemaineEntity, File) -> Unit
    ) {
        viewModelScope.launch {
            val items = calculerMouvementsSemaine()
            val rate = shopProfile.value?.tauxUsdCdf ?: 2850.0

            val startCal = Calendar.getInstance(Locale.FRANCE).apply {
                firstDayOfWeek = Calendar.MONDAY
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            }
            val endCal = Calendar.getInstance(Locale.FRANCE).apply {
                firstDayOfWeek = Calendar.MONDAY
                set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
            }
            val dateFmt = SimpleDateFormat("dd/MM", Locale.FRANCE)
            val fullFmt = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            val autoTitre = titre?.ifBlank { null } ?: "Semaine du ${dateFmt.format(startCal.time)} au ${fullFmt.format(endCal.time)}"

            val totalVenduQte = items.sumOf { it.quantiteVendue }
            val totalArgentVenduFc = items.sumOf { it.argentVenduFc }
            val totalResteFc = items.sumOf { it.valeurResteFc }

            val cloture = ClotureSemaineEntity(
                titreSemaine = autoTitre,
                dateClotureTimestamp = System.currentTimeMillis(),
                totalArticles = items.count { it.stockDebut > 0 || it.quantiteVendue > 0 || it.quantiteRestante > 0 },
                totalQuantiteVendue = totalVenduQte,
                totalArgentVenduFc = totalArgentVenduFc,
                totalArgentVenduUsd = convertCdfToUsd(totalArgentVenduFc, rate),
                totalValeurResteFc = totalResteFc,
                totalValeurResteUsd = convertCdfToUsd(totalResteFc, rate),
                notes = notes
            )

            val clotureId = repository.insertClotureSemaine(cloture)
            val finalCloture = cloture.copy(id = clotureId)

            val pdf = StockMovementPdfGenerator.generateWeeklyStockReportPdf(
                context = getApplication(),
                profile = shopProfile.value ?: ShopProfile(),
                cloture = finalCloture,
                items = items
            )

            val msg = if (_language.value == "SW") "Kufungwa kwa juma '$autoTitre' kumerekodiwa kwa mafanikio!"
            else "Clôture de la semaine '$autoTitre' enregistrée avec succès !"
            showFeedback(msg)
            onDone(finalCloture, pdf)
        }
    }

    fun genererPdfClotureSemaine(cloture: ClotureSemaineEntity, items: List<ItemMouvementSemaine>): File {
        return StockMovementPdfGenerator.generateWeeklyStockReportPdf(
            context = getApplication(),
            profile = shopProfile.value ?: ShopProfile(),
            cloture = cloture,
            items = items
        )
    }

    fun partagerPdfWhatsApp(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Clôture de Stock SmartStock")
            putExtra(Intent.EXTRA_TEXT, "Voici le rapport officiel de clôture de stock SmartStock.")
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Clôture de Stock SmartStock")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(fallback, "Partager le Bilan de Stock"))
        }
    }

    fun ouvrirOuImprimerPdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Ouvrir ou Imprimer le Rapport PDF"))
        } catch (e: Exception) {
            showFeedback("Aucune application disponible pour lire le fichier PDF.")
        }
    }
}
