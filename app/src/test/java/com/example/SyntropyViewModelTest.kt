package com.example

import com.example.model.SyntropyCatalog
import com.example.viewmodel.AppTab
import com.example.viewmodel.SyntropyUiState
import com.example.viewmodel.SyntropyViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyntropyViewModelTest {

    @Test
    fun quoteTotalsAndTierSelectionComputeAccurately() {
        val vm = SyntropyViewModel()
        assertEquals(150.0, vm.uiState.value.totalUsd, 0.01)

        val microTier = SyntropyCatalog.growthTiers.first { it.id == "tier_micro" }
        vm.addGrowthTier(microTier)

        assertEquals(AppTab.COTIZADOR, vm.uiState.value.currentTab)
        // Initial Nexus POS ($150) + Mantenimiento ($60) + Logotipos ($15) + Imagen ($10) = $235
        assertEquals(235.0, vm.uiState.value.totalUsd, 0.01)
    }

    @Test
    fun whatsAppUrlContainsCompanyAndPhoneNumber() {
        val vm = SyntropyViewModel()
        vm.updateCompanyName("Nova Tech")
        val url = vm.buildWhatsAppUrl()
        assertTrue(url.startsWith("https://wa.me/584243022807?text="))
        assertTrue(url.contains("Nova"))
    }

    @Test
    fun secretLogoTapOpensHiddenAdminOverlayOnFifthTap() {
        val vm = SyntropyViewModel()
        repeat(4) {
            assertFalse(vm.onLogoSecretTap())
            assertFalse(vm.uiState.value.isAdminOverlayOpen)
        }
        assertTrue(vm.onLogoSecretTap())
        assertTrue(vm.uiState.value.isAdminOverlayOpen)

        vm.closeAdminOverlay()
        assertFalse(vm.uiState.value.isAdminOverlayOpen)
    }

    @Test
    fun selectingPageModelPreloadsItemsAndSwitchesToQuote() {
        val vm = SyntropyViewModel()
        val model = SyntropyCatalog.pageModels.first { it.id == "model_cyber_vault" }
        vm.selectPageModel(model, goToQuote = true)

        assertEquals(model.id, vm.uiState.value.selectedModelId)
        assertEquals(model.painPoint, vm.uiState.value.selectedPainPoint)
        assertEquals(AppTab.COTIZADOR, vm.uiState.value.currentTab)
        assertEquals(model.preloadItems.toSet(), vm.uiState.value.quoteQuantities.keys)
    }

    @Test
    fun globalDiscountReducesTotalUsdCorrectly() {
        val state = SyntropyUiState(
            quoteQuantities = mapOf("sw_pos" to 1), // $150
            globalDiscountPercent = 20.0
        )
        assertEquals(150.0, state.subtotalUsd, 0.01)
        assertEquals(30.0, state.discountUsd, 0.01)
        assertEquals(120.0, state.totalUsd, 0.01)
    }
}
