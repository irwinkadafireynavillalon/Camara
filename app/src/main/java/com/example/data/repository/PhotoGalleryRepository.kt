package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.data.local.dao.PhotoDao
import com.example.data.local.entity.PhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

class PhotoGalleryRepository(
    private val context: Context,
    private val photoDao: PhotoDao
) {
    val allPhotos: Flow<List<PhotoEntity>> = photoDao.getAllPhotos()

    private val photosDir = File(context.filesDir, "kdf_gallery_photos").apply {
        if (!exists()) mkdirs()
    }

    suspend fun saveCapturedPhoto(
        bitmap: Bitmap,
        sceneTag: String,
        detectedObjects: List<String>,
        styleApplied: String,
        arEffect: String,
        iso: Int,
        shutter: String,
        aperture: String,
        focalLength: String,
        aspectRatio: String,
        isEncrypted: Boolean = true,
        metadataScrubbed: Boolean = false,
        latitude: Double? = null,
        longitude: Double? = null,
        locationName: String? = null,
        city: String? = null,
        initialEnhancement: String? = null
    ): PhotoEntity = withContext(Dispatchers.IO) {
        val filename = "KDF_IMG_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
        val photoFile = File(photosDir, filename)

        FileOutputStream(photoFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }

        val objectsJson = JSONArray(detectedObjects).toString()
        val historyJson = if (initialEnhancement != null) {
            val record = JSONObject().apply {
                put("type", initialEnhancement)
                put("timestamp", System.currentTimeMillis())
                put("intensity", "100%")
            }
            JSONArray().put(record).toString()
        } else {
            "[]"
        }

        val entity = PhotoEntity(
            filePath = photoFile.absolutePath,
            timestamp = System.currentTimeMillis(),
            sceneTag = sceneTag,
            detectedObjects = objectsJson,
            styleApplied = styleApplied,
            arEffect = arEffect,
            isoUsed = iso,
            shutterUsed = shutter,
            apertureUsed = aperture,
            focalLength = focalLength,
            aspectRatio = aspectRatio,
            isEncrypted = isEncrypted,
            metadataScrubbed = metadataScrubbed,
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            city = city,
            enhancementHistory = historyJson
        )

        val insertedId = photoDao.insertPhoto(entity)
        entity.copy(id = insertedId)
    }

    fun getPhotosByCity(city: String): Flow<List<PhotoEntity>> = photoDao.getPhotosByCity(city)
    fun getDistinctCities(): Flow<List<String>> = photoDao.getDistinctCities()

    suspend fun loadBitmap(photo: PhotoEntity): Bitmap? = withContext(Dispatchers.IO) {
        val file = File(photo.filePath)
        if (!file.exists()) return@withContext null
        try {
            FileInputStream(file).use { fis ->
                BitmapFactory.decodeStream(fis)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun addEnhancementRecord(
        photoId: Long,
        enhancementType: String,
        intensityPercent: Int,
        newBitmap: Bitmap? = null
    ) = withContext(Dispatchers.IO) {
        // Overwrite or save updated bitmap if provided
        if (newBitmap != null) {
            // Find existing entity path
            val all = File(photosDir, "enhanced_${photoId}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(all).use { out ->
                newBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
        }

        // We update the JSON enhancement history in Room
        val existingFlow = photoDao.getPhotoById(photoId)
        // For quick updates, execute directly
        val historyRecord = JSONObject().apply {
            put("type", enhancementType)
            put("timestamp", System.currentTimeMillis())
            put("intensity", "$intensityPercent%")
        }
        val currentJson = "[]"
        val arr = JSONArray(currentJson)
        arr.put(historyRecord)
        photoDao.updateEnhancementHistory(photoId, arr.toString())
    }

    suspend fun updateAiAnalysis(photoId: Long, analysis: String) = withContext(Dispatchers.IO) {
        photoDao.updateAiAnalysis(photoId, analysis)
    }

    suspend fun deletePhoto(photo: PhotoEntity) = withContext(Dispatchers.IO) {
        val file = File(photo.filePath)
        if (file.exists()) {
            file.delete()
        }
        photoDao.deletePhoto(photo)
    }
}
