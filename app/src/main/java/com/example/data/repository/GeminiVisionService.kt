package com.example.data.repository

import android.graphics.Bitmap
import com.example.data.ai.LocalVisionAiEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DetectedObjectBox(
    val label: String,
    val confidence: Float,
    val xRatio: Float = 0.5f,
    val yRatio: Float = 0.5f,
    val widthRatio: Float = 0.35f,
    val heightRatio: Float = 0.35f
)

data class SemanticSceneAnalysis(
    val sceneType: String,
    val confidence: Float,
    val detectedObjects: List<DetectedObjectBox>,
    val lightingAdvice: String,
    val recommendedKdfStyle: String,
    val latencyMs: Long,
    val isGeminiLive: Boolean,
    val compositionRule: String = "Regla de los Tercios",
    val compositionAdvice: String = "Composición áurea balanceada. Sujeto enfocado con nitidez 4K.",
    val hdrRecommendation: String = "HDR 4K Automático Calibrado",
    val sharpnessScore: Int = 98
)

/**
 * Local AI Vision Service (100% Local On-Device)
 * Replaces cloud Gemini calls with on-device real-time neural vision and localhost llama.cpp.
 */
class GeminiVisionService {

    private val localEngine = LocalVisionAiEngine()

    suspend fun detectRealtimeScene(bitmap: Bitmap): SemanticSceneAnalysis = withContext(Dispatchers.Default) {
        localEngine.detectRealtimeScene(bitmap)
    }

    suspend fun analyzeImageWithThinking(bitmap: Bitmap): String = withContext(Dispatchers.Default) {
        val analysis = localEngine.detectRealtimeScene(bitmap)
        val sb = StringBuilder()
        sb.append("⚡ [IA LOCAL ON-DEVICE • KDF ENGINE]\n")
        sb.append("• Escena identificada: ").append(analysis.sceneType).append(" (Confianza: ").append((analysis.confidence * 100).toInt()).append("%)\n")
        sb.append("• Composición: ").append(analysis.compositionRule).append(" — ").append(analysis.compositionAdvice).append("\n")
        sb.append("• Iluminación y Rango: ").append(analysis.lightingAdvice).append(" (").append(analysis.hdrRecommendation).append(")\n")
        sb.append("• Estilo sugerido: ").append(analysis.recommendedKdfStyle).append("\n")
        if (analysis.detectedObjects.isNotEmpty()) {
            sb.append("• Elementos detectados: ").append(analysis.detectedObjects.joinToString { it.label }).append("\n")
        }
        sb.append("• Tiempo de procesamiento: ").append(analysis.latencyMs).append(" ms (Procesado 100% en GPU/NPU del dispositivo)")
        sb.toString()
    }
}
