package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SISTEMA DE DISEÑO DE LUJO ESQUEUMÓRFICO BIMETÁLICO
 * - Fondo: Blanco puro (#FFFFFF) y perla/marfil (#F8F9FA) con filigrana adamascada tenue.
 * - Metal Primario: Plata líquida y cromo pulido reflectante (#D9E2EC, #BCCCDC, brillos en #FFFFFF).
 * - Metal Secundario: Oro amarillo pulido de alto brillo (#D4AF37, #FFDF73, sombras #997A15).
 * - Superficies: Blanco cerámico con efecto de profundidad, biselado 3D y sombras de contacto suaves.
 * - Textos: Carbón/grafito oscuro (#1C1C1E) sobre claro, títulos metálicos oro/cromo, secundario gris plomizo (#5A6065).
 * - Iconos y Botones: Volumen 3D, doble marco oro/cromo, porcelana blanca nacarada, relieves y reflejos especulares.
 * - Relojería Suiza: Diales estriados, marcos bimetálicos, precisión micrométrica.
 */

// 1. Degradados Metálicos Bimetálicos: ORO CON PLATA y PLATA CON ORO (con Negro, Morado y toque de Blanco)

// ORO CON PLATA: Oro 24K dominante fundido con Plata Líquida, Morado Imperial y destello Blanco Puro
val GoldSilverBorderGradient = Brush.linearGradient(
    colorStops = arrayOf(
        0.0f to GoldYellowBrilliant,
        0.22f to GoldHighShineSpecular,
        0.42f to ChromeSpecularHighlight, // Toque de Blanco Puro especular
        0.62f to ChromeLiquidSilver,      // Plata Líquida
        0.82f to PurpleElectricGlow,      // Morado Imperial
        1.0f to GoldYellowPolished
    )
)

// PLATA CON ORO: Plata Cromada Espejo dominante fundida con Oro 24K, Morado Imperial y destello Blanco Puro
val SilverGoldBorderGradient = Brush.linearGradient(
    colorStops = arrayOf(
        0.0f to ChromeMirrorPlatinum,
        0.22f to ChromeLiquidSilver,
        0.42f to ChromeSpecularHighlight, // Toque de Blanco Puro especular
        0.62f to GoldYellowBrilliant,     // Oro 24K
        0.82f to PurpleVibrantViolet,     // Morado Imperial
        1.0f to ChromePolishedMid
    )
)

// Gradiente Circular Sweep ORO CON PLATA para Biseles, Obturador y Diales
val GoldSilverSweepGradient = Brush.sweepGradient(
    listOf(
        GoldYellowBrilliant,
        GoldHighShineSpecular,
        ChromeSpecularHighlight,
        ChromeLiquidSilver,
        PurpleVibrantViolet,
        GoldYellowPolished,
        ChromeMirrorPlatinum,
        GoldYellowBrilliant
    )
)

// Gradiente Circular Sweep PLATA CON ORO para Biseles Secundarios y Controles Duales
val SilverGoldSweepGradient = Brush.sweepGradient(
    listOf(
        ChromeMirrorPlatinum,
        ChromeSpecularHighlight,
        GoldYellowBrilliant,
        GoldHighShineSpecular,
        PurpleElectricGlow,
        ChromeLiquidSilver,
        GoldYellowPolished,
        ChromeMirrorPlatinum
    )
)

// Gradiente Metálico para Títulos y Encabezados (Oro con Plata y Plata con Oro)
val MetallicHeaderGradient = Brush.horizontalGradient(
    listOf(
        GoldYellowBrilliant,
        GoldHighShineSpecular,
        ChromeSpecularHighlight,
        ChromeLiquidSilver,
        GoldYellowPolished
    )
)

// Separador Bimetálico Dual: Oro con Plata a la izquierda, destello Blanco central, Plata con Oro a la derecha
val BimetallicDividerGradient = Brush.horizontalGradient(
    listOf(
        GoldYellowPolished,
        GoldHighShineSpecular,
        ChromeLiquidSilver,
        ChromeSpecularHighlight,
        PurpleElectricGlow,
        ChromeSpecularHighlight,
        ChromeLiquidSilver,
        GoldHighShineSpecular,
        GoldYellowPolished
    )
)

// Superficie Cerámica y Cristal Nacarado
val CeramicPorcelainSurface = Color(0xFFFFFFFF)
val CeramicPorcelainIvory = Color(0xFFF9FAFC)
val KdfTransparentGlass = Color(0xE610091A) // Cristal Negro-Morado Profundo
val KdfTransparentLightGlass = Color(0xCC160C24) // Cristal Morado-Obsidiana

// Superficies Dark Translucent (Negro Obsidiana con Morado Imperial)
val ObsidianGlassDeep = Color(0xEB09060E) // Negro Obsidiana con subtono Morado Profundo
val ObsidianGlassMid = Color(0xCC12091C)  // Negro Morado Imperial translúcido

/**
 * Modificador para aplicar marco bimetálico ORO CON PLATA
 */
fun Modifier.goldSilverBorder(
    width: Dp = 1.2.dp,
    shape: Shape = RoundedCornerShape(14.dp)
): Modifier = this.border(
    border = BorderStroke(width, GoldSilverBorderGradient),
    shape = shape
)

/**
 * Modificador para aplicar marco bimetálico PLATA CON ORO
 */
fun Modifier.silverGoldBorder(
    width: Dp = 1.2.dp,
    shape: Shape = RoundedCornerShape(14.dp)
): Modifier = this.border(
    border = BorderStroke(width, SilverGoldBorderGradient),
    shape = shape
)

/**
 * Superficie Bimetálica Oscura (Negro con Morado Imperial y Borde Oro con Plata)
 */
fun Modifier.ceramicSurface(
    shape: Shape = RoundedCornerShape(16.dp),
    elevation: Dp = 6.dp,
    borderWidth: Dp = 1.2.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = CeramicAmbientShadow,
        spotColor = CeramicDeepContact
    )
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                CanvasDarkObsidiana,
                PurpleRoyalMatte,
                CanvasCarbonMatte
            )
        )
    )
    .border(BorderStroke(borderWidth, GoldSilverBorderGradient), shape)

/**
 * Superficie Obsidiana-Morado Translúcida con bisel bimetálico (Oro con Plata o Plata con Oro)
 */
fun Modifier.obsidianSurface(
    shape: Shape = RoundedCornerShape(16.dp),
    elevation: Dp = 8.dp,
    borderWidth: Dp = 1.2.dp,
    translucency: Color = ObsidianGlassDeep,
    useSilverGold: Boolean = false
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.6f),
        spotColor = Color.Black
    )
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(
                translucency,
                PurpleRoyalMatte.copy(alpha = 0.88f),
                CanvasDarkObsidiana.copy(alpha = 0.95f)
            )
        )
    )
    .border(
        BorderStroke(
            borderWidth,
            if (useSilverGold) SilverGoldBorderGradient else GoldSilverBorderGradient
        ),
        shape
    )

