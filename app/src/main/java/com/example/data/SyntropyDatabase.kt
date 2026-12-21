package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SaleRecordEntity::class, AdminSettingsEntity::class, FunnelEventEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SyntropyDatabase : RoomDatabase() {
    abstract fun salesDao(): SalesDao
    abstract fun adminSettingsDao(): AdminSettingsDao
    abstract fun funnelDao(): FunnelDao

    companion object {
        @Volatile
        private var INSTANCE: SyntropyDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `funnel_events` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `eventType` TEXT NOT NULL,
                        `detail` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `contactEmail` TEXT NOT NULL DEFAULT 'contacto@syntropylab.com'")
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `whatsappDisplay` TEXT NOT NULL DEFAULT '(+58) 0424 302 2807'")
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `whatsappUrl` TEXT NOT NULL DEFAULT 'https://wa.me/584243022807'")
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `promoBannerText` TEXT NOT NULL DEFAULT 'Cupos limitados esta semana · Diagnóstico + Cierre PNL prioritario'")
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `globalDiscountPercent` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `remoteEndpointUrl` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `admin_settings` ADD COLUMN `remoteApiToken` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): SyntropyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SyntropyDatabase::class.java,
                    "syntropy_sales_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
