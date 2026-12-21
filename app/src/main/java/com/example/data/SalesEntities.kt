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

enum class FunnelEventType(val label: String) {
    VIEW_MODEL("Vista Modelo 3D"),
    START_QUOTE("Inicio Cotización"),
    COPY_PITCH("Copia Pitch PNL"),
    SAVE_LEAD("Lead Guardado"),
    SEND_WHATSAPP("Envío WhatsApp"),
    CLOSE_SALE("Venta Cerrada");

    companion object {
        fun fromStorage(raw: String): FunnelEventType =
            entries.find { it.name == raw } ?: VIEW_MODEL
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

@Entity(tableName = "funnel_events")
data class FunnelEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val eventType: String,
    val detail: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_settings")
data class AdminSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val pinSaltBase64: String,
    val pinHashBase64: String,
    val monthlyGoalUsd: Double = 2500.0,
    val defaultRateBs: Double = 60.0,
    val contactEmail: String = "contacto@syntropylab.com",
    val whatsappDisplay: String = "(+58) 0424 302 2807",
    val whatsappUrl: String = "https://wa.me/584243022807",
    val promoBannerText: String = "Cupos limitados esta semana · Diagnóstico + Cierre PNL prioritario",
    val globalDiscountPercent: Double = 0.0,
    val remoteEndpointUrl: String = "",
    val remoteApiToken: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)
