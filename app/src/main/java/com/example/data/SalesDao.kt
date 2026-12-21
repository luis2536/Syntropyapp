package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SalesDao {
    @Query("SELECT * FROM sales_records ORDER BY updatedAtMillis DESC, id DESC")
    fun observeAllSales(): Flow<List<SaleRecordEntity>>

    @Query("SELECT * FROM sales_records WHERE id = :id LIMIT 1")
    suspend fun getSaleById(id: Long): SaleRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(record: SaleRecordEntity): Long

    @Update
    suspend fun updateSale(record: SaleRecordEntity)

    @Query(
        "UPDATE sales_records SET status = :status, paymentMethod = :paymentMethod, updatedAtMillis = :updatedAt WHERE id = :id"
    )
    suspend fun updateStatusAndPayment(
        id: Long,
        status: String,
        paymentMethod: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Delete
    suspend fun deleteSale(record: SaleRecordEntity)

    @Query("DELETE FROM sales_records WHERE id = :id")
    suspend fun deleteSaleById(id: Long)
}

@Dao
interface FunnelDao {
    @Query("SELECT * FROM funnel_events ORDER BY createdAtMillis DESC")
    fun observeAllEvents(): Flow<List<FunnelEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: FunnelEventEntity): Long

    @Query("DELETE FROM funnel_events")
    suspend fun clearEvents()
}

@Dao
interface AdminSettingsDao {
    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AdminSettingsEntity?>

    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AdminSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AdminSettingsEntity)

    @Query("UPDATE admin_settings SET monthlyGoalUsd = :goalUsd, updatedAtMillis = :updatedAt WHERE id = 1")
    suspend fun updateMonthlyGoal(goalUsd: Double, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE admin_settings SET defaultRateBs = :rateBs, updatedAtMillis = :updatedAt WHERE id = 1")
    suspend fun updateDefaultRate(rateBs: Double, updatedAt: Long = System.currentTimeMillis())
}
