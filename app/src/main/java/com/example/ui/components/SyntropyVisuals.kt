package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.PageModelTemplate
import com.example.model.ServicePillar
import com.example.model.SyntropyCatalog
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepInk
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.StageGrey
import com.example.ui.theme.VaultElevated
import com.example.ui.theme.VaultFrame
import com.example.ui.theme.WarmHighlight
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun SyntropyBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Image(
        painter = painterResource(id = R.drawable.syntropy_s_logo_icon_1797839854821),
        contentDescription = "Logotipo Syntropy Intelligence Lab",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .border(1.2.dp, ButterGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
    )
}

@Composable
fun IsometricLayersBadge(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Ícono isométrico 3D de capas"
        }
    ) {
        val sx = size.width / 75f
        val sy = size.height / 80f

        fun drawSlab(yOffset: Float, topBrush: Brush, sideColor: Color) {
            val side = Path().apply {
                moveTo(2f * sx, (58f + yOffset) * sy)
                lineTo(37.5f * sx, (72f + yOffset) * sy)
                lineTo(73f * sx, (58f + yOffset) * sy)
                lineTo(73f * sx, (63f + yOffset) * sy)
                lineTo(37.5f * sx, (77f + yOffset) * sy)
                lineTo(2f * sx, (63f + yOffset) * sy)
                close()
            }
            drawPath(side, sideColor)

            val top = Path().apply {
                moveTo(37.5f * sx, (44f + yOffset) * sy)
                lineTo(73f * sx, (58f + yOffset) * sy)
                lineTo(37.5f * sx, (72f + yOffset) * sy)
                lineTo(2f * sx, (58f + yOffset) * sy)
                close()
            }
            drawPath(top, topBrush)
        }

        drawSlab(0f, Brush.linearGradient(listOf(Color(0xFF7CFF3F), Color(0xFF3BE86B))), Color(0xFF219E4B))
        drawSlab(-16f, Brush.linearGradient(listOf(Color(0xFF14C99E), Color(0xFF009FA8))), Color(0xFF0A6C73))
        drawSlab(-36f, Brush.linearGradient(listOf(Color(0xFF38F3FF), Color(0xFF00B8D4))), Color(0xFF007B8E))
    }
}

