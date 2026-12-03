package com.example.smartstock.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartstock.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ShopProfile::class,
        ProduitEntity::class,
        ClientEntity::class,
        VenteEntity::class,
        RemboursementEntity::class,
        DepenseEntity::class,
        PerteStockEntity::class,
        AuditLogEntity::class,
        MouvementStockEntity::class,
        ClotureSemaineEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao
    abstract fun produitDao(): ProduitDao
    abstract fun clientDao(): ClientDao
    abstract fun venteDao(): VenteDao
    abstract fun remboursementDao(): RemboursementDao
    abstract fun depenseDao(): DepenseDao
    abstract fun perteStockDao(): PerteStockDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun mouvementStockDao(): MouvementStockDao
    abstract fun clotureSemaineDao(): ClotureSemaineDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartstock_app.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Initial blank setup: only default shop profile template, zero products/sales/debts
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getDatabase(context)
                                database.shopDao().insertOrUpdateShopProfile(
                                    ShopProfile(
                                        id = 1L,
                                        nomBoutique = "Ma Boutique",
                                        nomGerant = "",
                                        adresseBoutique = "",
                                        telephoneBoutique = "",
                                        tauxUsdCdf = 2850.0
                                    )
                                )
                                database.auditLogDao().insertAuditLog(
                                    AuditLogEntity(
                                        utilisateur = "Système",
                                        action = "Initialisation de la base de données SmartStock vierge"
                                    )
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
