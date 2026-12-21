package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class ServiceCategory(val label: String) {
    SOFTWARE_POS("Software & POS"),
    DISENO_PRODUCCION("Diseño y Producción"),
    MERCADEO_DIGITAL("Mercadeo Digital"),
    CIBERSEGURIDAD("Ciberseguridad"),
    FORMACION("Formación")
}

data class ServicePillar(
    val number: String,
    val title: String,
    val summary: String,
    val detail: String,
    @DrawableRes val artRes: Int
)

data class PageModelTemplate(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val recommendedPriceUsd: Double,
    val highlights: List<String>,
    val painPoint: PnlPainPoint,
    val preloadItems: List<String>,
    @DrawableRes val artRes: Int
)

data class GrowthTierItem(
    val label: String,
    val priceText: String,
    val numericPrice: Double
)

data class GrowthTier(
    val id: String,
    val name: String,
    val badge: String,
    val items: List<GrowthTierItem>,
    val bundlePrice: Double
)

data class NexusFeature(
    val title: String,
    val subtitle: String,
    val badge: String
)

data class ServiceCatalogItem(
    val id: String,
    val category: ServiceCategory,
    val name: String,
    val priceUsd: Double,
    val priceLabel: String,
    val unitLabel: String
)

object SyntropyCatalog {

    const val WHATSAPP_NUMBER_DISPLAY = "(+58) 0424 302 2807"
    const val WHATSAPP_URL = "https://wa.me/584243022807"
    const val DEFAULT_EMAIL = "contacto@syntropylab.com"

    val pageModels = listOf(
        PageModelTemplate(
            id = "model_cyber_vault",
            code = "MODELO /01",
            title = "Bóveda Cyber 3D",
            subtitle = "Landing de autoridad para ciberseguridad, consultoras B2B y software empresarial.",
            badge = "Alta Conversión",
            recommendedPriceUsd = 210.0,
            highlights = listOf("Diseño 3D liviano 60fps", "Cotizador PNL integrado", "Cifrado y auditoría"),
            painPoint = PnlPainPoint.CIBERSEGURIDAD,
            preloadItems = listOf("cb_audit", "cb_hack"),
            artRes = R.drawable.icon_3d_cyber_1797125624850
        ),
        PageModelTemplate(
            id = "model_nexus_pos",
            code = "MODELO /02",
            title = "Nexus POS Retail",
            subtitle = "Vitrina + Sistema POS multimoneda ($ / Bs.) para Comida Rápida, Retail y Servicios.",
            badge = "Más Vendido",
            recommendedPriceUsd = 150.0,
            highlights = listOf("POS multimoneda $/Bs.", "Alertas de stock crítico", "Cierre diario WhatsApp"),
            painPoint = PnlPainPoint.CONTROL_POS,
            preloadItems = listOf("sw_pos"),
            artRes = R.drawable.icon_3d_nexus_1797125627781
        ),
        PageModelTemplate(
            id = "model_ai_agency",
            code = "MODELO /03",
            title = "Agencia IA & Marca",
            subtitle = "Funnel visual con neuromarketing, campañas Meta Ads y producción audiovisual.",
            badge = "Escala Rápida",
            recommendedPriceUsd = 225.0,
            highlights = listOf("Anuncios Meta Ads", "Identidad + Pack Videos", "Guiones de cierre PNL"),
            painPoint = PnlPainPoint.MARCA_IA,
            preloadItems = listOf("mk_meta", "mk_neuro", "ds_logo", "ds_img"),
            artRes = R.drawable.icon_3d_growth_1797125626475
        )
    )

    val servicePillars = listOf(
        ServicePillar(
            number = "/01",
            title = "Vigilancia 24/7\ny Blindaje",
            summary = "Detectamos y neutralizamos amenazas antes de que sean incidentes.",
            detail = "Auditorías de seguridad, hacking ético, protección de servidores, bases de datos y cifrado AES-256.",
            artRes = R.drawable.icon_3d_cyber_1797125624850
        ),
        ServicePillar(
            number = "/02",
            title = "Nexus Ops Pro\nSaaS & POS",
            summary = "POS multimoneda ($ / Bs.), inventario crítico y cierre por WhatsApp.",
            detail = "Perfiles adaptables para Comida Rápida, Retail y Servicios con auditoría en tiempo real y soporte local 24/7.",
            artRes = R.drawable.icon_3d_nexus_1797125627781
        ),
        ServicePillar(
            number = "/03",
            title = "IA, Diseño &\nNeuromarketing",
            summary = "Decodificamos la psicología del consumidor para campañas de precisión.",
            detail = "Producción audiovisual, logotipos, video corporativo, anuncios Meta Ads y desarrollo de software a medida.",
            artRes = R.drawable.icon_3d_growth_1797125626475
        )
    )

    val partners = listOf("zenith", "vexora", "solstice", "cortrex", "omnic")

