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
import com.example.model.ServicePillar
import com.example.model.SyntropyCatalog
import com.example.ui.theme.ButterGold
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepInk
import com.example.ui.theme.IndigoMid
import com.example.ui.theme.LilacAccent
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.StageGrey
import com.example.ui.theme.VaultElevated
import com.example.ui.theme.VaultFrame
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay

@Composable
fun SyntropyBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, Color.White, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val path = Path().apply {
                moveTo(cx, 0f)
                quadraticTo(cx + w * 0.08f, cy - h * 0.08f, w, cy)
                quadraticTo(cx + w * 0.08f, cy + h * 0.08f, cx, h)
                quadraticTo(cx - w * 0.08f, cy + h * 0.08f, 0f, cy)
                quadraticTo(cx - w * 0.08f, cy - h * 0.08f, cx, 0f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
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

        drawSlab(
            yOffset = 0f,
            topBrush = Brush.linearGradient(listOf(Color(0xFFFBF3B8), Color(0xFFEFDC84))),
            sideColor = Color(0xFFE2CD6C)
        )
        drawSlab(
            yOffset = -16f,
            topBrush = Brush.linearGradient(listOf(Color(0xFF8C87EC), Color(0xFF6B66D4))),
            sideColor = Color(0xFF5B56C2)
        )
        drawSlab(
            yOffset = -36f,
            topBrush = Brush.linearGradient(listOf(Color(0xFFC4C1FB), Color(0xFF9E99F0))),
            sideColor = Color(0xFF8A85E6)
        )
    }
}

