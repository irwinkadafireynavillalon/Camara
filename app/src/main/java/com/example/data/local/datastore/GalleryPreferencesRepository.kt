package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.galleryDataStore: DataStore<Preferences> by preferencesDataStore(name = "kdf_gallery_preferences")

enum class GallerySortOrder(val label: String) {
    NEWEST("Más Recientes"),
    OLDEST("Más Antiguas"),
    ENHANCED_FIRST("Mejoradas Primero"),
    BY_SCENE("Por Escena")
}

data class GalleryPreferences(
    val sortOrder: GallerySortOrder = GallerySortOrder.NEWEST,
    val filterCategory: String = "ALL",
    val gridColumns: Int = 3,
    val showMetadataBadges: Boolean = true,
    val showTechnicalMetadata: Boolean = true,
    val lastViewedPhotoId: Long = 0L,
    val totalCapturedCount: Int = 0,
    val totalEnhancedCount: Int = 0,
    val lastEnhancedTimestamp: Long = 0L
)

class GalleryPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val SORT_ORDER = stringPreferencesKey("gallery_sort_order")
        val FILTER_CATEGORY = stringPreferencesKey("gallery_filter_category")
        val GRID_COLUMNS = intPreferencesKey("gallery_grid_columns")
        val SHOW_METADATA_BADGES = booleanPreferencesKey("gallery_show_metadata_badges")
        val SHOW_TECHNICAL_METADATA = booleanPreferencesKey("gallery_show_technical_metadata")
        val LAST_VIEWED_PHOTO_ID = longPreferencesKey("gallery_last_viewed_photo_id")
        val TOTAL_CAPTURED = intPreferencesKey("gallery_total_captured")
        val TOTAL_ENHANCED = intPreferencesKey("gallery_total_enhanced")
        val LAST_ENHANCED_TIME = longPreferencesKey("gallery_last_enhanced_time")
    }

    val galleryPreferences: Flow<GalleryPreferences> = context.galleryDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val sortOrderName = preferences[PreferencesKeys.SORT_ORDER] ?: GallerySortOrder.NEWEST.name
            val sortOrder = try {
                GallerySortOrder.valueOf(sortOrderName)
            } catch (_: Exception) {
                GallerySortOrder.NEWEST
            }

            GalleryPreferences(
                sortOrder = sortOrder,
                filterCategory = preferences[PreferencesKeys.FILTER_CATEGORY] ?: "ALL",
                gridColumns = preferences[PreferencesKeys.GRID_COLUMNS] ?: 3,
                showMetadataBadges = preferences[PreferencesKeys.SHOW_METADATA_BADGES] ?: true,
                showTechnicalMetadata = preferences[PreferencesKeys.SHOW_TECHNICAL_METADATA] ?: true,
                lastViewedPhotoId = preferences[PreferencesKeys.LAST_VIEWED_PHOTO_ID] ?: 0L,
                totalCapturedCount = preferences[PreferencesKeys.TOTAL_CAPTURED] ?: 0,
                totalEnhancedCount = preferences[PreferencesKeys.TOTAL_ENHANCED] ?: 0,
                lastEnhancedTimestamp = preferences[PreferencesKeys.LAST_ENHANCED_TIME] ?: 0L
            )
        }

    suspend fun setSortOrder(sortOrder: GallerySortOrder) {
        context.galleryDataStore.edit { preferences ->
            preferences[PreferencesKeys.SORT_ORDER] = sortOrder.name
        }
    }

    suspend fun setFilterCategory(category: String) {
        context.galleryDataStore.edit { preferences ->
            preferences[PreferencesKeys.FILTER_CATEGORY] = category
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.galleryDataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_COLUMNS] = columns.coerceIn(2, 4)
        }
    }

    suspend fun setShowMetadataBadges(show: Boolean) {
        context.galleryDataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_METADATA_BADGES] = show
        }
    }

    suspend fun setShowTechnicalMetadata(show: Boolean) {
        context.galleryDataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_TECHNICAL_METADATA] = show
        }
    }

    suspend fun setLastViewedPhotoId(id: Long) {
        context.galleryDataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_VIEWED_PHOTO_ID] = id
        }
    }

    suspend fun incrementCapturedPhotos() {
        context.galleryDataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.TOTAL_CAPTURED] ?: 0
            preferences[PreferencesKeys.TOTAL_CAPTURED] = current + 1
        }
    }

    suspend fun incrementEnhancedPhotos() {
        context.galleryDataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.TOTAL_ENHANCED] ?: 0
            preferences[PreferencesKeys.TOTAL_ENHANCED] = current + 1
            preferences[PreferencesKeys.LAST_ENHANCED_TIME] = System.currentTimeMillis()
        }
    }
}
