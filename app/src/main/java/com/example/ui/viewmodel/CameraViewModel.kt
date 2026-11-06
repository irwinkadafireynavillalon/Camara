package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KdfDatabase
import com.example.data.local.entity.PhotoEntity
import com.example.data.model.AiIntelligenceLevel
import com.example.data.model.ArDepthEffect
import com.example.data.model.AspectRatioMode
import com.example.data.model.CameraMode
import com.example.data.model.CameraQuality
import com.example.data.model.DiagnosticReport
import com.example.data.model.FocusTarget
import com.example.data.model.FpsRate
import com.example.data.model.GenerativeStyle
import com.example.data.model.NpuPowerMode
import com.example.data.model.PhotoItem
import com.example.data.model.SceneTag
import com.example.data.model.TelemetryState
import com.example.data.model.HistogramMode
import com.example.data.model.ZebraClippingMode
import com.example.data.model.FocusPeakingColor
import com.example.data.model.ProLensOption
import android.content.Context
import com.example.data.model.CaptureFormatMode
import com.example.data.model.KdfLaunchTheme
import com.example.data.processing.ImageFilterEngine
import com.example.data.repository.AdaptiveLearningEngine
import com.example.data.repository.BackgroundDiagnosticService
import com.example.data.repository.EncryptedVaultRepository
import com.example.data.repository.GeminiVisionService
import com.example.data.location.KdfLocationManager
import com.example.data.location.LocationMetadata
import com.example.data.repository.PhotoGalleryRepository
import com.example.data.repository.SemanticSceneAnalysis
import com.example.data.repository.UserHabitsProfile
import com.example.data.local.datastore.GalleryPreferences
import com.example.data.local.datastore.GalleryPreferencesRepository
import com.example.data.local.datastore.GallerySortOrder
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CameraUiState(
    val currentMode: CameraMode = CameraMode.FOTO,
    val isPremium: Boolean = false,
    val activeLaunchTheme: KdfLaunchTheme = KdfLaunchTheme.LAUNCH_KDF_DUAL,
    val detectedScene: SceneTag = SceneTag.RETRATO,
    val sceneConfidence: Float = 0.96f,
    val focusTarget: FocusTarget = FocusTarget(),
    val activeStyle: GenerativeStyle = GenerativeStyle.KDF_ORO_PLATA,
    val styleIntensity: Float = 0.85f,
    val activeArEffect: ArDepthEffect = ArDepthEffect.NINGUNO,
    val zoomLevel: Float = 1.0f,
    val bokehLevel: Float = 0.4f,
    val skinEngineLevel: Float = 0.6f,
    val isSuperResolutionActive: Boolean = false,
    val isCapturing: Boolean = false,
    val isMultiFrameProcessing: Boolean = false,
    val multiFrameProgress: Float = 0f,
    val lastCapturedPhoto: PhotoItem? = null,
    val intelligenceLevel: AiIntelligenceLevel = AiIntelligenceLevel.TOTAL_IA,
    val powerMode: NpuPowerMode = NpuPowerMode.TURBO_ULTRA,
    val isTotalPrivacyActive: Boolean = false,
    val isGpsLocationEnabled: Boolean = true,
    val currentLocation: LocationMetadata? = null,
    val showGrid: Boolean = true,
    val isAnalyzingPhoto: Boolean = false,
    val analysisResult: String? = null,
    val statusMessage: String? = "Camara KDF lista • Motor NPE Activo",
    val isFrontCamera: Boolean = false,
    val aspectRatio: AspectRatioMode = AspectRatioMode.RATIO_9_16,
    val cameraQuality: CameraQuality = CameraQuality.FHD_1080P,
    val fpsRate: FpsRate = FpsRate.FPS_60,
    val isAutoFocusActive: Boolean = true,
    val isStabilizationActive: Boolean = true,
    val isMicActive: Boolean = true,
    val isRecordingVideo: Boolean = false,
    val recordingTimerSeconds: Int = 0,
    val captureTimerSeconds: Int = 0, // 0: Off, 3: 3s, 5: 5s, 10: 10s
    val countdownRemaining: Int? = null,
    val isBurstCapturing: Boolean = false,
    val burstCurrentIndex: Int = 0,
    val burstTotalCount: Int = 5,
    val photoToEnhance: Bitmap? = null,
    val isSyncGalleryEnabled: Boolean = true,
    val isNotificationsEnabled: Boolean = true,
    val isQuickLaunchShortcutEnabled: Boolean = true,
    val isShutterSoundEnabled: Boolean = true,
    val isTouchCaptureEnabled: Boolean = false,
    val captureFormat: String = "Ultra HDR Pro (10-bit)",
    val isDistortionCorrectionEnabled: Boolean = true,
    val isAutoMicroscopeEnabled: Boolean = true,
    val showFondoProfundo: Boolean = true,
    val is4kUltraHd: Boolean = true,
    val isHdrAiActive: Boolean = true,
    val isNativeOfflineEngineActive: Boolean = true,
    val isAiCoachActive: Boolean = true,
    val showProDials: Boolean = false,
    val aiCompositionAdvice: String = "Sujeto alineado en punto focal áureo • 99% nitidez 4K",
    val aiLightingAdvice: String = "Luz suave balanceada • Rango dinámico HDR calibrado",
    val aiSharpnessScore: Int = 98,
    val histogramMode: HistogramMode = HistogramMode.OFF,
    val zebraClipping: ZebraClippingMode = ZebraClippingMode.ZEBRA_90,
    val focusPeaking: FocusPeakingColor = FocusPeakingColor.AMBER_GOLD,
    val manualFocusDistance: Float = 0.5f,
    val isManualFocusActive: Boolean = false,
    val activeLens: ProLensOption = ProLensOption.WIDE_MAIN,
    val captureFormatMode: CaptureFormatMode = CaptureFormatMode.ULTRA_HDR,
    val showVirtualHorizon: Boolean = true,
    val whiteBalanceKelvin: Int = 5400,
    val whiteBalanceTint: Int = 0,
    val evBiasManual: Float = 0.0f,
    val shutterSpeedManual: String = "1/250s",
    val isoManual: Int = 125,
    val simulatedHistogramLuma: FloatArray = floatArrayOf(
        0.05f, 0.12f, 0.28f, 0.45f, 0.62f, 0.78f, 0.85f, 0.92f, 0.75f, 0.60f, 0.48f, 0.35f, 0.22f, 0.15f, 0.08f, 0.03f
    ),
    val simulatedHistogramR: FloatArray = floatArrayOf(
        0.08f, 0.18f, 0.35f, 0.55f, 0.72f, 0.80f, 0.75f, 0.65f, 0.50f, 0.40f, 0.30f, 0.20f, 0.12f, 0.08f, 0.04f, 0.02f
    ),
    val simulatedHistogramG: FloatArray = floatArrayOf(
        0.04f, 0.10f, 0.24f, 0.42f, 0.65f, 0.82f, 0.90f, 0.88f, 0.70f, 0.55f, 0.42f, 0.28f, 0.18f, 0.10f, 0.05f, 0.02f
    ),
    val simulatedHistogramB: FloatArray = floatArrayOf(
        0.06f, 0.14f, 0.30f, 0.48f, 0.60f, 0.72f, 0.80f, 0.78f, 0.65f, 0.50f, 0.38f, 0.26f, 0.16f, 0.09f, 0.05f, 0.02f
    )
)


