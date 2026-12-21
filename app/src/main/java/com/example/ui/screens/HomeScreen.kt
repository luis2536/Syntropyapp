package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PageModelTemplate
import com.example.model.SyntropyCatalog
import com.example.ui.components.FounderAuthorityCard
import com.example.ui.components.Hero3DStageCard
import com.example.ui.components.PageModelShowcaseCard
import com.example.ui.components.PartnersMarqueePanel
import com.example.ui.components.Service3DCard
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VaultFrame
import com.example.viewmodel.SyntropyUiState

@Composable
fun HomeScreen(
    uiState: SyntropyUiState,
    onCrazyModeChange: (Boolean) -> Unit,
    onLogoSecretTap: () -> Unit,
    onSelectPageModel: (PageModelTemplate, Boolean) -> Unit,
    onToggleServiceCard: (Int) -> Unit,
    onNavigateToSolutions: () -> Unit,
    onNavigateToQuote: () -> Unit,
    onNavigateToWeb3D: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onShowQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Hero3DStageCard(
                crazyMode = uiState.crazyMode,
                promoBannerText = uiState.promoBannerText,
                globalDiscountPercent = uiState.globalDiscountPercent,
                onCrazyModeChange = onCrazyModeChange,
                onLogoSecretTap = onLogoSecretTap,
                onContactClick = onNavigateToQuote,
                onOpenWeb3D = onNavigateToWeb3D,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        // Showroom de Modelos Visuales 3D seleccionables (PNL + Precarga directa a Cotizador)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame,
                border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(vertical = 22.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "SHOWROOM DE MODELOS 3D",
                            color = LilacAccent,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Elige el estilo visual de tu plataforma",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Explora cada arquitectura optimizada para cargar rápido en cualquier teléfono y precárgala directo en tu presupuesto.",
                            color = SoftLavender,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(SyntropyCatalog.pageModels, key = { it.id }) { model ->
                            PageModelShowcaseCard(
                                model = model,
                                isSelected = uiState.selectedModelId == model.id,
                                globalDiscountPercent = uiState.globalDiscountPercent,
                                onPreview = { onSelectPageModel(model, false) },
                                onQuoteModel = { onSelectPageModel(model, true) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = onNavigateToWeb3D,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("home_open_showcase_btn"),
                        border = BorderStroke(1.dp, ButterGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = "Abrir vista 3D interactiva",
                            tint = ButterGold
                        )
                        Text(
                            text = "Abrir Showcase 3D Ultraliviano",
                            modifier = Modifier.padding(start = 8.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            PartnersMarqueePanel(
                whatsappDisplay = uiState.whatsappDisplay,
                onWhatsAppClick = onOpenWhatsApp,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        // Section 3: "¿Cómo ayuda Syntropy?" Vault Panel with 3D Service Cards
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame,
                border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 26.dp)) {
                    Text(
                        text = "¿Cómo ayuda Syntropy?",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    )
                    Text(
                        text = "Desde monitoreo 24/7 y cifrado AES-256 hasta el ecosistema SaaS Nexus Ops Pro y neuromarketing: visibilidad y control total.",
                        color = SoftLavender,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(22.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SyntropyCatalog.servicePillars.forEachIndexed { index, pillar ->
                            Service3DCard(
                                pillar = pillar,
                                isActive = uiState.activeServiceIndex == index,
                                crazyMode = uiState.crazyMode,
                                onToggle = { onToggleServiceCard(index) },
                                onExploreClick = onNavigateToSolutions
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Direct Action Strip (Solutions + QR + Quote)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, LilacAccent.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "SYNTROPY INTELLIGENCE LAB",
                                color = LilacAccent,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Planes desde $10 y Contacto Directo",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onNavigateToSolutions,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("home_explore_plans_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ButterGold,
                                        contentColor = DeepInk
                                    ),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text("Ver Planes", fontWeight = FontWeight.Medium)
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = onShowQr,
                                    modifier = Modifier.testTag("home_show_qr_btn"),
                                    border = BorderStroke(1.dp, LilacAccent),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = "Mostrar código QR",
                                        tint = LilacAccent
                                    )
                                    Text(
                                        text = "QR",
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Authority & Founder Card (Luis Silva — SSDS)
        item {
            FounderAuthorityCard(
                contactEmail = uiState.contactEmail,
                whatsappDisplay = uiState.whatsappDisplay,
                onContactClick = onOpenWhatsApp,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
