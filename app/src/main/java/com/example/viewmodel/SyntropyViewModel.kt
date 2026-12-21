package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FunnelEventEntity
import com.example.data.FunnelEventType
import com.example.data.PaymentMethod
import com.example.data.RemoteConfigPayload
import com.example.data.RemoteSyncClient
import com.example.data.SaleRecordEntity
import com.example.data.SaleStatus
import com.example.data.SalesAnalytics
import com.example.data.SalesAnalyticsCalculator
import com.example.data.SalesRepository
import com.example.model.GrowthTier
import com.example.model.PageModelTemplate
import com.example.model.PnlPainPoint
import com.example.model.PnlSalesEngine
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceCategory
import com.example.model.SyntropyCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.Locale

enum class AppTab(val label: String) {
    INICIO("Inicio"),
    SOLUCIONES("Planes"),
    COTIZADOR("Cotizar"),
    SHOWCASE("Showcase")
}

data class SyntropyUiState(
    val currentTab: AppTab = AppTab.INICIO,
    val isAdminOverlayOpen: Boolean = false,
    val crazyMode: Boolean = true,
    val activeServiceIndex: Int? = null,
    val selectedModelId: String = SyntropyCatalog.pageModels.first().id,
    val selectedCategory: ServiceCategory? = null,
    val selectedNexusProfile: String = "Retail",
    val quoteQuantities: Map<String, Int> = mapOf("sw_pos" to 1),
    val clientName: String = "",
    val companyName: String = "",
    val clientPhone: String = "",
    val selectedPainPoint: PnlPainPoint = PnlPainPoint.VENTAS,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.ZELLE,
    val exchangeRateBs: Double = 60.0,
    val contactEmail: String = SyntropyCatalog.DEFAULT_EMAIL,
    val whatsappDisplay: String = SyntropyCatalog.WHATSAPP_NUMBER_DISPLAY,
    val whatsappUrl: String = SyntropyCatalog.WHATSAPP_URL,
    val promoBannerText: String = "Cupos limitados esta semana · Diagnóstico + Cierre PNL prioritario",
    val globalDiscountPercent: Double = 0.0,
    val showQrDialog: Boolean = false,
    val statusBanner: String? = null,

    // Admin Local-First & Remote Hub State
    val isAdminSettingsLoaded: Boolean = false,
    val isAdminPinConfigured: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val isAdminBusy: Boolean = false,
    val adminPinError: String? = null,
    val failedPinAttempts: Int = 0,
    val adminLockoutUntilMillis: Long = 0L,
    val monthlyGoalUsd: Double = 2500.0,
    val remoteEndpointUrl: String = "",
    val remoteApiToken: String = "",
    val remoteSyncStatus: String? = null,
    val salesRecords: List<SaleRecordEntity> = emptyList(),
    val funnelEvents: List<FunnelEventEntity> = emptyList(),
    val analytics: SalesAnalytics = SalesAnalytics(),
    val adminSearchQuery: String = "",
    val adminStatusFilter: SaleStatus? = null
) {
    val selectedItems: List<Pair<ServiceCatalogItem, Int>>
        get() = quoteQuantities.entries.mapNotNull { (id, qty) ->
            if (qty <= 0) null
            else SyntropyCatalog.catalogItems.find { it.id == id }?.let { it to qty }
        }

    val subtotalUsd: Double
        get() = selectedItems.sumOf { (item, qty) -> item.priceUsd * qty }

    val discountUsd: Double
        get() = (subtotalUsd * (globalDiscountPercent.coerceIn(0.0, 50.0) / 100.0))

    val totalUsd: Double
        get() = (subtotalUsd - discountUsd).coerceAtLeast(0.0)

    val totalBs: Double
        get() = totalUsd * exchangeRateBs

    val totalItemCount: Int
        get() = quoteQuantities.values.sum()

    val filteredAdminSales: List<SaleRecordEntity>
        get() {
            val q = adminSearchQuery.trim().lowercase(Locale.getDefault())
            return salesRecords.filter { rec ->
                val matchesStatus = adminStatusFilter == null ||
                    SaleStatus.fromStorage(rec.status) == adminStatusFilter
                val matchesQuery = q.isEmpty() ||
                    rec.clientName.lowercase(Locale.getDefault()).contains(q) ||
                    rec.companyName.lowercase(Locale.getDefault()).contains(q) ||
                    rec.phone.lowercase(Locale.getDefault()).contains(q) ||
                    rec.itemsSummary.lowercase(Locale.getDefault()).contains(q) ||
                    rec.categoryTag.lowercase(Locale.getDefault()).contains(q)
                matchesStatus && matchesQuery
            }
        }
}

