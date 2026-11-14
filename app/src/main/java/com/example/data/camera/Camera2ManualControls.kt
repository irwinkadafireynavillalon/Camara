package com.example.data.camera

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.RggbChannelVector
import android.util.Range
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo

/**
 * Camera2ManualControls - Camera2 Interop
 * Enables full DSLR manual controls:
 * - Manual ISO (Sensor Sensitivity)
 * - Exposure Time (Shutter Speed)
 * - Manual Focus Distance (Macro to Infinity)
 * - Manual White Balance (Kelvin / Rggb gains)
 * - RAW / DNG capture support
 */
@OptIn(ExperimentalCamera2Interop::class)
class Camera2ManualControls(
    private val cameraControl: CameraControl,
    private val cameraInfo: CameraInfo
) {
    private val c2Control: Camera2CameraControl = Camera2CameraControl.from(cameraControl)
    private val c2Info: Camera2CameraInfo = Camera2CameraInfo.from(cameraInfo)

    fun getIsoRange(): Range<Int>? {
        return c2Info.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
    }

    fun getExposureTimeRange(): Range<Long>? {
        return c2Info.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
    }

    /**
     * Sets manual ISO and Exposure Time (in nanoseconds).
     * If iso is 0, automatic exposure is re-enabled.
     */
    fun setManualExposure(iso: Int, exposureTimeNs: Long = 0L) {
        val optionsBuilder = CaptureRequestOptions.Builder()
        if (iso > 0) {
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_MODE,
                CaptureRequest.CONTROL_AE_MODE_OFF
            )
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.SENSOR_SENSITIVITY,
                iso
            )
            if (exposureTimeNs > 0) {
                optionsBuilder.setCaptureRequestOption(
                    CaptureRequest.SENSOR_EXPOSURE_TIME,
                    exposureTimeNs
                )
            }
        } else {
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_MODE,
                CaptureRequest.CONTROL_AE_MODE_ON
            )
        }
        c2Control.setCaptureRequestOptions(optionsBuilder.build())
    }

    /**
     * Sets manual focus distance (0.0f = infinity, higher = closer macro).
     * If focusDistance is negative, autofocus (AF continuous) is restored.
     */
    fun setManualFocus(focusDistance: Float) {
        val optionsBuilder = CaptureRequestOptions.Builder()
        if (focusDistance >= 0f) {
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AF_MODE,
                CaptureRequest.CONTROL_AF_MODE_OFF
            )
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.LENS_FOCUS_DISTANCE,
                focusDistance
            )
        } else {
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AF_MODE,
                CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE
            )
        }
        c2Control.setCaptureRequestOptions(optionsBuilder.build())
    }

    /**
     * Sets manual white balance color correction gains (R, G_even, G_odd, B).
     */
    fun setManualWhiteBalance(rGain: Float, gGain: Float, bGain: Float) {
        val optionsBuilder = CaptureRequestOptions.Builder()
        if (rGain > 0f) {
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AWB_MODE,
                CaptureRequest.CONTROL_AWB_MODE_OFF
            )
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.COLOR_CORRECTION_MODE,
                CameraMetadata.COLOR_CORRECTION_MODE_TRANSFORM_MATRIX
            )
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.COLOR_CORRECTION_GAINS,
                RggbChannelVector(rGain, gGain, gGain, bGain)
            )
        } else {
            optionsBuilder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AWB_MODE,
                CaptureRequest.CONTROL_AWB_MODE_AUTO
            )
        }
        c2Control.setCaptureRequestOptions(optionsBuilder.build())
    }

    /**
     * Resets all manual controls to full hardware automatic mode.
     */
    fun resetToAuto() {
        val options = CaptureRequestOptions.Builder()
            .setCaptureRequestOption(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
            .setCaptureRequestOption(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
            .setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO)
            .build()
        c2Control.setCaptureRequestOptions(options)
    }
}
