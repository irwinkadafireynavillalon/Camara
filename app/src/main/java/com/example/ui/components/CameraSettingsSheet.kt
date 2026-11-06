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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HistogramMode
import com.example.data.model.ZebraClippingMode
import com.example.data.model.FocusPeakingColor
import com.example.data.model.CaptureFormatMode
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import com.example.data.model.CameraMode
import com.example.data.model.AiIntelligenceLevel
import com.example.data.model.CameraQuality
import com.example.data.model.FpsRate
import com.example.data.model.KdfLaunchTheme
import com.example.data.model.NpuPowerMode
import com.example.data.repository.UserHabitsProfile
import com.example.ui.theme.GoldSilverText
import com.example.ui.theme.SilverGoldBorderGradient
import com.example.ui.theme.SilverGoldText
import com.example.ui.theme.PurpleRoyalMatte
import com.example.ui.theme.PurpleElectricGlow
import com.example.ui.theme.PurpleVibrantViolet
import com.example.ui.theme.BimetallicDivider
import com.example.ui.theme.BimetallicSkeuomorphicIcon
import com.example.ui.theme.CanvasPearlIvory
import com.example.ui.theme.CanvasPorcelainCream
import com.example.ui.theme.CanvasPureWhite
import com.example.ui.theme.CeramicAmbientShadow
import com.example.ui.theme.CeramicDeepContact
import com.example.ui.theme.ChromeLiquidSilver
import com.example.ui.theme.ChromeMirrorPlatinum
import com.example.ui.theme.ChromePolishedMid
import com.example.ui.theme.ChromeSpecularHighlight
import com.example.ui.theme.GoldHighShineSpecular
import com.example.ui.theme.GoldSilverBorderGradient
import com.example.ui.theme.GoldYellowPolished
import com.example.ui.theme.HorologyWatchButton
import com.example.ui.theme.TextPureWhite
import com.example.ui.theme.TextSilverGrey
import com.example.ui.theme.CanvasDarkObsidiana
import com.example.ui.theme.ObsidianGlassDeep
import com.example.ui.theme.ObsidianGlassMid
import com.example.ui.theme.ChromeShadowDeep
import com.example.ui.theme.ceramicSurface
import com.example.ui.theme.obsidianSurface

