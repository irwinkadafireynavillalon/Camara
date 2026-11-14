package com.example.data.ai

import android.graphics.Bitmap

/**
 * Common interface for all on-device AI processors
 * Allows swapping between TFLite (LiteRT), ONNX, NCNN or native algorithms
 * without touching the UI or Camera pipeline.
 */
interface AiVisionProcessor {
    val processorName: String
    val isInitialized: Boolean

    suspend fun initialize(): Boolean
    suspend fun processFrame(frame: Bitmap): AiProcessingResult
    fun release()
}

data class AiProcessingResult(
    val detectedTag: String,
    val confidence: Float,
    val processingTimeMs: Long,
    val segmentationMask: Bitmap? = null,
    val landmarks: List<FloatArray> = emptyList(),
    val extractedText: String? = null,
    val metadata: Map<String, Any> = emptyMap()
)
