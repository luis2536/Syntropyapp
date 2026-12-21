package com.example

import com.example.data.PaymentMethod
import com.example.data.SaleRecordEntity
import com.example.data.SaleStatus
import com.example.data.SalesAnalyticsCalculator
import com.example.model.PnlPainPoint
import com.example.model.PnlSalesEngine
import com.example.model.SyntropyCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SalesAnalyticsTest {

    @Test
    fun analyticsComputesKpisAndBreakdownsCorrectly() {
        val records = listOf(
            SaleRecordEntity(
                id = 1,
                clientName = "Carlos",
                companyName = "Alpha",
                phone = "04241112233",
                itemsSummary = "Nexus Ops Pro",
                categoryTag = "Software & POS",
                totalUsd = 150.0,
                exchangeRateBs = 60.0,
                totalBs = 9000.0,
                status = SaleStatus.CERRADA.name,
                paymentMethod = PaymentMethod.ZELLE.name,
                pnlAngle = "Orden & Certeza"
            ),
            SaleRecordEntity(
                id = 2,
                clientName = "Ana",
                companyName = "Beta",
                phone = "04145556677",
                itemsSummary = "Auditoría",
                categoryTag = "Ciberseguridad",
                totalUsd = 90.0,
                exchangeRateBs = 60.0,
                totalBs = 5400.0,
                status = SaleStatus.NEGOCIACION.name,
                paymentMethod = PaymentMethod.POR_DEFINIR.name,
                pnlAngle = "Seguridad AES-256"
            ),
            SaleRecordEntity(
                id = 3,
                clientName = "Luis",
                companyName = "Gamma",
                phone = "",
                itemsSummary = "Redes Sociales",
                categoryTag = "Mercadeo Digital",
                totalUsd = 150.0,
                exchangeRateBs = 60.0,
                totalBs = 9000.0,
                status = SaleStatus.CANCELADA.name,
                paymentMethod = PaymentMethod.POR_DEFINIR.name,
                pnlAngle = "Expansión & ROI"
            )
        )

        val stats = SalesAnalyticsCalculator.compute(records, monthlyGoalUsd = 300.0)
        assertEquals(150.0, stats.totalClosedUsd, 0.01)
        assertEquals(9000.0, stats.totalClosedBs, 0.01)
        assertEquals(90.0, stats.pipelineUsd, 0.01)
        assertEquals(150.0, stats.canceledUsd, 0.01)
        assertEquals(0.5f, stats.monthlyGoalProgress, 0.01f)
        // 1 closed / (1 closed + 1 canceled + 1 negotiating) = 33.33%
        assertEquals(33.33, stats.conversionRatePercent, 0.1)
        assertEquals("Software & POS", stats.topCategories.first().label)
        assertEquals("Orden & Certeza", stats.topPnlAngles.first().label)
    }

    @Test
    fun csvExportNeutralizesFormulaInjection() {
        val records = listOf(
            SaleRecordEntity(
                id = 7,
                clientName = "=SUM(A1:A5)",
                companyName = "+Evil",
                phone = "",
                itemsSummary = "Test \"Quote\"",
                categoryTag = "General",
                totalUsd = 100.0,
                exchangeRateBs = 60.0,
                totalBs = 6000.0
            )
        )
        val csv = SalesAnalyticsCalculator.formatCsv(records)
        assertTrue(csv.contains("\"'=SUM(A1:A5)\""))
        assertTrue(csv.contains("\"'+Evil\""))
        assertTrue(csv.contains("\"Test \"\"Quote\"\"\""))
    }

    @Test
    fun pnlEngineBuildsPersonalizedClosingPitchAndObjections() {
        val pos = SyntropyCatalog.catalogItems.first { it.id == "sw_pos" }
        val pitch = PnlSalesEngine.buildClosingPitch(
            clientName = "María",
            companyName = "Café Sol",
            pain = PnlPainPoint.CONTROL_POS,
            items = listOf(pos to 1),
            totalUsd = 150.0,
            totalBs = 9000.0,
            exchangeRateBs = 60.0
        )
        assertTrue(pitch.contains("María"))
        assertTrue(pitch.contains("Café Sol"))
        assertTrue(pitch.contains("$5.00/día"))
        assertTrue(pitch.contains("Comida Rápida"))

        val scripts = PnlSalesEngine.buildObjectionScripts(PnlPainPoint.VENTAS, 150.0, 9000.0)
        assertEquals(3, scripts.size)
        assertTrue(scripts.first().response.contains("$5.00"))
    }
}
