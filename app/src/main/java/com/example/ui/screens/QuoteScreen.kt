package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    onCompanyNameChange: (String) -> Unit,
    onExchangeRateChange: (String) -> Unit,
    onAddItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    onClearQuote: () -> Unit,
    onGoToSolutions: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onShowQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    var rateInput by remember(uiState.exchangeRateBs) {
        mutableStateOf(
            if (uiState.exchangeRateBs % 1.0 == 0.0) uiState.exchangeRateBs.toInt().toString()
            else uiState.exchangeRateBs.toString()
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                        Column {
                            Text(
                                text = "PRESUPUESTO MULTIMONEDA ($ / Bs.)",
                                color = LilacAccent,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Cotizador Inteligente",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineLarge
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

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.companyName,
                            onValueChange = onCompanyNameChange,
                            label = { Text("Empresa o Proyecto") },
                            placeholder = { Text("Ej. Grupo Nova") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.4f)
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
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = null,
                                tint = LilacAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tu cotización está vacía",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Selecciona planes o servicios en Soluciones para calcular tu inversión en USD y Bolívares.",
                            color = SoftLavender,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onGoToSolutions,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ButterGold,
                                contentColor = DeepInk
                            ),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text("Explorar Servicios", fontWeight = FontWeight.Medium)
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
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${item.priceLabel} c/u · Subtotal: $${String.format(Locale.US, "%.2f", item.priceUsd * qty)}",
                                color = ButterGold,
                                fontSize = 13.sp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { onDecrementItem(item.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(VaultElevated, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Reducir ${item.name}",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = qty.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onAddItem(item.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(LilacAccent, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Aumentar ${item.name}",
                                    tint = DeepInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Totals + WhatsApp Direct Card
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Estimado (USD)", color = SoftLavender, fontSize = 15.sp)
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", uiState.totalUsd)}",
                            color = ButterGold,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Referencia en Bolívares", color = SoftLavender, fontSize = 13.sp)
                        Text(
                            text = "Bs. ${String.format(Locale.US, "%,.2f", uiState.totalBs)}",
                            color = CyberCyan,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    )

                    Text(
                        text = "Contacto y Pagos · WhatsApp ${SyntropyCatalog.WHATSAPP_NUMBER_DISPLAY}",
                        color = SoftLavender,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onSendWhatsApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_send_whatsapp_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = DeepInk
                        ),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviar Cotización por WhatsApp",
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onShowQr,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_show_qr_btn"),
                        border = BorderStroke(1.dp, LilacAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            tint = LilacAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mostrar Código QR de Pagos")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
