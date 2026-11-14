package com.example.data.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * CameraExtensionsHelper - CameraX Extensions Manager
 * Detects hardware OEM support for:
 * - ExtensionMode.BOKEH (Modo Retrato)
 * - ExtensionMode.NIGHT (Modo Noche)
 * - ExtensionMode.HDR (Rango Dinámico Alto)
 * - ExtensionMode.FACE_RETOUCH (Embellecer)
 */
class CameraExtensionsHelper(private val context: Context) {

    suspend fun getExtensionsManager(cameraProvider: ProcessCameraProvider): ExtensionsManager {
        return suspendCancellableCoroutine { continuation ->
            val future = ExtensionsManager.getInstanceAsync(context, cameraProvider)
            future.addListener({
                try {
                    continuation.resume(future.get())
                } catch (e: Exception) {
                    continuation.resume(ExtensionsManager.getInstanceAsync(context, cameraProvider).get())
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    /**
     * Checks if a specific mode is supported by hardware camera.
     */
    fun isExtensionSupported(
        extensionsManager: ExtensionsManager,
        cameraSelector: CameraSelector,
        extensionMode: Int
    ): Boolean {
        return try {
            extensionsManager.isExtensionAvailable(cameraSelector, extensionMode)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Builds an extension-enabled CameraSelector if supported by the phone hardware.
     */
    fun getExtensionCameraSelector(
        extensionsManager: ExtensionsManager,
        baseSelector: CameraSelector,
        extensionMode: Int
    ): CameraSelector {
        return if (isExtensionSupported(extensionsManager, baseSelector, extensionMode)) {
            extensionsManager.getExtensionEnabledCameraSelector(baseSelector, extensionMode)
        } else {
            baseSelector
        }
    }
}
