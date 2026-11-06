package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// SISTEMA DE DISEÑO DE LUJO ESQUEUMÓRFICO BIMETÁLICO
private val LuxuryBimetallicColorScheme = lightColorScheme(
    primary = GoldYellowPolished,
    onPrimary = Color.White,
    primaryContainer = CanvasPorcelainCream,
    onPrimaryContainer = TextCharcoalDark,
    secondary = ChromePolishedMid,
    onSecondary = TextCharcoalDark,
    secondaryContainer = CanvasPearlIvory,
    onSecondaryContainer = TextCharcoalDark,
    tertiary = GoldHighShineSpecular,
    onTertiary = TextCharcoalDark,
    background = CanvasPureWhite,
    onBackground = TextCharcoalDark,
    surface = CeramicWhiteSurface,
    onSurface = TextCharcoalDark,
    surfaceVariant = CanvasPearlIvory,
    onSurfaceVariant = TextLeadGrey,
    outline = GoldYellowPolished,
    outlineVariant = ChromeLiquidSilver
)

private val LuxuryBimetallicDarkScheme = darkColorScheme(
    primary = GoldYellowBrilliant,
    onPrimary = Color(0xFF1A1300),
    primaryContainer = Color(0xFF2C240A),
    onPrimaryContainer = GoldHighShineSpecular,
    secondary = ChromeLiquidSilver,
    onSecondary = TextPureWhite,
    secondaryContainer = Color(0xFF2A2D32),
    onSecondaryContainer = ChromeMirrorPlatinum,
    tertiary = GoldYellowPolished,
    onTertiary = Color.White,
    background = CanvasDarkObsidiana,
    onBackground = TextPureWhite,
    surface = CanvasDarkObsidiana,
    onSurface = TextPureWhite,
    surfaceVariant = CanvasCarbonMatte,
    onSurfaceVariant = TextSilverGrey,
    outline = GoldYellowPolished,
    outlineVariant = ChromeShadowDeep
)

@Composable
fun CamaraKdfTheme(
    darkTheme: Boolean = true, // Forzado a Obscuro por petición del usuario
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LuxuryBimetallicDarkScheme else LuxuryBimetallicColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
