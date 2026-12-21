package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentMethod
import com.example.data.SaleRecordEntity
import com.example.data.SaleStatus
import com.example.model.PnlPainPoint
import com.example.model.ServiceCategory
import com.example.ui.components.AdminKpiGrid
import com.example.ui.components.AdminRevenueBarChart
import com.example.ui.components.BreakdownCard
import com.example.ui.components.FunnelConversionCard
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VaultElevated
import com.example.ui.theme.VaultFrame
import com.example.ui.theme.WhatsAppGreen
import com.example.viewmodel.SyntropyUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminScreen(
    uiState: SyntropyUiState,
    onSetupPin: (String, String) -> Unit,
    onUnlockPin: (String) -> Unit,
    onChangePin: (String, String, String, () -> Unit) -> Unit,
    onLockAdmin: () -> Unit,
    onClearPinError: () -> Unit,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (SaleStatus?) -> Unit,
    onUpdateGoal: (String) -> Unit,
    onAddManualSale: (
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
    ) -> Unit,
    onUpdateSaleStatus: (Long, SaleStatus, PaymentMethod) -> Unit,
    onDeleteSale: (Long) -> Unit,
    onExportCsv: () -> Unit,
    onSendExecutiveWhatsApp: () -> Unit,
    onSaveStorefrontConfig: (
        contactEmail: String,
        whatsappDisplay: String,
        promoBannerText: String,
        globalDiscountText: String,
        remoteEndpointUrl: String,
        remoteApiToken: String
    ) -> Unit,
    onTestRemoteEndpoint: (String, String) -> Unit,
    onPushConfigToRemote: (String, String) -> Unit,
    onPullConfigFromRemote: (String, String) -> Unit,
    onClearFunnel: () -> Unit,
    onClose: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!uiState.isAdminSettingsLoaded) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LilacAccent)
        }
        return
    }

    if (!uiState.isAdminPinConfigured) {
        AdminPinSetupView(
            isBusy = uiState.isAdminBusy,
            errorText = uiState.adminPinError,
            onClearError = onClearPinError,
            onSubmit = onSetupPin,
            onClose = onClose,
            modifier = modifier
        )
        return
    }

    if (!uiState.isAdminUnlocked) {
        AdminPinUnlockView(
            isBusy = uiState.isAdminBusy,
            errorText = uiState.adminPinError,
            onClearError = onClearPinError,
            onUnlock = onUnlockPin,
            onClose = onClose,
            modifier = modifier
        )
        return
    }

    var showGoalDialog by remember { mutableStateOf(false) }
    var showAddSaleDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<SaleRecordEntity?>(null) }
    var closeCandidate by remember { mutableStateOf<SaleRecordEntity?>(null) }

    if (showGoalDialog) {
        EditGoalDialog(
            currentGoal = uiState.monthlyGoalUsd,
            onDismiss = { showGoalDialog = false },
            onSave = {
                onUpdateGoal(it)
                showGoalDialog = false
            }
        )
    }

    if (showAddSaleDialog) {
        ManualSaleDialog(
            onDismiss = { showAddSaleDialog = false },
            onConfirm = { client, company, phone, summary, cat, amount, status, method, angle, notes ->
                onAddManualSale(client, company, phone, summary, cat, amount, status, method, angle, notes)
                showAddSaleDialog = false
            }
        )
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            isBusy = uiState.isAdminBusy,
            errorText = uiState.adminPinError,
            onDismiss = {
                onClearPinError()
                showChangePinDialog = false
            },
            onSubmit = { current, newPin, confirm ->
                onChangePin(current, newPin, confirm) {
                    showChangePinDialog = false
                }
            }
        )
    }

    deleteCandidate?.let { record ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = VaultFrame,
            title = { Text("Eliminar registro", color = Color.White) },
            text = {
                Text(
                    "¿Eliminar la operación de ${record.clientName} ($${String.format(Locale.US, "%.2f", record.totalUsd)})?",
                    color = SoftLavender
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSale(record.id)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7A7A), contentColor = DeepInk)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Cancelar", color = SoftLavender)
                }
            }
        )
    }

    closeCandidate?.let { record ->
        ConfirmCloseSaleDialog(
            record = record,
            onDismiss = { closeCandidate = null },
            onConfirm = { method ->
                onUpdateSaleStatus(record.id, SaleStatus.CERRADA, method)
                closeCandidate = null
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Admin Security Controls
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(ButterGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Panel Administrador",
                                    tint = DeepInk
                                )
                            }
                            Column {
                                Text(
                                    text = "PANEL PRIVADO LOCAL-FIRST",
                                    color = CyberCyan,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Control de Ventas",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = { showChangePinDialog = true },
                                modifier = Modifier.testTag("admin_change_pin_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = "Cambiar clave",
                                    tint = LilacAccent
                                )
                            }
                            IconButton(
                                onClick = onLockAdmin,
                                modifier = Modifier.testTag("admin_lock_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Bloquear panel",
                                    tint = ButterGold
                                )
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("admin_close_overlay_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Salir al modo público",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    uiState.statusBanner?.let { banner ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            onClick = onDismissBanner,
                            shape = RoundedCornerShape(12.dp),
                            color = WhatsAppGreen.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = banner,
                                color = Color.White,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Row: Registrar Venta / Exportar CSV / Reporte WhatsApp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showAddSaleDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_add_sale_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ButterGold,
                                contentColor = DeepInk
                            ),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Venta", fontWeight = FontWeight.Medium)
                        }
                        OutlinedButton(
                            onClick = onExportCsv,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_export_csv_btn"),
                            border = BorderStroke(1.dp, LilacAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = LilacAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CSV")
                        }
                        OutlinedButton(
                            onClick = onSendExecutiveWhatsApp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_report_wa_btn"),
                            border = BorderStroke(1.dp, WhatsAppGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WA")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AdminKpiGrid(
                        analytics = uiState.analytics,
                        monthlyGoalUsd = uiState.monthlyGoalUsd,
                        onEditGoal = { showGoalDialog = true }
                    )
                }
            }
        }

        // Analytics Charts & Breakdowns
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdminRevenueBarChart(analytics = uiState.analytics)
                    FunnelConversionCard(funnel = uiState.analytics.funnel)
                    TextButton(
                        onClick = onClearFunnel,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Reiniciar contadores de embudo", color = SoftLavender, fontSize = 12.sp)
                    }
                    BreakdownCard(
                        title = "Top Categorías (Cerradas)",
                        items = uiState.analytics.topCategories,
                        accent = LilacAccent
                    )
                    BreakdownCard(
                        title = "Rendimiento por Ángulo PNL",
                        items = uiState.analytics.topPnlAngles,
                        accent = ButterGold
                    )
                    BreakdownCard(
                        title = "Ingresos por Método de Pago",
                        items = uiState.analytics.paymentBreakdown,
                        accent = CyberCyan
                    )
                }
            }
        }

        // Control Comercial & Puerto Principal (Multi-cliente / Termux / Servidor HTTPS)
        item {
            StorefrontAndRemoteHubCard(
                uiState = uiState,
                onSaveConfig = onSaveStorefrontConfig,
                onTestEndpoint = onTestRemoteEndpoint,
                onPushConfig = onPushConfigToRemote,
                onPullConfig = onPullConfigFromRemote,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        // Search & Filter Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Historial y Control de Operaciones (${uiState.filteredAdminSales.size})",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.adminSearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Buscar cliente, empresa, teléfono o servicio...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = LilacAccent)
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LilacAccent,
                            unfocusedBorderColor = CardOutline,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.adminStatusFilter == null,
                            onClick = { onStatusFilterChange(null) },
                            label = { Text("Todas") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LilacAccent,
                                selectedLabelColor = DeepInk,
                                containerColor = VaultElevated,
                                labelColor = SoftLavender
                            )
                        )
                        SaleStatus.entries.forEach { st ->
                            FilterChip(
                                selected = uiState.adminStatusFilter == st,
                                onClick = { onStatusFilterChange(st) },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ButterGold,
                                    selectedLabelColor = DeepInk,
                                    containerColor = VaultElevated,
                                    labelColor = SoftLavender
                                )
                            )
                        }
                    }
                }
            }
        }

        if (uiState.filteredAdminSales.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = VaultFrame
                ) {
                    Text(
                        text = "No hay registros que coincidan. Guarda una cotización desde la pestaña Cotizar o pulsa «+ Venta» para registrar una operación.",
                        color = SoftLavender,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(22.dp)
                    )
                }
            }
        } else {
            items(uiState.filteredAdminSales, key = { it.id }) { record ->
                AdminSaleRecordCard(
                    record = record,
                    onMarkNegotiating = {
                        onUpdateSaleStatus(record.id, SaleStatus.NEGOCIACION, PaymentMethod.fromStorage(record.paymentMethod))
                    },
                    onMarkClosed = { closeCandidate = record },
                    onMarkCanceled = {
                        onUpdateSaleStatus(record.id, SaleStatus.CANCELADA, PaymentMethod.fromStorage(record.paymentMethod))
                    },
                    onDelete = { deleteCandidate = record },
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun AdminPinSetupView(
    isBusy: Boolean,
    errorText: String?,
    onClearError: () -> Unit,
    onSubmit: (String, String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(26.dp),
            color = VaultFrame,
            border = BorderStroke(1.2.dp, LilacAccent.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("admin_setup_close_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Volver a la vista pública", tint = SoftLavender)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(ButterGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = DeepInk
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Configurar Acceso Administrador",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Define tu clave privada alfanumérica para proteger ventas, embudo y puerto central. Se cifra con salt aleatorio y PBKDF2 en tu dispositivo (nunca en texto plano).",
                    color = SoftLavender,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        onClearError()
                    },
                    label = { Text("Nueva clave (mín. 4 caracteres)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_setup_pin_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ButterGold,
                        unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = {
                        confirmPin = it
                        onClearError()
                    },
                    label = { Text("Confirmar clave") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_setup_confirm_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ButterGold,
                        unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                errorText?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = Color(0xFFFF7A7A), fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { onSubmit(pin, confirmPin) },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_setup_submit_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = DeepInk)
                    } else {
                        Text("Activar Panel Administrador", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPinUnlockView(
    isBusy: Boolean,
    errorText: String?,
    onClearError: () -> Unit,
    onUnlock: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(26.dp),
            color = VaultFrame,
            border = BorderStroke(1.2.dp, LilacAccent.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("admin_unlock_close_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Volver a la vista pública", tint = SoftLavender)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(VaultElevated, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = LilacAccent)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Panel Exclusivo Administrador",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ingresa tu clave privada para controlar embudo, precios, descuentos, correos y conexión al puerto principal.",
                    color = SoftLavender,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        onClearError()
                    },
                    label = { Text("Clave Administrador") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_unlock_pin_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent,
                        unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                errorText?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = Color(0xFFFF7A7A), fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { onUnlock(pin) },
                    enabled = !isBusy && pin.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_unlock_submit_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = LilacAccent, contentColor = DeepInk),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = DeepInk)
                    } else {
                        Text("Desbloquear", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSaleRecordCard(
    record: SaleRecordEntity,
    onMarkNegotiating: () -> Unit,
    onMarkClosed: () -> Unit,
    onMarkCanceled: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = SaleStatus.fromStorage(record.status)
    val payment = PaymentMethod.fromStorage(record.paymentMethod)
    val statusColor = when (status) {
        SaleStatus.CERRADA -> WhatsAppGreen
        SaleStatus.NEGOCIACION -> ButterGold
        SaleStatus.COTIZADA -> LilacAccent
        SaleStatus.CANCELADA -> Color(0xFFFF7A7A)
    }
    val dateLabel = remember(record.updatedAtMillis) {
        SimpleDateFormat("dd/MM/yy HH:mm", Locale.US).format(Date(record.updatedAtMillis))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = VaultFrame,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${record.clientName} · ${record.companyName}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$dateLabel · ${record.categoryTag}" +
                            if (record.pnlAngle.isNotBlank()) " · PNL: ${record.pnlAngle}" else "",
                        color = SoftLavender,
                        fontSize = 11.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = status.label,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = record.itemsSummary, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            if (record.phone.isNotBlank() || record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = listOf(record.phone, record.notes).filter { it.isNotBlank() }.joinToString(" · "),
                    color = SoftLavender,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${String.format(Locale.US, "%.2f", record.totalUsd)} USD · Bs. ${String.format(Locale.US, "%,.0f", record.totalBs)}",
                    color = ButterGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(text = payment.label, color = CyberCyan, fontSize = 12.sp)
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Color.White.copy(alpha = 0.1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (status != SaleStatus.CERRADA) {
                        TextButton(onClick = onMarkClosed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cerrar", color = WhatsAppGreen, fontSize = 12.sp)
                        }
                    }
                    if (status != SaleStatus.NEGOCIACION && status != SaleStatus.CERRADA) {
                        TextButton(onClick = onMarkNegotiating) {
                            Text("Negociación", color = ButterGold, fontSize = 12.sp)
                        }
                    }
                    if (status != SaleStatus.CANCELADA) {
                        TextButton(onClick = onMarkCanceled) {
                            Text("Cancelar", color = SoftLavender, fontSize = 12.sp)
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar operación",
                        tint = Color(0xFFFF7A7A)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditGoalDialog(
    currentGoal: Double,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var goalText by remember { mutableStateOf(String.format(Locale.US, "%.0f", currentGoal)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VaultFrame,
        title = { Text("Meta Mensual (USD)", color = Color.White) },
        text = {
            OutlinedTextField(
                value = goalText,
                onValueChange = { goalText = it },
                label = { Text("Objetivo en USD") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ButterGold,
                    unfocusedBorderColor = CardOutline,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(goalText) },
                colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk)
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SoftLavender) }
        }
    )
}

@Composable
private fun ConfirmCloseSaleDialog(
    record: SaleRecordEntity,
    onDismiss: () -> Unit,
    onConfirm: (PaymentMethod) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.ZELLE) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VaultFrame,
        title = { Text("Registrar Pago Recibido", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Confirmar cierre de ${record.clientName} por $${String.format(Locale.US, "%.2f", record.totalUsd)} USD.",
                    color = SoftLavender,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.filter { it != PaymentMethod.POR_DEFINIR }.forEach { m ->
                        FilterChip(
                            selected = selectedMethod == m,
                            onClick = { selectedMethod = m },
                            label = { Text(m.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WhatsAppGreen,
                                selectedLabelColor = DeepInk,
                                containerColor = VaultElevated,
                                labelColor = SoftLavender
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMethod) },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = DeepInk)
            ) { Text("Confirmar Cierre") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SoftLavender) }
        }
    )
}

@Composable
private fun ManualSaleDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, Double, SaleStatus, PaymentMethod, String, String) -> Unit
) {
    var client by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var service by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategory.SOFTWARE_POS.label) }
    var status by remember { mutableStateOf(SaleStatus.CERRADA) }
    var method by remember { mutableStateOf(PaymentMethod.ZELLE) }
    var angle by remember { mutableStateOf(PnlPainPoint.VENTAS.angleTag) }

    val parsedAmount = amountText.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VaultFrame,
        title = { Text("Registrar Venta / Lead", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = client,
                    onValueChange = { client = it },
                    label = { Text("Cliente") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Empresa") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Teléfono / WhatsApp") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = service,
                    onValueChange = { service = it },
                    label = { Text("Servicio / Plan") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Monto USD") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ButterGold, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SaleStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label, fontSize = 11.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ServiceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat.label,
                            onClick = { category = cat.label },
                            label = { Text(cat.label, fontSize = 11.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.filter { it != PaymentMethod.POR_DEFINIR }.forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m.label, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas / Seguimiento") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = parsedAmount ?: return@Button
                    onConfirm(client, company, phone, service, category, amt, status, method, angle, notes)
                },
                enabled = parsedAmount != null && parsedAmount > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk)
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SoftLavender) }
        }
    )
}

@Composable
private fun ChangePinDialog(
    isBusy: Boolean,
    errorText: String?,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VaultFrame,
        title = { Text("Cambiar Clave Admin", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { currentPin = it },
                    label = { Text("Clave actual") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LilacAccent, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it },
                    label = { Text("Nueva clave (mín. 4)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ButterGold, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it },
                    label = { Text("Confirmar nueva clave") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ButterGold, unfocusedBorderColor = CardOutline,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    )
                )
                errorText?.let {
                    Text(it, color = Color(0xFFFF7A7A), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(currentPin, newPin, confirmPin) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk)
            ) { Text("Actualizar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SoftLavender) }
        }
    )
}

@Composable
private fun StorefrontAndRemoteHubCard(
    uiState: SyntropyUiState,
    onSaveConfig: (String, String, String, String, String, String) -> Unit,
    onTestEndpoint: (String, String) -> Unit,
    onPushConfig: (String, String) -> Unit,
    onPullConfig: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember(uiState.contactEmail) { mutableStateOf(uiState.contactEmail) }
    var whatsapp by remember(uiState.whatsappDisplay) { mutableStateOf(uiState.whatsappDisplay) }
    var promo by remember(uiState.promoBannerText) { mutableStateOf(uiState.promoBannerText) }
    var discount by remember(uiState.globalDiscountPercent) {
        mutableStateOf(
            if (uiState.globalDiscountPercent % 1.0 == 0.0) uiState.globalDiscountPercent.toInt().toString()
            else uiState.globalDiscountPercent.toString()
        )
    }
    var endpoint by remember(uiState.remoteEndpointUrl) { mutableStateOf(uiState.remoteEndpointUrl) }
    var token by remember(uiState.remoteApiToken) { mutableStateOf(uiState.remoteApiToken) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = LilacAccent,
        unfocusedBorderColor = CardOutline,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = LilacAccent,
        unfocusedLabelColor = SoftLavender
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = VaultFrame,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.SettingsEthernet, contentDescription = null, tint = CyberCyan)
                Column {
                    Text(
                        text = "CONTROL COMERCIAL & PUERTO PRINCIPAL",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Configuración Dinámica Remota",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
            Text(
                text = "Modifica promociones, descuento global, correo y WhatsApp, o conecta todas las apps al puerto externo de tu servidor/túnel HTTPS.",
                color = SoftLavender,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo oficial de presupuestos") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().testTag("admin_cfg_email"),
                colors = fieldColors
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp display") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f).testTag("admin_cfg_whatsapp"),
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = discount,
                    onValueChange = { discount = it },
                    label = { Text("Desc. %") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.7f).testTag("admin_cfg_discount"),
                    colors = fieldColors
                )
            }
            OutlinedTextField(
                value = promo,
                onValueChange = { promo = it },
                label = { Text("Banner PNL / Urgencia en Inicio") },
                singleLine = false,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("admin_cfg_promo"),
                colors = fieldColors
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f), modifier = Modifier.padding(vertical = 2.dp))

            OutlinedTextField(
                value = endpoint,
                onValueChange = { endpoint = it },
                label = { Text("URL Puerto Principal (https://...)") },
                placeholder = { Text("https://tu-tunel-o-servidor.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth().testTag("admin_cfg_endpoint"),
                colors = fieldColors
            )
            OutlinedTextField(
                value = token,
                onValueChange = { token = it },
                label = { Text("Token Bearer opcional") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_cfg_token"),
                colors = fieldColors
            )

            uiState.remoteSyncStatus?.let { statusText ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VaultElevated,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSaveConfig(email, whatsapp, promo, discount, endpoint, token) },
                    modifier = Modifier.weight(1f).testTag("admin_cfg_save_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text("Guardar", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = { onTestEndpoint(endpoint, token) },
                    modifier = Modifier.weight(1f).testTag("admin_cfg_test_btn"),
                    border = BorderStroke(1.dp, CyberCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text("Probar", fontSize = 13.sp)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onPushConfig(endpoint, token) },
                    modifier = Modifier.weight(1f).testTag("admin_cfg_push_btn"),
                    border = BorderStroke(1.dp, LilacAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = LilacAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publicar", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = { onPullConfig(endpoint, token) },
                    modifier = Modifier.weight(1f).testTag("admin_cfg_pull_btn"),
                    border = BorderStroke(1.dp, WhatsAppGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Descargar", fontSize = 13.sp)
                }
            }
        }
    }
}

