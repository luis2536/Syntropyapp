package com.example

import com.example.model.SyntropyCatalog
import com.example.viewmodel.AppTab
import com.example.viewmodel.SyntropyViewModel
import org.junit.Assert.assertEquals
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
}
