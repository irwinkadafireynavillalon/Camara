package com.example.ui.screens

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BurstMode
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CameraMode
import com.example.data.model.PhotoItem
import com.example.data.model.HistogramMode
import com.example.data.model.ZebraClippingMode
import com.example.data.model.FocusPeakingColor
import com.example.data.model.ProLensOption
import com.example.data.model.CaptureFormatMode
import com.example.ui.theme.TextSilverGrey
import com.example.ui.theme.PurpleVibrantViolet
import com.example.ui.theme.PurpleElectricGlow
import com.example.ui.components.AiControlPanel
import com.example.ui.components.AiEnhancementSheet
import com.example.ui.components.CameraPreviewView
import com.example.ui.components.CameraSettingsSheet
import com.example.ui.components.EncryptedVaultSheet
import com.example.ui.components.FilterSelectorSheet
import com.example.ui.components.InteliHudOverlay
import com.example.ui.components.LocalGallerySheet
import com.example.ui.components.SelfHealingMonitorDialog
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
import com.example.ui.theme.GoldShadowDeep
import com.example.ui.theme.GoldSilverBorderGradient
import com.example.ui.theme.GoldSilverSweepGradient
import com.example.ui.theme.GoldSilverText
import com.example.ui.theme.SilverGoldBorderGradient
import com.example.ui.theme.SilverGoldSweepGradient
import com.example.ui.theme.SilverGoldText
import com.example.ui.theme.GoldYellowPolished
import com.example.ui.theme.GoldYellowBrilliant
import com.example.ui.theme.HorologySwissDial
import com.example.ui.theme.KdfAiEmeraldGreen
import com.example.ui.theme.KdfAiNeonCyan
import com.example.ui.theme.KdfGoldPrimary
import com.example.ui.theme.KdfSilverPrimary
import com.example.ui.theme.KdfTransparentGlass
import com.example.ui.theme.TextPureWhite
import com.example.ui.theme.CanvasDarkObsidiana
import com.example.ui.theme.DarkGlassBackground
import com.example.ui.theme.DarkGlassBackgroundSubtle
import com.example.ui.theme.ObsidianGlassMid
import com.example.ui.theme.PurpleRoyalMatte
import com.example.ui.theme.PurpleImperialDeep
import com.example.ui.theme.ceramicSurface
import com.example.ui.viewmodel.CameraViewModel

