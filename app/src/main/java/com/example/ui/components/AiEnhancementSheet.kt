package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiEnhancementType
import com.example.data.processing.ImageFilterEngine
import com.example.ui.theme.KdfAiEmeraldGreen
import com.example.ui.theme.KdfAiNeonCyan
import com.example.ui.theme.KdfGoldDark
import com.example.ui.theme.KdfGoldPrimary
import com.example.ui.theme.KdfSilverBorderDark
import com.example.ui.theme.KdfSilverPrimary

@Composable
fun AiEnhancementSheet(
    originalBitmap: Bitmap?,
    activeStyle: com.example.data.model.GenerativeStyle = com.example.data.model.GenerativeStyle.KDF_ORO_PLATA,
    styleIntensity: Float = 0.85f,
    onOpenFilterSelector: (() -> Unit)? = null,
    onSaveEnhanced: (Bitmap, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedType by remember { mutableStateOf(AiEnhancementType.SUPER_RESOLUCION) }
    var intensity by remember { mutableFloatStateOf(0.85f) }
    var fuseActiveFilter by remember { mutableStateOf(true) }
    var isMasterModeActive by remember { mutableStateOf(false) }
    var enhancedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showOriginalPreview by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    val fallbackBitmap = remember(originalBitmap) {
        originalBitmap ?: Bitmap.createBitmap(480, 640, Bitmap.Config.ARGB_8888).apply {
            val canvas = android.graphics.Canvas(this)
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            paint.shader = android.graphics.LinearGradient(
                0f, 0f, 480f, 640f,
                intArrayOf(0xFF0A0614.toInt(), 0xFF23113A.toInt(), 0xFF3A2608.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, 480f, 640f, paint)
            paint.shader = null
            paint.style = android.graphics.Paint.Style.STROKE
            paint.strokeWidth = 6f
            paint.color = 0xFFFFD700.toInt()
            canvas.drawCircle(240f, 320f, 130f, paint)
            paint.strokeWidth = 3f
            paint.color = 0xFFE8EEF5.toInt()
            canvas.drawCircle(240f, 320f, 90f, paint)
        }
    }

    LaunchedEffect(fallbackBitmap, selectedType, intensity, fuseActiveFilter, activeStyle, styleIntensity, isMasterModeActive) {
        isProcessing = true
        enhancedBitmap = if (isMasterModeActive) {
            ImageFilterEngine.applyMasterEnhancement(
                source = fallbackBitmap,
                activeStyle = if (fuseActiveFilter) activeStyle else com.example.data.model.GenerativeStyle.NATURAL,
                intensity = intensity
            )
        } else {
            ImageFilterEngine.applyAiEnhancement(
                source = fallbackBitmap,
                enhancementType = selectedType,
                intensity = intensity,
                activeStyle = if (fuseActiveFilter) activeStyle else com.example.data.model.GenerativeStyle.NATURAL,
                styleIntensity = if (fuseActiveFilter) styleIntensity else 0f
            )
        }
        isProcessing = false
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.92f)
            .testTag("ai_enhancement_sheet"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = com.example.ui.theme.ObsidianGlassDeep,
        border = BorderStroke(1.5.dp, com.example.ui.theme.GoldSilverBorderGradient),
        shadowElevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Drag handle bimetálico
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(com.example.ui.theme.GoldSilverBorderGradient)
            )

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.example.ui.theme.BimetallicSkeuomorphicIcon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        size = 36.dp,
                        isActive = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        com.example.ui.theme.GoldSilverText(
                            text = "LABORATORIO DE MEJORAS ÓPTICAS 4K",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        com.example.ui.theme.SilverGoldText(
                            text = "ORO CON PLATA • PLATA CON ORO • MOTOR LOCAL",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_enhancer_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = com.example.ui.theme.TextPureWhite
                    )
                }
            }

            // Interactive Preview Canvas with Before/After Compare toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black)
                    .border(BorderStroke(1.2.dp, com.example.ui.theme.GoldSilverBorderGradient), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                val displayBitmap = if (showOriginalPreview) fallbackBitmap else (enhancedBitmap ?: fallbackBitmap)
                Image(
                    bitmap = displayBitmap.asImageBitmap(),
                    contentDescription = "Vista previa mejorada",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                // Overlay pill showing active preview mode
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xD90A0614),
                    border = BorderStroke(1.dp, if (showOriginalPreview) KdfSilverBorderDark else KdfGoldPrimary),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    val modeBadge = when {
                        showOriginalPreview -> "ORIGINAL (SIN PROCESAR)"
                        isMasterModeActive -> "SUPER-MEJORA MAESTRA 4K + ${activeStyle.title.uppercase()}"
                        fuseActiveFilter -> "${selectedType.title.uppercase()} + ${activeStyle.title.uppercase()}"
                        else -> "MEJORADA (${selectedType.title.uppercase()})"
                    }
                    Text(
                        text = modeBadge,
                        color = if (showOriginalPreview) com.example.ui.theme.ChromeLiquidSilver else com.example.ui.theme.GoldHighShineSpecular,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Hold or tap to Compare button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xE60B0714),
                    border = BorderStroke(1.dp, com.example.ui.theme.SilverGoldBorderGradient),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clickable { showOriginalPreview = !showOriginalPreview }
                        .testTag("compare_before_after_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Compare,
                            contentDescription = "Comparar",
                            tint = com.example.ui.theme.GoldHighShineSpecular,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showOriginalPreview) "Ver Mejorada" else "Comparar Original",
                            color = com.example.ui.theme.TextPureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Botón de 1 Toque: Super-Mejora Maestra 4K Todo en Uno
            com.example.ui.theme.HorologyWatchButton(
                text = if (isMasterModeActive) "✓ SUPER-MEJORA MAESTRA 4K ACTIVA" else "✨ APLICAR SUPER-MEJORA MAESTRA 4K (TODO EN UNO)",
                onClick = {
                    isMasterModeActive = true
                    fuseActiveFilter = true
                    intensity = 0.92f
                },
                icon = Icons.Default.AutoAwesome,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_master_enhancement_button"),
                isPrimary = true
            )

            // Barra de Fusión con el Catálogo de 50 Filtros
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = com.example.ui.theme.CanvasDarkObsidiana,
                border = BorderStroke(1.dp, com.example.ui.theme.SilverGoldBorderGradient)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        com.example.ui.theme.GoldSilverText(
                            text = "FILTRO ACTIVO: ${activeStyle.title.uppercase()}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (fuseActiveFilter) "Fusionado con el motor de mejora 4K" else "Filtro desactivado en esta mejora",
                            color = com.example.ui.theme.TextSilverGrey,
                            fontSize = 9.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (fuseActiveFilter) com.example.ui.theme.PurpleRoyalMatte else com.example.ui.theme.ObsidianGlassDeep
                                )
                                .border(
                                    BorderStroke(1.dp, com.example.ui.theme.GoldSilverBorderGradient),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { fuseActiveFilter = !fuseActiveFilter }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (fuseActiveFilter) "Fusión ON" else "Fusión OFF",
                                color = if (fuseActiveFilter) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextSilverGrey,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (onOpenFilterSelector != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(com.example.ui.theme.PurpleImperialDeep)
                                    .border(
                                        BorderStroke(1.dp, com.example.ui.theme.SilverGoldBorderGradient),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onOpenFilterSelector() }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "50 Filtros",
                                    color = com.example.ui.theme.ChromeSpecularHighlight,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Enhancement Modes Carousel
            com.example.ui.theme.GoldSilverText(
                text = "TÉCNICAS INDIVIDUALES DE MEJORA ÓPTICA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiEnhancementType.values().forEachIndexed { idx, type ->
                    val isSelected = !isMasterModeActive && type == selectedType
                    val isSilverFirst = idx % 2 == 1
                    val icon = when (type) {
                        AiEnhancementType.SUPER_RESOLUCION -> Icons.Default.Speed
                        AiEnhancementType.REDUCCION_RUIDO -> Icons.Default.AutoFixHigh
                        AiEnhancementType.RESTAURACION_FACIAL -> Icons.Default.Face
                        AiEnhancementType.ILUMINACION_HDR -> Icons.Default.WbSunny
                        AiEnhancementType.ANTI_BORROSO -> Icons.Default.CenterFocusStrong
                        AiEnhancementType.COLOR_VIBRANTE -> Icons.Default.Palette
                    }

                    Card(
                        modifier = Modifier
                            .width(144.dp)
                            .clickable {
                                isMasterModeActive = false
                                selectedType = type
                            }
                            .testTag("enhancement_mode_${type.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                com.example.ui.theme.PurpleImperialDeep
                            } else {
                                com.example.ui.theme.CanvasDarkObsidiana
                            }
                        ),
                        border = BorderStroke(
                            if (isSelected) 2.dp else 1.1.dp,
                            if (isSilverFirst) com.example.ui.theme.SilverGoldBorderGradient else com.example.ui.theme.GoldSilverBorderGradient
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSilverFirst) com.example.ui.theme.ChromeSpecularHighlight else com.example.ui.theme.GoldHighShineSpecular,
                                    modifier = Modifier.size(16.dp)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.GoldHighShineSpecular,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (isSilverFirst) {
                                com.example.ui.theme.SilverGoldText(
                                    text = type.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            } else {
                                com.example.ui.theme.GoldSilverText(
                                    text = type.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = type.description,
                                color = com.example.ui.theme.TextPureWhite.copy(alpha = 0.85f),
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Intensity Slider
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = com.example.ui.theme.CanvasDarkObsidiana,
                border = BorderStroke(1.dp, com.example.ui.theme.GoldSilverBorderGradient)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Intensidad de Optimización Óptica",
                            color = com.example.ui.theme.TextPureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(intensity * 100).toInt()}% POTENCIA",
                            color = com.example.ui.theme.GoldHighShineSpecular,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Slider(
                        value = intensity,
                        onValueChange = { intensity = it },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = com.example.ui.theme.GoldHighShineSpecular,
                            activeTrackColor = KdfGoldPrimary,
                            inactiveTrackColor = KdfSilverPrimary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enhancement_intensity_slider")
                    )
                }
            }

            // Tarjeta Motor 100% Local y Offline (AIDE / Termux Engine)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = com.example.ui.theme.CanvasDarkObsidiana
                ),
                border = BorderStroke(1.2.dp, com.example.ui.theme.SilverGoldBorderGradient),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            com.example.ui.theme.BimetallicSkeuomorphicIcon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                size = 28.dp,
                                isActive = true,
                                invertMetals = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                com.example.ui.theme.SilverGoldText(
                                    text = "MOTOR LOCAL OFFLINE (0ms RED)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "HDR Sigmoideo • Denoise Bilateral • Unsharp 3x3",
                                    color = com.example.ui.theme.TextSilverGrey,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    com.example.ui.theme.HorologyWatchButton(
                        text = "EJECUTAR MOTOR LOCAL EN MEMORIA",
                        onClick = {
                            isProcessing = true
                            isMasterModeActive = false
                            enhancedBitmap = ImageFilterEngine.processWithNativeLocalEngine(
                                source = fallbackBitmap,
                                enableHdr = true,
                                enableDenoise = true,
                                enableSharpen = true,
                                enableBimetallicColor = true
                            )
                            isProcessing = false
                        },
                        icon = Icons.Default.Memory,
                        modifier = Modifier.fillMaxWidth(),
                        isPrimary = false
                    )
                }
            }

            // Metric Indicators card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = com.example.ui.theme.CanvasDarkObsidiana
                ),
                border = BorderStroke(1.dp, com.example.ui.theme.GoldSilverBorderGradient)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MetricBadge(label = "NITIDEZ", value = "+${(intensity * 85).toInt()}%")
                    MetricBadge(label = "RUIDO ISO", value = "-${(intensity * 92).toInt()}%")
                    MetricBadge(label = "RANGO HDR", value = "+${(intensity * 2.4 * 10).toInt() / 10f} EV")
                    MetricBadge(label = "FILTRO", value = if (fuseActiveFilter) "ACTIVO" else "PURO")
                }
            }

            // Action Buttons (Save Enhanced photo)
            com.example.ui.theme.HorologyWatchButton(
                text = "GUARDAR FOTOGRAFÍA MEJORADA 4K",
                onClick = {
                    val label = if (isMasterModeActive) {
                        "Super-Mejora Maestra 4K (${activeStyle.title})"
                    } else if (fuseActiveFilter) {
                        "${selectedType.title} + ${activeStyle.title}"
                    } else {
                        selectedType.title
                    }
                    (enhancedBitmap ?: fallbackBitmap).let { bmp ->
                        onSaveEnhanced(bmp, label)
                    }
                    onDismiss()
                },
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_enhanced_photo_button"),
                icon = Icons.Default.Save,
                isPrimary = true
            )

        }
    }
}

@Composable
private fun MetricBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = KdfGoldDark,
            fontSize = 8.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}