/**
 * Modificador para barra de navegación / contenedor translúcido bimetálico
 */
fun Modifier.goldSilverGlass(
    width: Dp = 1.2.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color = KdfTransparentGlass
): Modifier = this
    .shadow(elevation = 8.dp, shape = shape, spotColor = CeramicDeepContact)
    .clip(shape)
    .background(backgroundColor)
    .border(BorderStroke(width, GoldSilverBorderGradient), shape)

/**
 * Lienzo con sutil filigrana adamascada sobre Negro Obsidiana y Morado Imperial
 */
@Composable
fun DamaskCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(CanvasDarkObsidiana, PurpleRoyalMatte, CanvasDarkObsidiana)
                )
            )
            .drawBehind {
                val step = 48.dp.toPx()
                val filigreeGold = GoldYellowPolished.copy(alpha = 0.14f)
                val dotSilver = ChromeLiquidSilver.copy(alpha = 0.18f)

                var x = 0f
                while (x < size.width) {
                    var y = 0f
                    while (y < size.height) {
                        drawCircle(
                            color = filigreeGold,
                            radius = 2.dp.toPx(),
                            center = Offset(x, y)
                        )
                        drawLine(
                            color = filigreeGold,
                            start = Offset(x - 6.dp.toPx(), y),
                            end = Offset(x + 6.dp.toPx(), y),
                            strokeWidth = 0.5.dp.toPx()
                        )
                        drawLine(
                            color = filigreeGold,
                            start = Offset(x, y - 6.dp.toPx()),
                            end = Offset(x, y + 6.dp.toPx()),
                            strokeWidth = 0.5.dp.toPx()
                        )
                        drawCircle(
                            color = dotSilver,
                            radius = 1.2.dp.toPx(),
                            center = Offset(x + step / 2f, y + step / 2f)
                        )
                        y += step
                    }
                    x += step
                }
            }
    ) {
        content()
    }
}

