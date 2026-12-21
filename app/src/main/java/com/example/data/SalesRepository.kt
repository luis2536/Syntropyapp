package com.example.data

import kotlinx.coroutines.flow.Flow
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CategoryBreakdown(
    val label: String,
    val totalUsd: Double,
    val count: Int
)

data class FunnelMetrics(
    val modelViews: Int = 0,
    val quoteStarts: Int = 0,
    val pitchCopies: Int = 0,
    val leadsSaved: Int = 0,
    val whatsappSent: Int = 0,
    val closedSales: Int = 0
)

data class SalesAnalytics(
    val totalClosedUsd: Double = 0.0,
    val totalClosedBs: Double = 0.0,
    val pipelineUsd: Double = 0.0,
    val canceledUsd: Double = 0.0,
    val closedCount: Int = 0,
    val negotiatingCount: Int = 0,
    val quotedCount: Int = 0,
    val canceledCount: Int = 0,
    val totalCount: Int = 0,
    val conversionRatePercent: Double = 0.0,
    val averageTicketUsd: Double = 0.0,
    val monthlyGoalProgress: Float = 0f,
    val topCategories: List<CategoryBreakdown> = emptyList(),
    val topPnlAngles: List<CategoryBreakdown> = emptyList(),
    val paymentBreakdown: List<CategoryBreakdown> = emptyList(),
    val funnel: FunnelMetrics = FunnelMetrics()
)

object SalesAnalyticsCalculator {
    fun compute(
        records: List<SaleRecordEntity>,
        monthlyGoalUsd: Double,
        funnelEvents: List<FunnelEventEntity> = emptyList()
    ): SalesAnalytics {
        val counts = funnelEvents.groupingBy { FunnelEventType.fromStorage(it.eventType) }.eachCount()
        val closed = records.filter { SaleStatus.fromStorage(it.status) == SaleStatus.CERRADA }
        val negotiating = records.filter { SaleStatus.fromStorage(it.status) == SaleStatus.NEGOCIACION }
        val quoted = records.filter { SaleStatus.fromStorage(it.status) == SaleStatus.COTIZADA }
        val canceled = records.filter { SaleStatus.fromStorage(it.status) == SaleStatus.CANCELADA }

        val funnel = FunnelMetrics(
            modelViews = counts[FunnelEventType.VIEW_MODEL] ?: 0,
            quoteStarts = counts[FunnelEventType.START_QUOTE] ?: 0,
            pitchCopies = counts[FunnelEventType.COPY_PITCH] ?: 0,
            leadsSaved = maxOf(counts[FunnelEventType.SAVE_LEAD] ?: 0, quoted.size + negotiating.size),
            whatsappSent = counts[FunnelEventType.SEND_WHATSAPP] ?: 0,
            closedSales = maxOf(counts[FunnelEventType.CLOSE_SALE] ?: 0, closed.size)
        )

        if (records.isEmpty()) return SalesAnalytics(funnel = funnel)

        val totalClosedUsd = closed.sumOf { it.totalUsd }
        val totalClosedBs = closed.sumOf { it.totalBs }
        val pipelineUsd = (negotiating + quoted).sumOf { it.totalUsd }
        val canceledUsd = canceled.sumOf { it.totalUsd }

        val decidedPool = closed.size + canceled.size + negotiating.size
        val conversion = if (decidedPool > 0) (closed.size.toDouble() / decidedPool) * 100.0 else 0.0
        val avgTicket = if (closed.isNotEmpty()) totalClosedUsd / closed.size else 0.0
        val goalProgress = if (monthlyGoalUsd > 0.0) {
            (totalClosedUsd / monthlyGoalUsd).toFloat().coerceIn(0f, 1f)
        } else 0f

        val topCategories = closed
            .groupBy { it.categoryTag.ifBlank { "General" } }
            .map { (key, list) -> CategoryBreakdown(key, list.sumOf { it.totalUsd }, list.size) }
            .sortedByDescending { it.totalUsd }
            .take(5)

        val topAngles = closed
            .groupBy { it.pnlAngle.ifBlank { "Directo" } }
            .map { (key, list) -> CategoryBreakdown(key, list.sumOf { it.totalUsd }, list.size) }
            .sortedByDescending { it.totalUsd }
            .take(4)

        val payments = closed
            .groupBy { PaymentMethod.fromStorage(it.paymentMethod).label }
            .map { (key, list) -> CategoryBreakdown(key, list.sumOf { it.totalUsd }, list.size) }
            .sortedByDescending { it.totalUsd }

        return SalesAnalytics(
            totalClosedUsd = totalClosedUsd,
            totalClosedBs = totalClosedBs,
            pipelineUsd = pipelineUsd,
            canceledUsd = canceledUsd,
            closedCount = closed.size,
            negotiatingCount = negotiating.size,
            quotedCount = quoted.size,
            canceledCount = canceled.size,
            totalCount = records.size,
            conversionRatePercent = conversion,
            averageTicketUsd = avgTicket,
            monthlyGoalProgress = goalProgress,
            topCategories = topCategories,
            topPnlAngles = topAngles,
            paymentBreakdown = payments,
            funnel = funnel
        )
    }

