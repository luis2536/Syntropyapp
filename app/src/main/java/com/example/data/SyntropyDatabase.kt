package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SaleRecordEntity::class, AdminSettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SyntropyDatabase : RoomDatabase() {
    abstract fun salesDao(): SalesDao
    abstract fun adminSettingsDao(): AdminSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: SyntropyDatabase? = null

        fun getInstance(context: Context): SyntropyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SyntropyDatabase::class.java,
                    "syntropy_sales_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
