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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentMethod
import com.example.data.SaleStatus
import com.example.model.PnlPainPoint
import com.example.model.PnlSalesEngine
import com.example.model.SyntropyCatalog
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
import java.util.Locale

@Composable
fun QuoteScreen(
    uiState: SyntropyUiState,
    onClientNameChange: (String) -> Unit,
    onCompanyNameChange: (String) -> Unit,
    onClientPhoneChange: (String) -> Unit,
    onExchangeRateChange: (String) -> Unit,
    onSelectPainPoint: (PnlPainPoint) -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onAddItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onClearQuote: () -> Unit,
    onSaveToLedger: (SaleStatus) -> Unit,
    onDismissBanner: () -> Unit,
    onGoToSolutions: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onSendEmail: () -> Unit,
    onPitchCopied: (String) -> Unit,
    onShowQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    var rateInput by remember {
        mutableStateOf(
            if (uiState.exchangeRateBs % 1.0 == 0.0) uiState.exchangeRateBs.toInt().toString()
            else uiState.exchangeRateBs.toString()
        )
    }

    val anchorUsd = maxOf(uiState.selectedPainPoint.anchorReferenceUsd, uiState.totalUsd * 1.28)
    val savingsUsd = (anchorUsd - uiState.totalUsd).coerceAtLeast(0.0)
    val dailyUsd = uiState.totalUsd / 30.0
    val objectionScripts = remember(uiState.selectedPainPoint, uiState.totalUsd, uiState.totalBs) {
        PnlSalesEngine.buildObjectionScripts(uiState.selectedPainPoint, uiState.totalUsd, uiState.totalBs)
    }
    val pitchText = remember(
        uiState.clientName,
        uiState.companyName,
        uiState.selectedPainPoint,
        uiState.quoteQuantities,
        uiState.exchangeRateBs,
        uiState.globalDiscountPercent
    ) {
        val base = PnlSalesEngine.buildClosingPitch(
            clientName = uiState.clientName,
            companyName = uiState.companyName,
            pain = uiState.selectedPainPoint,
            items = uiState.selectedItems,
            totalUsd = uiState.totalUsd,
            totalBs = uiState.totalBs,
            exchangeRateBs = uiState.exchangeRateBs
        )
        if (uiState.globalDiscountPercent > 0.0) {
            "$base\n\n(Incluye descuento especial activo: ${String.format(Locale.US, "%.0f", uiState.globalDiscountPercent)}%)"
        } else base
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Datos del Cliente & Tasa
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MOTOR DE CIERRE PNL · $/Bs.",
                                color = LilacAccent,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Cotizador de Alta Conversión",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        if (uiState.selectedItems.isNotEmpty()) {
                            IconButton(onClick = onClearQuote) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Vaciar cotización",
                                    tint = SoftLavender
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

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.clientName,
                            onValueChange = onClientNameChange,
                            label = { Text("Cliente") },
                            placeholder = { Text("Ej. Luis Pérez") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quote_client_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LilacAccent,
                                unfocusedBorderColor = CardOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = LilacAccent,
                                unfocusedLabelColor = SoftLavender
                            )
                        )
                        OutlinedTextField(
                            value = uiState.companyName,
                            onValueChange = onCompanyNameChange,
                            label = { Text("Empresa") },
                            placeholder = { Text("Ej. Grupo Nova") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quote_company_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LilacAccent,
                                unfocusedBorderColor = CardOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = LilacAccent,
                                unfocusedLabelColor = SoftLavender
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.clientPhone,
                            onValueChange = onClientPhoneChange,
                            label = { Text("WhatsApp Cliente") },
                            placeholder = { Text("0424...") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("quote_phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LilacAccent,
                                unfocusedBorderColor = CardOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = LilacAccent,
                                unfocusedLabelColor = SoftLavender
                            )
                        )
                        OutlinedTextField(
                            value = rateInput,
                            onValueChange = {
                                rateInput = it
                                onExchangeRateChange(it)
                            },
                            label = { Text("Tasa Bs./$") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(0.8f)
                                .testTag("quote_rate_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = CardOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = CyberCyan,
                                unfocusedLabelColor = SoftLavender
                            )
                        )
                    }
                }
            }
        }

        // 2. Items list
        if (uiState.selectedItems.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = VaultFrame
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(VaultElevated, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = LilacAccent)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Tu cotización está vacía", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Elige servicios en Planes para activar el anclaje de valor y los guiones PNL.",
                            color = SoftLavender,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onGoToSolutions,
                            colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text("Explorar Planes", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        } else {
            items(uiState.selectedItems, key = { it.first.id }) { (item, qty) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = VaultFrame
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${item.priceLabel} c/u · Subtotal: $${String.format(Locale.US, "%.2f", item.priceUsd * qty)}",
                                color = ButterGold,
                                fontSize = 12.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onDecrementItem(item.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(VaultElevated, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Reducir ${item.name}", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = qty.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onAddItem(item.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(LilacAccent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Aumentar ${item.name}", tint = DeepInk, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. PNL Sales Engine (Pain Point, Value Anchoring, Objection Playbook, Pitch Preview)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame,
                border = BorderStroke(1.dp, LilacAccent.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, tint = ButterGold)
                        Text(
                            text = "Estrategia PNL de Cierre",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selecciona el objetivo del cliente para recalibrar anclaje, beneficios y manejo de objeciones.",
                        color = SoftLavender,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PnlPainPoint.entries.forEach { pain ->
                            FilterChip(
                                selected = uiState.selectedPainPoint == pain,
                                onClick = { onSelectPainPoint(pain) },
                                label = { Text(pain.shortLabel) },
                                modifier = Modifier.testTag("pnl_chip_${pain.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ButterGold,
                                    selectedLabelColor = DeepInk,
                                    containerColor = VaultElevated,
                                    labelColor = SoftLavender
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Anchoring & Daily Cost Framing
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VaultElevated,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = uiState.selectedPainPoint.headlineHook,
                                color = ButterGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Ref. individual: $${String.format(Locale.US, "%.0f", anchorUsd)}",
                                    color = SoftLavender,
                                    fontSize = 12.sp,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Text(
                                    text = "Ahorro percibido: $${String.format(Locale.US, "%.0f", savingsUsd)}",
                                    color = WhatsAppGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Fraccionamiento diario: solo $${String.format(Locale.US, "%.2f", dailyUsd)} USD/día (30 días)",
                                color = CyberCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Guiones rápidos ante objeciones",
                        color = LilacAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        objectionScripts.forEachIndexed { idx, script ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.04f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(script.objection, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                            Text(script.technique, color = CyberCyan, fontSize = 11.sp)
                                        }
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(script.response))
                                                onPitchCopied(script.objection)
                                                copiedNotice = "Guion ${idx + 1} copiado."
                                            }
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiar respuesta", tint = LilacAccent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(script.response, color = SoftLavender, fontSize = 12.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                    }

                    copiedNotice?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(it, color = WhatsAppGreen, fontSize = 12.sp)
                    }
                }
            }
        }

        // 4. Totals + Record to Admin Ledger + Send WhatsApp PNL Pitch
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame,
                border = BorderStroke(1.2.dp, ButterGold.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (uiState.globalDiscountPercent > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal base", color = SoftLavender, fontSize = 13.sp)
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", uiState.subtotalUsd)}",
                                color = SoftLavender,
                                fontSize = 13.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Descuento global activo (${String.format(Locale.US, "%.0f", uiState.globalDiscountPercent)}%)",
                                color = LilacAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "-$${String.format(Locale.US, "%.2f", uiState.discountUsd)}",
                                color = LilacAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Paquete (USD)", color = SoftLavender, fontSize = 15.sp)
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", uiState.totalUsd)}",
                            color = ButterGold,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Referencia en Bolívares", color = SoftLavender, fontSize = 13.sp)
                        Text(
                            text = "Bs. ${String.format(Locale.US, "%,.2f", uiState.totalBs)}",
                            color = CyberCyan,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Método de pago (al cerrar venta)", color = SoftLavender, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMethod.entries.filter { it != PaymentMethod.POR_DEFINIR }.forEach { m ->
                            FilterChip(
                                selected = uiState.selectedPaymentMethod == m,
                                onClick = { onSelectPaymentMethod(m) },
                                label = { Text(m.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WhatsAppGreen,
                                    selectedLabelColor = DeepInk,
                                    containerColor = VaultElevated,
                                    labelColor = SoftLavender
                                )
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSaveToLedger(SaleStatus.COTIZADA) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quote_save_lead_btn"),
                            border = BorderStroke(1.dp, LilacAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = LilacAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Guardar Lead", fontSize = 13.sp)
                        }
                        Button(
                            onClick = { onSaveToLedger(SaleStatus.CERRADA) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quote_close_sale_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Registrar Venta", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onSendWhatsApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_send_whatsapp_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = DeepInk),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviar Cierre PNL por WhatsApp",
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(pitchText))
                                onPitchCopied("Pitch completo")
                                copiedNotice = "Mensaje PNL completo copiado."
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, CardOutline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = LilacAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar", fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = onSendEmail,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quote_send_email_btn"),
                            border = BorderStroke(1.dp, CyberCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Correo", fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = onShowQr,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("quote_show_qr_btn"),
                            border = BorderStroke(1.dp, LilacAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = LilacAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("QR", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "WhatsApp: ${uiState.whatsappDisplay} · ${uiState.contactEmail}",
                        color = SoftLavender,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
