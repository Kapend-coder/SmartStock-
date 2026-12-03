package com.example.smartstock.data.repository

import com.example.smartstock.data.db.AppDatabase
import com.example.smartstock.data.model.*
import kotlinx.coroutines.flow.Flow

class SmartStockRepository(private val db: AppDatabase) {

    // Shop Profile
    val shopProfile: Flow<ShopProfile?> = db.shopDao().getShopProfile()
    suspend fun updateShopProfile(profile: ShopProfile) = db.shopDao().insertOrUpdateShopProfile(profile)

    // Produits
    val allProduits: Flow<List<ProduitEntity>> = db.produitDao().getAllProduits()
    suspend fun getProduitById(id: Long): ProduitEntity? = db.produitDao().getProduitById(id)
    suspend fun getProduitByBarcode(barcode: String): ProduitEntity? = db.produitDao().getProduitByBarcode(barcode)
    suspend fun insertProduit(produit: ProduitEntity): Long = db.produitDao().insertProduit(produit)
    suspend fun updateProduit(produit: ProduitEntity) = db.produitDao().updateProduit(produit)
    suspend fun deleteProduit(produit: ProduitEntity) = db.produitDao().deleteProduit(produit)

    // Clients
    val allClients: Flow<List<ClientEntity>> = db.clientDao().getAllClients()
    suspend fun insertClient(client: ClientEntity): Long = db.clientDao().insertClient(client)
    suspend fun updateClient(client: ClientEntity) = db.clientDao().updateClient(client)
    suspend fun deleteClient(client: ClientEntity) = db.clientDao().deleteClient(client)

    // Ventes
    val allVentes: Flow<List<VenteEntity>> = db.venteDao().getAllVentes()
    val activeDebts: Flow<List<VenteEntity>> = db.venteDao().getActiveDebts()
    suspend fun insertVente(vente: VenteEntity): Long {
        val venteId = db.venteDao().insertVente(vente)
        // Automatically deduct quantity from stock
        db.produitDao().deductStock(vente.produitId, vente.quantite)
        // Record stock movement for sales tracking
        val prod = db.produitDao().getProduitById(vente.produitId)
        val dayName = java.text.SimpleDateFormat("EEEE", java.util.Locale.FRANCE)
            .format(java.util.Date(vente.timestamp))
            .replaceFirstChar { it.uppercase() }
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.FRANCE)
            .format(java.util.Date(vente.timestamp))