    fun formatCsv(records: List<SaleRecordEntity>): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("ID,Fecha,Cliente,Empresa,Telefono,Servicios,Categoria,USD,TasaBs,Bs,Estado,MetodoPago,AnguloPNL,Notas")
        records.forEach { r ->
            val dateStr = dateFormat.format(Date(r.createdAtMillis))
            sb.appendLine(
                listOf(
                    r.id.toString(),
                    csvSafe(dateStr),
                    csvSafe(r.clientName),
                    csvSafe(r.companyName),
                    csvSafe(r.phone),
                    csvSafe(r.itemsSummary),
                    csvSafe(r.categoryTag),
                    String.format(Locale.US, "%.2f", r.totalUsd),
                    String.format(Locale.US, "%.2f", r.exchangeRateBs),
                    String.format(Locale.US, "%.2f", r.totalBs),
                    csvSafe(SaleStatus.fromStorage(r.status).label),
                    csvSafe(PaymentMethod.fromStorage(r.paymentMethod).label),
                    csvSafe(r.pnlAngle),
                    csvSafe(r.notes)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun csvSafe(value: String): String {
        val trimmed = value.replace("\r", " ").replace("\n", " ").trim()
        val neutralized = if (trimmed.isNotEmpty() && trimmed[0] in charArrayOf('=', '+', '-', '@', '\t')) {
            "'$trimmed"
        } else trimmed
        return "\"${neutralized.replace("\"", "\"\"")}\""
    }

    fun buildExecutiveWhatsAppUrl(
        basePhoneUrl: String,
        analytics: SalesAnalytics,
        monthlyGoalUsd: Double
    ): String {
        val sb = StringBuilder()
        sb.append("*REPORTE EJECUTIVO — SYNTROPY LAB*\n\n")
        sb.append("• Ingresos Cerrados: $${String.format(Locale.US, "%.2f", analytics.totalClosedUsd)} USD\n")
        sb.append("• Equivalente Bs.: Bs. ${String.format(Locale.US, "%,.2f", analytics.totalClosedBs)}\n")
        sb.append("• Pipeline Activo: $${String.format(Locale.US, "%.2f", analytics.pipelineUsd)} USD\n")
        sb.append("• Tasa de Conversión: ${String.format(Locale.US, "%.1f", analytics.conversionRatePercent)}%\n")
        sb.append("• Ticket Promedio: $${String.format(Locale.US, "%.2f", analytics.averageTicketUsd)} USD\n")
        sb.append("• Meta Mensual: $${String.format(Locale.US, "%.2f", monthlyGoalUsd)} (${String.format(Locale.US, "%.0f", analytics.monthlyGoalProgress * 100)}%)\n")
        sb.append("• Funnel: ${analytics.funnel.modelViews} vistas → ${analytics.funnel.quoteStarts} cotizaciones → ${analytics.funnel.whatsappSent} WA → ${analytics.funnel.closedSales} cierres\n")
        val topCat = analytics.topCategories.firstOrNull()
        if (topCat != null) {
            sb.append("• Categoría Líder: ${topCat.label} ($${String.format(Locale.US, "%.2f", topCat.totalUsd)})\n")
        }
        val encoded = URLEncoder.encode(sb.toString(), "UTF-8").replace("+", "%20")
        return "$basePhoneUrl?text=$encoded"
    }
}

class SalesRepository(
    private val salesDao: SalesDao,
    private val settingsDao: AdminSettingsDao,
    private val funnelDao: FunnelDao
) {
    val allSales: Flow<List<SaleRecordEntity>> = salesDao.observeAllSales()
    val adminSettings: Flow<AdminSettingsEntity?> = settingsDao.observeSettings()
    val allFunnelEvents: Flow<List<FunnelEventEntity>> = funnelDao.observeAllEvents()

    suspend fun insertSale(record: SaleRecordEntity): Long {
        val id = salesDao.insertSale(record)
        val settings = settingsDao.getSettings()
        if (settings != null && settings.remoteEndpointUrl.isNotBlank()) {
            RemoteSyncClient.pushSale(settings.remoteEndpointUrl, settings.remoteApiToken, record.copy(id = id))
        }
        return id
    }

    suspend fun recordFunnelEvent(type: FunnelEventType, detail: String = "") {
        val event = FunnelEventEntity(eventType = type.name, detail = detail)
        funnelDao.insertEvent(event)
        val settings = settingsDao.getSettings()
        if (settings != null && settings.remoteEndpointUrl.isNotBlank()) {
            RemoteSyncClient.pushFunnelEvent(settings.remoteEndpointUrl, settings.remoteApiToken, event)
        }
    }

    suspend fun clearFunnelEvents() = funnelDao.clearEvents()

    suspend fun updateSale(record: SaleRecordEntity) = salesDao.updateSale(record)

    suspend fun updateStatusAndPayment(id: Long, status: SaleStatus, paymentMethod: PaymentMethod) {
        salesDao.updateStatusAndPayment(id, status.name, paymentMethod.name)
        val settings = settingsDao.getSettings()
        if (settings != null && settings.remoteEndpointUrl.isNotBlank()) {
            salesDao.getSaleById(id)?.let { updated ->
                RemoteSyncClient.pushSale(settings.remoteEndpointUrl, settings.remoteApiToken, updated)
            }
        }
    }

    suspend fun deleteSaleById(id: Long) = salesDao.deleteSaleById(id)

    suspend fun setupOrUpdatePin(pin: String, monthlyGoalUsd: Double = 2500.0, defaultRateBs: Double = 60.0) {
        val current = settingsDao.getSettings()
        val cred = PinHasher.hashNewPin(pin)
        settingsDao.upsertSettings(
            (current ?: AdminSettingsEntity(
                id = 1,
                pinSaltBase64 = cred.saltBase64,
                pinHashBase64 = cred.hashBase64,
                monthlyGoalUsd = monthlyGoalUsd,
                defaultRateBs = defaultRateBs
            )).copy(
                pinSaltBase64 = cred.saltBase64,
                pinHashBase64 = cred.hashBase64,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveStorefrontConfig(
        monthlyGoalUsd: Double,
        defaultRateBs: Double,
        contactEmail: String,
        whatsappDisplay: String,
        promoBannerText: String,
        globalDiscountPercent: Double,
        remoteEndpointUrl: String,
        remoteApiToken: String
    ) {
        val current = settingsDao.getSettings() ?: return
        val digitsOnly = whatsappDisplay.filter { it.isDigit() }
        val waUrl = if (digitsOnly.length >= 10) "https://wa.me/$digitsOnly" else current.whatsappUrl
        settingsDao.upsertSettings(
            current.copy(
                monthlyGoalUsd = monthlyGoalUsd.coerceAtLeast(1.0),
                defaultRateBs = defaultRateBs.coerceAtLeast(0.01),
                contactEmail = contactEmail.trim().ifBlank { "contacto@syntropylab.com" },
                whatsappDisplay = whatsappDisplay.trim().ifBlank { "(+58) 0424 302 2807" },
                whatsappUrl = waUrl,
                promoBannerText = promoBannerText.trim(),
                globalDiscountPercent = globalDiscountPercent.coerceIn(0.0, 50.0),
                remoteEndpointUrl = remoteEndpointUrl.trim().trimEnd('/'),
                remoteApiToken = remoteApiToken.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun verifyAdminPin(pin: String): Boolean {
        val current = settingsDao.getSettings() ?: return false
        return PinHasher.verifyPin(pin, current.pinSaltBase64, current.pinHashBase64)
    }

    suspend fun updateMonthlyGoal(goalUsd: Double) {
        settingsDao.updateMonthlyGoal(goalUsd.coerceAtLeast(1.0))
    }

    suspend fun updateDefaultRate(rateBs: Double) {
        settingsDao.updateDefaultRate(rateBs.coerceAtLeast(1.0))
    }
}
