package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AiEnhancementType
import com.example.data.processing.ImageFilterEngine
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Camara KDF", appName)
    }

    @Test
    fun `test ai image enhancement processing`() {
        val bmp = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val enhanced = ImageFilterEngine.applyAiEnhancement(
            source = bmp,
            enhancementType = AiEnhancementType.SUPER_RESOLUCION,
            intensity = 0.8f
        )
        assertNotNull(enhanced)
        assertEquals(100, enhanced.width)
    }

    @Test
    fun `test native local image enhancer offline processing`() {
        val bmp = Bitmap.createBitmap(60, 60, Bitmap.Config.ARGB_8888)
        val enhanced = com.example.data.processing.NativeLocalImageEnhancer.enhanceFullCapture(
            bmp,
            true,
            true,
            true,
            true
        )
        assertNotNull(enhanced)
        assertEquals(60, enhanced.width)
        assertEquals(60, enhanced.height)
    }

    @Test
    fun `test all 50 filters color matrices and swatches`() {
        val bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        com.example.data.model.GenerativeStyle.values().forEach { style ->
            val matrix = ImageFilterEngine.getColorMatrixForStyle(style, 0.85f)
            assertNotNull(matrix)
            val swatches = ImageFilterEngine.getStylePreviewSwatches(style)
            assertNotNull(swatches)
        }
        val processed = ImageFilterEngine.applyProcessingPipeline(
            source = bmp,
            style = com.example.data.model.GenerativeStyle.CINE_TEAL_ORANGE,
            styleIntensity = 0.9f,
            arEffect = com.example.data.model.ArDepthEffect.NINGUNO,
            bokehLevel = 0f,
            skinSmoothing = 0.5f,
            superResolutionSharpness = 0.5f
        )
        assertEquals(32, processed.width)

        val masterEnhanced = ImageFilterEngine.applyMasterEnhancement(
            source = bmp,
            activeStyle = com.example.data.model.GenerativeStyle.KDF_ORO_PLATA,
            intensity = 0.92f
        )
        assertNotNull(masterEnhanced)
        assertEquals(32, masterEnhanced.width)
    }

    @Test
    fun `test room and datastore gallery integration`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = com.example.data.local.KdfDatabase.getDatabase(context)
        val dao = db.photoDao()

        val photo = com.example.data.local.entity.PhotoEntity(
            filePath = "/fake/path/kdf_test.jpg",
            sceneTag = "Retrato Semántico",
            styleApplied = "Oro con Plata Imperial",
            isoUsed = 200,
            shutterUsed = "1/500s",
            enhancementHistory = """[{"type":"Super-Resolución 4K","intensity":"90%"}]"""
        )
        val id = dao.insertPhoto(photo)
        org.junit.Assert.assertTrue(id > 0)

        val dsRepo = com.example.data.local.datastore.GalleryPreferencesRepository(context)
        dsRepo.setSortOrder(com.example.data.local.datastore.GallerySortOrder.ENHANCED_FIRST)
        dsRepo.setGridColumns(2)
        dsRepo.incrementEnhancedPhotos()

        val prefs = dsRepo.galleryPreferences.first()
        assertEquals(com.example.data.local.datastore.GallerySortOrder.ENHANCED_FIRST, prefs.sortOrder)
        assertEquals(2, prefs.gridColumns)
        org.junit.Assert.assertTrue(prefs.totalEnhancedCount >= 1)
    }
}
