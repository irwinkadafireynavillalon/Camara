package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lens
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BimetallicDivider
import com.example.ui.theme.BimetallicSkeuomorphicIcon
import com.example.ui.theme.CanvasDarkObsidiana
import com.example.ui.theme.ChromeLiquidSilver
import com.example.ui.theme.ChromeSpecularHighlight
import com.example.ui.theme.GoldHighShineSpecular
import com.example.ui.theme.GoldSilverBorderGradient
import com.example.ui.theme.GoldSilverText
import com.example.ui.theme.GoldYellowPolished
import com.example.ui.theme.ObsidianGlassDeep
import com.example.ui.theme.PurpleImperialDeep
import com.example.ui.theme.SilverGoldBorderGradient
import com.example.ui.theme.SilverGoldText
import com.example.ui.theme.TextPureWhite
import com.example.ui.theme.TextSilverGrey

/**
 * Panel de Control Neural IA (NPE) con Sistema de Diseño de Lujo Esqueumórfico Bimetálico.
 */
@Composable
fun AiControlPanel(
    zoomLevel: Float,
    bokehLevel: Float,
    skinEngineLevel: Float,
    isSuperResActive: Boolean,
    onZoomChange: (Float) -> Unit,
    onBokehChange: (Float) -> Unit,
    onSkinEngineChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_control_panel"),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = ObsidianGlassDeep,
        border = BorderStroke(1.5.dp, GoldSilverBorderGradient),
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Indicador de arrastre superior
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(GoldSilverBorderGradient)
            )

            // Encabezado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicSkeuomorphicIcon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        size = 36.dp,
                        isActive = true
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        GoldSilverText(
                            text = "NÚCLEO NEURAL KDF 4K (NPE)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        SilverGoldText(
                            text = "Procesamiento Óptico & Superresolución Local",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_ai_panel_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = TextPureWhite
                    )
                }
            }

            BimetallicDivider()

            // 1. Selector de Zoom y Superresolución IA
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = null,
                            tint = GoldYellowPolished,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Superresolución & Zoom Óptico/IA",
                            color = TextPureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${String.format("%.1f", zoomLevel)}x ${if (isSuperResActive) "(4K UHD IA)" else "(Óptico)"}",
                        color = GoldHighShineSpecular,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1.0f, 2.0f, 5.0f, 10.0f).forEachIndexed { idx, presetZoom ->
                        val isSelected = Math.abs(zoomLevel - presetZoom) < 0.1f
                        val useSilverGold = idx % 2 == 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) PurpleImperialDeep else CanvasDarkObsidiana
                                )
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.8.dp else 1.dp,
                                        if (useSilverGold) SilverGoldBorderGradient else GoldSilverBorderGradient
                                    ),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onZoomChange(presetZoom) }
                                .padding(vertical = 8.dp)
                                .testTag("zoom_preset_${presetZoom.toInt()}x"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${presetZoom.toInt()}x",
                                color = if (isSelected) GoldHighShineSpecular else TextPureWhite,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // 2. Segmentación Semántica y Bokeh (Apertura)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lens,
                            contentDescription = null,
                            tint = ChromeSpecularHighlight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Profundidad Semántica & Bokeh Suizo",
                            color = TextPureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    val apertureEquiv = "f/" + String.format("%.1f", 1.4 + (1.0 - bokehLevel) * 14.6)
                    Text(
                        text = "$apertureEquiv • ${(bokehLevel * 100).toInt()}%",
                        color = ChromeSpecularHighlight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Slider(
                    value = bokehLevel,
                    onValueChange = onBokehChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldHighShineSpecular,
                        activeTrackColor = GoldYellowPolished,
                        inactiveTrackColor = ChromeLiquidSilver.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bokeh_slider")
                )
            }

            // 3. AI Skin Engine & Textura
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = null,
                            tint = GoldYellowPolished,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Micro-Textura & Tono de Piel HD",
                            color = TextPureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${(skinEngineLevel * 100).toInt()}% Pureza",
                        color = GoldHighShineSpecular,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Slider(
                    value = skinEngineLevel,
                    onValueChange = onSkinEngineChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldHighShineSpecular,
                        activeTrackColor = GoldYellowPolished,
                        inactiveTrackColor = ChromeLiquidSilver.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("skin_engine_slider")
                )
            }
        }
    }
}
