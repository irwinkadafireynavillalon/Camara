package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// SISTEMA DE DISEÑO DE LUJO ESQUEUMÓRFICO BIMETÁLICO
// =========================================================================

// 1. Paleta de Colores y Materiales

// Fondo General (Canvas): Blanco puro y blanco perla/marfil con filigrana adamascada
val CanvasPureWhite = Color(0xFFFFFFFF)
val CanvasPearlIvory = Color(0xFFF8F9FA)
val CanvasFiligreeGrey = Color(0xFFE8ECEF)
val CanvasPorcelainCream = Color(0xFFFAFBFD)

// Fondo Obscuro (Dark Mode): Obsidiana, Carbón y Grafito
val CanvasDarkObsidiana = Color(0xFF0A0A0B)
val CanvasCarbonMatte = Color(0xFF141417)
val DarkGlassBackground = Color(0x99000000) // Transparente ligeramente obscuro (60%)
val DarkGlassBackgroundSubtle = Color(0x660A0A0B) // 40% opaco

// Metal Primario (Bordes y Relieves): Plata líquida y cromo pulido reflectante
val ChromeSpecularHighlight = Color(0xFFFFFFFF)
val ChromeLiquidSilver = Color(0xFFD9E2EC)
val ChromePolishedMid = Color(0xFFBCCCDC)
val ChromeShadowDeep = Color(0xFF8E9DAA)
val ChromeMirrorPlatinum = Color(0xFFF3F5F7)

// Metal Secundario (Acentos y Detalles): Oro amarillo pulido de alto brillo
val GoldHighShineSpecular = Color(0xFFFFDF73)
val GoldYellowPolished = Color(0xFFD4AF37)
val GoldYellowBrilliant = Color(0xFFFFD700)
val GoldShadowDeep = Color(0xFF997A15)
val GoldCoreAmber = Color(0xFFAA8012)
val GoldSubtleGleam = Color(0xFFFFF2B2)

// Superficies de Tarjetas / Paneles: Blanco cerámico con efecto de profundidad
val CeramicWhiteSurface = Color(0xFFFFFFFF)
val CeramicWhiteCard = Color(0xFFFDFEFE)
val CeramicSoftShadow = Color(0x1C000000)      // rgba(0, 0, 0, 0.11)
val CeramicAmbientShadow = Color(0x12000000)   // rgba(0, 0, 0, 0.07)
val CeramicDeepContact = Color(0x24000000)     // rgba(0, 0, 0, 0.14)

// Tipografía y Textos:
// Texto principal en grafito oscuro/carbón (#1C1C1E) para máxima legibilidad sobre fondo claro
val TextCharcoalDark = Color(0xFF1C1C1E)
// Texto secundario en gris plomizo (#5A6065)
val TextLeadGrey = Color(0xFF5A6065)

// Texto Dark Mode
val TextPureWhite = Color(0xFFFFFFFF)
val TextSilverGrey = Color(0xFFBCCCDC)
// Texto sutil / terciario en gris peltre
val TextPewterMuted = Color(0xFF7E868C)
// Texto de alto contraste sobre metales oscuros
val TextPureLight = Color(0xFFF8F9FA)

// Compatibilidad KDF tradicional para HUD y visores
val KdfGoldPrimary = GoldYellowBrilliant
val KdfGoldDark = GoldYellowPolished
val KdfGoldDeep = GoldCoreAmber
val KdfGoldLight = GoldHighShineSpecular
val KdfGoldContainerDark = Color(0xFF2C240A)
val KdfGoldContainerLight = Color(0xFFFFF7D6)

val KdfSilverPrimary = ChromeLiquidSilver
val KdfSilverDark = ChromeShadowDeep
val KdfSilverLight = ChromeMirrorPlatinum
val KdfSilverBorderDark = Color(0xFF45484D)
val KdfSilverBorderLight = ChromePolishedMid

// Acentos Morado Imperial / Violeta de Lujo (Oro, Plata, Negro y Morado)
val PurpleRoyalMatte = Color(0xFF1B0A26)
val PurpleImperialDeep = Color(0xFF2A093D)
val PurpleVibrantViolet = Color(0xFF8E24AA)
val PurpleElectricGlow = Color(0xFFAB47BC)
val PurpleLightLavender = Color(0xFFE1BEE7)
val ObsidianGlassPurple = Color(0xDC0E0617)

// HUD & AI Indicator Glows
val KdfAiNeonCyan = Color(0xFF00E5FF)
val KdfAiEmeraldGreen = Color(0xFF00E676)
val KdfAiAmberWarning = Color(0xFFFFB300)
val KdfAiCrimsonAlert = Color(0xFFFF3D00)
val KdfAi4kPurpleBadge = PurpleElectricGlow

