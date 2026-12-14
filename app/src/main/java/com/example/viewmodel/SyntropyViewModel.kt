package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.GrowthTier
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceCategory
import com.example.model.SyntropyCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URLEncoder
import java.util.Locale

enum class AppTab(val label: String) {
    INICIO("Inicio 3D"),
    SOLUCIONES("Soluciones"),
    COTIZADOR("Cotizador"),
    WEB_3D("Web 3D")
}

data class SyntropyUiState(
    val currentTab: AppTab = AppTab.INICIO,
    val crazyMode: Boolean = true,
    val activeServiceIndex: Int? = null,
    val selectedCategory: ServiceCategory? = null,
    val selectedNexusProfile: String = "Retail",
    val quoteQuantities: Map<String, Int> = mapOf("sw_pos" to 1),
    val companyName: String = "",
    val exchangeRateBs: Double = 60.0,
    val showQrDialog: Boolean = false
) {
    val selectedItems: List<Pair<ServiceCatalogItem, Int>>
        get() = quoteQuantities.entries.mapNotNull { (id, qty) ->
            if (qty <= 0) null
            else SyntropyCatalog.catalogItems.find { it.id == id }?.let { it to qty }
        }

    val totalUsd: Double
        get() = selectedItems.sumOf { (item, qty) -> item.priceUsd * qty }

    val totalBs: Double
        get() = totalUsd * exchangeRateBs

    val totalItemCount: Int
        get() = quoteQuantities.values.sum()
}

class SyntropyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SyntropyUiState())
    val uiState: StateFlow<SyntropyUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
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
    }

    fun clearQuote() {
        _uiState.update { it.copy(quoteQuantities = emptyMap()) }
    }

    fun updateCompanyName(name: String) {
        _uiState.update { it.copy(companyName = name) }
    }

    fun updateExchangeRate(rateText: String) {
        val parsed = rateText.toDoubleOrNull()
        if (parsed != null && parsed > 0) {
            _uiState.update { it.copy(exchangeRateBs = parsed) }
        }
    }

    fun setQrDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showQrDialog = visible) }
    }

    fun buildWhatsAppUrl(): String {
        val state = _uiState.value
        val sb = StringBuilder()
        sb.append("Hola *Syntropy Intelligence Lab*, solicito cotización")
        if (state.companyName.isNotBlank()) {
            sb.append(" para *${state.companyName.trim()}*")
        }
        sb.append(":\n\n")
        if (state.selectedItems.isEmpty()) {
            sb.append("• Información general de planes y Nexus Ops Pro.\n")
        } else {
            state.selectedItems.forEach { (item, qty) ->
                val sub = item.priceUsd * qty
                sb.append("• ${qty}x ${item.name} — $${String.format(Locale.US, "%.2f", sub)}\n")
            }
            sb.append("\n*Total Estimado:* $${String.format(Locale.US, "%.2f", state.totalUsd)} USD")
            sb.append(" (Bs. ${String.format(Locale.US, "%,.2f", state.totalBs)})")
        }
        val encoded = URLEncoder.encode(sb.toString(), "UTF-8").replace("+", "%20")
        return "${SyntropyCatalog.WHATSAPP_URL}?text=$encoded"
    }
}