@Composable
fun Hero3DStageCard(
    crazyMode: Boolean,
    onCrazyModeChange: (Boolean) -> Unit,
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
        targetValue = tiltX + if (crazyMode) floatPhase * 4.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f),
        label = "rotX"
    )
    val animRotY by animateFloatAsState(
        targetValue = tiltY + if (crazyMode) floatPhase * 7f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f),
        label = "rotY"
    )

    // Monumental Vault Frame (#100C20)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = VaultFrame
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Top Vault Header Bar (Cut-out tabs equivalent)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SyntropyBrandMark(size = 30.dp)
                    Column {
                        Text(
                            text = "SYNTROPY",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.4.sp
                        )
                        Text(
                            text = "INTELLIGENCE LAB",
                            color = LilacAccent,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp
                        )
                    }
                }

                Surface(
                    onClick = onOpenWeb3D,
                    modifier = Modifier.testTag("hero_web3d_pill"),
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewInAr,
                                contentDescription = "Abrir motor Web 3D",
                                tint = DeepInk,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "Motor 3D",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Pale Grey Sculpted Stage (#E8E8E8)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = StageGrey
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    // Display Headline + 3D Isometric Layers Icon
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
                            text = "para Equipos Ágiles.",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 27.sp),
                            color = DeepInk
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Contact CTA Row with Arrow Circle + Rule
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
                                contentDescription = "Ir a contacto",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Cotizar por WhatsApp",
                            color = DeepInk,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = DeepInk.copy(alpha = 0.24f)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = DeepInk.copy(alpha = 0.42f)
                    )

                    Text(
                        text = "Syntropy Intelligence Lab blindaje AES-256, software POS multimoneda Nexus Ops Pro, desarrollo a medida y neuromarketing para escalar sin fricción.",
                        color = MutedInk,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Interactive 3D Ceramic Shield + Velvet Sheet Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(275.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = {
                                        tiltX = 0f
                                        tiltY = 0f
                                    },
                                    onDragCancel = {
                                        tiltX = 0f
                                        tiltY = 0f
                                    }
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
                            contentDescription = "Escudo cerámico 3D sobre seda iridiscente de Syntropy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    cameraDistance = 12f * density
                                    rotationX = animRotX
                                    rotationY = animRotY
                                    scaleX = if (crazyMode) 1.07f else 1.02f
                                    scaleY = if (crazyMode) 1.07f else 1.02f
                                }
                                .drawWithContent {
                                    drawContent()
                                    if (crazyMode) {
                                        val startX = size.width * shimmerSweep
                                        drawRect(
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    LilacAccent.copy(alpha = 0.16f),
                                                    ButterGold.copy(alpha = 0.18f),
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
                            color = VaultFrame.copy(alpha = 0.78f)
                        ) {
                            Text(
                                text = "Desliza para inclinar en 3D",
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Cut-out Tab: Crazy Mode ("Modo Intenso")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Modo Intenso 3D",
                    color = Color(0xFFC8C6D6),
                    fontSize = 15.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CrazyPillButton(
                        text = "On",
                        selected = crazyMode,
                        onClick = { onCrazyModeChange(true) },
                        modifier = Modifier.testTag("crazy_mode_on")
                    )
                    CrazyPillButton(
                        text = "Off",
                        selected = !crazyMode,
                        onClick = { onCrazyModeChange(false) },
                        modifier = Modifier.testTag("crazy_mode_off")
                    )
                }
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
        animationSpec = tween(300),
        label = "crazyBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) DeepInk else Color.White,
        animationSpec = tween(300),
        label = "crazyText"
    )
    val borderColor = if (selected) LilacAccent else Color.White.copy(alpha = 0.5f)

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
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
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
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
        color = VaultFrame
    ) {
        Column(modifier = Modifier.padding(vertical = 26.dp)) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Nuestros Aliados",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 14.dp),
                    color = Color.White.copy(alpha = 0.25f)
                )
                Text(
                    text = "Construimos ecosistemas más seguros y resilientes junto a líderes tecnológicos, uniendo software SaaS, POS multimoneda y ciberseguridad.",
                    color = SoftLavender,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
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
                            .background(Color.White, CircleShape),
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
                        text = "WhatsApp ${SyntropyCatalog.WHATSAPP_NUMBER_DISPLAY}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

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
            .width(164.dp)
            .height(104.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, Color.White.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(26.dp)) {
                val w = size.width
                val h = size.height
                val markColor = Color(0xFFECEAF4)
                when (index % 5) {
                    0 -> { // zenith lightning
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
                    1 -> { // vexora concentric arcs
                        drawArc(
                            color = markColor,
                            startAngle = -60f,
                            sweepAngle = 250f,
                            useCenter = false,
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = markColor.copy(alpha = 0.75f),
                            startAngle = -40f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(w * 0.2f, h * 0.2f),
                            size = Size(w * 0.6f, h * 0.6f),
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    2 -> { // solstice clover
                        val r = w * 0.18f
                        drawCircle(markColor, r, Offset(w * 0.5f, h * 0.24f))
                        drawCircle(markColor, r, Offset(w * 0.5f, h * 0.76f))
                        drawCircle(markColor, r, Offset(w * 0.24f, h * 0.5f))
                        drawCircle(markColor, r, Offset(w * 0.76f, h * 0.5f))
                    }
                    3 -> { // cortrex peak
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
                    else -> { // omnic hexagon + dot
                        val hex = Path().apply {
                            moveTo(w * 0.5f, h * 0.1f)
                            lineTo(w * 0.86f, h * 0.3f)
                            lineTo(w * 0.86f, h * 0.7f)
                            lineTo(w * 0.5f, h * 0.9f)
                            lineTo(w * 0.14f, h * 0.7f)
                            lineTo(w * 0.14f, h * 0.3f)
                            close()
                        }
                        drawPath(hex, markColor, style = Stroke(width = 2.6.dp.toPx()))
                        drawCircle(markColor, w * 0.12f, Offset(w * 0.5f, h * 0.5f))
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name,
                color = Color(0xFFECEAF4),
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.5).sp
            )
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
        animationSpec = tween(durationMillis = 520),
        label = "cardCrossfade"
    )
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }
    val rotX by animateFloatAsState(
        targetValue = dragTiltX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardRotX"
    )
    val rotY by animateFloatAsState(
        targetValue = dragTiltY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardRotY"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(418f / 475f)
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
        // Dark resting face (#100C20 + CardOutline)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(1f - fillAlpha)
                .background(VaultFrame, RoundedCornerShape(22.dp))
                .border(1.2.dp, CardOutline, RoundedCornerShape(22.dp))
        ) {
            // Top-left Number Tab
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 44.dp)
                    .border(
                        width = 1.2.dp,
                        color = CardOutline,
                        shape = RoundedCornerShape(bottomEnd = 16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pillar.number,
                    color = LilacAccent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = pillar.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = pillar.summary,
                    color = SoftLavender,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(LilacAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = VaultFrame,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = "Tocar para detalle",
                        color = LilacAccent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Active Butter Face (#F8EC9E)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(fillAlpha)
                .background(ButterGold, RoundedCornerShape(22.dp))
        ) {
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 44.dp)
                    .border(
                        width = 1.2.dp,
                        color = DeepInk.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(bottomEnd = 16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pillar.number,
                    color = DeepInk,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = pillar.title,
                    color = DeepInk,
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = pillar.detail,
                    color = DeepInk.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    onClick = onExploreClick,
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(DeepInk, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = ButterGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = "Ver soluciones",
                            color = DeepInk,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Centered 3D Studio Render Floating Above Both Faces
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 26.dp)
                .size(168.dp)
                .clip(CircleShape)
                .background(VaultFrame)
                .border(1.dp, CardOutline.copy(alpha = 0.45f), CircleShape),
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
    onDismiss: () -> Unit,
    onOpenWhatsApp: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = VaultFrame,
            border = BorderStroke(1.2.dp, LilacAccent.copy(alpha = 0.5f))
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
                    Text(
                        text = "Contacto y Pagos",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar QR",
                            tint = SoftLavender
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // QR Frame inspired by the attached flyers
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(2.5.dp, WhatsAppGreen, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val grid = 15
                        val cell = size.width / grid
                        val seed = SyntropyCatalog.WHATSAPP_URL.hashCode()
                        for (r in 0 until grid) {
                            for (c in 0 until grid) {
                                val inFinderTopLeft = r < 4 && c < 4
                                val inFinderTopRight = r < 4 && c >= grid - 4
                                val inFinderBottomLeft = r >= grid - 4 && c < 4
                                val isFinderBorder =
                                    (inFinderTopLeft && (r == 0 || r == 3 || c == 0 || c == 3)) ||
                                    (inFinderTopRight && (r == 0 || r == 3 || c == grid - 4 || c == grid - 1)) ||
                                    (inFinderBottomLeft && (r == grid - 4 || r == grid - 1 || c == 0 || c == 3))
                                val isFinderDot =
                                    (r in 1..2 && c in 1..2 && (r == 1 || r == 2)) ||
                                    (r in 1..2 && c in (grid - 3)..(grid - 2)) ||
                                    (r in (grid - 3)..(grid - 2) && c in 1..2)
                                val isDataBit = !inFinderTopLeft && !inFinderTopRight && !inFinderBottomLeft &&
                                    (((r * 31 + c * 17 + seed) and 3) == 0 || (r + c) % 4 == 0)

                                if (isFinderBorder || isFinderDot || isDataBit) {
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
                Text(
                    text = "ESCANEA PARA MÁS INFORMACIÓN",
                    color = CyberCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "WhatsApp: ${SyntropyCatalog.WHATSAPP_NUMBER_DISPLAY}",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onOpenWhatsApp,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = DeepInk
                    ),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "Abrir Chat de WhatsApp",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
