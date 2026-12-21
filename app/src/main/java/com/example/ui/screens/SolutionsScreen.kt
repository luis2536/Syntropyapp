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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GrowthTier
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceCategory
import com.example.model.SyntropyCatalog
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VaultElevated
import com.example.ui.theme.VaultFrame
import com.example.viewmodel.SyntropyUiState

@Composable
fun SolutionsScreen(
    uiState: SyntropyUiState,
    onSelectCategory: (ServiceCategory?) -> Unit,
    onSelectNexusProfile: (String) -> Unit,
    onAddGrowthTier: (GrowthTier) -> Unit,
    onAddItem: (String) -> Unit,
    onDecrementItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredServices = if (uiState.selectedCategory == null) {
        SyntropyCatalog.catalogItems
    } else {
        SyntropyCatalog.catalogItems.filter { it.category == uiState.selectedCategory }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Crecimiento Empresarial Header + 5 Tiers Carousel
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame
            ) {
                Column(modifier = Modifier.padding(vertical = 22.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "CRECIMIENTO EMPRESARIAL",
                            color = LilacAccent,
                            fontSize = 11.sp,
                            letterSpacing = 1.3.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Planes por Escala de Negocio",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Desde emprendimientos hasta ecosistemas corporativos con soporte local 24/7.",
                            color = SoftLavender,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(SyntropyCatalog.growthTiers, key = { it.id }) { tier ->
                            GrowthTierCard(
                                tier = tier,
                                onAddTier = { onAddGrowthTier(tier) }
                            )
                        }
                    }
                }
            }
        }

        // 2. Soluciones SaaS & Control — Nexus Ops Pro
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    Brush.linearGradient(listOf(LilacAccent, CyberCyan)),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = "Nexus Ops Pro",
                                tint = DeepInk
                            )
                        }
                        Column {
                            Text(
                                text = "SISTEMA SAAS & CONTROL OPERATIVO",
                                color = CyberCyan,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Nexus Ops Pro",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Interactive Profile Switcher (Comida Rápida, Retail, Servicios)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Comida Rápida", "Retail", "Servicios").forEach { profile ->
                            val selected = uiState.selectedNexusProfile == profile
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectNexusProfile(profile) },
                                label = { Text("Perfil: $profile") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ButterGold,
                                    selectedLabelColor = DeepInk,
                                    containerColor = VaultElevated,
                                    labelColor = SoftLavender
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = VaultElevated,
                        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Vista previa operativa · Modo ${uiState.selectedNexusProfile}",
                                color = ButterGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when (uiState.selectedNexusProfile) {
                                    "Comida Rápida" -> "Comandas instantáneas, combos, cobro mixto $/Bs. y cierre de turno automático por WhatsApp."
                                    "Retail" -> "Lectura de códigos de barra, alertas críticas de inventario y trazabilidad multimoneda ($ / Bs.)."
                                    else -> "Gestión de citas, facturación de servicios técnicos, auditoría de caja y cifrado AES-256."
                                },
                                color = SoftLavender,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SyntropyCatalog.nexusFeatures.forEach { feat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = feat.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = feat.subtitle,
                                        color = SoftLavender,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = LilacAccent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, LilacAccent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = feat.badge,
                                        color = LilacAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Catálogo de Servicios y Precios
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                shape = RoundedCornerShape(26.dp),
                color = VaultFrame
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "SERVICIOS Y PRECIOS",
                        color = LilacAccent,
                        fontSize = 11.sp,
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Catálogo Modular",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text("Todos") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LilacAccent,
                                selectedLabelColor = DeepInk,
                                containerColor = VaultElevated,
                                labelColor = SoftLavender
                            )
                        )
                        ServiceCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = uiState.selectedCategory == cat,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(cat.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LilacAccent,
                                    selectedLabelColor = DeepInk,
                                    containerColor = VaultElevated,
                                    labelColor = SoftLavender
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredServices.forEach { item ->
                            val qty = uiState.quoteQuantities[item.id] ?: 0
                            CatalogItemRow(
                                item = item,
                                quantity = qty,
                                onAdd = { onAddItem(item.id) },
                                onDecrement = { onDecrementItem(item.id) }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun GrowthTierCard(
    tier: GrowthTier,
    onAddTier: () -> Unit
) {
    Surface(
        modifier = Modifier.width(236.dp),
        shape = RoundedCornerShape(20.dp),
        color = VaultElevated,
        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = tier.badge.uppercase(),
                color = CyberCyan,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tier.name,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Color.White.copy(alpha = 0.14f)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tier.items.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = entry.label,
                            color = SoftLavender,
                            fontSize = 13.sp
                        )
                        Text(
                            text = entry.priceText,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAddTier,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_tier_${tier.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButterGold,
                    contentColor = DeepInk
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text("Armar en Cotizador", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CatalogItemRow(
    item: ServiceCatalogItem,
    quantity: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (quantity > 0) LilacAccent.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
        border = BorderStroke(
            width = 1.dp,
            color = if (quantity > 0) LilacAccent else Color.White.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${item.category.label} · ${item.unitLabel}",
                    color = SoftLavender,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.priceLabel,
                color = ButterGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (quantity == 0) {
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_item_${item.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(LilacAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Agregar ${item.name}",
                            tint = DeepInk
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(VaultElevated, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Quitar ${item.name}",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = quantity.toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = onAdd,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(ButterGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Sumar ${item.name}",
                                tint = DeepInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
