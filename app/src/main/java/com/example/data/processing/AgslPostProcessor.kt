package com.example.data.processing

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * AgslPostProcessor - Fast AGSL (Android Graphics Shading Language) and RenderEffect
 * For hardware accelerated post-processing, blur and color grading on Android 13+ (API 33+).
 */
object AgslPostProcessor {

    private const val AGSL_BOKEH_VIGNETTE = """
        uniform shader inputShader;
        uniform float2 uResolution;
        uniform float uBlurRadius;
        uniform float uVignetteWeight;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / uResolution;
            half4 color = inputShader.eval(fragCoord);
            
            // Soft radial vignette & bokeh falloff
            float dist = distance(uv, float2(0.5, 0.5));
            float vignette = smoothstep(0.75, 0.25, dist * (1.0 + uVignetteWeight));
            
            return half4(color.rgb * vignette, color.a);
        }
    """

    /**
     * Checks whether AGSL RuntimeShader is supported by the OS.
     */
    fun isAgslSupported(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }

    /**
     * Creates a high performance native blur effect using RenderEffect.
     */
    @RequiresApi(Build.VERSION_CODES.S)
    fun createFastBlurEffect(radius: Float): RenderEffect? {
        if (radius <= 0.1f) return null
        return RenderEffect.createBlurEffect(
            radius.coerceIn(1f, 100f),
            radius.coerceIn(1f, 100f),
            Shader.TileMode.CLAMP
        )
    }

    /**
     * Creates an AGSL RuntimeShader effect for real-time color grading.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createAgslVignetteEffect(width: Float, height: Float, vignetteWeight: Float): RenderEffect {
        val runtimeShader = RuntimeShader(AGSL_BOKEH_VIGNETTE)
        runtimeShader.setFloatUniform("uResolution", width, height)
        runtimeShader.setFloatUniform("uBlurRadius", 15.0f)
        runtimeShader.setFloatUniform("uVignetteWeight", vignetteWeight.coerceIn(0f, 1f))
        return RenderEffect.createRuntimeShaderEffect(runtimeShader, "inputShader")
    }
}