/**
 * Icono de Sistema Esqueumórfico 3D de Lujo Dual (Oro con Plata & Plata con Oro):
 * - Primer aro exterior: Oro con Plata (`!invertMetals`) o Plata con Oro (`invertMetals`)
 * - Segundo aro interior: Plata con Oro (`!invertMetals`) u Oro con Plata (`invertMetals`)
 * - Núcleo interior: Negro Obsidiana con Morado Imperial y destello Blanco Puro
 */
@Composable
fun BimetallicSkeuomorphicIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    isActive: Boolean = false,
    invertMetals: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = GoldYellowPolished),
            onClick = onClick
        )
    } else Modifier

    val outerBrush = if (invertMetals) SilverGoldSweepGradient else GoldSilverSweepGradient
    val innerBrush = if (invertMetals) GoldSilverBorderGradient else SilverGoldBorderGradient

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (isPressed) 2.dp else 5.dp,
                shape = CircleShape,
                ambientColor = CeramicAmbientShadow,
                spotColor = CeramicDeepContact
            )
            .clip(CircleShape)
            // Primer aro exterior: Oro con Plata (o Plata con Oro si invertMetals)
            .background(outerBrush)
            .padding(1.8.dp)
            // Segundo aro interior: Plata con Oro (u Oro con Plata si invertMetals)
            .clip(CircleShape)
            .background(innerBrush)
            .padding(1.3.dp)
            // Superficie interior: Negro Obsidiana con Morado Imperial y ligero brillo
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        CanvasDarkObsidiana,
                        PurpleRoyalMatte,
                        if (isActive) PurpleImperialDeep else Color.Black
                    )
                )
            )
            .then(clickableModifier),
        contentAlignment = Alignment.Center
    ) {
        val iconSize = (size.value * 0.48f).dp

        // Sombra profunda
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.65f),
            modifier = Modifier
                .size(iconSize)
                .offset(x = 0.8.dp, y = 0.8.dp)
        )

        // Reflejo especular en Blanco Puro / Plata Espejo
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = ChromeSpecularHighlight.copy(alpha = 0.90f),
            modifier = Modifier
                .size(iconSize)
                .offset(x = (-0.5).dp, y = (-0.5).dp)
        )

        // Silueta principal en Oro Brillante o Plata Espejo con Blanco
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = when {
                isActive && invertMetals -> ChromeMirrorPlatinum
                isActive -> GoldYellowBrilliant
                invertMetals -> GoldHighShineSpecular
                else -> ChromeLiquidSilver
            },
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Botón Físico de Alta Relojería Suiza (Horology Watch Button):
 * - Si `isPrimary = true`: Bisel ORO CON PLATA con acentos dorados y texto Blanco Puro sobre Negro-Morado.
 * - Si `isPrimary = false`: Bisel PLATA CON ORO con acentos de plata espejo y texto Blanco Puro sobre Negro-Morado.
 */
@Composable
fun HorologyWatchButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimary: Boolean = true,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val borderBrush = if (isPrimary) GoldSilverBorderGradient else SilverGoldBorderGradient

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        modifier = modifier
            .shadow(
                elevation = if (isPressed) 2.dp else 6.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black
            )
            .clip(RoundedCornerShape(14.dp))
            .background(borderBrush)
            .padding(1.8.dp) // Bisel joya Oro con Plata o Plata con Oro
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    if (isPressed) {
                        listOf(PurpleImperialDeep, CanvasDarkObsidiana)
                    } else if (isPrimary) {
                        listOf(Color(0xFF1A1026), CanvasDarkObsidiana, Color(0xFF1F1608))
                    } else {
                        listOf(Color(0xFF121622), PurpleRoyalMatte, CanvasDarkObsidiana)
                    }
                )
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPrimary) GoldYellowBrilliant else ChromeMirrorPlatinum,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                color = TextPureWhite,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

