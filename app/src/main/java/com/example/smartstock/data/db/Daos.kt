package com.example.smartstock.data.db

import androidx.room.*
import com.example.smartstock.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {
    @Query("SELECT * FROM shop_profile WHERE id = 1 LIMIT 1")
    fun getShopProfile(): Flow<ShopProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateShopProfile(profile: ShopProfile)
}

@Dao
interface ProduitDao {
    @Query("SELECT * FROM produits ORDER BY nom ASC")
    fun getAllProduits(): Flow<List<ProduitEntity>>

    @Query("SELECT * FROM produits WHERE id = :id LIMIT 1")
    suspend fun getProduitById(id: Long): ProduitEntity?

    @Query("SELECT * FROM produits WHERE codeBarre = :barcode LIMIT 1")
    suspend fun getProduitByBarcode(barcode: String): ProduitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduit(produit: ProduitEntity): Long

    @Update
    suspend fun updateProduit(produit: ProduitEntity)

    @Delete
    suspend fun deleteProduit(produit: ProduitEntity)

    @Query("UPDATE produits SET quantiteStock = quantiteStock - :quantite WHERE id = :produitId")
    suspend fun deductStock(produitId: Long, quantite: Int)

    @Query("UPDATE produits SET quantiteStock = quantiteStock + :quantite WHERE id = :produitId")
    suspend fun addStock(produitId: Long, quantite: Int)

    @Query("DELETE FROM produits")
    suspend fun clearAllProduits()
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY nom ASC")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id LIMIT 1")
    suspend fun getClientById(id: Long): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    @Query("DELETE FROM clients")
    suspend fun clearAllClients()
}

@Dao
interface VenteDao {
    @Query("SELECT * FROM ventes ORDER BY timestamp DESC")
    fun getAllVentes(): Flow<List<VenteEntity>>

    @Query("SELECT * FROM ventes WHERE typeVente = 'CREDIT' AND statutDette != 'SOLDE' ORDER BY timestamp DESC")
    fun getActiveDebts(): Flow<List<VenteEntity>>

    @Query("SELECT * FROM ventes WHERE clientId = :clientId ORDER BY timestamp DESC")
    fun getVentesForClient(clientId: Long): Flow<List<VenteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVente(vente: VenteEntity): Long

    @Update
    suspend fun updateVente(vente: VenteEntity)

    @Delete
    suspend fun deleteVente(vente: VenteEntity)

    @Query("DELETE FROM ventes")
    suspend fun clearAllVentes()
}

@Dao
interface RemboursementDao {
    @Query("SELECT * FROM remboursements WHERE venteId = :venteId ORDER BY timestamp DESC")
    fun getRemboursementsForVente(venteId: Long): Flow<List<RemboursementEntity>>

    @Query("SELECT * FROM remboursements ORDER BY timestamp DESC")
    fun getAllRemboursements(): Flow<List<RemboursementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemboursement(remboursement: RemboursementEntity): Long

    @Delete
    suspend fun deleteRemboursement(remboursement: RemboursementEntity)

    @Query("DELETE FROM remboursements")
    suspend fun clearAllRemboursements()
}

@Dao
interface DepenseDao {
    @Query("SELECT * FROM depenses ORDER BY timestamp DESC")
    fun getAllDepenses(): Flow<List<DepenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDepense(depense: DepenseEntity): Long

    @Update
    suspend fun updateDepense(depense: DepenseEntity)

    @Delete
    suspend fun deleteDepense(depense: DepenseEntity)

    @Query("DELETE FROM depenses")
    suspend fun clearAllDepenses()
}

@Dao
interface PerteStockDao {
    @Query("SELECT * FROM pertes_stock ORDER BY timestamp DESC")
    fun getAllPertes(): Flow<List<PerteStockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerte(perte: PerteStockEntity): Long

    @Delete
    suspend fun deletePerte(perte: PerteStockEntity)

    @Query("DELETE FROM pertes_stock")
    suspend fun clearAllPertes()
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long
}

@Dao
interface MouvementStockDao {
    @Query("SELECT * FROM mouvements_stock ORDER BY timestamp DESC")
    fun getAllMouvements(): Flow<List<MouvementStockEntity>>

    @Query("SELECT * FROM mouvements_stock WHERE produitId = :produitId ORDER BY timestamp DESC")
    fun getMouvementsForProduit(produitId: Long): Flow<List<MouvementStockEntity>>

    @Query("SELECT * FROM mouvements_stock WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    fun getMouvementsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<MouvementStockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMouvement(mouvement: MouvementStockEntity): Long

    @Delete
    suspend fun deleteMouvement(mouvement: MouvementStockEntity)

    @Query("DELETE FROM mouvements_stock")
    suspend fun clearAllMouvements()
}

@Dao
interface ClotureSemaineDao {
    @Query("SELECT * FROM clotures_semaine ORDER BY dateClotureTimestamp DESC")
    fun getAllClotures(): Flow<List<ClotureSemaineEntity>>

    @Query("SELECT * FROM clotures_semaine WHERE id = :id LIMIT 1")
    suspend fun getClotureById(id: Long): ClotureSemaineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCloture(cloture: ClotureSemaineEntity): Long

    @Delete
    suspend fun deleteCloture(cloture: ClotureSemaineEntity)

    @Query("DELETE FROM clotures_semaine")
    suspend fun clearAllClotures()
}

