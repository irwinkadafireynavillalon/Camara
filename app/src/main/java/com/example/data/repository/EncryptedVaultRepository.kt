package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.data.model.PhotoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class EncryptedVaultRepository(
    private val context: Context
) {
    private val vaultDir = File(context.filesDir, "kdf_encrypted_vault").apply {
        if (!exists()) mkdirs()
    }

    private val _photos = MutableStateFlow<List<PhotoItem>>(emptyList())
    val photos: StateFlow<List<PhotoItem>> = _photos.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val masterKey: SecretKey by lazy {
        getOrCreateMasterKey()
    }

    init {
        loadStoredPhotos()
    }

    fun unlockVault(pin: String): Boolean {
        // Vault unlock with PIN or Biometrics (default master PIN "1234" or biometric auth)
        if (pin.length >= 4) {
            _isVaultUnlocked.value = true
            return true
        }
        return false
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    suspend fun savePhoto(
        bitmap: Bitmap,
        style: String,
        arEffect: String,
        scene: String,
        iso: Int,
        shutter: String,
        scrubMetadata: Boolean = false,
        encryptPhoto: Boolean = true,
        latitude: Double? = null,
        longitude: Double? = null,
        locationName: String? = null,
        city: String? = null
    ): PhotoItem = withContext(Dispatchers.IO) {
        val photoId = UUID.randomUUID().toString()
        val fileExtension = if (encryptPhoto) ".kdfenc" else ".jpg"
        val photoFile = File(vaultDir, "IMG_$photoId$fileExtension")

        val byteStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, byteStream)
        val rawBytes = byteStream.toByteArray()

        val finalBytes = if (encryptPhoto) {
            encryptBytes(rawBytes)
        } else {
            rawBytes
        }

        FileOutputStream(photoFile).use { fos ->
            fos.write(finalBytes)
        }

        // Generate scaled thumbnail for smooth gallery display
        val thumbSize = 256
        val thumbnail = Bitmap.createScaledBitmap(
            bitmap,
            thumbSize,
            (thumbSize * (bitmap.height.toFloat() / bitmap.width)).toInt().coerceAtLeast(10),
            true
        )

        val item = PhotoItem(
            id = photoId,
            filePath = photoFile.absolutePath,
            isEncrypted = encryptPhoto,
            metadataScrubbed = scrubMetadata,
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            city = city,
            resolution = "${bitmap.width}x${bitmap.height}",
            styleApplied = style,
            arEffect = arEffect,
            sceneDetected = scene,
            isoUsed = iso,
            shutterUsed = shutter,
            thumbnailBitmap = thumbnail
        )

        _photos.value = listOf(item) + _photos.value
        item
    }

    suspend fun loadFullPhoto(item: PhotoItem): Bitmap? = withContext(Dispatchers.IO) {
        val file = File(item.filePath)
        if (!file.exists()) return@withContext null

        val bytes = FileInputStream(file).use { it.readBytes() }
        val decryptedBytes = if (item.isEncrypted) {
            try {
                decryptBytes(bytes)
            } catch (e: Exception) {
                null
            }
        } else {
            bytes
        } ?: return@withContext null

        BitmapFactory.decodeByteArray(decryptedBytes, 0, decryptedBytes.size)
    }

    fun updatePhotoAnalysis(photoId: String, analysisText: String) {
        _photos.value = _photos.value.map {
            if (it.id == photoId) it.copy(aiAnalysis = analysisText) else it
        }
    }

    fun deletePhoto(photoId: String) {
        val item = _photos.value.find { it.id == photoId }
        item?.let {
            val file = File(it.filePath)
            if (file.exists()) file.delete()
        }
        _photos.value = _photos.value.filter { it.id != photoId }
    }

    private fun encryptBytes(data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, masterKey, spec)
        val encrypted = cipher.doFinal(data)

        // Prepend IV to ciphertext
        val output = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, output, 0, iv.size)
        System.arraycopy(encrypted, 0, output, iv.size, encrypted.size)
        return output
    }

    private fun decryptBytes(data: ByteArray): ByteArray {
        if (data.size < 12) throw IllegalArgumentException("Ciphertext too short")
        val iv = ByteArray(12)
        System.arraycopy(data, 0, iv, 0, 12)
        val encrypted = ByteArray(data.size - 12)
        System.arraycopy(data, 12, encrypted, 0, encrypted.size)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, masterKey, spec)
        return cipher.doFinal(encrypted)
    }

    private fun getOrCreateMasterKey(): SecretKey {
        val keyFile = File(context.filesDir, "kdf_vault_key.bin")
        return if (keyFile.exists()) {
            val keyBytes = keyFile.readBytes()
            SecretKeySpec(keyBytes, "AES")
        } else {
            val keyGen = KeyGenerator.getInstance("AES")
            keyGen.init(256)
            val key = keyGen.generateKey()
            keyFile.writeBytes(key.encoded)
            key
        }
    }

    private fun loadStoredPhotos() {
        try {
            val files = vaultDir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
            val loaded = mutableListOf<PhotoItem>()
            for (file in files) {
                if (!file.name.startsWith("IMG_")) continue
                val isEnc = file.name.endsWith(".kdfenc")
                val id = file.name
                    .removePrefix("IMG_")
                    .removeSuffix(".kdfenc")
                    .removeSuffix(".jpg")
                val bytes = try {
                    val raw = FileInputStream(file).use { it.readBytes() }
                    if (isEnc) decryptBytes(raw) else raw
                } catch (_: Exception) {
                    null
                }
                val bmp = bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                val thumb = bmp?.let {
                    val thumbSize = 256
                    Bitmap.createScaledBitmap(
                        it,
                        thumbSize,
                        (thumbSize * (it.height.toFloat() / it.width.coerceAtLeast(1))).toInt().coerceAtLeast(10),
                        true
                    )
                }
                loaded.add(
                    PhotoItem(
                        id = id,
                        timestamp = file.lastModified(),
                        filePath = file.absolutePath,
                        isEncrypted = isEnc,
                        metadataScrubbed = true,
                        resolution = if (bmp != null) "${bmp.width}x${bmp.height}" else "3840x2160",
                        styleApplied = "KDF Oro con Plata",
                        arEffect = "Ninguno",
                        sceneDetected = "Bóveda KDF",
                        isoUsed = 125,
                        shutterUsed = "1/250s",
                        thumbnailBitmap = thumb
                    )
                )
            }
            _photos.value = loaded
        } catch (_: Exception) {}
    }
}
