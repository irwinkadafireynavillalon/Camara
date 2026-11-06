package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CaptureFormatMode
import com.example.data.model.FocusPeakingColor
import com.example.data.model.FocusTarget
import com.example.data.model.HistogramMode
import com.example.data.model.SceneTag
import com.example.data.model.TelemetryState
import com.example.data.model.ZebraClippingMode
import com.example.data.repository.SemanticSceneAnalysis
import com.example.ui.theme.ChromeLiquidSilver
import com.example.ui.theme.ChromePolishedMid
import com.example.ui.theme.GoldHighShineSpecular
import com.example.ui.theme.GoldYellowPolished
import com.example.ui.theme.KdfAiEmeraldGreen
import com.example.ui.theme.KdfAiNeonCyan
import com.example.ui.theme.PurpleElectricGlow
import com.example.ui.theme.PurpleVibrantViolet
import com.example.ui.theme.TextPureWhite
import com.example.ui.theme.TextSilverGrey

@Composable
fun InteliHudOverlay(
    modifier: Modifier = Modifier,
    detectedScene: SceneTag,
    sceneConfidence: Float,
    focusTarget: FocusTarget,
    telemetry: TelemetryState,
    isSuperResActive: Boolean,
    isTotalPrivacy: Boolean,
    showGrid: Boolean,
    showFondoProfundo: Boolean,
    activeStyleName: String,
    arEffectName: String,
    recommendationNote: String?,
    semanticAnalysis: SemanticSceneAnalysis? = null,
    isNativeOfflineEngineActive: Boolean = true,
    histogramMode: HistogramMode = HistogramMode.LUMA,
    simulatedHistogramLuma: FloatArray = floatArrayOf(0.1f, 0.3f, 0.5f, 0.7f, 0.6f, 0.4f, 0.2f),
    simulatedHistogramR: FloatArray = floatArrayOf(0.15f, 0.4f, 0.6f, 0.5f, 0.3f),
    simulatedHistogramG: FloatArray = floatArrayOf(0.1f, 0.35f, 0.7f, 0.6f, 0.35f),
    simulatedHistogramB: FloatArray = floatArrayOf(0.2f, 0.45f, 0.55f, 0.4f, 0.25f),
    zebraClipping: ZebraClippingMode = ZebraClippingMode.ZEBRA_90,
    focusPeaking: FocusPeakingColor = FocusPeakingColor.AMBER_GOLD,
    showVirtualHorizon: Boolean = true,
    captureFormatMode: CaptureFormatMode = CaptureFormatMode.ULTRA_HDR,
    onCycleHistogram: (() -> Unit)? = null,
    onScanGemini: (() -> Unit)? = null,
    onToggle4k: (() -> Unit)? = null,
    onToggleHdr: (() -> Unit)? = null,
    onToggleNativeEngine: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.50f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val maxHeightPx = constraints.maxHeight.toFloat()

        // 1. Regla Áurea / Guías de Tercios Tenues (Oro, Plata y Morado)
        if (showGrid) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 0.75.dp.toPx()
                val gridColor = GoldYellowPolished.copy(alpha = 0.15f)
                val silverColor = ChromeLiquidSilver.copy(alpha = 0.12f)

                // Líneas verticales
                drawLine(gridColor, Offset(size.width * 0.382f, 0f), Offset(size.width * 0.382f, size.height), strokeW)
                drawLine(gridColor, Offset(size.width * 0.618f, 0f), Offset(size.width * 0.618f, size.height), strokeW)

                // Líneas horizontales
                drawLine(silverColor, Offset(0f, size.height * 0.382f), Offset(size.width, size.height * 0.382f), strokeW)
                drawLine(silverColor, Offset(0f, size.height * 0.618f), Offset(size.width, size.height * 0.618f), strokeW)

                // Nodos áureos tenues
                val p1 = Offset(size.width * 0.382f, size.height * 0.382f)
                val p2 = Offset(size.width * 0.618f, size.height * 0.382f)
                val p3 = Offset(size.width * 0.382f, size.height * 0.618f)
                val p4 = Offset(size.width * 0.618f, size.height * 0.618f)

                listOf(p1, p2, p3, p4).forEach { pt ->
                    drawCircle(color = GoldHighShineSpecular.copy(alpha = 0.45f), radius = 2.5.dp.toPx(), center = pt)
                }
            }
        }

        // 2. Advertencia de Recorte de Altas Luces Zebra Stripes (Hatched Pattern)
        if (zebraClipping != ZebraClippingMode.OFF) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.TopCenter)
            ) {
                val stripeSpacing = 16.dp.toPx()
                val stripeColor = Color(0x35FFD700)
                var x = 0f
                while (x < size.width + size.height) {
                    drawLine(
                        color = stripeColor,
                        start = Offset(x, 0f),
                        end = Offset(x - size.height, size.height),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    x += stripeSpacing
                }
            }
        }

        // 3. Focus Peaking Contour Points (Sin cuadros framing)
        if (focusPeaking != FocusPeakingColor.OFF) {
            val peakingColor = if (focusPeaking == FocusPeakingColor.AMBER_GOLD) {
                GoldYellowPolished.copy(alpha = pulseAlpha)
            } else {
                KdfAiNeonCyan.copy(alpha = pulseAlpha)
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * focusTarget.xRatio
                val cy = size.height * focusTarget.yRatio
                val rw = size.width * (focusTarget.widthRatio * 0.5f)
                val rh = size.height * (focusTarget.heightRatio * 0.5f)

                for (angle in 0..360 step 30) {
                    val rad = Math.toRadians(angle.toDouble())
                    val px = (cx + Math.cos(rad) * rw).toFloat()
                    val py = (cy + Math.sin(rad) * rh).toFloat()
                    drawCircle(peakingColor, radius = 2.dp.toPx(), center = Offset(px, py))
                }
            }
        }

        // 4. Detección Semántica / Enfoque LIMPIO SIN CUADROS (Etiquetas Flotantes Minimalistas)
        if (semanticAnalysis != null && semanticAnalysis.detectedObjects.isNotEmpty()) {
            semanticAnalysis.detectedObjects.filter { obj ->
                val isFondo = obj.label.contains("Fondo", true)
                (isFondo && showFondoProfundo) || (!isFondo)
            }.forEachIndexed { index, obj ->
                val objLeft = (maxWidthPx * obj.xRatio)
                val objTop = (maxHeightPx * obj.yRatio)

                // Sin cuadro ni borde rectangular: solo un micro punto de enfoque y la etiqueta limpia
                Box(
                    modifier = Modifier
                        .offset { IntOffset(objLeft.toInt().coerceAtLeast(0), objTop.toInt().coerceAtLeast(0)) }
                        .testTag("gemini_detected_object_$index")
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x990A0612), // Negro obsidiana con tinte morado
                        border = BorderStroke(0.6.dp, PurpleElectricGlow.copy(alpha = 0.6f)),
                        modifier = Modifier.offset(x = (-20).dp, y = (-10).dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(PurpleElectricGlow)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${obj.label} ${(obj.confidence * 100).toInt()}%",
                                color = TextPureWhite,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        } else {
            // Indicador de enfoque central limpio SIN CUADROS rectangulares
            val focusX = maxWidthPx * focusTarget.xRatio
            val focusY = maxHeightPx * focusTarget.yRatio

            Box(
                modifier = Modifier
                    .offset { IntOffset((focusX - 30f).toInt(), (focusY - 15f).toInt()) }
                    .testTag("semantic_focus_box"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x990A0612),
                    border = BorderStroke(0.6.dp, GoldYellowPolished.copy(alpha = pulseAlpha * 0.8f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CenterFocusStrong,
                            contentDescription = "Enfoque Semántico",
                            tint = GoldYellowPolished,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${focusTarget.label} (${(focusTarget.confidence * 100).toInt()}%)",
                            color = TextPureWhite,
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 5. Nivel de Horizonte Giroscópico Virtual (Oro con Plata y Plata con Oro)
        if (showVirtualHorizon) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.44f)
                    .height(24.dp),
                contentAlignment = Alignment.Center
            ) {
                val levelColor = if (telemetry.isLevel) GoldHighShineSpecular else ChromeLiquidSilver.copy(alpha = 0.85f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rollOffset = (telemetry.gyroRollDeg * 2.5f).coerceIn(-12f, 12f)

                    // Línea izquierda Oro con Plata
                    drawLine(
                        color = GoldYellowPolished.copy(alpha = 0.65f),
                        start = Offset(0f, cy + rollOffset),
                        end = Offset(cx - 16f, cy - rollOffset * 0.15f),
                        strokeWidth = 1.2.dp.toPx()
                    )
                    // Punto central Blanco Puro / Oro
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 3.2.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = levelColor,
                        radius = 2.0.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    // Línea derecha Plata con Oro y Morado
                    drawLine(
                        color = ChromeLiquidSilver.copy(alpha = 0.65f),
                        start = Offset(cx + 16f, cy - rollOffset * 0.15f),
                        end = Offset(size.width, cy - rollOffset),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }

                Text(
                    text = "${String.format("%.1f", telemetry.gyroRollDeg)}°",
                    color = if (telemetry.isLevel) GoldHighShineSpecular else ChromeLiquidSilver,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 12.dp)
                )
            }
        }
    }
}

