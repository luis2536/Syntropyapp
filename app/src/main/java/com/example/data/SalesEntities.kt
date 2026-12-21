package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SaleStatus(val label: String) {
    COTIZADA("Cotizada"),
    NEGOCIACION("En Negociación"),
    CERRADA("Cerrada / Pagada"),
    CANCELADA("Cancelada");

    companion object {
        fun fromStorage(raw: String): SaleStatus =
            entries.find { it.name == raw } ?: COTIZADA
    }
}

enum class PaymentMethod(val label: String) {
    ZELLE("Zelle"),
    PAGO_MOVIL("Pago Móvil (Bs.)"),
    BINANCE_USDT("Binance USDT"),
    EFECTIVO_USD("Efectivo USD"),
    TRANSFERENCIA_BS("Transferencia Bs."),
    POR_DEFINIR("Por definir");

    companion object {
        fun fromStorage(raw: String): PaymentMethod =
            entries.find { it.name == raw } ?: POR_DEFINIR
    }
}

@Entity(tableName = "sales_records")
data class SaleRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val clientName: String,
    val companyName: String,
    val phone: String,
    val itemsSummary: String,
    val categoryTag: String,
    val totalUsd: Double,
    val exchangeRateBs: Double,
    val totalBs: Double,
    val status: String = SaleStatus.COTIZADA.name,
    val paymentMethod: String = PaymentMethod.POR_DEFINIR.name,
    val pnlAngle: String = "",
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_settings")
data class AdminSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val pinSaltBase64: String,
    val pinHashBase64: String,
    val monthlyGoalUsd: Double = 2500.0,
    val defaultRateBs: Double = 60.0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
