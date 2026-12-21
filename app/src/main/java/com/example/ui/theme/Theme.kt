package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SyntropyColorScheme = darkColorScheme(
    primary = LilacAccent,
    onPrimary = DeepInk,
    primaryContainer = VaultElevated,
    onPrimaryContainer = ButterGold,
    secondary = ButterGold,
    onSecondary = DeepInk,
    secondaryContainer = IndigoMid,
    onSecondaryContainer = Color.White,
    tertiary = CyberCyan,
    onTertiary = DeepInk,
    background = PageWhite,
    onBackground = Color(0xFFF4FAFC),
    surface = VaultFrame,
    onSurface = Color(0xFFF4FAFC),
    surfaceVariant = VaultElevated,
    onSurfaceVariant = SoftLavender,
    outline = CardOutline
)

@Composable
fun SyntropyLabTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SyntropyColorScheme,
        typography = SyntropyTypography,
        content = content
    )
}
