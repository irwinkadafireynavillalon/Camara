package com.example.data.processing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * 3D LUT (.cube) Parser & Engine
 * Parses standard Adobe / DaVinci Resolve .cube files (17x17x17, 33x33x33 or custom)
 * Applies trilinear interpolation to transform pixel colors with zero latency.
 */
class Lut3DEngine(private val context: Context) {

    private var lutSize: Int = 0
    private var lutTable: Array<Array<Array<FloatArray>>>? = null

    /**
     * Loads a .cube LUT file from application assets.
     */
    fun loadLutFromAsset(assetPath: String): Boolean {
        return try {
            context.assets.open(assetPath).use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    parseCubeFile(reader)
                }
            }
        } catch (e: Exception) {
            Log.e("Lut3DEngine", "Failed to load LUT asset $assetPath: ${e.message}")
            false
        }
    }

    private fun parseCubeFile(reader: BufferedReader): Boolean {
        var size = 0
        val points = mutableListOf<FloatArray>()

        reader.forEachLine { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("TITLE")) {
                return@forEachLine
            }
            if (trimmed.startsWith("LUT_3D_SIZE")) {
                val parts = trimmed.split("\\s+".toRegex())
                if (parts.size >= 2) {
                    size = parts[1].toIntOrNull() ?: 0
                }
                return@forEachLine
            }
            if (trimmed.startsWith("DOMAIN_MIN") || trimmed.startsWith("DOMAIN_MAX")) {
                return@forEachLine
            }

            val values = trimmed.split("\\s+".toRegex()).mapNotNull { it.toFloatOrNull() }
            if (values.size >= 3) {
                points.add(floatArrayOf(values[0], values[1], values[2]))
            }
        }

        if (size <= 0 || points.size < size * size * size) {
            Log.w("Lut3DEngine", "Invalid LUT format or incomplete data points: size=$size, points=${points.size}")
            return false
        }

        lutSize = size
        val table = Array(size) { Array(size) { Array(size) { FloatArray(3) } } }
        var index = 0
        for (b in 0 until size) {
            for (g in 0 until size) {
                for (r in 0 until size) {
                    table[r][g][b] = points[index++]
                }
            }
        }
        lutTable = table
        return true
    }

    /**
     * Applies the current 3D LUT to a Bitmap with trilinear interpolation.
     */
    fun applyLut(source: Bitmap, intensity: Float = 1.0f): Bitmap {
        val table = lutTable ?: return source
        val size = lutSize
        if (size < 2) return source

        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)

        val maxIdx = size - 1

        for (i in pixels.indices) {
            val color = pixels[i]
            val r = (color shr 16 and 0xFF) / 255.0f
            val g = (color shr 8 and 0xFF) / 255.0f
            val b = (color and 0xFF) / 255.0f

            val rIdx = (r * maxIdx).toInt().coerceIn(0, maxIdx - 1)
            val gIdx = (g * maxIdx).toInt().coerceIn(0, maxIdx - 1)
            val bIdx = (b * maxIdx).toInt().coerceIn(0, maxIdx - 1)

            val rFrac = (r * maxIdx) - rIdx
            val gFrac = (g * maxIdx) - gIdx
            val bFrac = (b * maxIdx) - bIdx

            // Trilinear interpolation
            val c000 = table[rIdx][gIdx][bIdx]
            val c100 = table[rIdx + 1][gIdx][bIdx]
            val c010 = table[rIdx][gIdx + 1][bIdx]
            val c110 = table[rIdx + 1][gIdx + 1][bIdx]
            val c001 = table[rIdx][gIdx][bIdx + 1]
            val c101 = table[rIdx + 1][gIdx][bIdx + 1]
            val c011 = table[rIdx][gIdx + 1][bIdx + 1]
            val c111 = table[rIdx + 1][gIdx + 1][bIdx + 1]

            val targetR = trilinear(c000[0], c100[0], c010[0], c110[0], c001[0], c101[0], c011[0], c111[0], rFrac, gFrac, bFrac)
            val targetG = trilinear(c000[1], c100[1], c010[1], c110[1], c001[1], c101[1], c011[1], c111[1], rFrac, gFrac, bFrac)
            val targetB = trilinear(c000[2], c100[2], c010[2], c110[2], c001[2], c101[2], c011[2], c111[2], rFrac, gFrac, bFrac)

            val finalR = ((r * (1f - intensity) + targetR * intensity).coerceIn(0f, 1f) * 255).toInt()
            val finalG = ((g * (1f - intensity) + targetG * intensity).coerceIn(0f, 1f) * 255).toInt()
            val finalB = ((b * (1f - intensity) + targetB * intensity).coerceIn(0f, 1f) * 255).toInt()

            pixels[i] = (color and -0x1000000) or (finalR shl 16) or (finalG shl 8) or finalB
        }

        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, width, 0, 0, width, height)
        return out
    }

    private fun trilinear(
        c000: Float, c100: Float, c010: Float, c110: Float,
        c001: Float, c101: Float, c011: Float, c111: Float,
        rx: Float, gy: Float, bz: Float
    ): Float {
        val c00 = c000 * (1f - rx) + c100 * rx
        val c10 = c010 * (1f - rx) + c110 * rx
        val c01 = c001 * (1f - rx) + c101 * rx
        val c11 = c011 * (1f - rx) + c111 * rx

        val c0 = c00 * (1f - gy) + c10 * gy
        val c1 = c01 * (1f - gy) + c11 * gy

        return c0 * (1f - bz) + c1 * bz
    }
}
