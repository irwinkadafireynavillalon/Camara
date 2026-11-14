package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Log
import android.view.MotionEvent
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.SceneTag
import com.example.ui.theme.KdfGoldDark
import com.example.ui.theme.KdfGoldPrimary
import com.example.ui.theme.KdfSilverPrimary
import java.util.concurrent.TimeUnit

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput

import com.example.data.model.GenerativeStyle
import com.example.data.processing.ImageFilterEngine
import androidx.compose.ui.graphics.Brush

@SuppressLint("ClickableViewAccessibility")
@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    isFrontCamera: Boolean,
    detectedScene: SceneTag,
    zoomLevel: Float,
    hasCameraPermission: Boolean,
    isAutoFocusActive: Boolean = true,
    activeStyle: GenerativeStyle = GenerativeStyle.NATURAL,
    styleIntensity: Float = 0.85f,
    onTapFocus: ((Float, Float) -> Unit)? = null,
    onPreviewReady: (((() -> Bitmap?)) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isCameraBound by remember { mutableStateOf(false) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    val currentAutoFocus by rememberUpdatedState(isAutoFocusActive)
    val currentOnTapFocus by rememberUpdatedState(onTapFocus)

    val infiniteTransition = rememberInfiniteTransition(label = "simulated_sensor")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    // Sync camera zoom with active hardware camera
    LaunchedEffect(zoomLevel, activeCamera) {
        try {
            activeCamera?.cameraControl?.setLinearZoom(((zoomLevel - 0.5f) / 9.5f).coerceIn(0f, 1f))
        } catch (_: Exception) {}
    }

    // Rebind CameraX whenever front/back camera selection or permission changes
    LaunchedEffect(isFrontCamera, hasCameraPermission, previewViewRef) {
        val pv = previewViewRef ?: return@LaunchedEffect
        if (!hasCameraPermission) {
            isCameraBound = false
            return@LaunchedEffect
        }
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = pv.surfaceProvider
                }
                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setTargetResolution(android.util.Size(320, 240))
                    .build()

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                    // High-efficiency frame analysis on Moto G24
                    imageProxy.close()
                }

                val cameraSelector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                cameraProvider.unbindAll()
                if (cameraProvider.hasCamera(cameraSelector)) {
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture,
                        imageAnalysis
                    )
                    activeCamera = camera
                    isCameraBound = true

                    pv.post {
                        if (currentAutoFocus && pv.width > 0 && pv.height > 0) {
                            val factory = pv.meteringPointFactory
                            val centerPoint = factory.createPoint(pv.width / 2f, pv.height / 2f)
                            val action = FocusMeteringAction.Builder(centerPoint)
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            camera.cameraControl.startFocusAndMetering(action)
                        }
                    }

                    pv.setOnTouchListener { v, event ->
                        if (event.action == MotionEvent.ACTION_UP) {
                            if (currentAutoFocus) {
                                val factory = pv.meteringPointFactory
                                val point = factory.createPoint(event.x, event.y)
                                val action = FocusMeteringAction.Builder(point)
                                    .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                    .build()
                                camera.cameraControl.startFocusAndMetering(action)
                            }
                            currentOnTapFocus?.invoke(
                                event.x / v.width.coerceAtLeast(1),
                                event.y / v.height.coerceAtLeast(1)
                            )
                            v.performClick()
                        }
                        true
                    }
                } else {
                    isCameraBound = false
                }
            } catch (e: Exception) {
                Log.w("CameraPreviewView", "Camera binding fallback to simulated sensor: ${e.message}")
                isCameraBound = false
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    }
                    previewViewRef = previewView
                    onPreviewReady?.invoke { previewView.bitmap }
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Seamless fall-through / aesthetic sensor render for simulated or preview environments
        if (!isCameraBound || !hasCameraPermission) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            currentOnTapFocus?.invoke(
                                offset.x / size.width.coerceAtLeast(1),
                                offset.y / size.height.coerceAtLeast(1)
                            )
                        }
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val baseRadius = (size.width * 0.32f * (1f + (zoomLevel - 1f) * 0.1f)).coerceAtMost(size.width * 0.46f)

                // Atmospheric background hue depending on scene
                val sceneGradient = when (detectedScene) {
                    SceneTag.NOCHE -> Color(0xFF0A0F18)
                    SceneTag.CIELO_AUREO -> Color(0xFF2A1C06)
                    SceneTag.RETRATO -> Color(0xFF14171C)
                    SceneTag.PAISAJE -> Color(0xFF0D1B12)
                    SceneTag.MACRO -> Color(0xFF1A101C)
                    else -> Color(0xFF0F1115)
                }
                drawRect(color = sceneGradient)

                // Concentric Sacred Rings (KDF Metatron Lens)
                drawCircle(
                    color = KdfGoldDark.copy(alpha = 0.35f),
                    radius = baseRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = KdfSilverPrimary.copy(alpha = 0.25f),
                    radius = baseRadius * 0.72f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = KdfGoldPrimary.copy(alpha = 0.45f),
                    radius = baseRadius * 0.45f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // 6 Satellite Metatron Nodes
                for (i in 0..5) {
                    val angleRad = Math.toRadians((i * 60 + orbitAngle).toDouble())
                    val nx = cx + (Math.cos(angleRad) * baseRadius * 0.72f).toFloat()
                    val ny = cy + (Math.sin(angleRad) * baseRadius * 0.72f).toFloat()

                    drawCircle(
                        color = KdfGoldPrimary.copy(alpha = 0.6f),
                        radius = 4.dp.toPx(),
                        center = Offset(nx, ny)
                    )
                    drawLine(
                        color = KdfGoldDark.copy(alpha = 0.25f),
                        start = Offset(cx, cy),
                        end = Offset(nx, ny),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Full Frame Viewfinder Guides (showing 100% complete framing)
                val frameMargin = 16.dp.toPx()
                val cornerLen = 24.dp.toPx()
                val guideColor = KdfGoldDark.copy(alpha = 0.4f)
                val stroke = 1.5.dp.toPx()

                // Top-Left corner
                drawLine(guideColor, Offset(frameMargin, frameMargin), Offset(frameMargin + cornerLen, frameMargin), stroke)
                drawLine(guideColor, Offset(frameMargin, frameMargin), Offset(frameMargin, frameMargin + cornerLen), stroke)

                // Top-Right corner
                drawLine(guideColor, Offset(size.width - frameMargin, frameMargin), Offset(size.width - frameMargin - cornerLen, frameMargin), stroke)
                drawLine(guideColor, Offset(size.width - frameMargin, frameMargin), Offset(size.width - frameMargin, frameMargin + cornerLen), stroke)

                // Bottom-Left corner
                drawLine(guideColor, Offset(frameMargin, size.height - frameMargin), Offset(frameMargin + cornerLen, size.height - frameMargin), stroke)
                drawLine(guideColor, Offset(frameMargin, size.height - frameMargin), Offset(frameMargin, size.height - frameMargin - cornerLen), stroke)

                // Bottom-Right corner
                drawLine(guideColor, Offset(size.width - frameMargin, size.height - frameMargin), Offset(size.width - frameMargin - cornerLen, size.height - frameMargin), stroke)
                drawLine(guideColor, Offset(size.width - frameMargin, size.height - frameMargin), Offset(size.width - frameMargin, size.height - frameMargin - cornerLen), stroke)
            }
        }

        // Live optical color grading glaze for the active filter
        if (activeStyle != GenerativeStyle.NATURAL && styleIntensity > 0.01f) {
            val (c1, c2) = remember(activeStyle) {
                ImageFilterEngine.getStylePreviewSwatches(activeStyle)
            }
            val glazeAlpha = (styleIntensity * 0.22f).coerceIn(0f, 0.28f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(c1).copy(alpha = glazeAlpha),
                                Color.Transparent,
                                Color(c2).copy(alpha = glazeAlpha)
                            )
                        )
                    )
            )
        }
    }
}