@Composable
fun CameraMainScreen(
    viewModel: CameraViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hapticFeedback = LocalHapticFeedback.current
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val diagnosticReport by viewModel.diagnosticReport.collectAsStateWithLifecycle()
    val habitsProfile by viewModel.habitsProfile.collectAsStateWithLifecycle()
    val vaultPhotos by viewModel.vaultPhotos.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val semanticAnalysis by viewModel.semanticAnalysis.collectAsStateWithLifecycle()
    val roomPhotos by viewModel.roomPhotos.collectAsStateWithLifecycle()
    val galleryPreferences by viewModel.galleryPreferences.collectAsStateWithLifecycle()

    var showFiltersSheet by remember { mutableStateOf(false) }
    var showAiPanel by remember { mutableStateOf(false) }
    var showBdsDialog by remember { mutableStateOf(false) }
    var showVaultSheet by remember { mutableStateOf(false) }
    var showGallerySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showEnhancementSheet by remember { mutableStateOf(false) }
    var flashMode by remember { mutableIntStateOf(0) } // 0: Auto, 1: On, 2: Off
    var hasCameraPermission by remember { mutableStateOf(false) }
    var getPreviewBitmap by remember { mutableStateOf<(() -> Bitmap?)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            viewModel.refreshGpsLocation()
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    val anyOverlayOpen = showEnhancementSheet || showFiltersSheet || showAiPanel ||
        showVaultSheet || showGallerySheet || showSettingsSheet || showBdsDialog

    BackHandler(enabled = anyOverlayOpen) {
        when {
            showBdsDialog -> showBdsDialog = false
            showEnhancementSheet -> showEnhancementSheet = false
            showFiltersSheet -> showFiltersSheet = false
            showAiPanel -> showAiPanel = false
            showVaultSheet -> showVaultSheet = false
            showGallerySheet -> showGallerySheet = false
            showSettingsSheet -> showSettingsSheet = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("camera_main_screen"),
        containerColor = Color.Black
    ) { paddingValues ->
        // Contenedor principal: El visor de cámara ocupa el 100% de la pantalla edge-to-edge
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // 1. Visor de Cámara HD / 4K
            CameraPreviewView(
                isFrontCamera = uiState.isFrontCamera,
                detectedScene = uiState.detectedScene,
                zoomLevel = uiState.zoomLevel,
                hasCameraPermission = hasCameraPermission,
                isAutoFocusActive = uiState.isAutoFocusActive,
                activeStyle = uiState.activeStyle,
                styleIntensity = uiState.styleIntensity,
                onTapFocus = { _, _ ->
                    if (uiState.isTouchCaptureEnabled) {
                        viewModel.onShutterPressed(getPreviewBitmap?.invoke())
                    }
                },
                onPreviewReady = { getPreviewBitmap = it }
            )

            // 2. HUD Inteligente con Guías de Tercios Áureas, Histograma en Vivo y Rayas Zebra
            InteliHudOverlay(
                detectedScene = uiState.detectedScene,
                sceneConfidence = uiState.sceneConfidence,
                focusTarget = uiState.focusTarget,
                telemetry = telemetry,
                isSuperResActive = uiState.isSuperResolutionActive,
                isTotalPrivacy = uiState.isTotalPrivacyActive,
                showGrid = uiState.showGrid,
                showFondoProfundo = uiState.showFondoProfundo,
                activeStyleName = uiState.activeStyle.title,
                arEffectName = uiState.activeArEffect.title,
                recommendationNote = habitsProfile.currentRecommendation,
                semanticAnalysis = semanticAnalysis,
                isNativeOfflineEngineActive = uiState.isNativeOfflineEngineActive,
                histogramMode = uiState.histogramMode,
                simulatedHistogramLuma = uiState.simulatedHistogramLuma,
                simulatedHistogramR = uiState.simulatedHistogramR,
                simulatedHistogramG = uiState.simulatedHistogramG,
                simulatedHistogramB = uiState.simulatedHistogramB,
                zebraClipping = uiState.zebraClipping,
                focusPeaking = uiState.focusPeaking,
                showVirtualHorizon = uiState.showVirtualHorizon,
                captureFormatMode = uiState.captureFormatMode,
                onCycleHistogram = {
                    val next = when (uiState.histogramMode) {
                        HistogramMode.LUMA -> HistogramMode.RGB
                        HistogramMode.RGB -> HistogramMode.OFF
                        HistogramMode.OFF -> HistogramMode.LUMA
                    }
                    viewModel.setHistogramMode(next)
                },
                onScanGemini = { viewModel.scanSceneWithGemini() },
                onToggle4k = { viewModel.toggle4kUltraHd() },
                onToggleHdr = { viewModel.toggleHdrAi() },
                onToggleNativeEngine = { viewModel.toggleNativeOfflineEngine() }
            )

            // 3. Sistema de Control Minimalista "Zen" (Transparente, Obscuro y Tenue)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                val isSilverTheme = uiState.activeLaunchTheme.isSilverDominant

                // Botón Joya Izquierdo (Plata con Oro): Estudio de Temas Launch KDF
                BimetallicSkeuomorphicIcon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Temas Launch KDF",
                    size = 44.dp,
                    isActive = true,
                    invertMetals = !isSilverTheme,
                    onClick = { showFiltersSheet = true },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .testTag("floating_themes_button")
                )

                // Micro Barra Superior de Estados Pro (Oro con Plata y Plata con Oro con Negro, Morado y Blanco)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xB30B0614)) // Negro obsidiana con morado imperial
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isSilverTheme) SilverGoldBorderGradient else GoldSilverBorderGradient
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Badge Formato RAW / HDR (Oro con Plata / Plata con Oro)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (uiState.captureFormatMode == CaptureFormatMode.RAW_DNG) {
                                    GoldSilverBorderGradient
                                } else {
                                    SilverGoldBorderGradient
                                }
                            )
                            .clickable {
                                val next = if (uiState.captureFormatMode == CaptureFormatMode.RAW_DNG) {
                                    CaptureFormatMode.ULTRA_HDR
                                } else {
                                    CaptureFormatMode.RAW_DNG
                                }
                                viewModel.setCaptureFormat(next)
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = uiState.captureFormatMode.badge,
                            color = Color.Black,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // EV Bias (Blanco Puro y Plata)
                    Text(
                        text = "EV ${if (telemetry.evBias >= 0f) "+" else ""}${String.format("%.1f", telemetry.evBias)}",
                        color = ChromeSpecularHighlight,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable {
                            val nextEv = if (telemetry.evBias >= 1.0f) -1.0f else telemetry.evBias + 0.5f
                            viewModel.setEvBias(nextEv)
                        }
                    )

                    // ISO (Oro Pulido - Toca para ciclar)
                    Text(
                        text = "ISO ${telemetry.iso}",
                        color = GoldHighShineSpecular,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable {
                            val presets = listOf(100, 125, 200, 400, 800, 1600, 3200)
                            val nextIdx = (presets.indexOfFirst { it >= telemetry.iso } + 1) % presets.size
                            viewModel.setIsoManual(presets[nextIdx])
                        }
                    )

                    // Shutter Speed (Plata Líquida - Toca para ciclar)
                    Text(
                        text = telemetry.shutterSpeed,
                        color = ChromeLiquidSilver,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable {
                            val speeds = listOf("1/60s", "1/125s", "1/250s", "1/500s", "1/1000s", "1/2000s")
                            val nextIdx = (speeds.indexOf(telemetry.shutterSpeed) + 1) % speeds.size
                            viewModel.setShutterSpeedManual(speeds[nextIdx])
                        }
                    )

                    // Color Temp Kelvin (Oro Brillante - Toca para ciclar)
                    Text(
                        text = "${telemetry.colorTempK}K",
                        color = GoldYellowBrilliant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.clickable {
                            val kelvins = listOf(3200, 4500, 5400, 6500, 7500)
                            val nextIdx = (kelvins.indexOfFirst { it >= telemetry.colorTempK } + 1) % kelvins.size
                            viewModel.setWhiteBalanceKelvin(kelvins[nextIdx])
                        }
                    )
                }

                // Botón de Acceso a Ajustes (Joya Oro con Plata / Plata con Oro)
                BimetallicSkeuomorphicIcon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Ajustes",
                    size = 44.dp,
                    isActive = false,
                    invertMetals = isSilverTheme,
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("floating_settings_button")
                )

                // Área Central de Estados (Scrollable Minimal)
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.8f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Cuenta regresiva
                    if (uiState.countdownRemaining != null) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .background(DarkGlassBackground)
                                .border(BorderStroke(2.dp, GoldSilverSweepGradient), CircleShape)
                                .clickable { viewModel.cancelCountdown() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${uiState.countdownRemaining}",
                                color = GoldYellowPolished,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Fusión Multi-Frame
                    if (uiState.isMultiFrameProcessing) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0x990A0612),
                            border = BorderStroke(1.dp, GoldSilverBorderGradient)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                GoldSilverText("FUSIÓN IA 4K", fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { uiState.multiFrameProgress },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                    color = GoldYellowPolished,
                                    trackColor = Color.White.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }

                    // Indicador de Grabación de Vídeo en Vivo
                    if (uiState.isRecordingVideo) {
                        val mins = uiState.recordingTimerSeconds / 60
                        val secs = uiState.recordingTimerSeconds % 60
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xCC1A050A),
                            border = BorderStroke(1.2.dp, SilverGoldBorderGradient)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = String.format("REC %02d:%02d • 4K", mins, secs),
                                    color = TextPureWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Toast de estado minimalista
                    if (!uiState.statusMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0x990A0612),
                            border = BorderStroke(1.dp, GoldSilverBorderGradient)
                        ) {
                            Text(
                                text = uiState.statusMessage ?: "",
                                color = TextPureWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Diales de Alta Relojería Suiza en Modo PRO
                if (uiState.currentMode == CameraMode.PRO || uiState.showProDials) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 152.dp)
                    ) {
                        HorologySwissDialsBar(
                            iso = telemetry.iso,
                            evBias = telemetry.evBias,
                            shutter = telemetry.shutterSpeed,
                            wbK = telemetry.colorTempK,
                            onCycleIso = {
                                val presets = listOf(100, 160, 400, 800, 1600, 3200)
                                val nextIdx = (presets.indexOfFirst { it >= telemetry.iso } + 1) % presets.size
                                viewModel.setIsoManual(presets[nextIdx])
                            },
                            onCycleEv = {
                                val nextEv = if (telemetry.evBias >= 1.5f) -1.5f else telemetry.evBias + 0.5f
                                viewModel.setEvBias(nextEv)
                            },
                            onCycleShutter = {
                                val speeds = listOf("1/60s", "1/125s", "1/250s", "1/500s", "1/1000s")
                                val nextIdx = (speeds.indexOf(telemetry.shutterSpeed) + 1) % speeds.size
                                viewModel.setShutterSpeedManual(speeds[nextIdx])
                            },
                            onCycleWb = {
                                val kelvins = listOf(3200, 4500, 5400, 6500, 7500)
                                val nextIdx = (kelvins.indexOfFirst { it >= telemetry.colorTempK } + 1) % kelvins.size
                                viewModel.setWhiteBalanceKelvin(kelvins[nextIdx])
                            }
                        )
                    }
                }

                // Selector Discreto de Lentes Ópticos (0.5x, 1x, 2x, 5x) - Oro con Plata y Plata con Oro
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 104.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xB30B0614))
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isSilverTheme) SilverGoldBorderGradient else GoldSilverBorderGradient
                            ),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for ((idx, lens) in ProLensOption.values().withIndex()) {
                        val isSelected = lens == uiState.activeLens
                        val lensBrush = if (idx % 2 == 0) GoldSilverBorderGradient else SilverGoldBorderGradient
                        Box(
                            modifier = Modifier
                                .size(33.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) lensBrush else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .border(
                                    BorderStroke(
                                        if (isSelected) 1.dp else 0.5.dp,
                                        if (idx % 2 == 0) GoldSilverBorderGradient else SilverGoldBorderGradient
                                    ),
                                    CircleShape
                                )
                                .clickable {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.selectLens(lens)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lens.zoomLabel,
                                color = if (isSelected) Color.Black else TextPureWhite,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Fila Inferior de Controles Secundarios y Disparo (Oro con Plata & Plata con Oro)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Acceso a Galería Rápida (Izquierda del obturador - Marco Plata con Oro)
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 12.dp)
                            .size(48.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(CanvasDarkObsidiana, PurpleRoyalMatte)
                                )
                            )
                            .border(BorderStroke(1.6.dp, SilverGoldBorderGradient), CircleShape)
                            .clickable { showGallerySheet = true }
                            .testTag("gallery_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        val lastPhoto = uiState.lastCapturedPhoto
                        if (lastPhoto?.thumbnailBitmap != null) {
                            Image(
                                bitmap = lastPhoto.thumbnailBitmap.asImageBitmap(),
                                contentDescription = "Última Foto",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Galería",
                                tint = ChromeSpecularHighlight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Botón Obturador Central Flotante (Doble Corona: Oro con Plata exterior + Plata con Oro interior)
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .shadow(14.dp, CircleShape)
                            .clip(CircleShape)
                            .background(if (isSilverTheme) SilverGoldSweepGradient else GoldSilverSweepGradient)
                            .padding(2.5.dp)
                            .clip(CircleShape)
                            .background(if (isSilverTheme) GoldSilverSweepGradient else SilverGoldSweepGradient)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(PurpleImperialDeep, CanvasDarkObsidiana)
                                )
                            )
                            .clickable(enabled = !uiState.isCapturing) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.onShutterPressed(getPreviewBitmap?.invoke())
                                if (uiState.currentMode == CameraMode.MEJORAR_IA) {
                                    showEnhancementSheet = true
                                }
                            }
                            .testTag("shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.isCapturing) {
                            CircularProgressIndicator(color = GoldHighShineSpecular, modifier = Modifier.size(28.dp))
                        } else {
                            val isVideo = uiState.currentMode == CameraMode.VIDEO || uiState.isRecordingVideo
                            Box(
                                modifier = Modifier
                                    .size(if (uiState.isRecordingVideo) 26.dp else 48.dp)
                                    .clip(if (uiState.isRecordingVideo) RoundedCornerShape(6.dp) else CircleShape)
                                    .background(
                                        if (isVideo) {
                                            Brush.radialGradient(listOf(Color.Red, Color(0xFF880000)))
                                        } else if (isSilverTheme) {
                                            SilverGoldSweepGradient
                                        } else {
                                            GoldSilverSweepGradient
                                        }
                                    )
                                    .border(
                                        BorderStroke(1.dp, ChromeSpecularHighlight.copy(alpha = 0.85f)),
                                        if (uiState.isRecordingVideo) RoundedCornerShape(6.dp) else CircleShape
                                    )
                            )
                        }
                    }

                    // Cambio de Cámara Frontal/Trasera (Derecha del obturador - Marco Oro con Plata)
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .size(48.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(CanvasDarkObsidiana, PurpleRoyalMatte)
                                )
                            )
                            .border(BorderStroke(1.6.dp, GoldSilverBorderGradient), CircleShape)
                            .clickable { viewModel.toggleCameraFacing() }
                            .testTag("switch_camera_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cameraswitch,
                            contentDescription = "Cambiar Cámara",
                            tint = GoldHighShineSpecular,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

        }
    }

    // Modal Sheets y Diálogos alineados en la parte inferior con scrim obsidiana
    val isBottomSheetVisible = showEnhancementSheet || showFiltersSheet || showAiPanel ||
        showVaultSheet || showGallerySheet || showSettingsSheet

    if (isBottomSheetVisible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xA6040208))
                .clickable {
                    showEnhancementSheet = false
                    showFiltersSheet = false
                    showAiPanel = false
                    showVaultSheet = false
                    showGallerySheet = false
                    showSettingsSheet = false
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .clickable(enabled = false) {}
            ) {
                if (showEnhancementSheet) {
                    AiEnhancementSheet(
                        originalBitmap = uiState.photoToEnhance
                            ?: uiState.lastCapturedPhoto?.thumbnailBitmap
                            ?: getPreviewBitmap?.invoke()
                            ?: remember { viewModel.getOrCreateEnhanceableBitmap() },
                        activeStyle = uiState.activeStyle,
                        styleIntensity = uiState.styleIntensity,
                        onOpenFilterSelector = {
                            showEnhancementSheet = false
                            showFiltersSheet = true
                        },
                        onSaveEnhanced = { bmp, label ->
                            viewModel.saveEnhancedPhoto(bmp, label)
                        },
                        onDismiss = { showEnhancementSheet = false }
                    )
                }

                if (showFiltersSheet) {
                    FilterSelectorSheet(
                        activeStyle = uiState.activeStyle,
                        styleIntensity = uiState.styleIntensity,
                        activeArEffect = uiState.activeArEffect,
                        isPremium = uiState.isPremium,
                        onSelectStyle = { viewModel.setStyle(it) },
                        onIntensityChange = { viewModel.setStyleIntensity(it) },
                        onSelectArEffect = { viewModel.setArEffect(it) },
                        onOpenEnhancer = {
                            showFiltersSheet = false
                            showEnhancementSheet = true
                        },
                        onDismiss = { showFiltersSheet = false }
                    )
                }

                if (showAiPanel) {
                    AiControlPanel(
                        zoomLevel = uiState.zoomLevel,
                        bokehLevel = uiState.bokehLevel,
                        skinEngineLevel = uiState.skinEngineLevel,
                        isSuperResActive = uiState.isSuperResolutionActive,
                        onZoomChange = { viewModel.setZoom(it) },
                        onBokehChange = { viewModel.setBokehLevel(it) },
                        onSkinEngineChange = { viewModel.setSkinEngineLevel(it) },
                        onDismiss = { showAiPanel = false }
                    )
                }

                if (showVaultSheet) {
                    EncryptedVaultSheet(
                        photos = vaultPhotos,
                        isUnlocked = isVaultUnlocked,
                        onUnlock = { viewModel.unlockVault(it) },
                        onLock = { viewModel.lockVault() },
                        onLoadDecrypted = { viewModel.getDecryptedPhoto(it) },
                        onDeletePhoto = { viewModel.deletePhoto(it) },
                        onAnalyzeWithGemini = { viewModel.analyzePhotoWithGemini(it) },
                        isAnalyzing = uiState.isAnalyzingPhoto,
                        analysisResult = uiState.analysisResult,
                        onOpenGallery = {
                            showVaultSheet = false
                            showGallerySheet = true
                        },
                        onDismiss = { showVaultSheet = false }
                    )
                }

                if (showGallerySheet) {
                    LocalGallerySheet(
                        photos = roomPhotos,
                        galleryPreferences = galleryPreferences,
                        onLoadBitmap = { viewModel.loadRoomBitmap(it) },
                        onDeletePhoto = { viewModel.deleteRoomPhoto(it) },
                        onEnhancePhoto = { bitmap ->
                            viewModel.setPhotoToEnhance(bitmap)
                            showGallerySheet = false
                            showEnhancementSheet = true
                        },
                        onAnalyzeWithGemini = { viewModel.analyzeRoomPhotoWithGemini(it) },
                        onSetSortOrder = { viewModel.setGallerySortOrder(it) },
                        onSetFilterCategory = { viewModel.setGalleryFilterCategory(it) },
                        onSetGridColumns = { viewModel.setGalleryGridColumns(it) },
                        onToggleMetadataBadges = { viewModel.toggleGalleryMetadataBadges() },
                        onSetLastViewedPhotoId = { viewModel.setLastViewedPhotoId(it) },
                        isAnalyzing = uiState.isAnalyzingPhoto,
                        analysisResult = uiState.analysisResult,
                        onOpenVault = {
                            showGallerySheet = false
                            showVaultSheet = true
                        },
                        onDismiss = { showGallerySheet = false }
                    )
                }

                if (showSettingsSheet) {
                    CameraSettingsSheet(
                        intelligenceLevel = uiState.intelligenceLevel,
                        powerMode = uiState.powerMode,
                        isTotalPrivacy = uiState.isTotalPrivacyActive,
                        showGrid = uiState.showGrid,
                        habitsProfile = habitsProfile,
                        cameraQuality = uiState.cameraQuality,
                        fpsRate = uiState.fpsRate,
                        isAutoFocusActive = uiState.isAutoFocusActive,
                        isStabilizationActive = uiState.isStabilizationActive,
                        isMicActive = uiState.isMicActive,
                        isGpsLocationEnabled = uiState.isGpsLocationEnabled,
                        isSyncGalleryEnabled = uiState.isSyncGalleryEnabled,
                        isNotificationsEnabled = uiState.isNotificationsEnabled,
                        isQuickLaunchShortcutEnabled = uiState.isQuickLaunchShortcutEnabled,
                        isShutterSoundEnabled = uiState.isShutterSoundEnabled,
                        isTouchCaptureEnabled = uiState.isTouchCaptureEnabled,
                        captureFormat = uiState.captureFormat,
                        isDistortionCorrectionEnabled = uiState.isDistortionCorrectionEnabled,
                        isAutoMicroscopeEnabled = uiState.isAutoMicroscopeEnabled,
                        showFondoProfundo = uiState.showFondoProfundo,
                        isNativeOfflineEngineActive = uiState.isNativeOfflineEngineActive,
                        onIntelligenceChange = { viewModel.setIntelligenceLevel(it) },
                        onPowerModeChange = { viewModel.setPowerMode(it) },
                        onTogglePrivacy = { viewModel.toggleTotalPrivacy() },
                        onToggleNativeOfflineEngine = { viewModel.toggleNativeOfflineEngine() },
                        onToggleGpsLocation = { viewModel.toggleGpsLocation() },
                        onToggleSyncGallery = { viewModel.toggleSyncGallery() },
                        onToggleNotifications = { viewModel.toggleNotifications() },
                        onToggleQuickLaunchShortcut = { viewModel.toggleQuickLaunchShortcut() },
                        onToggleShutterSound = { viewModel.toggleShutterSound() },
                        onToggleTouchCapture = { viewModel.toggleTouchCapture() },
                        onSelectCaptureFormat = { viewModel.setCaptureFormat(it) },
                        onToggleDistortionCorrection = { viewModel.toggleDistortionCorrection() },
                        onToggleAutoMicroscope = { viewModel.toggleAutoMicroscope() },
                        onToggleShowFondoProfundo = { viewModel.toggleShowFondoProfundo() },
                        onToggleGrid = { viewModel.toggleGrid() },
                        onQualityChange = { viewModel.setCameraQuality(it) },
                        onFpsRateChange = { viewModel.setFpsRate(it) },
                        onToggleAutoFocus = { viewModel.toggleAutoFocus() },
                        onToggleStabilization = { viewModel.toggleStabilization() },
                        onToggleMic = { viewModel.toggleMic() },
                        onSetFlashMode = { flashMode = it },
                        onSetTimer = { viewModel.toggleCaptureTimer() },
                        onSetAspectRatio = { viewModel.toggleAspectRatio() },
                        onSetMode = { viewModel.setMode(it) },
                        currentFlashMode = flashMode,
                        currentTimer = uiState.captureTimerSeconds,
                        currentAspectRatio = uiState.aspectRatio.label,
                        currentMode = uiState.currentMode,
                        histogramMode = uiState.histogramMode,
                        zebraClipping = uiState.zebraClipping,
                        focusPeaking = uiState.focusPeaking,
                        captureFormatMode = uiState.captureFormatMode,
                        showVirtualHorizon = uiState.showVirtualHorizon,
                        whiteBalanceKelvin = uiState.whiteBalanceKelvin,
                        isManualFocusActive = uiState.isManualFocusActive,
                        manualFocusDistance = uiState.manualFocusDistance,
                        onSetHistogramMode = { viewModel.setHistogramMode(it) },
                        onSetZebraClipping = { viewModel.setZebraClipping(it) },
                        onSetFocusPeaking = { viewModel.setFocusPeaking(it) },
                        onSetCaptureFormatMode = { viewModel.setCaptureFormat(it) },
                        onToggleVirtualHorizon = { viewModel.toggleVirtualHorizon() },
                        onSetWhiteBalanceKelvin = { viewModel.setWhiteBalanceKelvin(it) },
                        onSetManualFocus = { active, dist -> viewModel.setManualFocus(active, dist) },
                        activeLaunchTheme = uiState.activeLaunchTheme,
                        onSelectLaunchTheme = { viewModel.setLaunchTheme(it) },
                        onOpenFilters = {
                            showSettingsSheet = false
                            showFiltersSheet = true
                        },
                        onOpenEnhancer = {
                            showSettingsSheet = false
                            showEnhancementSheet = true
                        },
                        onOpenAiPanel = {
                            showSettingsSheet = false
                            showAiPanel = true
                        },
                        onOpenVault = {
                            showSettingsSheet = false
                            showVaultSheet = true
                        },
                        onOpenBds = {
                            showSettingsSheet = false
                            showBdsDialog = true
                        },
                        isPremium = uiState.isPremium,
                        onTogglePremium = { viewModel.togglePremium() },
                        onDismiss = { showSettingsSheet = false }
                    )
                }
            }
        }
    }

    if (showBdsDialog) {
        SelfHealingMonitorDialog(
            report = diagnosticReport,
            onRestartDriver = { viewModel.restartOpticalDriver() },
            onCleanCache = { viewModel.cleanCache() },
            onScrubLogs = { viewModel.scrubLogs() },
            onDismiss = { showBdsDialog = false }
        )
    }
    }
}