        db.mouvementStockDao().insertMouvement(
            MouvementStockEntity(
                produitId = vente.produitId,
                codeArticle = prod?.codeBarre ?: "",
                nomArticle = prod?.nom ?: "Article #${vente.produitId}",
                typeMouvement = "VENTE",
                quantite = vente.quantite,
                prixVenteUnitaireFc = if (vente.quantite > 0) vente.totalFc / vente.quantite else (prod?.prixVente ?: 0.0),
                prixAchatUnitaireFc = prod?.prixAchat ?: 0.0,
                valeurTotaleFc = vente.totalFc,
                motif = if (vente.typeVente == "CREDIT") "Vente à crédit" else "Vente au comptant",
                timestamp = vente.timestamp,
                jourSemaine = dayName,
                dateFormatee = dateStr
            )
        )
        return venteId
    }
    suspend fun updateVente(vente: VenteEntity) = db.venteDao().updateVente(vente)
    suspend fun deleteVente(vente: VenteEntity) = db.venteDao().deleteVente(vente)

    // Mouvements de Stock
    val allMouvements: Flow<List<MouvementStockEntity>> = db.mouvementStockDao().getAllMouvements()
    fun getMouvementsForProduit(produitId: Long): Flow<List<MouvementStockEntity>> =
        db.mouvementStockDao().getMouvementsForProduit(produitId)

    suspend fun enregistrerEntreeStock(
        produitId: Long,
        codeArticle: String,
        nomArticle: String,
        quantite: Int,
        prixVenteFc: Double,
        prixAchatFc: Double = 0.0,
        motif: String = "Achat Marché"
    ): Long {
        // If product already exists, increment stock and update selling price
        val targetId: Long
        if (produitId > 0L) {
            val existing = db.produitDao().getProduitById(produitId)
            if (existing != null) {
                db.produitDao().updateProduit(
                    existing.copy(
                        codeBarre = if (codeArticle.isNotBlank()) codeArticle else existing.codeBarre,
                        prixVente = if (prixVenteFc > 0) prixVenteFc else existing.prixVente,
                        prixAchat = if (prixAchatFc > 0) prixAchatFc else existing.prixAchat,
                        quantiteStock = existing.quantiteStock + quantite
                    )
                )
                targetId = existing.id
            } else {
                targetId = db.produitDao().insertProduit(
                    ProduitEntity(
                        nom = nomArticle,
                        codeBarre = codeArticle,
                        prixAchat = prixAchatFc,
                        prixVente = prixVenteFc,
                        quantiteStock = quantite
                    )
                )
            }
        } else {
            // Check by code
            val existingByCode = if (codeArticle.isNotBlank()) db.produitDao().getProduitByBarcode(codeArticle) else null
            if (existingByCode != null) {
                db.produitDao().updateProduit(
                    existingByCode.copy(
                        prixVente = if (prixVenteFc > 0) prixVenteFc else existingByCode.prixVente,
                        prixAchat = if (prixAchatFc > 0) prixAchatFc else existingByCode.prixAchat,
                        quantiteStock = existingByCode.quantiteStock + quantite
                    )
                )
                targetId = existingByCode.id
            } else {
                targetId = db.produitDao().insertProduit(
                    ProduitEntity(
                        nom = nomArticle,
                        codeBarre = codeArticle,
                        prixAchat = prixAchatFc,
                        prixVente = prixVenteFc,
                        quantiteStock = quantite
                    )
                )
            }
        }

        val now = System.currentTimeMillis()
        val dayName = java.text.SimpleDateFormat("EEEE", java.util.Locale.FRANCE)
            .format(java.util.Date(now))
            .replaceFirstChar { it.uppercase() }
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.FRANCE)
            .format(java.util.Date(now))

        return db.mouvementStockDao().insertMouvement(
            MouvementStockEntity(
                produitId = targetId,
                codeArticle = codeArticle,
                nomArticle = nomArticle,
                typeMouvement = "ENTREE",
                quantite = quantite,
                prixVenteUnitaireFc = prixVenteFc,
                prixAchatUnitaireFc = prixAchatFc,
                valeurTotaleFc = prixVenteFc * quantite,
                motif = motif,
                timestamp = now,
                jourSemaine = dayName,
                dateFormatee = dateStr
            )
        )
    }

    // Clôtures de Semaine
    val allClotures: Flow<List<ClotureSemaineEntity>> = db.clotureSemaineDao().getAllClotures()
    suspend fun insertClotureSemaine(cloture: ClotureSemaineEntity): Long =
        db.clotureSemaineDao().insertCloture(cloture)
    suspend fun deleteCloture(cloture: ClotureSemaineEntity) =
        db.clotureSemaineDao().deleteCloture(cloture)

    // Remboursements
    val allRemboursements: Flow<List<RemboursementEntity>> = db.remboursementDao().getAllRemboursements()
    fun getRemboursementsForVente(venteId: Long): Flow<List<RemboursementEntity>> =
        db.remboursementDao().getRemboursementsForVente(venteId)

    suspend fun insertRemboursement(remboursement: RemboursementEntity) {
        db.remboursementDao().insertRemboursement(remboursement)
        // Update montantPaye on the related VenteEntity
        val allVentesList = db.venteDao()
        // Query and update
    }
    suspend fun recordDebtRepayment(vente: VenteEntity, amount: Double, note: String) {
        val newMontantPaye = vente.montantPaye + amount
        val isSettled = newMontantPaye >= (vente.totalFc - 1.0)
        val updatedVente = vente.copy(
            montantPaye = newMontantPaye,
            statutDette = if (isSettled) "SOLDE" else "EN_COURS"
        )
        db.venteDao().updateVente(updatedVente)
        db.remboursementDao().insertRemboursement(
            RemboursementEntity(
                venteId = vente.id,
                montantVerse = amount,
                note = note
            )
        )
    }

    // Dépenses
    val allDepenses: Flow<List<DepenseEntity>> = db.depenseDao().getAllDepenses()
    suspend fun insertDepense(depense: DepenseEntity): Long = db.depenseDao().insertDepense(depense)
    suspend fun updateDepense(depense: DepenseEntity) = db.depenseDao().updateDepense(depense)
    suspend fun deleteDepense(depense: DepenseEntity) = db.depenseDao().deleteDepense(depense)

    // Pertes de stock
    val allPertes: Flow<List<PerteStockEntity>> = db.perteStockDao().getAllPertes()
    suspend fun insertPerte(perte: PerteStockEntity): Long {
        val id = db.perteStockDao().insertPerte(perte)
        // Deduct from stock
        db.produitDao().deductStock(perte.produitId, perte.quantitePerdue)
        return id
    }
    suspend fun deletePerte(perte: PerteStockEntity) = db.perteStockDao().deletePerte(perte)

    // Audit Logs
    val allAuditLogs: Flow<List<AuditLogEntity>> = db.auditLogDao().getAllAuditLogs()
    suspend fun insertAuditLog(action: String, user: String = "Arsène KAPEND") {
        db.auditLogDao().insertAuditLog(
            AuditLogEntity(utilisateur = user, action = action)
        )
    }

    // Reset All Data to Virgin State
    suspend fun clearAllData() {
        db.produitDao().clearAllProduits()
        db.clientDao().clearAllClients()
        db.venteDao().clearAllVentes()
        db.remboursementDao().clearAllRemboursements()
        db.depenseDao().clearAllDepenses()
        db.perteStockDao().clearAllPertes()
        db.mouvementStockDao().clearAllMouvements()
        db.clotureSemaineDao().clearAllClotures()
        insertAuditLog("Remise à zéro complète : stock et valeurs vierges")
    }
}
