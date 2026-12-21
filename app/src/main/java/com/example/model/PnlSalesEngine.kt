package com.example.model

import java.util.Locale

enum class PnlPainPoint(
    val shortLabel: String,
    val angleTag: String,
    val headlineHook: String,
    val painStatement: String,
    val sensoryBenefit: String,
    val anchorReferenceUsd: Double,
    val binaryCloseQuestion: String
) {
    VENTAS(
        shortLabel = "Aumentar Ventas",
        angleTag = "Expansión & ROI",
        headlineHook = "Convierte atención en facturación predecible",
        painStatement = "cada semana sin campañas estructuradas y neuromarketing son clientes comprándole a tu competencia",
        sensoryBenefit = "visualiza tu flujo de consultas diarias por WhatsApp escalando con anuncios de precisión",
        anchorReferenceUsd = 540.0,
        binaryCloseQuestion = "¿Prefieres activar la estrategia este lunes o el miércoles para captar el cierre de mes?"
    ),
    CONTROL_POS(
        shortLabel = "Control POS / Caja",
        angleTag = "Orden & Certeza",
        headlineHook = "Cero fugas, control total $/Bs. desde tu móvil",
        painStatement = "llevar inventario y cierres manuales genera pérdidas invisibles y descontrol en caja",
        sensoryBenefit = "siente la tranquilidad de recibir tu cierre auditado cada noche directo en WhatsApp",
        anchorReferenceUsd = 480.0,
        binaryCloseQuestion = "¿Activamos Nexus Ops Pro en modo Retail/Servicios o en modo Comida Rápida?"
    ),
    CIBERSEGURIDAD(
        shortLabel = "Blindar Datos",
        angleTag = "Seguridad AES-256",
        headlineHook = "Protege la reputación y datos de tu empresa",
        painStatement = "una sola brecha en correo, base de datos o servidor puede frenar tus operaciones por días",
        sensoryBenefit = "opera con la calma de tener cifrado AES-256, auditoría y soporte local 24/7",
        anchorReferenceUsd = 420.0,
        binaryCloseQuestion = "¿Iniciamos primero con la auditoría preventiva o con el blindaje integral de servidores?"
    ),
    MARCA_IA(
        shortLabel = "Marca & IA",
        angleTag = "Autoridad Digital",
        headlineHook = "Posiciona tu marca como líder tecnológico",
        painStatement = "una imagen genérica obliga a competir por precio en lugar de cobrar por valor",
        sensoryBenefit = "haz que tu cliente perciba calidad premium desde el primer segundo que ve tu marca",
        anchorReferenceUsd = 460.0,
        binaryCloseQuestion = "¿Empezamos con la identidad visual y logo o incluimos el pack de videos de lanzamiento?"
    )
}

data class PnlObjectionScript(
    val objection: String,
    val technique: String,
    val response: String
)

object PnlSalesEngine {

    fun buildObjectionScripts(
        pain: PnlPainPoint,
        totalUsd: Double,
        totalBs: Double
    ): List<PnlObjectionScript> {
        val dailyUsd = (totalUsd / 30.0).coerceAtLeast(0.01)
        val dailyBs = (totalBs / 30.0).coerceAtLeast(0.01)
        val savingsUsd = (pain.anchorReferenceUsd - totalUsd).coerceAtLeast(0.0)

        return listOf(
            PnlObjectionScript(
                objection = "«Está caro / no tengo presupuesto»",
                technique = "Reencuadre + Fraccionamiento Diario",
                response = "Entiendo que cuidas cada inversión. Dividido en 30 días, son apenas $${String.format(Locale.US, "%.2f", dailyUsd)} USD al día (Bs. ${String.format(Locale.US, "%,.2f", dailyBs)}). ${if (savingsUsd > 0) "Además ahorras $${String.format(Locale.US, "%.0f", savingsUsd)} frente a contratar cada pieza por separado." else "Con una sola venta extra recuperas todo el sistema."}"
            ),
            PnlObjectionScript(
                objection = "«Déjame pensarlo»",
                technique = "Anclaje de Costo de Inacción",
                response = "Totalmente válido. Solo considera esto: ${pain.painStatement}. Mientras lo evalúas, podemos apartar tu cupo de implementación sin compromiso esta semana. ${pain.binaryCloseQuestion}"
            ),
            PnlObjectionScript(
                objection = "«Ahora mismo estamos ocupados»",
                technique = "Inversión del Esfuerzo + Alivio",
                response = "Justamente por eso lo diseñamos llave en mano: nuestro equipo local 24/7 hace la configuración por ti para que tú solo revises los resultados en WhatsApp."
            )
        )
    }

    fun buildClosingPitch(
        clientName: String,
        companyName: String,
        pain: PnlPainPoint,
        items: List<Pair<ServiceCatalogItem, Int>>,
        totalUsd: Double,
        totalBs: Double,
        exchangeRateBs: Double
    ): String {
        val greeting = when {
            clientName.isNotBlank() && companyName.isNotBlank() ->
                "Hola *${clientName.trim()}* (${companyName.trim()}),"
            clientName.isNotBlank() -> "Hola *${clientName.trim()}*,"
            companyName.isNotBlank() -> "Hola equipo de *${companyName.trim()}*,"
            else -> "Hola,"
        }
        val dailyUsd = totalUsd / 30.0
        val anchor = maxOf(pain.anchorReferenceUsd, totalUsd * 1.28)
        val savings = (anchor - totalUsd).coerceAtLeast(0.0)

        val sb = StringBuilder()
        sb.append("$greeting\n\n")
        sb.append("*${pain.headlineHook}.*\n")
        sb.append("Sabemos que ${pain.painStatement}. Por eso preparamos esta solución integral para que ${pain.sensoryBenefit}:\n\n")
        if (items.isEmpty()) {
            sb.append("• Asesoría estratégica personalizada Nexus Ops Pro\n")
        } else {
            items.forEach { (item, qty) ->
                sb.append("✓ ${qty}x ${item.name} — $${String.format(Locale.US, "%.2f", item.priceUsd * qty)}\n")
            }
        }
        sb.append("\n• Valor referencial individual: ~$${String.format(Locale.US, "%.0f", anchor)} USD\n")
        sb.append("• *Inversión Paquete Hoy: $${String.format(Locale.US, "%.2f", totalUsd)} USD* (ahorras $${String.format(Locale.US, "%.0f", savings)})\n")
        sb.append("• Equivalente Bs.: *Bs. ${String.format(Locale.US, "%,.2f", totalBs)}* (tasa ${String.format(Locale.US, "%.2f", exchangeRateBs)})\n")
        sb.append("• Equivale a solo *$${String.format(Locale.US, "%.2f", dailyUsd)}/día* en 30 días.\n\n")
        sb.append("Soporte local 24/7 y arranque prioritario.\n")
        sb.append(pain.binaryCloseQuestion)
        return sb.toString()
    }
}