class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val learningEngine = AdaptiveLearningEngine()
    private val diagnosticService = BackgroundDiagnosticService(viewModelScope)
    private val vaultRepository = EncryptedVaultRepository(application)
    private val geminiService = GeminiVisionService()

    // Room Database Repository
    private val database = KdfDatabase.getDatabase(application)
    private val galleryRepository = PhotoGalleryRepository(application, database.photoDao())

    // GPS Geolocation Provider
    private val locationManager = KdfLocationManager(application, viewModelScope)
    val availablePlaces: List<LocationMetadata> get() = locationManager.getAvailablePlaces()

    val roomPhotos: StateFlow<List<PhotoEntity>> = galleryRepository.allPhotos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // DataStore Gallery Preferences Repository
    private val galleryPreferencesRepository = GalleryPreferencesRepository(application)
    val galleryPreferences: StateFlow<GalleryPreferences> = galleryPreferencesRepository.galleryPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GalleryPreferences()
        )

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _telemetry = MutableStateFlow(TelemetryState())
    val telemetry: StateFlow<TelemetryState> = _telemetry.asStateFlow()

    // Real-time Semantic Scene Detection State (Gemini AI)
    private val _semanticAnalysis = MutableStateFlow<SemanticSceneAnalysis?>(null)
    val semanticAnalysis: StateFlow<SemanticSceneAnalysis?> = _semanticAnalysis.asStateFlow()

    val diagnosticReport: StateFlow<DiagnosticReport> = diagnosticService.report
    val habitsProfile: StateFlow<UserHabitsProfile> = learningEngine.habitsProfile
    val vaultPhotos: StateFlow<List<PhotoItem>> = vaultRepository.photos
    val isVaultUnlocked: StateFlow<Boolean> = vaultRepository.isVaultUnlocked

    private var sceneSimulationJob: Job? = null
    private var telemetryJob: Job? = null
    private var videoJob: Job? = null

    private val prefs = application.getSharedPreferences("kdf_theme_prefs", Context.MODE_PRIVATE)

    init {
        loadSavedThemeAndPremium()
        startSceneAndFocusTracking()
        startTelemetryLoop()
        applyHabitsPreload()
        observeLocationUpdates()
    }

    private fun loadSavedThemeAndPremium() {
        val savedPremium = prefs.getBoolean("is_premium", false)
        val savedThemeName = prefs.getString("active_launch_theme", KdfLaunchTheme.LAUNCH_KDF_DUAL.name)
        val theme = KdfLaunchTheme.values().firstOrNull { it.name == savedThemeName } ?: KdfLaunchTheme.LAUNCH_KDF_DUAL
        _uiState.update {
            it.copy(
                isPremium = savedPremium,
                activeLaunchTheme = theme
            )
        }
    }

    private fun observeLocationUpdates() {
        viewModelScope.launch {
            locationManager.currentLocation.collect { loc ->
                _uiState.update { it.copy(currentLocation = loc) }
            }
        }
    }

    private fun applyHabitsPreload() {
        val (suggestedMode, suggestedIso) = learningEngine.getSuggestedPresetForTime()
        _uiState.update { it.copy(currentMode = suggestedMode) }
        _telemetry.update { it.copy(iso = suggestedIso) }
    }

    private fun startSceneAndFocusTracking() {
        sceneSimulationJob?.cancel()
        sceneSimulationJob = viewModelScope.launch(Dispatchers.Default) {
            val sceneRotation = listOf(
                SceneTag.RETRATO,
                SceneTag.CIELO_AUREO,
                SceneTag.PAISAJE,
                SceneTag.ARQUITECTURA,
                SceneTag.MACRO
            )
            var index = 0
            while (isActive) {
                // Generate a current frame to analyze with Gemini in real-time
                val frame = generateSimulatedCameraFrame(_uiState.value.detectedScene, _uiState.value.zoomLevel)
                val analysis = geminiService.detectRealtimeScene(frame)
                _semanticAnalysis.value = analysis
                _uiState.update {
                    it.copy(
                        aiCompositionAdvice = analysis.compositionAdvice,
                        aiLightingAdvice = analysis.lightingAdvice,
                        aiSharpnessScore = analysis.sharpnessScore
                    )
                }
                _telemetry.update {
                    it.copy(
                        compositionTip = analysis.compositionAdvice,
                        sharpnessScore = analysis.sharpnessScore,
                        is4kActive = _uiState.value.is4kUltraHd,
                        isHdrActive = _uiState.value.isHdrAiActive
                    )
                }

                delay(5000)

                if (_uiState.value.currentMode == CameraMode.NOCHE_AI) {
                    _uiState.update {
                        it.copy(
                            detectedScene = SceneTag.NOCHE,
                            sceneConfidence = 0.98f,
                            focusTarget = FocusTarget(
                                xRatio = 0.5f,
                                yRatio = 0.5f,
                                label = "Punto Focal Nocturno",
                                confidence = 0.95f
                            )
                        )
                    }
                } else if (_uiState.value.currentMode == CameraMode.RETRATO_AI) {
                    _uiState.update {
                        it.copy(
                            detectedScene = SceneTag.RETRATO,
                            sceneConfidence = 0.99f,
                            focusTarget = FocusTarget(
                                xRatio = 0.5f,
                                yRatio = 0.42f,
                                label = "Ojos & Rasgos Faciales",
                                confidence = 0.98f
                            )
                        )
                    }
                } else {
                    index = (index + 1) % sceneRotation.size
                    val newScene = sceneRotation[index]
                    _uiState.update {
                        it.copy(
                            detectedScene = newScene,
                            sceneConfidence = 0.92f + (index * 0.015f),
                            focusTarget = when (newScene) {
                                SceneTag.RETRATO -> FocusTarget(0.5f, 0.42f, 0.28f, 0.32f, "Sujeto / Rostro", 0.97f)
                                SceneTag.MACRO -> FocusTarget(0.48f, 0.55f, 0.22f, 0.22f, "Detalle Textura", 0.94f)
                                else -> FocusTarget(0.5f, 0.48f, 0.34f, 0.30f, "Centro Semántico", 0.91f)
                            }
                        )
                    }
                }
            }
        }
    }

    private fun startTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch(Dispatchers.Default) {
            var tick = 0
            while (isActive) {
                delay(1000)
                tick++
                val angleJitter = (Math.sin(tick * 0.4) * 0.8).toFloat()
                _telemetry.update { current ->
                    current.copy(
                        gyroPitchDeg = angleJitter,
                        gyroRollDeg = (Math.cos(tick * 0.3) * 0.6).toFloat(),
                        isLevel = Math.abs(angleJitter) < 0.9f,
                        npuTempC = 36.2f + (Math.sin(tick * 0.1) * 0.6).toFloat()
                    )
                }
            }
        }
    }

    fun scanSceneWithGemini() {
        viewModelScope.launch {
            _uiState.update { it.copy(statusMessage = "Escaneando escena con Gemini AI...") }
            val frame = generateSimulatedCameraFrame(_uiState.value.detectedScene, _uiState.value.zoomLevel)
            val analysis = geminiService.detectRealtimeScene(frame)
            _semanticAnalysis.value = analysis
            _uiState.update {
                it.copy(
                    statusMessage = "Escena identificada: ${analysis.sceneType} (${(analysis.confidence * 100).toInt()}%)"
                )
            }
        }
    }

    fun setMode(mode: CameraMode) {
        _uiState.update { it.copy(currentMode = mode) }
        when (mode) {
            CameraMode.NOCHE_AI -> {
                _telemetry.update { it.copy(iso = 800, shutterSpeed = "1/15s", aperture = "f/1.4") }
                _uiState.update { it.copy(detectedScene = SceneTag.NOCHE) }
            }
            CameraMode.RETRATO_AI -> {
                _telemetry.update { it.copy(iso = 100, shutterSpeed = "1/320s", aperture = "f/1.4") }
                _uiState.update { it.copy(bokehLevel = 0.75f, detectedScene = SceneTag.RETRATO) }
            }
            CameraMode.PRO -> {
                _telemetry.update { it.copy(iso = 160, shutterSpeed = "1/500s", aperture = "f/1.8") }
            }
            else -> {
                _telemetry.update { it.copy(iso = 125, shutterSpeed = "1/250s", aperture = "f/1.8") }
            }
        }
    }

    fun setStyle(style: GenerativeStyle) {
        _uiState.update { it.copy(activeStyle = style) }
    }

    fun setStyleIntensity(intensity: Float) {
        _uiState.update { it.copy(styleIntensity = intensity.coerceIn(0f, 1f)) }
    }

    fun setArEffect(effect: ArDepthEffect) {
        _uiState.update { it.copy(activeArEffect = effect) }
    }

    fun setZoom(zoom: Float) {
        val clamped = zoom.coerceIn(0.8f, 10.0f)
        val superRes = clamped > 2.0f
        _uiState.update {
            it.copy(
                zoomLevel = clamped,
                isSuperResolutionActive = superRes
            )
        }
        _telemetry.update {
            val mm = (26 * clamped).toInt()
            it.copy(focalLength = "${mm}mm (${String.format("%.1f", clamped)}x)")
        }
    }

    fun setBokehLevel(level: Float) {
        _uiState.update { it.copy(bokehLevel = level.coerceIn(0f, 1f)) }
    }

    fun setSkinEngineLevel(level: Float) {
        _uiState.update { it.copy(skinEngineLevel = level.coerceIn(0f, 1f)) }
    }

    fun toggleCameraFacing() {
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun setIntelligenceLevel(level: AiIntelligenceLevel) {
        _uiState.update { it.copy(intelligenceLevel = level) }
    }

    fun setPowerMode(mode: NpuPowerMode) {
        _uiState.update { it.copy(powerMode = mode) }
    }

    fun toggleTotalPrivacy() {
        _uiState.update { it.copy(isTotalPrivacyActive = !it.isTotalPrivacyActive) }
    }

    fun toggleGpsLocation() {
        val next = !_uiState.value.isGpsLocationEnabled
        _uiState.update {
            it.copy(
                isGpsLocationEnabled = next,
                statusMessage = if (next) "📍 Geolocalización GPS Activada" else "📍 Geolocalización GPS Desactivada"
            )
        }
    }

    fun refreshGpsLocation() {
        locationManager.refreshLocation()
    }

    fun setPlace(place: LocationMetadata) {
        locationManager.setPlace(place)
        _uiState.update {
            it.copy(
                currentLocation = place,
                statusMessage = "📍 Ubicación fijada: ${place.locationName}"
            )
        }
    }

    fun cycleSimulatedPlace() {
        locationManager.cycleSimulatedPlace()
    }

    fun toggleGrid() {
        _uiState.update { it.copy(showGrid = !it.showGrid) }
    }

    fun adjustManualIso(delta: Int) {
        _telemetry.update {
            val newIso = (it.iso + delta).coerceIn(50, 6400)
            it.copy(iso = newIso)
        }
    }

    fun adjustManualEv(delta: Float) {
        _telemetry.update {
            val newEv = ((it.evBias + delta) * 10).toInt() / 10f
            it.copy(evBias = newEv.coerceIn(-3.0f, 3.0f))
        }
    }

    fun toggleAspectRatio() {
        val ratios = AspectRatioMode.values()
        val nextIndex = (_uiState.value.aspectRatio.ordinal + 1) % ratios.size
        _uiState.update { it.copy(aspectRatio = ratios[nextIndex]) }
    }

    fun toggleStabilization() {
        _uiState.update { it.copy(isStabilizationActive = !it.isStabilizationActive) }
    }

    fun toggleMic() {
        _uiState.update { it.copy(isMicActive = !it.isMicActive) }
    }

    fun toggleCameraQuality() {
        val qualities = CameraQuality.values()
        val nextIndex = (_uiState.value.cameraQuality.ordinal + 1) % qualities.size
        val nextQuality = qualities[nextIndex]
        _uiState.update {
            it.copy(
                cameraQuality = nextQuality,
                statusMessage = "Calidad cambiada a ${nextQuality.label} (${nextQuality.resolution})"
            )
        }
    }

    fun toggle4kUltraHd() {
        val next = !_uiState.value.is4kUltraHd
        _uiState.update {
            it.copy(
                is4kUltraHd = next,
                cameraQuality = if (next) CameraQuality.UHD_4K else CameraQuality.FHD_1080P,
                statusMessage = if (next) "✨ Modo 4K Ultra HD AI Activado (3840x2160)" else "Modo HD 1080p Activado"
            )
        }
        _telemetry.update { it.copy(is4kActive = next) }
    }

    fun toggleHdrAi() {
        val next = !_uiState.value.isHdrAiActive
        _uiState.update {
            it.copy(
                isHdrAiActive = next,
                statusMessage = if (next) "☀️ Fusión HDR Dinámica 4K Activada" else "HDR Desactivado"
            )
        }
        _telemetry.update { it.copy(isHdrActive = next) }
    }

    fun toggleNativeOfflineEngine() {
        val next = !_uiState.value.isNativeOfflineEngineActive
        _uiState.update {
            it.copy(
                isNativeOfflineEngineActive = next,
                statusMessage = if (next) "⚡ Motor Local Nativo Activado (100% Offline • HDR + Denoise + Unsharp Mask)" else "Motor Local Nativo Pausado"
            )
        }
    }

    fun applyNativeOfflineEnhanceDirectly(source: Bitmap) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingPhoto = true, statusMessage = "Procesando 100% local en memoria (0ms red)...") }
            val enhanced = withContext(Dispatchers.Default) {
                ImageFilterEngine.processWithNativeLocalEngine(
                    source = source,
                    enableHdr = true,
                    enableDenoise = true,
                    enableSharpen = true,
                    enableBimetallicColor = true
                )
            }
            _uiState.update {
                it.copy(
                    isAnalyzingPhoto = false,
                    photoToEnhance = enhanced,
                    statusMessage = "✅ Mejora local completada en memoria RAM"
                )
            }
        }
    }

    fun toggleAiCoach() {
        val next = !_uiState.value.isAiCoachActive
        _uiState.update {
            it.copy(
                isAiCoachActive = next,
                statusMessage = if (next) "🎯 Asistente Fotográfico & Guía Áurea Activado" else "Asistente Silenciado"
            )
        }
    }

    fun toggleProDials() {
        _uiState.update { it.copy(showProDials = !it.showProDials) }
    }

    fun setManualIso(iso: Int) {
        _telemetry.update { it.copy(iso = iso) }
        _uiState.update { it.copy(statusMessage = "ISO ajustado a $iso") }
    }

    fun setManualEv(ev: Float) {
        _telemetry.update { it.copy(evBias = ev) }
        _uiState.update { it.copy(statusMessage = "Compensación EV: ${if (ev > 0) "+$ev" else "$ev"} EV") }
    }

    fun setManualShutter(shutter: String) {
        _telemetry.update { it.copy(shutterSpeed = shutter) }
        _uiState.update { it.copy(statusMessage = "Velocidad de obturación: $shutter") }
    }

    fun setManualWb(wb: Int) {
        _telemetry.update { it.copy(colorTempK = wb) }
        _uiState.update { it.copy(statusMessage = "Balance de Blancos: ${wb}K") }
    }

    fun setCameraQuality(quality: CameraQuality) {
        val is4k = quality == CameraQuality.UHD_4K || quality == CameraQuality.ULTRA_MAX_SENSOR
        _uiState.update {
            it.copy(
                cameraQuality = quality,
                is4kUltraHd = is4k,
                statusMessage = "Calidad configurada en ${quality.label}"
            )
        }
        _telemetry.update { it.copy(is4kActive = is4k) }
    }


    fun setFpsRate(rate: FpsRate) {
        _uiState.update {
            it.copy(
                fpsRate = rate,
                statusMessage = "Frecuencia de captura: ${rate.label}"
            )
        }
        _telemetry.update { it.copy(sensorFps = rate.fpsValue) }
    }

    fun toggleAutoFocus() {
        val newState = !_uiState.value.isAutoFocusActive
        _uiState.update {
            it.copy(
                isAutoFocusActive = newState,
                statusMessage = if (newState) "Enfoque Automático HD Continuo Activado" else "Enfoque Manual Activado"
            )
        }
    }

    fun zoomIn() {
        val current = _uiState.value.zoomLevel
        val next = (current + 0.5f).coerceAtMost(10.0f)
        val rounded = (next * 10).toInt() / 10f
        _uiState.update {
            it.copy(
                zoomLevel = rounded,
                isSuperResolutionActive = rounded > 2.0f,
                statusMessage = "Zoom: ${rounded}x (Botón Volumen +)"
            )
        }
    }

    fun zoomOut() {
        val current = _uiState.value.zoomLevel
        val next = (current - 0.5f).coerceAtLeast(1.0f)
        val rounded = (next * 10).toInt() / 10f
        _uiState.update {
            it.copy(
                zoomLevel = rounded,
                isSuperResolutionActive = rounded > 2.0f,
                statusMessage = "Zoom: ${rounded}x (Botón Volumen -)"
            )
        }
    }

    fun triggerAutoMicroscope(active: Boolean = true) {
        if (active) {
            _uiState.update {
                it.copy(
                    zoomLevel = 2.5f,
                    isSuperResolutionActive = true,
                    statusMessage = "🔬 Microscopio IA: Modo Macro Auto-Ajustado"
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    zoomLevel = 1.0f,
                    isSuperResolutionActive = false,
                    statusMessage = "Zoom Normal 1.0x"
                )
            }
        }
    }

    fun toggleSyncGallery() {
        val next = !_uiState.value.isSyncGalleryEnabled
        _uiState.update {
            it.copy(
                isSyncGalleryEnabled = next,
                statusMessage = if (next) "Sincronización con Galería Android Activada" else "Sincronización con Galería Desactivada"
            )
        }
    }

    fun toggleNotifications() {
        val next = !_uiState.value.isNotificationsEnabled
        _uiState.update {
            it.copy(
                isNotificationsEnabled = next,
                statusMessage = if (next) "Notificaciones de Cámara Activadas" else "Notificaciones Silenciadas"
            )
        }
    }

    fun toggleQuickLaunchShortcut() {
        val next = !_uiState.value.isQuickLaunchShortcutEnabled
        _uiState.update {
            it.copy(
                isQuickLaunchShortcutEnabled = next,
                statusMessage = if (next) "Atajo de Inicio Rápido Activado" else "Atajo de Inicio Desactivado"
            )
        }
    }

    fun toggleShutterSound() {
        val next = !_uiState.value.isShutterSoundEnabled
        _uiState.update { it.copy(isShutterSoundEnabled = next) }
    }

    fun toggleTouchCapture() {
        val next = !_uiState.value.isTouchCaptureEnabled
        _uiState.update {
            it.copy(
                isTouchCaptureEnabled = next,
                statusMessage = if (next) "Captura Táctil Activada" else "Captura Táctil Desactivada"
            )
        }
    }

    fun setCaptureFormat(format: String) {
        _uiState.update {
            it.copy(
                captureFormat = format,
                statusMessage = "Formato de captura: $format"
            )
        }
    }

    fun toggleDistortionCorrection() {
        val next = !_uiState.value.isDistortionCorrectionEnabled
        _uiState.update { it.copy(isDistortionCorrectionEnabled = next) }
    }

    fun toggleAutoMicroscope() {
        val next = !_uiState.value.isAutoMicroscopeEnabled
        _uiState.update {
            it.copy(
                isAutoMicroscopeEnabled = next,
                statusMessage = if (next) "Auto-Microscopio IA Activado" else "Auto-Microscopio Desactivado"
            )
        }
    }

    fun toggleShowFondoProfundo() {
        _uiState.update { it.copy(showFondoProfundo = !it.showFondoProfundo) }
    }

    private fun syncToSystemGallery(bitmap: Bitmap, title: String): Boolean {
        return try {
            val resolver = getApplication<Application>().contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "${title}_${System.currentTimeMillis()}.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CamaraKDF")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                }
                true
            } else false
        } catch (e: Exception) {
            Log.w("CameraViewModel", "Sync gallery failed: ${e.message}")
            false
        }
    }

    fun toggleVideoRecording() {
        if (_uiState.value.isRecordingVideo) {
            videoJob?.cancel()
            _uiState.update {
                it.copy(
                    isRecordingVideo = false,
                    recordingTimerSeconds = 0,
                    statusMessage = "Grabación de vídeo finalizada y archivada"
                )
            }
        } else {
            _uiState.update { it.copy(isRecordingVideo = true, recordingTimerSeconds = 0) }
            videoJob = viewModelScope.launch {
                while (isActive && _uiState.value.isRecordingVideo) {
                    delay(1000)
                    _uiState.update { it.copy(recordingTimerSeconds = it.recordingTimerSeconds + 1) }
                }
            }
        }
    }

    fun setPhotoToEnhance(bitmap: Bitmap?) {
        _uiState.update { it.copy(photoToEnhance = bitmap) }
    }

    fun getOrCreateEnhanceableBitmap(cameraPreviewBitmap: Bitmap? = null): Bitmap {
        val existing = _uiState.value.photoToEnhance ?: _uiState.value.lastCapturedPhoto?.thumbnailBitmap ?: cameraPreviewBitmap
        if (existing != null) return existing
        val generated = generateSimulatedCameraFrame(_uiState.value.detectedScene, _uiState.value.zoomLevel)
        _uiState.update { it.copy(photoToEnhance = generated) }
        return generated
    }

    fun saveEnhancedPhoto(bitmap: Bitmap, enhancementLabel: String) {
        viewModelScope.launch {
            // Save in Encrypted Vault
            val item = vaultRepository.savePhoto(
                bitmap = bitmap,
                style = "Mejora IA ($enhancementLabel)",
                arEffect = "Optimizado NPE",
                scene = _uiState.value.detectedScene.label,
                iso = _telemetry.value.iso,
                shutter = _telemetry.value.shutterSpeed,
                scrubMetadata = _uiState.value.isTotalPrivacyActive,
                encryptPhoto = true
            )

            // Also record in Room Database Gallery with enhancement history
            val objectsList = _semanticAnalysis.value?.detectedObjects?.map { it.label } ?: listOf("Sujeto KDF")
            galleryRepository.saveCapturedPhoto(
                bitmap = bitmap,
                sceneTag = _uiState.value.detectedScene.label,
                detectedObjects = objectsList,
                styleApplied = _uiState.value.activeStyle.title,
                arEffect = _uiState.value.activeArEffect.title,
                iso = _telemetry.value.iso,
                shutter = _telemetry.value.shutterSpeed,
                aperture = _telemetry.value.aperture,
                focalLength = _telemetry.value.focalLength,
                aspectRatio = _uiState.value.aspectRatio.label,
                isEncrypted = true,
                metadataScrubbed = _uiState.value.isTotalPrivacyActive,
                initialEnhancement = enhancementLabel
            )

            _uiState.update {
                it.copy(
                    lastCapturedPhoto = item,
                    statusMessage = "Foto mejorada guardada en Galería Local (Room)"
                )
            }
            galleryPreferencesRepository.incrementEnhancedPhotos()
        }
    }

    private var countdownJob: Job? = null

    fun toggleCaptureTimer() {
        val current = _uiState.value.captureTimerSeconds
        val next = when (current) {
            0 -> 3
            3 -> 5
            5 -> 10
            else -> 0
        }
        _uiState.update {
            it.copy(
                captureTimerSeconds = next,
                statusMessage = if (next == 0) "Temporizador Desactivado" else "Temporizador: ${next}s"
            )
        }
    }

    fun setCaptureTimer(seconds: Int) {
        _uiState.update {
            it.copy(
                captureTimerSeconds = seconds,
                statusMessage = if (seconds == 0) "Temporizador Desactivado" else "Temporizador: ${seconds}s"
            )
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _uiState.update { it.copy(countdownRemaining = null, statusMessage = "Temporizador cancelado") }
    }

    fun onShutterPressed(cameraBitmap: Bitmap? = null) {
        if (_uiState.value.countdownRemaining != null) {
            cancelCountdown()
            return
        }

        val timerSeconds = _uiState.value.captureTimerSeconds
        if (timerSeconds > 0) {
            countdownJob = viewModelScope.launch {
                for (sec in timerSeconds downTo 1) {
                    _uiState.update { it.copy(countdownRemaining = sec) }
                    delay(1000)
                }
                _uiState.update { it.copy(countdownRemaining = null) }
                performCaptureAction(cameraBitmap)
            }
        } else {
            performCaptureAction(cameraBitmap)
        }
    }

    private fun performCaptureAction(cameraBitmap: Bitmap? = null) {
        when (_uiState.value.currentMode) {
            CameraMode.RAFAGA -> captureBurst(cameraBitmap, totalShots = 5)
            CameraMode.VIDEO, CameraMode.CAMARA_LENTA -> toggleVideoRecording()
            else -> capturePhoto(cameraBitmap)
        }
    }

    fun captureBurst(cameraBitmap: Bitmap? = null, totalShots: Int = 5) {
        if (_uiState.value.isCapturing || _uiState.value.isBurstCapturing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBurstCapturing = true,
                    burstCurrentIndex = 0,
                    burstTotalCount = totalShots,
                    statusMessage = "Iniciando ráfaga de $totalShots fotos..."
                )
            }

            for (i in 1..totalShots) {
                _uiState.update {
                    it.copy(
                        burstCurrentIndex = i,
                        statusMessage = "📸 Ráfaga: foto $i de $totalShots"
                    )
                }

                val rawBitmap = cameraBitmap ?: generateSimulatedCameraFrame(
                    _uiState.value.detectedScene,
                    _uiState.value.zoomLevel
                )

                val processed = withContext(Dispatchers.Default) {
                    val localEnhanced = if (_uiState.value.isNativeOfflineEngineActive) {
                        ImageFilterEngine.processWithNativeLocalEngine(
                            source = rawBitmap,
                            enableHdr = _uiState.value.isHdrAiActive,
                            enableDenoise = true,
                            enableSharpen = true,
                            enableBimetallicColor = true
                        )
                    } else rawBitmap

                    ImageFilterEngine.process4kUltraHdCapture(
                        source = localEnhanced,
                        ratioWidth = _uiState.value.aspectRatio.ratioWidth,
                        ratioHeight = _uiState.value.aspectRatio.ratioHeight,
                        is4kActive = _uiState.value.is4kUltraHd,
                        isHdrActive = _uiState.value.isHdrAiActive,
                        style = _uiState.value.activeStyle,
                        styleIntensity = _uiState.value.styleIntensity,
                        arEffect = _uiState.value.activeArEffect,
                        bokehLevel = _uiState.value.bokehLevel,
                        skinSmoothing = _uiState.value.skinEngineLevel
                    )
                }


                val currentLoc = if (_uiState.value.isGpsLocationEnabled && !_uiState.value.isTotalPrivacyActive) {
                    _uiState.value.currentLocation
                } else null

                // Save in Vault
                val photoItem = vaultRepository.savePhoto(
                    bitmap = processed,
                    style = "${_uiState.value.activeStyle.title} (Ráfaga $i/$totalShots)",
                    arEffect = _uiState.value.activeArEffect.title,
                    scene = _uiState.value.detectedScene.label,
                    iso = _telemetry.value.iso,
                    shutter = _telemetry.value.shutterSpeed,
                    scrubMetadata = _uiState.value.isTotalPrivacyActive || !_uiState.value.isGpsLocationEnabled,
                    encryptPhoto = true,
                    latitude = currentLoc?.latitude,
                    longitude = currentLoc?.longitude,
                    locationName = currentLoc?.locationName,
                    city = currentLoc?.city
                )

                // Save in Room Gallery with GPS Geolocation Metadata
                val objectsList = _semanticAnalysis.value?.detectedObjects?.map { it.label } ?: listOf("Ráfaga de Acción")
                galleryRepository.saveCapturedPhoto(
                    bitmap = processed,
                    sceneTag = _semanticAnalysis.value?.sceneType ?: _uiState.value.detectedScene.label,
                    detectedObjects = objectsList,
                    styleApplied = "Ráfaga $i/$totalShots",
                    arEffect = _uiState.value.activeArEffect.title,
                    iso = _telemetry.value.iso,
                    shutter = _telemetry.value.shutterSpeed,
                    aperture = _telemetry.value.aperture,
                    focalLength = _telemetry.value.focalLength,
                    aspectRatio = _uiState.value.aspectRatio.label,
                    isEncrypted = true,
                    metadataScrubbed = _uiState.value.isTotalPrivacyActive || !_uiState.value.isGpsLocationEnabled,
                    latitude = currentLoc?.latitude,
                    longitude = currentLoc?.longitude,
                    locationName = currentLoc?.locationName,
                    city = currentLoc?.city
                )

                _uiState.update { it.copy(lastCapturedPhoto = photoItem, photoToEnhance = processed) }
                delay(220)
            }

            val locSummary = _uiState.value.currentLocation?.city?.let { " en $it" } ?: ""
            _uiState.update {
                it.copy(
                    isBurstCapturing = false,
                    burstCurrentIndex = 0,
                    statusMessage = "¡Ráfaga de $totalShots fotos completada$locSummary y guardada en Room!"
                )
            }
        }
    }

    fun capturePhoto(cameraBitmap: Bitmap? = null) {
        if (_uiState.value.isCapturing) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCapturing = true, statusMessage = "Capturando luz...") }

            val isNightMode = _uiState.value.currentMode == CameraMode.NOCHE_AI
            if (isNightMode) {
                _uiState.update { it.copy(isMultiFrameProcessing = true, multiFrameProgress = 0.1f) }
                for (step in 1..8) {
                    delay(120)
                    _uiState.update { it.copy(multiFrameProgress = step / 8f) }
                }
                _uiState.update { it.copy(isMultiFrameProcessing = false, statusMessage = "Fusionando fotogramas con NPE...") }
            } else {
                delay(180)
            }

            // Create or process frame
            val rawBitmap = cameraBitmap ?: generateSimulatedCameraFrame(
                _uiState.value.detectedScene,
                _uiState.value.zoomLevel
            )

            // Apply filters via ImageFilterEngine with 4K UHD Super-Resolution and AI HDR
            val processedBitmap = withContext(Dispatchers.Default) {
                val localEnhanced = if (_uiState.value.isNativeOfflineEngineActive) {
                    ImageFilterEngine.processWithNativeLocalEngine(
                        source = rawBitmap,
                        enableHdr = _uiState.value.isHdrAiActive,
                        enableDenoise = true,
                        enableSharpen = true,
                        enableBimetallicColor = true
                    )
                } else rawBitmap

                ImageFilterEngine.process4kUltraHdCapture(
                    source = localEnhanced,
                    ratioWidth = _uiState.value.aspectRatio.ratioWidth,
                    ratioHeight = _uiState.value.aspectRatio.ratioHeight,
                    is4kActive = _uiState.value.is4kUltraHd,
                    isHdrActive = _uiState.value.isHdrAiActive,
                    style = _uiState.value.activeStyle,
                    styleIntensity = _uiState.value.styleIntensity,
                    arEffect = _uiState.value.activeArEffect,
                    bokehLevel = _uiState.value.bokehLevel,
                    skinSmoothing = _uiState.value.skinEngineLevel
                )
            }


            val currentLoc = if (_uiState.value.isGpsLocationEnabled && !_uiState.value.isTotalPrivacyActive) {
                _uiState.value.currentLocation
            } else null

            // Save in Encrypted Vault
            val photoItem = vaultRepository.savePhoto(
                bitmap = processedBitmap,
                style = _uiState.value.activeStyle.title,
                arEffect = _uiState.value.activeArEffect.title,
                scene = _uiState.value.detectedScene.label,
                iso = _telemetry.value.iso,
                shutter = _telemetry.value.shutterSpeed,
                scrubMetadata = _uiState.value.isTotalPrivacyActive || !_uiState.value.isGpsLocationEnabled,
                encryptPhoto = true,
                latitude = currentLoc?.latitude,
                longitude = currentLoc?.longitude,
                locationName = currentLoc?.locationName,
                city = currentLoc?.city
            )

            // Save in Room Database Gallery with detected objects and GPS location metadata
            val objectsList = _semanticAnalysis.value?.detectedObjects?.map { it.label } ?: listOf("Sujeto Principal")
            galleryRepository.saveCapturedPhoto(
                bitmap = processedBitmap,
                sceneTag = _semanticAnalysis.value?.sceneType ?: _uiState.value.detectedScene.label,
                detectedObjects = objectsList,
                styleApplied = _uiState.value.activeStyle.title,
                arEffect = _uiState.value.activeArEffect.title,
                iso = _telemetry.value.iso,
                shutter = _telemetry.value.shutterSpeed,
                aperture = _telemetry.value.aperture,
                focalLength = _telemetry.value.focalLength,
                aspectRatio = _uiState.value.aspectRatio.label,
                isEncrypted = true,
                metadataScrubbed = _uiState.value.isTotalPrivacyActive || !_uiState.value.isGpsLocationEnabled,
                latitude = currentLoc?.latitude,
                longitude = currentLoc?.longitude,
                locationName = currentLoc?.locationName,
                city = currentLoc?.city
            )

            // Update user habits profile
            learningEngine.recordCapture(
                scene = _uiState.value.detectedScene,
                style = _uiState.value.activeStyle,
                iso = _telemetry.value.iso,
                ev = _telemetry.value.evBias,
                mode = _uiState.value.currentMode
            )

            val placeText = currentLoc?.city?.let { " en $it" } ?: ""
            if (_uiState.value.isSyncGalleryEnabled) {
                syncToSystemGallery(processedBitmap, "KDF_IMG")
            }
            _uiState.update {
                it.copy(
                    isCapturing = false,
                    lastCapturedPhoto = photoItem,
                    photoToEnhance = processedBitmap,
                    statusMessage = "Foto guardada$placeText en Galería Room, Bóveda y Dispositivo"
                )
            }
            galleryPreferencesRepository.incrementCapturedPhotos()
        }
    }

    // Room Gallery and DataStore helpers
    suspend fun loadRoomBitmap(photo: PhotoEntity): Bitmap? {
        return galleryRepository.loadBitmap(photo)
    }

    fun deleteRoomPhoto(photo: PhotoEntity) {
        viewModelScope.launch {
            galleryRepository.deletePhoto(photo)
        }
    }

    fun setGallerySortOrder(order: GallerySortOrder) {
        viewModelScope.launch {
            galleryPreferencesRepository.setSortOrder(order)
        }
    }

    fun setGalleryFilterCategory(category: String) {
        viewModelScope.launch {
            galleryPreferencesRepository.setFilterCategory(category)
        }
    }

    fun setGalleryGridColumns(columns: Int) {
        viewModelScope.launch {
            galleryPreferencesRepository.setGridColumns(columns)
        }
    }

    fun toggleGalleryMetadataBadges() {
        viewModelScope.launch {
            val current = galleryPreferences.value.showMetadataBadges
            galleryPreferencesRepository.setShowMetadataBadges(!current)
        }
    }

    fun toggleGalleryTechnicalMetadata() {
        viewModelScope.launch {
            val current = galleryPreferences.value.showTechnicalMetadata
            galleryPreferencesRepository.setShowTechnicalMetadata(!current)
        }
    }

    fun setLastViewedPhotoId(id: Long) {
        viewModelScope.launch {
            galleryPreferencesRepository.setLastViewedPhotoId(id)
        }
    }

    fun analyzeRoomPhotoWithGemini(photo: PhotoEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingPhoto = true, statusMessage = "Analizando con Gemini...") }
            val bitmap = galleryRepository.loadBitmap(photo)
            if (bitmap != null) {
                val result = geminiService.analyzeImageWithThinking(bitmap)
                galleryRepository.updateAiAnalysis(photo.id, result)
                _uiState.update {
                    it.copy(
                        isAnalyzingPhoto = false,
                        analysisResult = result,
                        statusMessage = "Análisis guardado en Room"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isAnalyzingPhoto = false,
                        analysisResult = "No se pudo cargar la imagen para análisis.",
                        statusMessage = "Error al leer imagen"
                    )
                }
            }
        }
    }

    fun analyzePhotoWithGemini(item: PhotoItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingPhoto = true, statusMessage = "Analizando con Gemini...") }
            val bitmap = vaultRepository.loadFullPhoto(item)
            if (bitmap != null) {
                val result = geminiService.analyzeImageWithThinking(bitmap)
                vaultRepository.updatePhotoAnalysis(item.id, result)
                _uiState.update {
                    it.copy(
                        isAnalyzingPhoto = false,
                        analysisResult = result,
                        statusMessage = "Análisis completado"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isAnalyzingPhoto = false,
                        analysisResult = "No se pudo cargar la imagen para análisis.",
                        statusMessage = "Error al leer imagen"
                    )
                }
            }
        }
    }

    fun restartOpticalDriver() {
        diagnosticService.restartOpticalDriver()
        _uiState.update { it.copy(statusMessage = "Reiniciando driver del sensor óptico...") }
    }

    fun cleanCache() {
        val freed = diagnosticService.autoCleanProcessedCache()
        _uiState.update { it.copy(statusMessage = "Caché liberado: ${String.format("%.1f", freed)} MB") }
    }

    fun scrubLogs() {
        diagnosticService.purgeDiagnosticLogs()
        _uiState.update { it.copy(statusMessage = "Registros de diagnóstico depurados") }
    }

    fun unlockVault(pin: String): Boolean {
        return vaultRepository.unlockVault(pin)
    }

    fun lockVault() {
        vaultRepository.lockVault()
    }

    suspend fun getDecryptedPhoto(item: PhotoItem): Bitmap? {
        return vaultRepository.loadFullPhoto(item)
    }

    fun deletePhoto(item: PhotoItem) {
        vaultRepository.deletePhoto(item.id)
    }

    fun setHistogramMode(mode: HistogramMode) {
        _uiState.update { it.copy(histogramMode = mode, statusMessage = "Histograma: ${mode.label}") }
    }

    fun setZebraClipping(mode: ZebraClippingMode) {
        _uiState.update { it.copy(zebraClipping = mode, statusMessage = "Advertencia Zebra: ${mode.label}") }
    }

    fun setFocusPeaking(color: FocusPeakingColor) {
        _uiState.update { it.copy(focusPeaking = color, statusMessage = "Focus Peaking: ${color.label}") }
    }

    fun setManualFocus(active: Boolean, distance: Float) {
        val clamped = distance.coerceIn(0f, 1f)
        _uiState.update { 
            it.copy(
                isManualFocusActive = active,
                manualFocusDistance = clamped,
                statusMessage = if (active) "Enfoque Manual: ${(clamped * 100).toInt()}%" else "Enfoque Automático AI"
            ) 
        }
    }

    fun selectLens(lens: ProLensOption) {
        _uiState.update {
            it.copy(
                activeLens = lens,
                zoomLevel = lens.zoomFactor,
                statusMessage = "Lente: ${lens.title} (${lens.zoomLabel})"
            )
        }
        _telemetry.update {
            it.copy(
                focalLength = when (lens) {
                    ProLensOption.ULTRA_WIDE -> "13mm (0.5x Ultra-Gran Angular)"
                    ProLensOption.WIDE_MAIN -> "24mm (1.0x Principal Gran Angular)"
                    ProLensOption.TELE_2X -> "48mm (2.0x Teleobjetivo)"
                    ProLensOption.PERISCOPE_5X -> "120mm (5.0x Periscopio Pro)"
                }
            )
        }
    }

    fun setCaptureFormat(format: CaptureFormatMode) {
        _uiState.update {
            it.copy(
                captureFormatMode = format,
                captureFormat = format.label,
                statusMessage = "Formato de captura: ${format.label}"
            )
        }
    }

    fun toggleVirtualHorizon() {
        _uiState.update { 
            val nextState = !it.showVirtualHorizon
            it.copy(
                showVirtualHorizon = nextState,
                statusMessage = if (nextState) "Horizonte artificial activado" else "Horizonte artificial oculto"
            ) 
        }
    }

    fun setWhiteBalanceKelvin(kelvin: Int) {
        val clamped = kelvin.coerceIn(2800, 8500)
        _uiState.update { it.copy(whiteBalanceKelvin = clamped) }
        _telemetry.update { it.copy(colorTempK = clamped) }
    }

    fun setEvBias(ev: Float) {
        val clamped = (Math.round(ev * 10f) / 10f).coerceIn(-3.0f, 3.0f)
        _uiState.update { it.copy(evBiasManual = clamped) }
        _telemetry.update { it.copy(evBias = clamped) }
    }

    fun setIsoManual(iso: Int) {
        _uiState.update { it.copy(isoManual = iso) }
        _telemetry.update { it.copy(iso = iso) }
    }

    fun setShutterSpeedManual(speed: String) {
        _uiState.update { it.copy(shutterSpeedManual = speed) }
        _telemetry.update { it.copy(shutterSpeed = speed) }
    }

    private fun generateSimulatedCameraFrame(scene: SceneTag, zoom: Float): Bitmap {
        val w = 1080
        val h = 1920
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val bgPaint = Paint()
        bgPaint.color = when (scene) {
            SceneTag.NOCHE -> Color.rgb(12, 16, 26)
            SceneTag.CIELO_AUREO -> Color.rgb(180, 130, 40)
            SceneTag.RETRATO -> Color.rgb(36, 40, 46)
            SceneTag.PAISAJE -> Color.rgb(30, 56, 40)
            SceneTag.MACRO -> Color.rgb(42, 28, 48)
            else -> Color.rgb(22, 26, 32)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Sacred geometry / optics emblem
        paint.color = Color.argb(180, 212, 175, 55)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3.5f
        val cx = w / 2f
        val cy = h / 2f
        val r = (280f * (1.0f + (zoom - 1f) * 0.15f)).coerceAtMost(w * 0.45f)
        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx, cy, r * 0.65f, paint)

        // Metatron geometry lines
        for (i in 0..5) {
            val angle = i * (Math.PI / 3)
            val px = cx + (Math.cos(angle) * r).toFloat()
            val py = cy + (Math.sin(angle) * r).toFloat()
            canvas.drawCircle(px, py, r * 0.25f, paint)
            canvas.drawLine(cx, cy, px, py, paint)
        }

        // Text label inside frame
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(240, 220, 223, 227)
        paint.textSize = 34f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("KDF OPTIX NEURAL 4K SENSOR", cx, cy + r + 60f, paint)
        canvas.drawText("${scene.label} • 4K UHD AI Active • Zoom ${String.format("%.1f", zoom)}x", cx, cy + r + 105f, paint)

        return bitmap
    }
    fun togglePremium() {
        val next = !_uiState.value.isPremium
        prefs.edit().putBoolean("is_premium", next).apply()
        _uiState.update {
            it.copy(
                isPremium = next,
                statusMessage = if (next) "👑 Modo Premium Desbloqueado: Temas Oro-Plata & Perla Activos" else "Modo Estándar Activo"
            )
        }
    }

    fun setLaunchTheme(theme: KdfLaunchTheme) {
        if (theme.isPremium && !_uiState.value.isPremium) {
            _uiState.update {
                it.copy(statusMessage = "🔒 Desbloquea el Modo Premium en Ajustes para usar ${theme.title}")
            }
            return
        }
        prefs.edit().putString("active_launch_theme", theme.name).apply()
        val matchingStyle = when (theme) {
            KdfLaunchTheme.ORO_CON_PLATA -> GenerativeStyle.KDF_ORO_PLATA
            KdfLaunchTheme.PLATA_CON_ORO -> GenerativeStyle.KDF_PLATA_ORO
            KdfLaunchTheme.BIMETALICO_REAL_PERLA -> GenerativeStyle.BIMETALICO_REAL_PERLA
            KdfLaunchTheme.LAUNCH_KDF_DUAL, KdfLaunchTheme.LAUNCH_KDF_SUPREMO -> GenerativeStyle.LAUNCH_KDF_MORADO
        }
        _uiState.update {
            it.copy(
                activeLaunchTheme = theme,
                activeStyle = matchingStyle,
                statusMessage = "✨ Tema Launch KDF activo: ${theme.title}"
            )
        }
    }
}