/**
 * Divisor Bimetálico (Oro con Plata y Plata con Oro con centro Blanco y Morado)
 */
@Composable
fun BimetallicDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(BimetallicDividerGradient)
    )
}

/**
 * Texto Bimetálico ORO CON PLATA (Relieve de Plata Líquida con Faz de Oro 24K y Brillo Blanco)
 */
@Composable
fun GoldSilverText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    fontFamily: FontFamily? = FontFamily.SansSerif,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE
) {
    Box(modifier = modifier) {
        // Sombra de bisel en Plata Líquida
        Text(
            text = text,
            color = ChromeLiquidSilver.copy(alpha = 0.85f),
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines,
            modifier = Modifier.offset(x = 0.7.dp, y = 0.7.dp)
        )
        // Faz principal en Oro Brillante con toque Blanco
        Text(
            text = text,
            color = GoldHighShineSpecular,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines
        )
    }
}

/**
 * Texto Bimetálico PLATA CON ORO (Relieve de Oro 24K con Faz de Plata Espejo y Brillo Blanco)
 */
@Composable
fun SilverGoldText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    fontFamily: FontFamily? = FontFamily.SansSerif,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE
) {
    Box(modifier = modifier) {
        // Sombra de bisel en Oro 24K
        Text(
            text = text,
            color = GoldYellowPolished,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines,
            modifier = Modifier.offset(x = 0.7.dp, y = 0.7.dp)
        )
        // Faz principal en Plata Espejo / Blanco Puro
        Text(
            text = text,
            color = ChromeSpecularHighlight,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines
        )
    }
}

/**
 * Widget Dial de Alta Relojería Suiza (Horology Swiss Dial):
 * Dial circular con marco estriado en metales bimetálicos, marcas de graduación
 * y lectura nítida de parámetros ópticos (ISO, EV, Velocidad, Temperatura de Color).
 */
@Composable
fun HorologySwissDial(
    label: String,
    value: String,
    unit: String = "",
    progress: Float = 0.5f, // 0f to 1f
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableMod = if (onClick != null) Modifier.clickable { onClick() } else Modifier

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.then(clickableMod)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(elevation = 4.dp, shape = CircleShape, spotColor = CeramicDeepContact)
                .clip(CircleShape)
                // Marco estriado exterior bimetálico (Oro y Cromo)
                .background(GoldSilverSweepGradient)
                .padding(2.dp)
                // Anillo de profundidad biselado
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(ChromeSpecularHighlight, ChromeLiquidSilver, ChromePolishedMid)
                    )
                )
                .padding(1.5.dp)
                // Esfera interior: Obsidiana Translucida con reflejo cenital
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(CanvasDarkObsidiana, Color.Black)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Marcas de graduación del dial de reloj
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.width * 0.44f

                // Marcas perimetrales estriadas
                for (i in 0 until 12) {
                    val angleRad = Math.toRadians((i * 30 - 90).toDouble())
                    val innerR = if (i % 3 == 0) r * 0.74f else r * 0.84f
                    val strokeW = if (i % 3 == 0) 1.5.dp.toPx() else 0.8.dp.toPx()
                    val color = if (i % 3 == 0) GoldYellowPolished else ChromeShadowDeep.copy(alpha = 0.6f)

                    val x1 = cx + (Math.cos(angleRad) * innerR).toFloat()
                    val y1 = cy + (Math.sin(angleRad) * innerR).toFloat()
                    val x2 = cx + (Math.cos(angleRad) * r).toFloat()
                    val y2 = cy + (Math.sin(angleRad) * r).toFloat()

                    drawLine(
                        color = color,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = strokeW
                    )
                }

                // Arco de progreso áureo de precisión
                val sweepAngle = 260f * progress.coerceIn(0f, 1f)
                drawArc(
                    brush = GoldSilverBorderGradient,
                    startAngle = 140f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            // Lectura numérica central
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(2.dp)
            ) {
                Text(
                    text = value,
                    color = TextPureWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
                if (unit.isNotEmpty()) {
                    Text(
                        text = unit,
                        color = TextLeadGrey,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = TextLeadGrey,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
    }
}
