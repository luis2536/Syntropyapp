package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FunnelEventType
import com.example.data.SalesRepository
import com.example.data.SyntropyDatabase
import com.example.ui.components.WhatsAppQrDialog
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuoteScreen
import com.example.ui.screens.SolutionsScreen
import com.example.ui.screens.Web3DScreen
import com.example.ui.theme.ButterGold
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.PageWhite
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SyntropyLabTheme
import com.example.ui.theme.VaultFrame
import com.example.viewmodel.AppTab
import com.example.viewmodel.SyntropyViewModel
import com.example.viewmodel.SyntropyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SyntropyLabTheme {
                SyntropyApp()
            }
        }
    }
}

@Composable
fun SyntropyApp() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val factory = remember(context) {
        val db = SyntropyDatabase.getInstance(context)
        val repo = SalesRepository(db.salesDao(), db.adminSettingsDao(), db.funnelDao())
        SyntropyViewModelFactory(repo)
    }
    val viewModel: SyntropyViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun sendEmailQuote() {
        viewModel.trackFunnel(FunnelEventType.SEND_WHATSAPP, "Email ${uiState.contactEmail}")
        val subject = "Presupuesto Syntropy Lab — ${uiState.companyName.ifBlank { uiState.clientName.ifBlank { "Propuesta" } }}"
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(uiState.contactEmail)}")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, viewModel.buildPnlPitchText())
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Enviar presupuesto por correo"))
        }
    }

    fun shareCsv(csvContent: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Reporte Ventas Syntropy Lab")
            putExtra(Intent.EXTRA_TEXT, csvContent)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Exportar reporte CSV"))
        }
    }

    // Back gesture closes hidden Admin overlay first, otherwise returns to Inicio tab
    if (uiState.isAdminOverlayOpen) {
        BackHandler {
            viewModel.closeAdminOverlay()
        }
    } else if (uiState.currentTab != AppTab.INICIO) {
        BackHandler {
            viewModel.selectTab(AppTab.INICIO)
        }
    }

    if (uiState.showQrDialog) {
        WhatsAppQrDialog(
            whatsappDisplay = uiState.whatsappDisplay,
            whatsappUrl = uiState.whatsappUrl,
            onDismiss = { viewModel.setQrDialogVisible(false) },
            onOpenWhatsApp = {
                viewModel.setQrDialogVisible(false)
                openUrl(viewModel.buildWhatsAppUrl())
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PageWhite,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NavigationBar(
                    containerColor = VaultFrame,
                    contentColor = Color.White
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = uiState.currentTab == tab
                        val selectedIcon = when (tab) {
                            AppTab.INICIO -> Icons.Rounded.Home
                            AppTab.SOLUCIONES -> Icons.Rounded.Layers
                            AppTab.COTIZADOR -> Icons.Rounded.Calculate
                            AppTab.SHOWCASE -> Icons.Rounded.ViewInAr
                        }
                        val unselectedIcon = when (tab) {
                            AppTab.INICIO -> Icons.Outlined.Home
                            AppTab.SOLUCIONES -> Icons.Outlined.Layers
                            AppTab.COTIZADOR -> Icons.Outlined.Calculate
                            AppTab.SHOWCASE -> Icons.Outlined.ViewInAr
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            icon = {
                                if (tab == AppTab.COTIZADOR && uiState.totalItemCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = ButterGold,
                                                contentColor = DeepInk
                                            ) {
                                                Text(uiState.totalItemCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) selectedIcon else unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) selectedIcon else unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepInk,
                                selectedTextColor = LilacAccent,
                                indicatorColor = LilacAccent,
                                unselectedIconColor = SoftLavender,
                                unselectedTextColor = SoftLavender
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = uiState.currentTab, label = "tabCrossfade") { tab ->
                    when (tab) {
                        AppTab.INICIO -> HomeScreen(
                            uiState = uiState,
                            onCrazyModeChange = viewModel::setCrazyMode,
                            onLogoSecretTap = {
                                if (viewModel.onLogoSecretTap()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            },
                            onSelectPageModel = viewModel::selectPageModel,
                            onToggleServiceCard = viewModel::toggleServiceCard,
                            onNavigateToSolutions = { viewModel.selectTab(AppTab.SOLUCIONES) },
                            onNavigateToQuote = { viewModel.selectTab(AppTab.COTIZADOR) },
                            onNavigateToWeb3D = { viewModel.selectTab(AppTab.SHOWCASE) },
                            onOpenWhatsApp = { openUrl(uiState.whatsappUrl) },
                            onShowQr = { viewModel.setQrDialogVisible(true) }
                        )

                        AppTab.SOLUCIONES -> SolutionsScreen(
                            uiState = uiState,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectNexusProfile = viewModel::selectNexusProfile,
                            onAddGrowthTier = viewModel::addGrowthTier,
                            onAddItem = viewModel::addItem,
                            onDecrementItem = viewModel::decrementItem
                        )

                        AppTab.COTIZADOR -> QuoteScreen(
                            uiState = uiState,
                            onClientNameChange = viewModel::updateClientName,
                            onCompanyNameChange = viewModel::updateCompanyName,
                            onClientPhoneChange = viewModel::updateClientPhone,
                            onExchangeRateChange = viewModel::updateExchangeRate,
                            onSelectPainPoint = viewModel::selectPainPoint,
                            onSelectPaymentMethod = viewModel::selectPaymentMethod,
                            onAddItem = viewModel::addItem,
                            onDecrementItem = viewModel::decrementItem,
                            onClearQuote = viewModel::clearQuote,
                            onSaveToLedger = viewModel::saveQuoteToLedger,
                            onDismissBanner = viewModel::clearStatusBanner,
                            onGoToSolutions = { viewModel.selectTab(AppTab.SOLUCIONES) },
                            onSendWhatsApp = { openUrl(viewModel.buildWhatsAppUrl()) },
                            onSendEmail = ::sendEmailQuote,
                            onPitchCopied = { detail ->
                                viewModel.trackFunnel(FunnelEventType.COPY_PITCH, detail)
                            },
                            onShowQr = { viewModel.setQrDialogVisible(true) }
                        )

                        AppTab.SHOWCASE -> Web3DScreen()
                    }
                }
            }
        }

        // Hidden Private Admin Overlay (unlocked via 5 rapid taps on the Syntropy logo)
        AnimatedVisibility(
            visible = uiState.isAdminOverlayOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PageWhite)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .testTag("admin_hidden_overlay")
            ) {
                AdminScreen(
                    uiState = uiState,
                    onSetupPin = viewModel::setupAdminPin,
                    onUnlockPin = viewModel::unlockAdmin,
                    onChangePin = viewModel::changeAdminPin,
                    onLockAdmin = viewModel::lockAdmin,
                    onClearPinError = viewModel::clearAdminPinError,
                    onSearchChange = viewModel::updateAdminSearch,
                    onStatusFilterChange = viewModel::updateAdminStatusFilter,
                    onUpdateGoal = viewModel::updateMonthlyGoal,
                    onAddManualSale = viewModel::addManualSale,
                    onUpdateSaleStatus = viewModel::updateSaleStatus,
                    onDeleteSale = viewModel::deleteSale,
                    onExportCsv = { shareCsv(viewModel.buildCsvExportText()) },
                    onSendExecutiveWhatsApp = { openUrl(viewModel.buildExecutiveReportUrl()) },
                    onSaveStorefrontConfig = viewModel::saveStorefrontConfig,
                    onTestRemoteEndpoint = viewModel::testRemoteEndpoint,
                    onPushConfigToRemote = viewModel::pushConfigToRemote,
                    onPullConfigFromRemote = viewModel::pullConfigFromRemote,
                    onClearFunnel = viewModel::clearFunnelEvents,
                    onClose = viewModel::closeAdminOverlay,
                    onDismissBanner = viewModel::clearStatusBanner
                )
            }
        }
    }
}