@Composable
fun CameraSettingsSheet(
    intelligenceLevel: AiIntelligenceLevel,
    powerMode: NpuPowerMode,
    isTotalPrivacy: Boolean,
    showGrid: Boolean,
    habitsProfile: UserHabitsProfile,
    cameraQuality: CameraQuality,
    fpsRate: FpsRate,
    isAutoFocusActive: Boolean,
    isStabilizationActive: Boolean,
    isMicActive: Boolean,
    isGpsLocationEnabled: Boolean = true,
    isSyncGalleryEnabled: Boolean = true,
    isNotificationsEnabled: Boolean = true,
    isQuickLaunchShortcutEnabled: Boolean = true,
    isShutterSoundEnabled: Boolean = true,
    isTouchCaptureEnabled: Boolean = false,
    captureFormat: String = "Ultra HDR Pro (10-bit)",
    isDistortionCorrectionEnabled: Boolean = true,
    isAutoMicroscopeEnabled: Boolean = true,
    showFondoProfundo: Boolean = true,
    showRostroSujeto: Boolean = true,
    isNativeOfflineEngineActive: Boolean = true,
    onIntelligenceChange: (AiIntelligenceLevel) -> Unit,
    onPowerModeChange: (NpuPowerMode) -> Unit,
    onTogglePrivacy: () -> Unit,
    onToggleNativeOfflineEngine: () -> Unit = {},
    onToggleGpsLocation: () -> Unit = {},
    onToggleSyncGallery: () -> Unit = {},
    onToggleNotifications: () -> Unit = {},
    onToggleQuickLaunchShortcut: () -> Unit = {},
    onToggleShutterSound: () -> Unit = {},
    onToggleTouchCapture: () -> Unit = {},
    onSelectCaptureFormat: (String) -> Unit = {},
    onToggleDistortionCorrection: () -> Unit = {},
    onToggleAutoMicroscope: () -> Unit = {},
    onToggleShowFondoProfundo: () -> Unit = {},
    onToggleShowRostroSujeto: () -> Unit = {},
    onToggleGrid: () -> Unit,
    onQualityChange: (CameraQuality) -> Unit,
    onFpsRateChange: (FpsRate) -> Unit,
    onToggleAutoFocus: () -> Unit,
    onToggleStabilization: () -> Unit,
    onToggleMic: () -> Unit,
    onSetFlashMode: (Int) -> Unit = {},
    onSetTimer: (Int) -> Unit = {},
    onSetAspectRatio: () -> Unit = {},
    onSetMode: (CameraMode) -> Unit = {},
    currentFlashMode: Int = 0,
    currentTimer: Int = 0,
    currentAspectRatio: String = "4:3",
    currentMode: CameraMode = CameraMode.FOTO,
    histogramMode: HistogramMode = HistogramMode.LUMA,
    zebraClipping: ZebraClippingMode = ZebraClippingMode.ZEBRA_90,
    focusPeaking: FocusPeakingColor = FocusPeakingColor.AMBER_GOLD,
    captureFormatMode: CaptureFormatMode = CaptureFormatMode.ULTRA_HDR,
    showVirtualHorizon: Boolean = true,
    whiteBalanceKelvin: Int = 5400,
    isManualFocusActive: Boolean = false,
    manualFocusDistance: Float = 0.5f,
    isPremium: Boolean = false,
    onTogglePremium: () -> Unit = {},
    activeLaunchTheme: KdfLaunchTheme = KdfLaunchTheme.LAUNCH_KDF_DUAL,
    onSelectLaunchTheme: (KdfLaunchTheme) -> Unit = {},
    onSetHistogramMode: (HistogramMode) -> Unit = {},
    onSetZebraClipping: (ZebraClippingMode) -> Unit = {},
    onSetFocusPeaking: (FocusPeakingColor) -> Unit = {},
    onSetCaptureFormatMode: (CaptureFormatMode) -> Unit = {},
    onToggleVirtualHorizon: () -> Unit = {},
    onSetWhiteBalanceKelvin: (Int) -> Unit = {},
    onSetManualFocus: (Boolean, Float) -> Unit = { _, _ -> },
    onOpenFilters: (() -> Unit)? = null,
    onOpenEnhancer: (() -> Unit)? = null,
    onOpenAiPanel: (() -> Unit)? = null,
    onOpenVault: (() -> Unit)? = null,
    onOpenBds: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.92f)
            .testTag("camera_settings_sheet"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = ObsidianGlassDeep,
        border = BorderStroke(1.5.dp, GoldSilverBorderGradient),
        shadowElevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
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
                    .background(GoldSilverBorderGradient)
            )

            // Encabezado en Obsidiana con moldura oro y cromo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicSkeuomorphicIcon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Ajustes",
                        size = 36.dp,
                        isActive = true
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CENTRO DE CONTROL 4K",
                            color = TextPureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "Tecnología Óptica & Motor Neuronal",
                            color = TextSilverGrey,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = TextPureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            BimetallicDivider()

            // Sección Premium
            CeramicSettingSection(
                title = if (isPremium) "MODO PREMIUM KDF ACTIVADO" else "DESBLOQUEAR MODO PREMIUM",
                icon = Icons.Default.AutoAwesome,
                useSilverGold = false
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPremium) Color(0x442A093D) else Color(0x330A0A0B))
                        .border(
                            BorderStroke(1.dp, if (isPremium) GoldSilverBorderGradient else SilverGoldBorderGradient),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onTogglePremium() }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldSilverText(
                            text = if (isPremium) "👑 LICENCIA IMPERIAL ACTIVA" else "DESBLOQUEAR TEMAS & FUNCIONES PRO",
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isPremium) "Todos los temas Launch KDF Oro-Plata y Perla desbloqueados" else "Toca aquí para activar Bimetálico Real Perla y Launch KDF Supremo",
                            color = TextPureWhite,
                            fontSize = 10.sp
                        )
                    }
                    Icon(
                        imageVector = if (isPremium) Icons.Default.AutoAwesome else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isPremium) GoldHighShineSpecular else ChromeSpecularHighlight
                    )
                }
            }

            // Sección de Temas Launch KDF: Oro con Plata y Plata con Oro
            CeramicSettingSection(
                title = "TEMAS LAUNCH KDF (ORO CON PLATA & PLATA CON ORO)",
                icon = Icons.Default.Palette,
                useSilverGold = true
            ) {
                Text(
                    text = "Selecciona la aleación visual de la interfaz y motor óptico:",
                    color = TextSilverGrey,
                    fontSize = 10.5.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (theme in KdfLaunchTheme.values()) {
                        val isSelected = theme == activeLaunchTheme
                        val isLocked = theme.isPremium && !isPremium
                        val cardBorder = if (theme.isSilverDominant) SilverGoldBorderGradient else GoldSilverBorderGradient

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (isSelected) {
                                            listOf(Color(0xFF1F1130), CanvasDarkObsidiana, Color(0xFF241A08))
                                        } else {
                                            listOf(CanvasDarkObsidiana, Color(0xFF120A1D))
                                        }
                                    )
                                )
                                .border(
                                    BorderStroke(if (isSelected) 1.8.dp else 0.9.dp, cardBorder),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectLaunchTheme(theme) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (theme.isSilverDominant) {
                                            SilverGoldText(text = theme.title, fontSize = 11.5.sp)
                                        } else {
                                            GoldSilverText(text = theme.title, fontSize = 11.5.sp)
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (theme.isSilverDominant) ChromeLiquidSilver.copy(alpha = 0.2f) else GoldYellowPolished.copy(alpha = 0.25f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = theme.badge,
                                                color = if (theme.isSilverDominant) ChromeSpecularHighlight else GoldHighShineSpecular,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = theme.subtitle,
                                        color = TextPureWhite.copy(alpha = 0.85f),
                                        fontSize = 9.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (isLocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = ChromeLiquidSilver,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (theme.isSilverDominant) ChromeSpecularHighlight else GoldHighShineSpecular)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Accesos directos a los Estudios y Motores desde Ajustes (para mantener el visor limpio)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenFilters != null) {
                        HorologyWatchButton(
                            text = "ESTUDIO DE TEMAS",
                            onClick = onOpenFilters,
                            icon = Icons.Default.Palette,
                            isPrimary = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (onOpenEnhancer != null) {
                        HorologyWatchButton(
                            text = "MEJORA LOCAL 4K",
                            onClick = onOpenEnhancer,
                            icon = Icons.Default.AutoFixHigh,
                            isPrimary = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (onOpenAiPanel != null || onOpenVault != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onOpenAiPanel != null) {
                            HorologyWatchButton(
                                text = "ÓPTICA & BOKEH",
                                onClick = onOpenAiPanel,
                                icon = Icons.Default.Tune,
                                isPrimary = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (onOpenVault != null) {
                            HorologyWatchButton(
                                text = "BÓVEDA SEGURA",
                                onClick = onOpenVault,
                                icon = Icons.Default.Security,
                                isPrimary = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            BimetallicDivider()

            // Tarjeta 0: Modos y Acción Rápida (Lo que estaba en las barras)
            CeramicSettingSection(
                title = "MODOS Y ACCIONES RÁPIDAS",
                icon = Icons.Default.CameraAlt
            ) {
                // Selector de Modos
                Text("Modo de Cámara:", color = TextSilverGrey, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                for (mode in CameraMode.values()) {
                    val isSelected = mode == currentMode
                    Box(
                        modifier = Modifier
                            .shadow(if (isSelected) 3.dp else 1.dp, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) GoldYellowPolished else CanvasDarkObsidiana)
                            .clickable { onSetMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(mode.label, color = if (isSelected) Color.Black else TextPureWhite, fontSize = 11.sp)
                    }
                }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Fila de Flash, Timer y Ratio
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Flash
                    Box(
                        modifier = Modifier.weight(1f).obsidianSurface(shape = RoundedCornerShape(10.dp), elevation = 2.dp)
                            .clickable { onSetFlashMode((currentFlashMode + 1) % 3) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                when(currentFlashMode) {
                                    1 -> Icons.Default.WbSunny
                                    2 -> Icons.Default.Close
                                    else -> Icons.Default.AutoAwesome
                                },
                                null, tint = GoldYellowPolished, modifier = Modifier.size(18.dp)
                            )
                            Text("FLASH", color = TextSilverGrey, fontSize = 9.sp)
                        }
                    }
                    // Timer
                    Box(
                        modifier = Modifier.weight(1f).obsidianSurface(shape = RoundedCornerShape(10.dp), elevation = 2.dp)
                            .clickable { onSetTimer((currentTimer + 3) % 15) } // Simplificado
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Speed, null, tint = GoldYellowPolished, modifier = Modifier.size(18.dp))
                            Text("TIMER ${if(currentTimer > 0) "${currentTimer}s" else "OFF"}", color = TextSilverGrey, fontSize = 9.sp)
                        }
                    }
                    // Ratio
                    Box(
                        modifier = Modifier.weight(1f).obsidianSurface(shape = RoundedCornerShape(10.dp), elevation = 2.dp)
                            .clickable { onSetAspectRatio() }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(currentAspectRatio, color = GoldYellowPolished, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text("RATIO", color = TextSilverGrey, fontSize = 9.sp)
                        }
                    }
                }
            }

            BimetallicDivider()

            // Tarjeta 1: Tecnologías de Captura en 4K Ultra HD y HDR
            CeramicSettingSection(
                title = "MOTOR ÓPTICO 4K ULTRA HD",
                icon = Icons.Default.HighQuality
            ) {
                // Selector de Calidad de Sensor
                Text(
                    text = "Resolución Óptica del Sensor:",
                    color = TextSilverGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                for (quality in CameraQuality.values()) {
                    val isSelected = quality == cameraQuality
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(if (isSelected) 3.dp else 1.dp, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) CanvasDarkObsidiana else Color.Black.copy(alpha = 0.3f)
                            )
                            .border(
                                BorderStroke(
                                    if (isSelected) 1.5.dp else 0.8.dp,
                                    if (isSelected) GoldSilverBorderGradient else BorderStroke(1.dp, ChromeShadowDeep.copy(alpha = 0.5f)).brush
                                ),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onQualityChange(quality) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (quality == CameraQuality.UHD_4K) "4K UHD" else quality.label.take(8),
                                color = if (isSelected) GoldYellowPolished else TextPureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = quality.resolution.split("x").firstOrNull() ?: "",
                                color = TextSilverGrey,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Selector de Frecuencia FPS
                Text(
                    text = "Tasa de Cuadros por Segundo (FPS):",
                    color = TextSilverGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                for (rate in FpsRate.values()) {
                    val isSelected = rate == fpsRate
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(if (isSelected) 3.dp else 1.dp, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) CanvasDarkObsidiana else Color.Black.copy(alpha = 0.2f)
                            )
                            .border(
                                BorderStroke(
                                    if (isSelected) 1.5.dp else 0.8.dp,
                                    if (isSelected) GoldSilverBorderGradient else BorderStroke(1.dp, ChromeShadowDeep.copy(alpha = 0.4f)).brush
                                ),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onFpsRateChange(rate) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rate.label,
                            color = if (isSelected) GoldYellowPolished else TextPureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                }
            }

            // Tarjeta PRO: Herramientas Pro & Analítica de Visor
            CeramicSettingSection(
                title = "HERRAMIENTAS PRO & ANALÍTICA DE VISOR",
                icon = Icons.Default.BarChart
            ) {
                // Formato de captura RAW / HDR
                Text(
                    text = "Formato de Captura de Imagen:",
                    color = TextSilverGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (fmt in CaptureFormatMode.values()) {
                        val isSelected = fmt == captureFormatMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(if (isSelected) 3.dp else 1.dp, RoundedCornerShape(10.dp))
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CanvasDarkObsidiana else Color.Black.copy(alpha = 0.25f))
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.5.dp else 0.8.dp,
                                        if (isSelected) GoldSilverBorderGradient else BorderStroke(1.dp, ChromeShadowDeep.copy(alpha = 0.4f)).brush
                                    ),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSetCaptureFormatMode(fmt) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = fmt.badge,
                                    color = if (isSelected) GoldYellowPolished else TextPureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = fmt.label.take(10),
                                    color = TextSilverGrey,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Advertencia Zebra
                Text(
                    text = "Advertencia Zebra de Sobreexposición:",
                    color = TextSilverGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (zm in ZebraClippingMode.values()) {
                        val isSelected = zm == zebraClipping
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CanvasDarkObsidiana else Color.Black.copy(alpha = 0.2f))
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.2.dp else 0.6.dp,
                                        if (isSelected) GoldSilverBorderGradient else BorderStroke(1.dp, Color(0x33FFFFFF)).brush
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSetZebraClipping(zm) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (zm == ZebraClippingMode.OFF) "Off" else zm.label.take(8),
                                color = if (isSelected) GoldYellowPolished else TextPureWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Focus Peaking
                Text(
                    text = "Resaltado de Enfoque (Focus Peaking):",
                    color = TextSilverGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (fp in FocusPeakingColor.values()) {
                        val isSelected = fp == focusPeaking
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CanvasDarkObsidiana else Color.Black.copy(alpha = 0.2f))
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.2.dp else 0.6.dp,
                                        if (isSelected) GoldSilverBorderGradient else BorderStroke(1.dp, Color(0x33FFFFFF)).brush
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSetFocusPeaking(fp) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (fp == FocusPeakingColor.OFF) "Off" else fp.label,
                                color = if (isSelected) GoldYellowPolished else TextPureWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Balance de Blancos Kelvin
                Text(
                    text = "Temperatura Kelvin de Color (WB): $whiteBalanceKelvin K",
                    color = TextSilverGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val kelvinPresets = listOf(3200 to "3200K Tungst.", 5400 to "5400K Sol", 6500 to "6500K Nublado", 7500 to "7500K Sombra")
                    for (preset in kelvinPresets) {
                        val isSelected = Math.abs(preset.first - whiteBalanceKelvin) < 300
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) CanvasDarkObsidiana else Color.Black.copy(alpha = 0.2f))
                                .border(
                                    BorderStroke(if (isSelected) 1.dp else 0.5.dp, if (isSelected) GoldSilverBorderGradient else BorderStroke(0.5.dp, Color(0x22FFFFFF)).brush),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { onSetWhiteBalanceKelvin(preset.first) }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.second,
                                color = if (isSelected) GoldYellowPolished else TextSilverGrey,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Horizonte Virtual Switch
                CeramicSwitchRow(
                    title = "Nivel de Horizonte Artificial Giroscópico",
                    subtitle = "Muestra eje pitch/roll en tiempo real sobre el visor",
                    checked = showVirtualHorizon,
                    onCheckedChange = { onToggleVirtualHorizon() },
                    icon = Icons.Default.Visibility
                )

                // Enfoque Manual
                CeramicSwitchRow(
                    title = "Control Manual de Enfoque (MF)",
                    subtitle = "Ajuste milimétrico de la lente de Macro a Infinito",
                    checked = isManualFocusActive,
                    onCheckedChange = { onSetManualFocus(!isManualFocusActive, manualFocusDistance) },
                    icon = Icons.Default.CenterFocusStrong
                )

                if (isManualFocusActive) {
                    Column(modifier = Modifier.padding(horizontal = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Macro 0.0", color = TextSilverGrey, fontSize = 9.sp)
                            Text("Distancia: ${(manualFocusDistance * 100).toInt()}%", color = GoldYellowPolished, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("Infinito ∞", color = TextSilverGrey, fontSize = 9.sp)
                        }
                        Slider(
                            value = manualFocusDistance,
                            onValueChange = { onSetManualFocus(true, it) },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldYellowPolished,
                                activeTrackColor = GoldYellowPolished,
                                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }

            // Tarjeta 2: Funciones Inteligentes y Asistente Fotográfico
            CeramicSettingSection(
                title = "ASISTENTE FOTOGRÁFICO & ÓPTICA",
                icon = Icons.Default.AutoAwesome
            ) {
                CeramicSwitchRow(
                    title = "Enfoque Automático Continuo HD",
                    subtitle = "Mantiene al sujeto nítido automáticamente",
                    checked = isAutoFocusActive,
                    onCheckedChange = { onToggleAutoFocus() },
                    icon = Icons.Default.CenterFocusStrong
                )
                CeramicSwitchRow(
                    title = "Estabilización Óptica Dinámica",
                    subtitle = "Elimina vibraciones para disparos 4K estables",
                    checked = isStabilizationActive,
                    onCheckedChange = { onToggleStabilization() },
                    icon = Icons.Default.Speed
                )
                CeramicSwitchRow(
                    title = "Cuadrícula y Proporción Áurea",
                    subtitle = "Guías de tercios y espiral de composición",
                    checked = showGrid,
                    onCheckedChange = { onToggleGrid() },
                    icon = Icons.Default.GridOn
                )
                CeramicSwitchRow(
                    title = "Auto-Microscopio Macro IA",
                    subtitle = "Detección automática de texturas y detalle macro",
                    checked = isAutoMicroscopeEnabled,
                    onCheckedChange = { onToggleAutoMicroscope() },
                    icon = Icons.Default.Grain
                )
                CeramicSwitchRow(
                    title = "Motor Local Nativo Offline (HDR + Denoise)",
                    subtitle = "Procesamiento 100% en memoria (AIDE/Termux Engine)",
                    checked = isNativeOfflineEngineActive,
                    onCheckedChange = { onToggleNativeOfflineEngine() },
                    icon = Icons.Default.Memory
                )
                CeramicSwitchRow(
                    title = "Corrección de Distorsión Óptica",
                    subtitle = "Elimina aberración esférica en bordes 4K",
                    checked = isDistortionCorrectionEnabled,
                    onCheckedChange = { onToggleDistortionCorrection() },
                    icon = Icons.Default.WbSunny
                )
            }

            // Tarjeta 3: Captura Táctil, Sonido y Sistema
            CeramicSettingSection(
                title = "PREFERENCIAS DE CAPTURA",
                icon = Icons.Default.TouchApp
            ) {
                CeramicSwitchRow(
                    title = "Disparo al Tocar la Pantalla",
                    subtitle = "Captura inmediata al pulsar sobre el visor",
                    checked = isTouchCaptureEnabled,
                    onCheckedChange = { onToggleTouchCapture() },
                    icon = Icons.Default.TouchApp
                )
                CeramicSwitchRow(
                    title = "Sonido Mecánico del Obturador",
                    subtitle = "Resonancia clásica de reloj y cámara suiza",
                    checked = isShutterSoundEnabled,
                    onCheckedChange = { onToggleShutterSound() },
                    icon = Icons.AutoMirrored.Filled.VolumeUp
                )
                CeramicSwitchRow(
                    title = "Geolocalización GPS de Lugares",
                    subtitle = "Organiza las fotos por ciudad y coordenadas",
                    checked = isGpsLocationEnabled,
                    onCheckedChange = { onToggleGpsLocation() },
                    icon = Icons.Default.LocationOn
                )
                CeramicSwitchRow(
                    title = "Sincronización con Galería Android",
                    subtitle = "Guarda copia 4K en la carpeta Imágenes del teléfono",
                    checked = isSyncGalleryEnabled,
                    onCheckedChange = { onToggleSyncGallery() },
                    icon = Icons.Default.Sync
                )
                CeramicSwitchRow(
                    title = "Privacidad Total (Exif Limpio)",
                    subtitle = "Elimina metadatos de ubicación y dispositivo al guardar",
                    checked = isTotalPrivacy,
                    onCheckedChange = { onTogglePrivacy() },
                    icon = Icons.Default.Security
                )
            }

            // Botón de Diagnóstico y Autocuidado BDS
            if (onOpenBds != null) {
                HorologyWatchButton(
                    text = "ABRIR MONITOR DE AUTORREPARACIÓN BDS",
                    onClick = onOpenBds,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.RestartAlt,
                    isPrimary = false
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CeramicSettingSection(
    title: String,
    icon: ImageVector,
    useSilverGold: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .obsidianSurface(shape = RoundedCornerShape(18.dp), elevation = 4.dp, useSilverGold = useSilverGold)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (useSilverGold) ChromeSpecularHighlight else GoldYellowPolished,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                if (useSilverGold) {
                    SilverGoldText(
                        text = title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                } else {
                    GoldSilverText(
                        text = title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            BimetallicDivider(thickness = 0.8.dp)
            content()
        }
    }
}

@Composable
private fun CeramicSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: () -> Unit,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) GoldYellowPolished else TextSilverGrey,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    color = TextPureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = TextSilverGrey,
                    fontSize = 10.sp
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { onCheckedChange() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = GoldYellowPolished,
                checkedBorderColor = GoldHighShineSpecular,
                uncheckedThumbColor = ChromeShadowDeep,
                uncheckedTrackColor = Color.Black.copy(alpha = 0.5f),
                uncheckedBorderColor = ChromeShadowDeep
            )
        )
    }
}