    val growthTiers = listOf(
        GrowthTier(
            id = "tier_micro",
            name = "Microempresa",
            badge = "Fundación Confiable",
            items = listOf(
                GrowthTierItem("Mantenimiento", "$33.30", 33.30),
                GrowthTierItem("Logotipos", "$15", 15.0),
                GrowthTierItem("Imagen", "$10", 10.0)
            ),
            bundlePrice = 58.30
        ),
        GrowthTier(
            id = "tier_pyme",
            name = "Pymes & Start-Ups",
            badge = "Expansión de Visibilidad",
            items = listOf(
                GrowthTierItem("Soporte", "$77.70", 77.70),
                GrowthTierItem("Capacitación", "$22.20", 22.20),
                GrowthTierItem("Anuncios Meta", "$150 c/u", 150.0)
            ),
            bundlePrice = 249.90
        ),
        GrowthTier(
            id = "tier_grande",
            name = "Empresa Grande",
            badge = "Rendimiento Inteligente",
            items = listOf(
                GrowthTierItem("IA + Neuromarketing", "$150", 150.0),
                GrowthTierItem("Mantenimiento", "$33.00", 33.0),
                GrowthTierItem("Ciberseguridad", "$120", 120.0)
            ),
            bundlePrice = 303.00
        ),
        GrowthTier(
            id = "tier_macro",
            name = "Macro-Empresa",
            badge = "Economía y Protección",
            items = listOf(
                GrowthTierItem("Neuroanálisis", "$80", 80.0),
                GrowthTierItem("Protección", "$90", 90.0)
            ),
            bundlePrice = 170.00
        ),
        GrowthTier(
            id = "tier_corp",
            name = "Macro-Corporación",
            badge = "Dominio y Ecosistema",
            items = listOf(
                GrowthTierItem("Ecosistema", "$333.00", 333.0),
                GrowthTierItem("Soporte 24/7", "$33.30", 33.30)
            ),
            bundlePrice = 366.30
        )
    )

    val nexusFeatures = listOf(
        NexusFeature(
            title = "Punto de Venta (POS) Multimoneda",
            subtitle = "Cobro y conversión instantánea entre Dólares ($) y Bolívares (Bs.).",
            badge = "$ / Bs."
        ),
        NexusFeature(
            title = "Perfiles Adaptables",
            subtitle = "Flujos optimizados para Comida Rápida, Retail y Servicios.",
            badge = "3 Modos"
        ),
        NexusFeature(
            title = "Control de Inventario y Alertas",
            subtitle = "Alertas críticas de stock bajo y trazabilidad por lote.",
            badge = "Tiempo Real"
        ),
        NexusFeature(
            title = "Auditoría, Cierre de Caja y WhatsApp",
            subtitle = "Reportes automáticos de cierre diario directo a tu WhatsApp.",
            badge = "Auto"
        ),
        NexusFeature(
            title = "IA + Neuromarketing",
            subtitle = "Decodificamos la psicología para campañas de alta precisión.",
            badge = "Neural"
        ),
        NexusFeature(
            title = "Ciberseguridad Avanzada AES-256",
            subtitle = "Auditorías integrales, cifrado AES-256 y soporte local 24/7.",
            badge = "AES-256"
        )
    )

    val catalogItems = listOf(
        ServiceCatalogItem("sw_pos", ServiceCategory.SOFTWARE_POS, "Sistema SaaS Nexus Ops Pro (POS / Inventario)", 150.0, "$150", "Implementación"),
        ServiceCatalogItem("sw_custom", ServiceCategory.SOFTWARE_POS, "Desarrollo de Software & Apps a Medida", 250.0, "$250", "Base proyecto"),
        ServiceCatalogItem("ds_logo", ServiceCategory.DISENO_PRODUCCION, "Logotipos Profesionales", 15.0, "$15", "Unidad"),
        ServiceCatalogItem("ds_img", ServiceCategory.DISENO_PRODUCCION, "Creación de Imagen", 10.0, "$10", "Pieza"),
        ServiceCatalogItem("ds_vidpack", ServiceCategory.DISENO_PRODUCCION, "Pack Videos (3 unidades)", 15.0, "$15", "Pack x3"),
        ServiceCatalogItem("ds_photo", ServiceCategory.DISENO_PRODUCCION, "Sesión Fotográfica", 60.0, "$60", "Sesión"),
        ServiceCatalogItem("ds_corpvid", ServiceCategory.DISENO_PRODUCCION, "Video Corporativo", 200.0, "$200", "Producción"),
        ServiceCatalogItem("ds_print", ServiceCategory.DISENO_PRODUCCION, "Diseño Impreso", 30.0, "$30", "Arte"),
        ServiceCatalogItem("mk_social", ServiceCategory.MERCADEO_DIGITAL, "Redes Sociales (Mes)", 150.0, "$150", "Mensual"),
        ServiceCatalogItem("mk_meta", ServiceCategory.MERCADEO_DIGITAL, "Campaña Meta / Ads", 120.0, "$120", "Campaña"),
        ServiceCatalogItem("mk_neuro", ServiceCategory.MERCADEO_DIGITAL, "Neuromarketing", 80.0, "$80", "Estrategia"),
        ServiceCatalogItem("mk_db", ServiceCategory.MERCADEO_DIGITAL, "Consultoría Database", 25.0, "$25", "Sesión"),
        ServiceCatalogItem("cb_audit", ServiceCategory.CIBERSEGURIDAD, "Auditoría de Ciberseguridad", 90.0, "$90", "Auditoría"),
        ServiceCatalogItem("cb_hack", ServiceCategory.CIBERSEGURIDAD, "Hacking Ético (Pentesting)", 120.0, "$120", "Evaluación"),
        ServiceCatalogItem("cb_db", ServiceCategory.CIBERSEGURIDAD, "Seguridad Base de Datos", 70.0, "$70", "Blindaje"),
        ServiceCatalogItem("cb_srv", ServiceCategory.CIBERSEGURIDAD, "Protección de Servidores", 50.0, "$50", "Servidor"),
        ServiceCatalogItem("cb_mail", ServiceCategory.CIBERSEGURIDAD, "Blindaje de Correo", 30.0, "$30", "Dominio"),
        ServiceCatalogItem("cb_maint", ServiceCategory.CIBERSEGURIDAD, "Mantenimiento Preventivo", 60.0, "$60", "Mensual"),
        ServiceCatalogItem("fm_neuro", ServiceCategory.FORMACION, "Psicología / Neuromarketing", 15.0, "$15 c/u", "Por persona")
    )
}
