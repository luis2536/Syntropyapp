package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryBreakdown
import com.example.data.FunnelMetrics
import com.example.data.SalesAnalytics
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VaultElevated
import com.example.ui.theme.VaultFrame
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale

@Composable
fun AdminKpiGrid(
    analytics: SalesAnalytics,
    monthlyGoalUsd: Double,
    onEditGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiTile(
                title = "INGRESOS CERRADOS",
                value = "$${String.format(Locale.US, "%.2f", analytics.totalClosedUsd)}",
                subtitle = "Bs. ${String.format(Locale.US, "%,.0f", analytics.totalClosedBs)}",
                accent = ButterGold,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                title = "PIPELINE ACTIVO",
                value = "$${String.format(Locale.US, "%.2f", analytics.pipelineUsd)}",
                subtitle = "${analytics.negotiatingCount + analytics.quotedCount} en seguimiento",
                accent = LilacAccent,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiTile(
                title = "CONVERSIÓN",
                value = "${String.format(Locale.US, "%.1f", analytics.conversionRatePercent)}%",
                subtitle = "${analytics.closedCount} cerradas",
                accent = WhatsAppGreen,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                title = "TICKET PROMEDIO",
                value = "$${String.format(Locale.US, "%.2f", analytics.averageTicketUsd)}",
                subtitle = "${analytics.totalCount} registros",
                accent = CyberCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            onClick = onEditGoal,
            shape = RoundedCornerShape(18.dp),
            color = VaultElevated,
            border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "META MENSUAL (tocar para editar)",
                        color = SoftLavender,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.0f", analytics.monthlyGoalProgress * 100)}%",
                        color = ButterGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { analytics.monthlyGoalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ButterGold,
                    trackColor = VaultFrame,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$${String.format(Locale.US, "%.2f", analytics.totalClosedUsd)} de $${String.format(Locale.US, "%.2f", monthlyGoalUsd)} USD",
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun KpiTile(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = VaultElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = SoftLavender,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun AdminRevenueBarChart(
    analytics: SalesAnalytics,
    modifier: Modifier = Modifier
) {
    val bars = listOf(
        Triple("Cerrada", analytics.totalClosedUsd, WhatsAppGreen),
        Triple("Pipeline", analytics.pipelineUsd, LilacAccent),
        Triple("Cancelada", analytics.canceledUsd, Color(0xFFFF7A7A))
    )
    val maxVal = bars.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = VaultElevated,
        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Distribución Financiera (USD)",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val barCount = bars.size
                val slotWidth = size.width / barCount
                val barWidth = (slotWidth * 0.48f).coerceAtMost(90.dp.toPx())
                bars.forEachIndexed { idx, (_, amount, color) ->
                    val ratio = (amount / maxVal).toFloat().coerceIn(0.04f, 1f)
                    val barHeight = size.height * ratio
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - barHeight
                    drawRoundRect(
                        color = color.copy(alpha = 0.16f),
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                bars.forEach { (label, amount, color) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(color, RoundedCornerShape(3.dp))
                            )
                            Text(label, color = SoftLavender, fontSize = 11.sp)
                        }
                        Text(
                            text = "$${String.format(Locale.US, "%.0f", amount)}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BreakdownCard(
    title: String,
    items: List<CategoryBreakdown>,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = VaultElevated,
        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            if (items.isEmpty()) {
                Text(
                    text = "Aún no hay ventas cerradas en esta métrica.",
                    color = SoftLavender,
                    fontSize = 13.sp
                )
            } else {
                val maxTotal = items.maxOf { it.totalUsd }.coerceAtLeast(1.0)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.forEach { entry ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${entry.label} (${entry.count})",
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "$${String.format(Locale.US, "%.2f", entry.totalUsd)}",
                                    color = accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (entry.totalUsd / maxTotal).toFloat().coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = accent,
                                trackColor = VaultFrame
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FunnelConversionCard(
    funnel: FunnelMetrics,
    modifier: Modifier = Modifier
) {
    val steps = listOf(
        Triple("Vistas Modelos 3D", funnel.modelViews, CyberCyan),
        Triple("Cotizaciones Iniciadas", funnel.quoteStarts, LilacAccent),
        Triple("Pitch / Guion Copiado", funnel.pitchCopies, ButterGold),
        Triple("Leads Guardados", funnel.leadsSaved, Color(0xFF64E8B6)),
        Triple("Enviados a WhatsApp", funnel.whatsappSent, WhatsAppGreen),
        Triple("Ventas Cerradas", funnel.closedSales, Color(0xFFF8EC9E))
    )
    val peak = steps.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = VaultElevated,
        border = BorderStroke(1.dp, LilacAccent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Embudo de Conversión PNL (Funnel)",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Trazabilidad completa desde la vista del modelo 3D hasta el cierre real.",
                color = SoftLavender,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                steps.forEach { (label, count, color) ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, color = Color.White, fontSize = 13.sp)
                            Text(
                                text = count.toString(),
                                color = color,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { if (count == 0) 0.02f else (count.toFloat() / peak).coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = color,
                            trackColor = VaultFrame,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