/**
 * Barra de Diales de Alta Relojería Suiza (Horology Swiss Dials Bar)
 * Diales circulares estriados en metales bimetálicos oro y plata para ajuste micrométrico.
 */
@Composable
private fun HorologySwissDialsBar(
    iso: Int,
    evBias: Float,
    shutter: String,
    wbK: Int,
    onCycleIso: () -> Unit,
    onCycleEv: () -> Unit,
    onCycleShutter: () -> Unit,
    onCycleWb: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(22.dp),
        color = ObsidianGlassMid,
        border = BorderStroke(1.2.dp, GoldSilverBorderGradient),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dial 1: ISO
            val isoProgress = ((iso - 50) / 6350f).coerceIn(0.1f, 1.0f)
            HorologySwissDial(
                label = "SENSIBILIDAD",
                value = "$iso",
                unit = "ISO",
                progress = isoProgress,
                onClick = onCycleIso
            )

            // Dial 2: EV Bias
            val evProgress = ((evBias + 3f) / 6f).coerceIn(0.0f, 1.0f)
            val evDisplay = if (evBias > 0) "+$evBias" else "$evBias"
            HorologySwissDial(
                label = "EXPOSICIÓN",
                value = evDisplay,
                unit = "EV",
                progress = evProgress,
                onClick = onCycleEv
            )

            // Dial 3: Shutter Speed
            HorologySwissDial(
                label = "OBTURACIÓN",
                value = shutter,
                unit = "VEL",
                progress = 0.65f,
                onClick = onCycleShutter
            )

            // Dial 4: White Balance
            val wbProgress = ((wbK - 2800) / 5000f).coerceIn(0.1f, 1.0f)
            HorologySwissDial(
                label = "BALANCE",
                value = "${wbK}K",
                unit = "TEMP",
                progress = wbProgress,
                onClick = onCycleWb
            )
        }
    }
}

