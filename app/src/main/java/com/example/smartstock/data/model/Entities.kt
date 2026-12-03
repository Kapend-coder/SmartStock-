package com.example.smartstock.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shop_profile")
data class ShopProfile(
    @PrimaryKey val id: Long = 1L,
    val nomBoutique: String = "Alimentation Kolwezi",
    val nomGerant: String = "Gérant Principal",
    val adresseBoutique: String = "Av. Laurent Désiré Kabila, Kolwezi",
    val telephoneBoutique: String = "+243 977811446",
    val tauxUsdCdf: Double = 2850.0
)

@Entity(tableName = "produits")
data class ProduitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nom: String,
    val codeBarre: String = "",
    val prixAchat: Double,
    val prixVente: Double,
    val quantiteStock: Int,
    val devise: String = "CDF", // "CDF" or "USD"
    val categorie: String = "Général"
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nom: String,
    val telephone: String = "",
    val adresse: String = "",
    val plafondCredit: Double = 500000.0, // in CDF
    val photoPath: String = ""
)

@Entity(tableName = "ventes")
data class VenteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val produitId: Long,
    val clientId: Long? = null,
    val quantite: Int,
    val totalFc: Double,
    val typeVente: String = "CASH", // "CASH" or "CREDIT"
    val timestamp: Long = System.currentTimeMillis(),
    val statutDette: String = "PAYE", // "PAYE", "EN_COURS", "SOLDE"
    val montantPaye: Double = 0.0
)

@Entity(tableName = "remboursements")
data class RemboursementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val venteId: Long,
    val montantVerse: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "depenses")
data class DepenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titre: String,
    val montantFc: Double,
    val categorie: String = "Exploitation",
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "pertes_stock")
data class PerteStockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val produitId: Long,
    val quantitePerdue: Int,
    val motif: String = "Casse", // Casse, Vol, Péremption
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val utilisateur: String = "Arsène KAPEND",
    val action: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mouvements_stock")
data class MouvementStockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val produitId: Long,
    val codeArticle: String,
    val nomArticle: String,
    val typeMouvement: String, // "ENTREE", "VENTE", "PERTE", "AJUSTEMENT"
    val quantite: Int,
    val prixVenteUnitaireFc: Double,
    val prixAchatUnitaireFc: Double = 0.0,
    val valeurTotaleFc: Double,
    val motif: String = "Achat Marché",
    val timestamp: Long = System.currentTimeMillis(),
    val jourSemaine: String = "", // "Lundi", "Mardi", etc.
    val dateFormatee: String = "" // "2026-10-07"
)

@Entity(tableName = "clotures_semaine")
data class ClotureSemaineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titreSemaine: String, // ex: "Semaine du 05/10 au 10/10/2026"
    val dateClotureTimestamp: Long = System.currentTimeMillis(),
    val totalArticles: Int,
    val totalQuantiteVendue: Int,
    val totalArgentVenduFc: Double,
    val totalArgentVenduUsd: Double,
    val totalValeurResteFc: Double,
    val totalValeurResteUsd: Double,
    val detailsJson: String = "", // JSON string containing serialized items
    val notes: String = ""
)

data class ItemMouvementSemaine(
    val produitId: Long,
    val code: String,
    val nom: String,
    val stockDebut: Int,
    val quantiteEntree: Int,
    val quantiteVendue: Int,
    val quantiteRestante: Int,
    val prixVenteFc: Double,
    val argentVenduFc: Double,
    val valeurResteFc: Double,
    val ventesParJour: Map<String, Int> = emptyMap()
)

