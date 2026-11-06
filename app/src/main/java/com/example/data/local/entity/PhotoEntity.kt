package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kdf_photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val filePath: String,
    val timestamp: Long = System.currentTimeMillis(),
    val sceneTag: String = "Retrato Semántico",
    val detectedObjects: String = "[]", // JSON array of detected object labels
    val styleApplied: String = "KDF Pureza",
    val arEffect: String = "Ninguno",
    val isoUsed: Int = 125,
    val shutterUsed: String = "1/250s",
    val apertureUsed: String = "f/1.8",
    val focalLength: String = "26mm (1.0x)",
    val aspectRatio: String = "9:16",
    val isEncrypted: Boolean = true,
    val metadataScrubbed: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val city: String? = null,
    val aiAnalysis: String? = null,
    val enhancementHistory: String = "[]" // JSON array of applied enhancements
)