@Composable
fun Hero3DStageCard(
    crazyMode: Boolean,
    promoBannerText: String,
    globalDiscountPercent: Double,
    onCrazyModeChange: (Boolean) -> Unit,
    onLogoSecretTap: () -> Unit,
    onContactClick: () -> Unit,
    onOpenWeb3D: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    val infinite = rememberInfiniteTransition(label = "hero3d")
    val floatPhase by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    val shimmerSweep by infinite.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val animRotX by animateFloatAsState(
        targetValue = tiltX + if (crazyMode) floatPhase * 4f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f),
        label = "rotX"
    )
    val animRotY by animateFloatAsState(
        targetValue = tiltY + if (crazyMode) floatPhase * 6.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f),
        label = "rotY"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = VaultFrame,
        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Top Brand Bar (5 rapid taps on logo opens hidden Admin access)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onLogoSecretTap)
                        .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                        .testTag("syntropy_logo_header"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SyntropyBrandMark(size = 34.dp)
                    Column {
                        Text(
                            text = "SYNTROPY",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "INTELLIGENCE LAB",
                            color = LilacAccent,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    onClick = onOpenWeb3D,
                    modifier = Modifier.testTag("hero_web3d_pill"),
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, ButterGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(ButterGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewInAr,
                                contentDescription = "Abrir Showcase 3D ligero",
                                tint = DeepInk,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "Showcase 3D",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (promoBannerText.isNotBlank() || globalDiscountPercent > 0.0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = LilacAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, LilacAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = buildString {
                            if (globalDiscountPercent > 0.0) {
                                append("PROMO -${String.format(Locale.US, "%.0f", globalDiscountPercent)}% · ")
                            }
                            append(promoBannerText)
                        },
                        color = LilacAccent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // High-Contrast Light Cyber Stage
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = StageGrey
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "Defensa Serena",
                        style = MaterialTheme.typography.displayLarge,
                        color = DeepInk
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IsometricLayersBadge(
                            modifier = Modifier.size(width = 36.dp, height = 38.dp)
                        )
                        Text(
                            text = "para Escalar Hoy.",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 27.sp),
                            color = DeepInk
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onContactClick)
                            .padding(vertical = 6.dp)
                            .testTag("hero_contact_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(DeepInk, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Ir a cotizador",
                                tint = LilacAccent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Presupuestar con PNL",
                            color = DeepInk,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        HorizontalDivider(modifier = Modifier.weight(1f), color = DeepInk.copy(alpha = 0.25f))
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = DeepInk.copy(alpha = 0.42f))

                    Text(
                        text = "Arquitectura de ciberseguridad AES-256, sistemas POS multimoneda Nexus Ops Pro y modelos 3D ultralivianos listos para vender en cualquier teléfono.",
                        color = MutedInk,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Fast GPU-accelerated 3D Tilt Showcase (Zero video decoder overhead)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = { tiltX = 0f; tiltY = 0f },
                                    onDragCancel = { tiltX = 0f; tiltY = 0f }
                                ) { change, dragAmount ->
                                    change.consume()
                                    tiltY = (tiltY + dragAmount.x * 0.14f).coerceIn(-16f, 16f)
                                    tiltX = (tiltX - dragAmount.y * 0.14f).coerceIn(-12f, 12f)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hero_3d_shield_1797125625552),
                            contentDescription = "Escudo cerámico 3D de Syntropy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    cameraDistance = 12f * density
                                    rotationX = animRotX
                                    rotationY = animRotY
                                    scaleX = if (crazyMode) 1.06f else 1.01f
                                    scaleY = if (crazyMode) 1.06f else 1.01f
                                }
                                .drawWithContent {
                                    drawContent()
                                    if (crazyMode) {
                                        val startX = size.width * shimmerSweep
                                        drawRect(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    LilacAccent.copy(alpha = 0.14f),
                                                    ButterGold.copy(alpha = 0.16f),
                                                    Color.Transparent
                                                ),
                                                start = Offset(startX - 180f, 0f),
                                                end = Offset(startX + 180f, size.height)
                                            )
                                        )
                                    }
                                }
                        )

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = VaultFrame.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "Motor 3D Ligero · 60fps",
                                color = LilacAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Modo Intenso 3D",
                    color = SoftLavender,
                    fontSize = 14.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CrazyPillButton("On", crazyMode, { onCrazyModeChange(true) }, Modifier.testTag("crazy_mode_on"))
                    CrazyPillButton("Off", !crazyMode, { onCrazyModeChange(false) }, Modifier.testTag("crazy_mode_off"))
                }
            }
        }
    }
}