class SyntropyViewModel(
    private val repository: SalesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SyntropyUiState(isAdminSettingsLoaded = repository == null)
    )
    val uiState: StateFlow<SyntropyUiState> = _uiState.asStateFlow()

    private var secretTapCount = 0
    private var lastSecretTapMs = 0L

    init {
        if (repository != null) {
            observePersistence(repository)
        }
    }

    private fun observePersistence(repo: SalesRepository) {
        viewModelScope.launch {
            repo.adminSettings.collect { settings ->
                _uiState.update { state ->
                    val goal = settings?.monthlyGoalUsd ?: state.monthlyGoalUsd
                    state.copy(
                        isAdminSettingsLoaded = true,
                        isAdminPinConfigured = settings != null && settings.pinHashBase64.isNotBlank(),
                        monthlyGoalUsd = goal,
                        exchangeRateBs = settings?.defaultRateBs ?: state.exchangeRateBs,
                        contactEmail = settings?.contactEmail ?: state.contactEmail,
                        whatsappDisplay = settings?.whatsappDisplay ?: state.whatsappDisplay,
                        whatsappUrl = settings?.whatsappUrl ?: state.whatsappUrl,
                        promoBannerText = settings?.promoBannerText ?: state.promoBannerText,
                        globalDiscountPercent = settings?.globalDiscountPercent ?: state.globalDiscountPercent,
                        remoteEndpointUrl = settings?.remoteEndpointUrl ?: state.remoteEndpointUrl,
                        remoteApiToken = settings?.remoteApiToken ?: state.remoteApiToken,
                        analytics = SalesAnalyticsCalculator.compute(state.salesRecords, goal, state.funnelEvents)
                    )
                }
            }
        }
        viewModelScope.launch {
            repo.allSales.collect { records ->
                _uiState.update { state ->
                    state.copy(
                        salesRecords = records,
                        analytics = SalesAnalyticsCalculator.compute(records, state.monthlyGoalUsd, state.funnelEvents)
                    )
                }
            }
        }
        viewModelScope.launch {
            repo.allFunnelEvents.collect { events ->
                _uiState.update { state ->
                    state.copy(
                        funnelEvents = events,
                        analytics = SalesAnalyticsCalculator.compute(state.salesRecords, state.monthlyGoalUsd, events)
                    )
                }
            }
        }
    }

    /**
     * Hidden Admin gesture: 5 rapid taps on the Syntropy logo mark open the private Admin panel.
     */
    fun onLogoSecretTap(): Boolean {
        val now = System.currentTimeMillis()
        if (now - lastSecretTapMs > 2200L) {
            secretTapCount = 1
        } else {
            secretTapCount++
        }
        lastSecretTapMs = now
        if (secretTapCount >= 5) {
            secretTapCount = 0
            _uiState.update { it.copy(isAdminOverlayOpen = true, adminPinError = null) }
            return true
        }
        return false
    }

    fun closeAdminOverlay() {
        _uiState.update { it.copy(isAdminOverlayOpen = false, isAdminUnlocked = false, adminPinError = null) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, statusBanner = null) }
        if (tab == AppTab.COTIZADOR) {
            trackFunnel(FunnelEventType.START_QUOTE, "Tab Cotizador")
        }
    }

    fun selectPageModel(model: PageModelTemplate, goToQuote: Boolean = false) {
        val preloaded = model.preloadItems.associateWith { 1 }
        _uiState.update { state ->
            state.copy(
                selectedModelId = model.id,
                selectedPainPoint = if (goToQuote) model.painPoint else state.selectedPainPoint,
                quoteQuantities = if (goToQuote) preloaded else state.quoteQuantities,
                currentTab = if (goToQuote) AppTab.COTIZADOR else state.currentTab
            )
        }
        trackFunnel(if (goToQuote) FunnelEventType.START_QUOTE else FunnelEventType.VIEW_MODEL, model.title)
    }

    fun trackFunnel(type: FunnelEventType, detail: String = "") {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.recordFunnelEvent(type, detail)
        }
    }

    fun clearFunnelEvents() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.clearFunnelEvents()
            _uiState.update { it.copy(statusBanner = "Eventos de embudo reiniciados.") }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun setCrazyMode(enabled: Boolean) {
        _uiState.update { it.copy(crazyMode = enabled) }
    }

    fun toggleServiceCard(index: Int) {
        _uiState.update { state ->
            state.copy(activeServiceIndex = if (state.activeServiceIndex == index) null else index)
        }
    }

    fun selectCategory(category: ServiceCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectNexusProfile(profile: String) {
        _uiState.update { it.copy(selectedNexusProfile = profile) }
    }

    fun selectPainPoint(painPoint: PnlPainPoint) {
        _uiState.update { it.copy(selectedPainPoint = painPoint) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun addItem(itemId: String) {
        _uiState.update { state ->
            val current = state.quoteQuantities[itemId] ?: 0
            state.copy(quoteQuantities = state.quoteQuantities + (itemId to (current + 1)))
        }
    }

    fun decrementItem(itemId: String) {
        _uiState.update { state ->
            val current = state.quoteQuantities[itemId] ?: 0
            val nextMap = if (current <= 1) {
                state.quoteQuantities - itemId
            } else {
                state.quoteQuantities + (itemId to (current - 1))
            }
            state.copy(quoteQuantities = nextMap)
        }
    }

    fun addGrowthTier(tier: GrowthTier) {
        _uiState.update { state ->
            val nextMap = state.quoteQuantities.toMutableMap()
            when (tier.id) {
                "tier_micro" -> {
                    nextMap["cb_maint"] = (nextMap["cb_maint"] ?: 0) + 1
                    nextMap["ds_logo"] = (nextMap["ds_logo"] ?: 0) + 1
                    nextMap["ds_img"] = (nextMap["ds_img"] ?: 0) + 1
                }
                "tier_pyme" -> {
                    nextMap["cb_srv"] = (nextMap["cb_srv"] ?: 0) + 1
                    nextMap["fm_neuro"] = (nextMap["fm_neuro"] ?: 0) + 1
                    nextMap["mk_meta"] = (nextMap["mk_meta"] ?: 0) + 1
                }
                "tier_grande" -> {
                    nextMap["mk_neuro"] = (nextMap["mk_neuro"] ?: 0) + 1
                    nextMap["cb_audit"] = (nextMap["cb_audit"] ?: 0) + 1
                    nextMap["cb_maint"] = (nextMap["cb_maint"] ?: 0) + 1
                }
                "tier_macro" -> {
                    nextMap["mk_neuro"] = (nextMap["mk_neuro"] ?: 0) + 1
                    nextMap["cb_audit"] = (nextMap["cb_audit"] ?: 0) + 1
                }
                "tier_corp" -> {
                    nextMap["sw_custom"] = (nextMap["sw_custom"] ?: 0) + 1
                    nextMap["sw_pos"] = (nextMap["sw_pos"] ?: 0) + 1
                    nextMap["cb_hack"] = (nextMap["cb_hack"] ?: 0) + 1
                }
            }
            state.copy(quoteQuantities = nextMap, currentTab = AppTab.COTIZADOR)
        }
        trackFunnel(FunnelEventType.START_QUOTE, tier.name)
    }

    fun clearQuote() {
        _uiState.update { it.copy(quoteQuantities = emptyMap()) }
    }

    fun updateClientName(name: String) {
        _uiState.update { it.copy(clientName = name) }
    }

    fun updateCompanyName(name: String) {
        _uiState.update { it.copy(companyName = name) }
    }

    fun updateClientPhone(phone: String) {
        _uiState.update { it.copy(clientPhone = phone) }
    }

    fun updateExchangeRate(rateText: String) {
        val normalized = rateText.replace(',', '.')
        val parsed = normalized.toDoubleOrNull()
        if (parsed != null && parsed in 0.01..1_000_000.0) {
            _uiState.update { it.copy(exchangeRateBs = parsed) }
            repository?.let { repo ->
                if (_uiState.value.isAdminPinConfigured) {
                    viewModelScope.launch { repo.updateDefaultRate(parsed) }
                }
            }
        }
    }

    fun setQrDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showQrDialog = visible) }
    }

    fun buildPnlPitchText(): String {
        val state = _uiState.value
        val pitch = PnlSalesEngine.buildClosingPitch(
            clientName = state.clientName,
            companyName = state.companyName,
            pain = state.selectedPainPoint,
            items = state.selectedItems,
            totalUsd = state.totalUsd,
            totalBs = state.totalBs,
            exchangeRateBs = state.exchangeRateBs
        )
        return if (state.globalDiscountPercent > 0.0) {
            "$pitch\n\n(Incluye descuento especial activo: ${String.format(Locale.US, "%.0f", state.globalDiscountPercent)}%)"
        } else pitch
    }

    fun buildWhatsAppUrl(): String {
        trackFunnel(FunnelEventType.SEND_WHATSAPP, _uiState.value.selectedPainPoint.angleTag)
        val encoded = URLEncoder.encode(buildPnlPitchText(), "UTF-8").replace("+", "%20")
        return "${_uiState.value.whatsappUrl}?text=$encoded"
    }

    fun saveQuoteToLedger(status: SaleStatus) {
        val repo = repository ?: run {
            _uiState.update { it.copy(statusBanner = "Base de datos local no disponible.") }
            return
        }
        val state = _uiState.value
        if (state.selectedItems.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "Agrega al menos un servicio antes de guardar.") }
            return
        }
        val itemsSummary = state.selectedItems.joinToString(" + ") { (item, qty) ->
            "${qty}x ${item.name}"
        }
        val topCategory = state.selectedItems
            .groupBy { it.first.category.label }
            .maxByOrNull { entry -> entry.value.sumOf { it.first.priceUsd * it.second } }
            ?.key ?: "General"

        val record = SaleRecordEntity(
            clientName = state.clientName.trim().ifBlank { "Cliente WhatsApp" },
            companyName = state.companyName.trim().ifBlank { "Sin empresa" },
            phone = state.clientPhone.trim(),
            itemsSummary = itemsSummary,
            categoryTag = topCategory,
            totalUsd = state.totalUsd,
            exchangeRateBs = state.exchangeRateBs,
            totalBs = state.totalBs,
            status = status.name,
            paymentMethod = if (status == SaleStatus.CERRADA) state.selectedPaymentMethod.name else PaymentMethod.POR_DEFINIR.name,
            pnlAngle = state.selectedPainPoint.angleTag,
            notes = "Creado desde Cotizador PNL"
        )
        viewModelScope.launch {
            repo.insertSale(record)
            repo.recordFunnelEvent(
                if (status == SaleStatus.CERRADA) FunnelEventType.CLOSE_SALE else FunnelEventType.SAVE_LEAD,
                record.companyName
            )
            _uiState.update {
                it.copy(statusBanner = "Presupuesto enviado al sistema (${status.label}).")
            }
        }
    }

    // ================= ADMIN SECURITY & CRUD =================

    fun setupAdminPin(pin: String, confirmPin: String) {
        val cleanPin = pin.trim()
        if (cleanPin.length < 4) {
            _uiState.update { it.copy(adminPinError = "La clave debe tener mínimo 4 caracteres.") }
            return
        }
        if (cleanPin != confirmPin.trim()) {
            _uiState.update { it.copy(adminPinError = "Las claves no coinciden.") }
            return
        }
        val repo = repository ?: return
        _uiState.update { it.copy(isAdminBusy = true, adminPinError = null) }
        viewModelScope.launch {
            withContext(Dispatchers.Default) {
                repo.setupOrUpdatePin(
                    pin = cleanPin,
                    monthlyGoalUsd = _uiState.value.monthlyGoalUsd,
                    defaultRateBs = _uiState.value.exchangeRateBs
                )
            }
            _uiState.update {
                it.copy(
                    isAdminBusy = false,
                    isAdminPinConfigured = true,
                    isAdminUnlocked = true,
                    failedPinAttempts = 0,
                    adminLockoutUntilMillis = 0L,
                    adminPinError = null
                )
            }
        }
    }

    fun unlockAdmin(pin: String) {
        val now = System.currentTimeMillis()
        val state = _uiState.value
        if (now < state.adminLockoutUntilMillis) {
            val secs = ((state.adminLockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
            _uiState.update { it.copy(adminPinError = "Panel bloqueado. Espera ${secs}s.") }
            return
        }
        val repo = repository ?: return
        _uiState.update { it.copy(isAdminBusy = true, adminPinError = null) }
        viewModelScope.launch {
            val valid = withContext(Dispatchers.Default) {
                repo.verifyAdminPin(pin.trim())
            }
            if (valid) {
                _uiState.update {
                    it.copy(
                        isAdminBusy = false,
                        isAdminUnlocked = true,
                        failedPinAttempts = 0,
                        adminLockoutUntilMillis = 0L,
                        adminPinError = null
                    )
                }
            } else {
                val fails = state.failedPinAttempts + 1
                val lockout = if (fails >= 5) System.currentTimeMillis() + 30_000L else 0L
                val msg = if (lockout > 0L) {
                    "Demasiados intentos. Bloqueo de seguridad por 30s."
                } else {
                    "Clave incorrecta ($fails/5)."
                }
                _uiState.update {
                    it.copy(
                        isAdminBusy = false,
                        failedPinAttempts = if (lockout > 0L) 0 else fails,
                        adminLockoutUntilMillis = lockout,
                        adminPinError = msg
                    )
                }
            }
        }
    }

    fun changeAdminPin(currentPin: String, newPin: String, confirmNewPin: String, onSuccess: () -> Unit) {
        val cleanNew = newPin.trim()
        if (cleanNew.length < 4) {
            _uiState.update { it.copy(adminPinError = "La nueva clave debe tener mínimo 4 caracteres.") }
            return
        }
        if (cleanNew != confirmNewPin.trim()) {
            _uiState.update { it.copy(adminPinError = "La confirmación no coincide.") }
            return
        }
        val repo = repository ?: return
        _uiState.update { it.copy(isAdminBusy = true, adminPinError = null) }
        viewModelScope.launch {
            val ok = withContext(Dispatchers.Default) {
                if (repo.verifyAdminPin(currentPin.trim())) {
                    repo.setupOrUpdatePin(
                        pin = cleanNew,
                        monthlyGoalUsd = _uiState.value.monthlyGoalUsd,
                        defaultRateBs = _uiState.value.exchangeRateBs
                    )
                    true
                } else false
            }
            if (ok) {
                _uiState.update {
                    it.copy(
                        isAdminBusy = false,
                        adminPinError = null,
                        statusBanner = "Clave de administrador actualizada."
                    )
                }
                onSuccess()
            } else {
                _uiState.update {
                    it.copy(isAdminBusy = false, adminPinError = "La clave actual no es correcta.")
                }
            }
        }
    }

    fun lockAdmin() {
        _uiState.update { it.copy(isAdminUnlocked = false, adminPinError = null) }
    }

    fun clearAdminPinError() {
        _uiState.update { it.copy(adminPinError = null) }
    }

    fun updateAdminSearch(query: String) {
        _uiState.update { it.copy(adminSearchQuery = query) }
    }

    fun updateAdminStatusFilter(status: SaleStatus?) {
        _uiState.update { it.copy(adminStatusFilter = status) }
    }

    fun updateMonthlyGoal(goalText: String) {
        val parsed = goalText.replace(',', '.').toDoubleOrNull() ?: return
        if (parsed <= 0.0) return
        val repo = repository ?: return
        viewModelScope.launch {
            repo.updateMonthlyGoal(parsed)
        }
    }

    fun saveStorefrontConfig(
        contactEmail: String,
        whatsappDisplay: String,
        promoBannerText: String,
        globalDiscountText: String,
        remoteEndpointUrl: String,
        remoteApiToken: String
    ) {
        val repo = repository ?: return
        val discount = globalDiscountText.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 50.0) ?: 0.0
        val cleanEndpoint = if (remoteEndpointUrl.isBlank()) "" else RemoteSyncClient.validateEndpointUrl(remoteEndpointUrl)
        if (remoteEndpointUrl.isNotBlank() && cleanEndpoint == null) {
            _uiState.update {
                it.copy(remoteSyncStatus = "URL inválida. Usa https:// o http://servidor:puerto")
            }
            return
        }
        viewModelScope.launch {
            repo.saveStorefrontConfig(
                monthlyGoalUsd = _uiState.value.monthlyGoalUsd,
                defaultRateBs = _uiState.value.exchangeRateBs,
                contactEmail = contactEmail,
                whatsappDisplay = whatsappDisplay,
                promoBannerText = promoBannerText,
                globalDiscountPercent = discount,
                remoteEndpointUrl = cleanEndpoint ?: "",
                remoteApiToken = remoteApiToken
            )
            _uiState.update {
                it.copy(
                    remoteSyncStatus = "Configuración guardada localmente.",
                    statusBanner = "Configuración comercial actualizada."
                )
            }
        }
    }

    fun testRemoteEndpoint(url: String, token: String) {
        _uiState.update { it.copy(remoteSyncStatus = "Probando conexión al puerto principal...") }
        viewModelScope.launch {
            val result = RemoteSyncClient.testConnection(url, token)
            _uiState.update { state ->
                state.copy(
                    remoteSyncStatus = result.fold(
                        onSuccess = { msg -> "OK: $msg" },
                        onFailure = { err -> "Error: ${err.message ?: "No reachable"}" }
                    )
                )
            }
        }
    }

    fun pushConfigToRemote(url: String, token: String) {
        val s = _uiState.value
        val payload = RemoteConfigPayload(
            monthlyGoalUsd = s.monthlyGoalUsd,
            defaultRateBs = s.exchangeRateBs,
            contactEmail = s.contactEmail,
            whatsappDisplay = s.whatsappDisplay,
            whatsappUrl = s.whatsappUrl,
            promoBannerText = s.promoBannerText,
            globalDiscountPercent = s.globalDiscountPercent
        )
        _uiState.update { it.copy(remoteSyncStatus = "Publicando configuración al servidor...") }
        viewModelScope.launch {
            val result = RemoteSyncClient.pushConfig(url, token, payload)
            _uiState.update { state ->
                state.copy(
                    remoteSyncStatus = result.fold(
                        onSuccess = { ok -> if (ok) "Configuración publicada al puerto principal." else "Servidor no confirmó la publicación." },
                        onFailure = { err -> "Error al publicar: ${err.message}" }
                    )
                )
            }
        }
    }

    fun pullConfigFromRemote(url: String, token: String) {
        val repo = repository ?: return
        _uiState.update { it.copy(remoteSyncStatus = "Sincronizando configuración remota...") }
        viewModelScope.launch {
            val result = RemoteSyncClient.pullConfig(url, token)
            result.onSuccess { cfg ->
                repo.saveStorefrontConfig(
                    monthlyGoalUsd = cfg.monthlyGoalUsd,
                    defaultRateBs = cfg.defaultRateBs,
                    contactEmail = cfg.contactEmail,
                    whatsappDisplay = cfg.whatsappDisplay,
                    promoBannerText = cfg.promoBannerText,
                    globalDiscountPercent = cfg.globalDiscountPercent,
                    remoteEndpointUrl = url,
                    remoteApiToken = token
                )
                _uiState.update { it.copy(remoteSyncStatus = "Configuración descargada y aplicada.") }
            }.onFailure { err ->
                _uiState.update { it.copy(remoteSyncStatus = "Error al sincronizar: ${err.message}") }
            }
        }
    }

    fun addManualSale(
        clientName: String,
        companyName: String,
        phone: String,
        serviceSummary: String,
        categoryTag: String,
        amountUsd: Double,
        status: SaleStatus,
        paymentMethod: PaymentMethod,
        pnlAngle: String,
        notes: String
    ) {
        val repo = repository ?: return
        val rate = _uiState.value.exchangeRateBs
        viewModelScope.launch {
            repo.insertSale(
                SaleRecordEntity(
                    clientName = clientName.trim().ifBlank { "Cliente Directo" },
                    companyName = companyName.trim().ifBlank { "Independiente" },
                    phone = phone.trim(),
                    itemsSummary = serviceSummary.trim().ifBlank { "Servicio Syntropy" },
                    categoryTag = categoryTag,
                    totalUsd = amountUsd.coerceAtLeast(0.01),
                    exchangeRateBs = rate,
                    totalBs = amountUsd.coerceAtLeast(0.01) * rate,
                    status = status.name,
                    paymentMethod = paymentMethod.name,
                    pnlAngle = pnlAngle,
                    notes = notes.trim()
                )
            )
            _uiState.update { it.copy(statusBanner = "Venta registrada en el panel.") }
        }
    }

    fun updateSaleStatus(id: Long, status: SaleStatus, paymentMethod: PaymentMethod) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.updateStatusAndPayment(id, status, paymentMethod)
            if (status == SaleStatus.CERRADA) {
                repo.recordFunnelEvent(FunnelEventType.CLOSE_SALE, "ID #$id")
            }
        }
    }

    fun deleteSale(id: Long) {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteSaleById(id)
        }
    }

    fun buildCsvExportText(): String = SalesAnalyticsCalculator.formatCsv(_uiState.value.salesRecords)

    fun buildExecutiveReportUrl(): String = SalesAnalyticsCalculator.buildExecutiveWhatsAppUrl(
        basePhoneUrl = _uiState.value.whatsappUrl,
        analytics = _uiState.value.analytics,
        monthlyGoalUsd = _uiState.value.monthlyGoalUsd
    )
}

class SyntropyViewModelFactory(
    private val repository: SalesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SyntropyViewModel::class.java)) {
            return SyntropyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
