package com.example.data.model

import android.graphics.Bitmap

data class PhotoItem(
    val id: String,
    val filePath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isEncrypted: Boolean = true,
    val metadataScrubbed: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val city: String? = null,
    val resolution: String = "4000x3000 (12MP)",
    val styleApplied: String = "KDF Pureza",
    val arEffect: String = "Ninguno",
    val sceneDetected: String = "Retrato Semántico",
    val isoUsed: Int = 100,
    val shutterUsed: String = "1/200s",
    val aiAnalysis: String? = null,
    val thumbnailBitmap: Bitmap? = null
)

data class BdsDiagnosticEvent(
    val id: String,
    val timestamp: Long = System.currentTimeMillis(),
    val severity: EventSeverity,
    val component: String,
    val message: String
)

enum class EventSeverity {
    INFO,
    WARNING,
    RECOVERED,
    OPTIMIZED
}

data class DiagnosticReport(
    val sensorHealthScore: Int = 98,
    val driverStatus: String = "RESPONDIENDO (OK)",
    val ispLatencyMs: Long = 14,
    val droppedFrames: Int = 0,
    val heapUsedMb: Long = 42,
    val heapMaxMb: Long = 256,
    val cacheSizeMb: Double = 12.4,
    val events: List<BdsDiagnosticEvent> = emptyList(),
    val isSelfHealingActive: Boolean = true
)
