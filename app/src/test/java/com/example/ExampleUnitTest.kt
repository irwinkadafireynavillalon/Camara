package com.example

import com.example.data.model.AiEnhancementType
import com.example.data.model.AspectRatioMode
import com.example.data.model.CameraMode
import com.example.data.model.GenerativeStyle
import com.example.data.model.SceneTag
import com.example.data.repository.AdaptiveLearningEngine
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testAdaptiveLearningEngine() {
        val engine = AdaptiveLearningEngine()
        val initialProfile = engine.habitsProfile.value
        assertNotNull(initialProfile)

        engine.recordCapture(
            scene = SceneTag.NOCHE,
            style = GenerativeStyle.MATRIX_GOLD,
            iso = 400,
            ev = -0.5f,
            mode = CameraMode.NOCHE_AI
        )

        val updated = engine.habitsProfile.value
        assertEquals(GenerativeStyle.MATRIX_GOLD, updated.topStyle)
        assertTrue(updated.totalCapturesLearned > initialProfile.totalCapturesLearned)
    }

    @Test
    fun testCameraModes() {
        assertEquals(8, CameraMode.values().size)
        assertEquals("Foto", CameraMode.FOTO.label)
        assertEquals("Noche IA", CameraMode.NOCHE_AI.label)
        assertEquals("Mejorar IA", CameraMode.MEJORAR_IA.label)
        assertEquals("Ráfaga", CameraMode.RAFAGA.label)
    }

    @Test
    fun testAspectRatios() {
        assertEquals(5, AspectRatioMode.values().size)
        assertEquals("9:16", AspectRatioMode.RATIO_9_16.label)
        assertEquals("1:1", AspectRatioMode.RATIO_1_1.label)
    }

    @Test
    fun testAiEnhancementTypes() {
        assertEquals(6, AiEnhancementType.values().size)
        val superRes = AiEnhancementType.SUPER_RESOLUCION
        assertEquals("Super-Resolución 4K", superRes.title)
    }

    @Test
    fun testGenerativeStyleCatalog() {
        val styles = GenerativeStyle.values()
        assertEquals(50, styles.size)
        styles.forEach { style ->
            assertTrue(style.title.isNotBlank())
            assertTrue(style.description.isNotBlank())
            assertTrue(style.category.isNotBlank())
        }
    }

    @Test
    fun testGalleryPreferencesDefaults() {
        val prefs = com.example.data.local.datastore.GalleryPreferences()
        assertEquals(com.example.data.local.datastore.GallerySortOrder.NEWEST, prefs.sortOrder)
        assertEquals("ALL", prefs.filterCategory)
        assertEquals(3, prefs.gridColumns)
        assertTrue(prefs.showMetadataBadges)
        assertTrue(prefs.showTechnicalMetadata)
    }

    @Test
    fun testGallerySortOrders() {
        val orders = com.example.data.local.datastore.GallerySortOrder.values()
        assertEquals(4, orders.size)
        assertEquals("Más Recientes", com.example.data.local.datastore.GallerySortOrder.NEWEST.label)
        assertEquals("Mejoradas Primero", com.example.data.local.datastore.GallerySortOrder.ENHANCED_FIRST.label)
    }
}