@Composable
fun PageModelShowcaseCard(
    model: PageModelTemplate,
    isSelected: Boolean,
    globalDiscountPercent: Double,
    onPreview: () -> Unit,
    onQuoteModel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finalPrice = model.recommendedPriceUsd * (1.0 - globalDiscountPercent.coerceIn(0.0, 50.0) / 100.0)
    Surface(
        onClick = onPreview,
        modifier = modifier.width(268.dp),
        shape = RoundedCornerShape(22.dp),
        color = VaultElevated,
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) LilacAccent else CardOutline.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(VaultFrame)
            ) {
                Image(
                    painter = painterResource(id = model.artRes),
                    contentDescription = model.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = VaultFrame.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = model.badge,
                        color = LilacAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(model.code, color = ButterGold, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Medium)
            Text(model.title, color = Color.White, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(model.subtitle, color = SoftLavender, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            model.highlights.forEach { bullet ->
                Text("• $bullet", color = Color.White.copy(alpha = 0.86f), fontSize = 11.5.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Desde", color = SoftLavender, fontSize = 10.sp)
                    Text(
                        text = "$${String.format(Locale.US, "%.0f", finalPrice)} USD",
                        color = WarmHighlight,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Button(
                    onClick = onQuoteModel,
                    colors = ButtonDefaults.buttonColors(containerColor = LilacAccent, contentColor = DeepInk),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("quote_model_${model.id}")
                ) {
                    Text("Cotizar", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun FounderAuthorityCard(
    contactEmail: String,
    whatsappDisplay: String,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = VaultFrame,
        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_founder_luis),
                contentDescription = "Luis Silva — Cyber Security & Software Agency",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ARQUITECTURA Y DIRECCIÓN · LUIS SILVA",
                color = LilacAccent,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Código Seguro. Despliegue de Dominio.",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Especialistas en arquitectura de redes, software a medida, auditorías y mitigación de amenazas con soporte directo: $whatsappDisplay · $contactEmail",
                color = SoftLavender,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onContactClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ButterGold, contentColor = DeepInk),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text("Hablar con Arquitectura", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CrazyPillButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) LilacAccent else Color.Transparent,
        animationSpec = tween(250),
        label = "crazyBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) DeepInk else Color.White,
        animationSpec = tween(250),
        label = "crazyText"
    )
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, if (selected) LilacAccent else Color.White.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PartnersMarqueePanel(
    whatsappDisplay: String,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        while (true) {
            delay(20L)
            val max = scrollState.maxValue
            if (max > 0) {
                val next = scrollState.value + 2
                scrollState.scrollTo(if (next >= max) 0 else next)
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = VaultFrame,
        border = BorderStroke(1.dp, CardOutline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(vertical = 24.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Nuestros Aliados",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ButterGold.copy(alpha = 0.3f))
                Text(
                    text = "Construimos ecosistemas más seguros y resilientes junto a líderes tecnológicos, uniendo software SaaS, POS multimoneda y ciberseguridad.",
                    color = SoftLavender,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onWhatsAppClick)
                        .padding(vertical = 4.dp)
                        .testTag("partners_whatsapp_link"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(WhatsAppGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Abrir WhatsApp",
                            tint = DeepInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "WhatsApp $whatsappDisplay",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState, enabled = false),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                repeat(3) {
                    SyntropyCatalog.partners.forEachIndexed { idx, brand ->
                        PartnerMarqueeCard(name = brand, index = idx)
                    }
                }
            }
        }
    }
}

@Composable
private fun PartnerMarqueeCard(name: String, index: Int) {
    Surface(
        modifier = Modifier
            .width(156.dp)
            .height(94.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, CardOutline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val w = size.width
                val h = size.height
                val markColor = Color(0xFFE5FAFF)
                when (index % 5) {
                    0 -> {
                        val p = Path().apply {
                            moveTo(w * 0.52f, h * 0.08f)
                            lineTo(w * 0.22f, h * 0.52f)
                            lineTo(w * 0.48f, h * 0.52f)
                            lineTo(w * 0.38f, h * 0.92f)
                            lineTo(w * 0.78f, h * 0.42f)
                            lineTo(w * 0.52f, h * 0.42f)
                            close()
                        }
                        drawPath(p, markColor)
                    }
                    1 -> {
                        drawArc(markColor, -60f, 250f, false, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(markColor.copy(alpha = 0.75f), -40f, 210f, false, Offset(w * 0.2f, h * 0.2f), Size(w * 0.6f, h * 0.6f), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
                    }
                    2 -> {
                        val r = w * 0.18f
                        drawCircle(markColor, r, Offset(w * 0.5f, h * 0.24f))
                        drawCircle(markColor, r, Offset(w * 0.5f, h * 0.76f))
                        drawCircle(markColor, r, Offset(w * 0.24f, h * 0.5f))
                        drawCircle(markColor, r, Offset(w * 0.76f, h * 0.5f))
                    }
                    3 -> {
                        val p = Path().apply {
                            moveTo(w * 0.5f, h * 0.12f)
                            lineTo(w * 0.88f, h * 0.88f)
                            lineTo(w * 0.64f, h * 0.88f)
                            lineTo(w * 0.5f, h * 0.58f)
                            lineTo(w * 0.36f, h * 0.88f)
                            lineTo(w * 0.12f, h * 0.88f)
                            close()
                        }
                        drawPath(p, markColor)
                    }
                    else -> {
                        val hex = Path().apply {
                            moveTo(w * 0.5f, h * 0.1f)
                            lineTo(w * 0.86f, h * 0.3f)
                            lineTo(w * 0.86f, h * 0.7f)
                            lineTo(w * 0.5f, h * 0.9f)
                            lineTo(w * 0.14f, h * 0.7f)
                            lineTo(w * 0.14f, h * 0.3f)
                            close()
                        }
                        drawPath(hex, markColor, style = Stroke(2.4.dp.toPx()))
                        drawCircle(markColor, w * 0.12f, Offset(w * 0.5f, h * 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, color = Color(0xFFE5FAFF), fontSize = 20.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun Service3DCard(
    pillar: ServicePillar,
    isActive: Boolean,
    crazyMode: Boolean,
    onToggle: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fillAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "cardCrossfade"
    )
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }
    val rotX by animateFloatAsState(dragTiltX, spring(stiffness = Spring.StiffnessMediumLow), label = "cardRotX")
    val rotY by animateFloatAsState(dragTiltY, spring(stiffness = Spring.StiffnessMediumLow), label = "cardRotY")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(418f / 465f)
            .graphicsLayer {
                cameraDistance = 12f * density
                rotationX = rotX
                rotationY = rotY
            }
            .pointerInput(crazyMode) {
                if (crazyMode) {
                    detectDragGestures(
                        onDragEnd = { dragTiltX = 0f; dragTiltY = 0f },
                        onDragCancel = { dragTiltX = 0f; dragTiltY = 0f }
                    ) { change, dragAmount ->
                        change.consume()
                        dragTiltY = (dragTiltY + dragAmount.x * 0.1f).coerceIn(-12f, 12f)
                        dragTiltX = (dragTiltX - dragAmount.y * 0.1f).coerceIn(-10f, 10f)
                    }
                }
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onToggle)
            .testTag("service_card_${pillar.number.removePrefix("/")}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(1f - fillAlpha)
                .background(VaultElevated, RoundedCornerShape(22.dp))
                .border(1.2.dp, CardOutline, RoundedCornerShape(22.dp))
        ) {
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 42.dp)
                    .border(1.2.dp, CardOutline, RoundedCornerShape(bottomEnd = 16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(pillar.number, color = LilacAccent, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(pillar.title, color = Color.White, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(pillar.summary, color = SoftLavender, fontSize = 13.5.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(22.dp).background(LilacAccent, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = DeepInk, modifier = Modifier.size(13.dp))
                    }
                    Text("Tocar para detalle", color = LilacAccent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(fillAlpha)
                .background(Brush.linearGradient(listOf(LilacAccent, ButterGold)), RoundedCornerShape(22.dp))
        ) {
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 42.dp)
                    .border(1.2.dp, DeepInk.copy(alpha = 0.72f), RoundedCornerShape(bottomEnd = 16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(pillar.number, color = DeepInk, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(pillar.title, color = DeepInk, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(pillar.detail, color = DeepInk.copy(alpha = 0.9f), fontSize = 13.5.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Surface(onClick = onExploreClick, shape = RoundedCornerShape(999.dp), color = DeepInk) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Ver soluciones", color = LilacAccent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = LilacAccent, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 24.dp)
                .size(160.dp)
                .clip(CircleShape)
                .background(VaultFrame)
                .border(1.2.dp, CardOutline.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = pillar.artRes),
                contentDescription = pillar.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun WhatsAppQrDialog(
    whatsappDisplay: String,
    whatsappUrl: String,
    onDismiss: () -> Unit,
    onOpenWhatsApp: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = VaultFrame,
            border = BorderStroke(1.2.dp, LilacAccent.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Contacto y Pagos", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cerrar QR", tint = SoftLavender)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .size(192.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(2.5.dp, WhatsAppGreen, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val grid = 15
                        val cell = size.width / grid
                        val seed = whatsappUrl.hashCode()
                        for (r in 0 until grid) {
                            for (c in 0 until grid) {
                                val inTL = r < 4 && c < 4
                                val inTR = r < 4 && c >= grid - 4
                                val inBL = r >= grid - 4 && c < 4
                                val isBorder =
                                    (inTL && (r == 0 || r == 3 || c == 0 || c == 3)) ||
                                    (inTR && (r == 0 || r == 3 || c == grid - 4 || c == grid - 1)) ||
                                    (inBL && (r == grid - 4 || r == grid - 1 || c == 0 || c == 3))
                                val isDot =
                                    (r in 1..2 && c in 1..2) ||
                                    (r in 1..2 && c in (grid - 3)..(grid - 2)) ||
                                    (r in (grid - 3)..(grid - 2) && c in 1..2)
                                val isBit = !inTL && !inTR && !inBL &&
                                    (((r * 31 + c * 17 + seed) and 3) == 0 || (r + c) % 4 == 0)
                                if (isBorder || isDot || isBit) {
                                    drawRoundRect(
                                        color = DeepInk,
                                        topLeft = Offset(c * cell, r * cell),
                                        size = Size(cell * 0.92f, cell * 0.92f),
                                        cornerRadius = CornerRadius(2f, 2f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("ESCANEA PARA MÁS INFORMACIÓN", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("WhatsApp: $whatsappDisplay", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onOpenWhatsApp,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = DeepInk),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text("Abrir Chat de WhatsApp", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
