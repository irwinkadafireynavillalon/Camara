package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.datastore.GalleryPreferences
import com.example.data.local.datastore.GallerySortOrder
import com.example.data.local.entity.PhotoEntity
import com.example.ui.theme.GoldSilverBorderGradient
import com.example.ui.theme.GoldSilverText
import com.example.ui.theme.KdfAiEmeraldGreen
import com.example.ui.theme.KdfAiNeonCyan
import com.example.ui.theme.KdfGoldDark
import com.example.ui.theme.KdfGoldPrimary
import com.example.ui.theme.KdfSilverBorderDark
import com.example.ui.theme.KdfSilverLight
import com.example.ui.theme.KdfSilverPrimary
import com.example.ui.theme.SilverGoldBorderGradient
import com.example.ui.theme.SilverGoldText
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocalGallerySheet(
    photos: List<PhotoEntity>,
    galleryPreferences: GalleryPreferences = GalleryPreferences(),
    onLoadBitmap: suspend (PhotoEntity) -> Bitmap?,
    onDeletePhoto: (PhotoEntity) -> Unit,
    onEnhancePhoto: (Bitmap) -> Unit,
    onAnalyzeWithGemini: (PhotoEntity) -> Unit,
    onSetSortOrder: (GallerySortOrder) -> Unit = {},
    onSetFilterCategory: (String) -> Unit = {},
    onSetGridColumns: (Int) -> Unit = {},
    onToggleMetadataBadges: () -> Unit = {},
    onSetLastViewedPhotoId: (Long) -> Unit = {},
    isAnalyzing: Boolean,
    analysisResult: String?,
    onOpenVault: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedPlaceFilter by remember { mutableStateOf<String?>(null) }
    var selectedPhoto by remember { mutableStateOf<PhotoEntity?>(null) }
    var loadedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(selectedPhoto) {
        val p = selectedPhoto
        if (p != null) {
            onSetLastViewedPhotoId(p.id)
            loadedBitmap = onLoadBitmap(p)
        } else {
            loadedBitmap = null
        }
    }

    val distinctPlaces = remember(photos) {
        photos.mapNotNull { it.city ?: it.locationName }.filter { it.isNotBlank() }.distinct()
    }

    val enhancedCount = remember(photos) {
        photos.count { it.enhancementHistory != "[]" }
    }
    val portraitCount = remember(photos) {
        photos.count { it.sceneTag.contains("Retrato", ignoreCase = true) }
    }
    val landscapeCount = remember(photos) {
        photos.count { it.sceneTag.contains("Paisaje", ignoreCase = true) }
    }
    val nightCount = remember(photos) {
        photos.count { it.sceneTag.contains("Noche", ignoreCase = true) || it.sceneTag.contains("Luz", ignoreCase = true) }
    }

    // Filter photos based on category stored in DataStore
    val filteredPhotos = remember(photos, galleryPreferences.filterCategory, selectedPlaceFilter) {
        when (galleryPreferences.filterCategory) {
            "ENHANCED" -> photos.filter { it.enhancementHistory != "[]" }
            "PORTRAIT" -> photos.filter { it.sceneTag.contains("Retrato", ignoreCase = true) }
            "LANDSCAPE" -> photos.filter { it.sceneTag.contains("Paisaje", ignoreCase = true) }
            "NIGHT" -> photos.filter { it.sceneTag.contains("Noche", ignoreCase = true) || it.sceneTag.contains("Luz", ignoreCase = true) }
            "PLACES" -> {
                if (selectedPlaceFilter != null) {
                    photos.filter { it.city == selectedPlaceFilter || it.locationName == selectedPlaceFilter }
                } else {
                    photos.filter { it.city != null || it.locationName != null }
                }
            }
            else -> photos
        }
    }

    // Sort photos based on sort order stored in DataStore
    val sortedPhotos = remember(filteredPhotos, galleryPreferences.sortOrder) {
        when (galleryPreferences.sortOrder) {
            GallerySortOrder.NEWEST -> filteredPhotos.sortedByDescending { it.timestamp }
            GallerySortOrder.OLDEST -> filteredPhotos.sortedBy { it.timestamp }
            GallerySortOrder.ENHANCED_FIRST -> filteredPhotos.sortedWith(
                compareByDescending<PhotoEntity> { it.enhancementHistory != "[]" }
                    .thenByDescending { it.timestamp }
            )
            GallerySortOrder.BY_SCENE -> filteredPhotos.sortedWith(
                compareBy<PhotoEntity> { it.sceneTag }
                    .thenByDescending { it.timestamp }
            )
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.94f)
            .testTag("local_gallery_sheet"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = com.example.ui.theme.ObsidianGlassDeep,
        border = BorderStroke(1.5.dp, GoldSilverBorderGradient),
        shadowElevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Drag handle bimetálico
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GoldSilverBorderGradient)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.example.ui.theme.BimetallicSkeuomorphicIcon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        size = 36.dp,
                        isActive = true
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GoldSilverText(
                                text = "GALERÍA LOCAL KDF",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = com.example.ui.theme.PurpleRoyalMatte,
                                border = BorderStroke(0.8.dp, GoldSilverBorderGradient)
                            ) {
                                Text(
                                    text = "ROOM + DATASTORE",
                                    color = com.example.ui.theme.GoldHighShineSpecular,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        SilverGoldText(
                            text = "${photos.size} capturas • ${enhancedCount} mejoradas con IA 4K",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onOpenVault != null) {
                        IconButton(
                            onClick = onOpenVault,
                            modifier = Modifier.testTag("gallery_switch_to_vault_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Bóveda Cifrada",
                                tint = KdfGoldPrimary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = com.example.ui.theme.TextPureWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // DataStore Statistics & Storage Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = com.example.ui.theme.CanvasDarkObsidiana
                ),
                border = BorderStroke(1.dp, SilverGoldBorderGradient)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = com.example.ui.theme.GoldHighShineSpecular,
                            modifier = Modifier.size(15.dp)
                        )
                        Column {
                            Text(
                                text = "Base de Datos SQLite (Room) + DataStore",
                                color = com.example.ui.theme.TextPureWhite,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Metadatos técnicos EXIF, Historial 4K y Preferencias",
                                color = com.example.ui.theme.TextSilverGrey,
                                fontSize = 8.sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GalleryStatBadge(label = "ROOM", value = "${photos.size}")
                        GalleryStatBadge(label = "4K MEJ.", value = "$enhancedCount")
                        GalleryStatBadge(label = "DATASTORE", value = "OK")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // DataStore Quick Configuration Bar (Sort Order, Columns, Metadata Badges)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sort Order Dropdown/Cycler stored in DataStore
                val currentOrder = galleryPreferences.sortOrder
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = com.example.ui.theme.CanvasDarkObsidiana,
                    border = BorderStroke(1.dp, GoldSilverBorderGradient),
                    modifier = Modifier
                        .clickable {
                            val nextOrder = when (currentOrder) {
                                GallerySortOrder.NEWEST -> GallerySortOrder.ENHANCED_FIRST
                                GallerySortOrder.ENHANCED_FIRST -> GallerySortOrder.BY_SCENE
                                GallerySortOrder.BY_SCENE -> GallerySortOrder.OLDEST
                                GallerySortOrder.OLDEST -> GallerySortOrder.NEWEST
                            }
                            onSetSortOrder(nextOrder)
                        }
                        .testTag("gallery_sort_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = null,
                            tint = com.example.ui.theme.GoldHighShineSpecular,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentOrder.label,
                            color = com.example.ui.theme.GoldHighShineSpecular,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Grid Columns Toggle stored in DataStore (2 cols vs 3 cols)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = com.example.ui.theme.CanvasDarkObsidiana,
                        border = BorderStroke(1.dp, SilverGoldBorderGradient),
                        modifier = Modifier
                            .clickable {
                                val nextCols = if (galleryPreferences.gridColumns == 2) 3 else 2
                                onSetGridColumns(nextCols)
                            }
                            .testTag("gallery_columns_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (galleryPreferences.gridColumns == 2) Icons.Default.ViewModule else Icons.Default.GridView,
                                contentDescription = null,
                                tint = com.example.ui.theme.ChromeSpecularHighlight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${galleryPreferences.gridColumns} Col.",
                                color = com.example.ui.theme.ChromeSpecularHighlight,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Metadata Badges Toggle stored in DataStore
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (galleryPreferences.showMetadataBadges) com.example.ui.theme.PurpleRoyalMatte else com.example.ui.theme.CanvasDarkObsidiana,
                        border = if (galleryPreferences.showMetadataBadges) {
                            BorderStroke(1.dp, GoldSilverBorderGradient)
                        } else {
                            BorderStroke(1.dp, KdfSilverBorderDark)
                        },
                        modifier = Modifier
                            .clickable { onToggleMetadataBadges() }
                            .testTag("gallery_toggle_badges_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null,
                                tint = if (galleryPreferences.showMetadataBadges) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextSilverGrey,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (galleryPreferences.showMetadataBadges) "Metadatos ON" else "Metadatos OFF",
                                color = if (galleryPreferences.showMetadataBadges) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextSilverGrey,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Category Tabs (stored in DataStore)
            val currentCategory = galleryPreferences.filterCategory
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabCategories = listOf(
                    "ALL" to "Todas (${photos.size})",
                    "ENHANCED" to "Mejoradas 4K ✨ ($enhancedCount)",
                    "PORTRAIT" to "Retratos ($portraitCount)",
                    "LANDSCAPE" to "Paisajes ($landscapeCount)",
                    "NIGHT" to "Nocturnas ($nightCount)",
                    "PLACES" to "Por Lugar 📍 (${distinctPlaces.size})"
                )

                tabCategories.forEach { (catKey, label) ->
                    val isSelected = currentCategory == catKey
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) com.example.ui.theme.PurpleImperialDeep else com.example.ui.theme.CanvasDarkObsidiana
                            )
                            .border(
                                if (isSelected) {
                                    BorderStroke(1.5.dp, GoldSilverBorderGradient)
                                } else {
                                    BorderStroke(0.8.dp, KdfSilverBorderDark)
                                },
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onSetFilterCategory(catKey)
                                if (catKey != "PLACES") selectedPlaceFilter = null
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("gallery_tab_$catKey")
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextPureWhite,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Sub-bar: Lugar / Place Selector Chips when "PLACES" is active
            if (currentCategory == "PLACES") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isAllPlaces = selectedPlaceFilter == null
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAllPlaces) com.example.ui.theme.PurpleRoyalMatte else com.example.ui.theme.CanvasDarkObsidiana,
                        border = if (isAllPlaces) {
                            BorderStroke(0.8.dp, GoldSilverBorderGradient)
                        } else {
                            BorderStroke(0.8.dp, KdfSilverBorderDark)
                        },
                        modifier = Modifier
                            .clickable { selectedPlaceFilter = null }
                            .testTag("place_filter_chip_all")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = if (isAllPlaces) com.example.ui.theme.GoldHighShineSpecular else KdfGoldPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Todos los lugares",
                                color = if (isAllPlaces) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextPureWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    distinctPlaces.forEach { place ->
                        val isSelected = selectedPlaceFilter == place
                        val count = photos.count { it.city == place || it.locationName == place }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) com.example.ui.theme.PurpleRoyalMatte else com.example.ui.theme.CanvasDarkObsidiana,
                            border = if (isSelected) {
                                BorderStroke(0.8.dp, GoldSilverBorderGradient)
                            } else {
                                BorderStroke(0.8.dp, KdfSilverBorderDark)
                            },
                            modifier = Modifier
                                .clickable { selectedPlaceFilter = place }
                                .testTag("place_filter_chip_$place")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = if (isSelected) com.example.ui.theme.GoldHighShineSpecular else KdfGoldPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "$place ($count)",
                                    color = if (isSelected) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextPureWhite,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Photo Grid (Dynamic 2 or 3 columns persisted in DataStore)
            if (sortedPhotos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = com.example.ui.theme.ChromeLiquidSilver,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        GoldSilverText(
                            text = "NO HAY FOTOS EN ESTA CATEGORÍA",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Captura fotos en Cámara KDF para ver sus metadatos almacenados en Room y gestionados con DataStore.",
                            color = com.example.ui.theme.TextSilverGrey,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(galleryPreferences.gridColumns),
                    contentPadding = PaddingValues(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("gallery_photos_grid")
                ) {
                    items(sortedPhotos, key = { it.id }) { photo ->
                        GalleryGridItem(
                            photo = photo,
                            showBadges = galleryPreferences.showMetadataBadges,
                            isTwoColumnMode = galleryPreferences.gridColumns == 2,
                            onLoadBitmap = onLoadBitmap,
                            onClick = { selectedPhoto = photo }
                        )
                    }
                }
            }
        }
    }

    // Full Photo Detail & Metadata History Inspector Dialog
    selectedPhoto?.let { photo ->
        Dialog(onDismissRequest = { selectedPhoto = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .testTag("photo_metadata_inspector_dialog"),
                shape = RoundedCornerShape(20.dp),
                color = com.example.ui.theme.ObsidianGlassDeep,
                border = BorderStroke(1.5.dp, GoldSilverBorderGradient),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = com.example.ui.theme.GoldHighShineSpecular,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                GoldSilverText(
                                    text = "METADATOS DE CAPTURA & MEJORA",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                SilverGoldText(
                                    text = "Registro Room #${photo.id} • Persistente en Disco",
                                    fontSize = 8.5.sp
                                )
                            }
                        }
                        IconButton(onClick = { selectedPhoto = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = com.example.ui.theme.TextPureWhite
                            )
                        }
                    }

                    // Photo Viewer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(BorderStroke(1.dp, SilverGoldBorderGradient), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (loadedBitmap != null) {
                            Image(
                                bitmap = loadedBitmap!!.asImageBitmap(),
                                contentDescription = "Foto",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            CircularProgressIndicator(color = KdfGoldPrimary)
                        }

                        // Formato badge
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xCC0A0614),
                            border = BorderStroke(0.8.dp, GoldSilverBorderGradient)
                        ) {
                            Text(
                                text = "${photo.aspectRatio} • ${if (photo.enhancementHistory != "[]") "4K MEJORADA" else "ORIGINAL"}",
                                color = com.example.ui.theme.GoldHighShineSpecular,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Card 1: Identificación y Almacenamiento Local (Room)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CanvasDarkObsidiana),
                        border = BorderStroke(1.dp, GoldSilverBorderGradient)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            GoldSilverText("ALMACENAMIENTO LOCAL (ROOM DATABASE)", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                            Text(
                                text = "• ID de Registro: #${photo.id}\n• Fecha: ${dateFormat.format(Date(photo.timestamp))}\n• Archivo: ${photo.filePath.substringAfterLast("/")}\n• Cifrado AES-256: ${if (photo.isEncrypted) "Activo en disco local" else "Estándar"}",
                                color = com.example.ui.theme.TextPureWhite,
                                fontSize = 9.5.sp,
                                lineHeight = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Card 2: Parámetros Ópticos EXIF
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CanvasDarkObsidiana),
                        border = BorderStroke(1.dp, SilverGoldBorderGradient)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            SilverGoldText("PARÁMETROS ÓPTICOS DE CAPTURA (EXIF)", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Sensibilidad: ISO ${photo.isoUsed}\n• Velocidad de Obturación: ${photo.shutterUsed}\n• Apertura del Diafragma: ${photo.apertureUsed}\n• Longitud Focal: ${photo.focalLength}\n• Estilo KDF: ${photo.styleApplied}\n• Capa de Profundidad AR: ${photo.arEffect}",
                                color = com.example.ui.theme.TextPureWhite,
                                fontSize = 9.5.sp,
                                lineHeight = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Card 3: Historial de Mejoras 4K
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CanvasDarkObsidiana),
                        border = BorderStroke(1.dp, GoldSilverBorderGradient)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = com.example.ui.theme.GoldHighShineSpecular,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                GoldSilverText("HISTORIAL DE MEJORAS IA 4K", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val historyArray = try {
                                JSONArray(photo.enhancementHistory)
                            } catch (_: Exception) {
                                JSONArray()
                            }
                            if (historyArray.length() == 0) {
                                Text(
                                    text = "Captura original pura sin procesar. Puedes optimizarla tocando 'Mejorar IA 4K'.",
                                    color = com.example.ui.theme.TextSilverGrey,
                                    fontSize = 9.5.sp
                                )
                            } else {
                                for (i in 0 until historyArray.length()) {
                                    val item = historyArray.optJSONObject(i) ?: continue
                                    val type = item.optString("type", "Mejora")
                                    val intensity = item.optString("intensity", "100%")
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "• $type ($intensity)", color = com.example.ui.theme.TextPureWhite, fontSize = 9.5.sp)
                                        Text(text = "✓ APLICADO", color = KdfAiEmeraldGreen, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Card 4: Geolocalización GPS
                    val locName = photo.locationName ?: (photo.city ?: "Sin ubicación")
                    if (photo.city != null || photo.locationName != null || photo.latitude != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CanvasDarkObsidiana),
                            border = BorderStroke(1.dp, SilverGoldBorderGradient)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.ChromeSpecularHighlight,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    SilverGoldText("METADATOS DE GEOLOCALIZACIÓN GPS", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val latStr = photo.latitude?.let { String.format(Locale.US, "%.4f° N", it) } ?: "N/D"
                                val lonStr = photo.longitude?.let { String.format(Locale.US, "%.4f° O", it) } ?: "N/D"
                                Text(
                                    text = "• Ubicación: $locName\n• Ciudad: ${photo.city ?: "N/D"}\n• Coordenadas: $latStr, $lonStr",
                                    color = com.example.ui.theme.TextPureWhite,
                                    fontSize = 9.5.sp,
                                    lineHeight = 14.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    // Card 5: Objetos y Análisis Semántico
                    if (!photo.aiAnalysis.isNullOrBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.CanvasDarkObsidiana),
                            border = BorderStroke(1.dp, GoldSilverBorderGradient)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                GoldSilverText("ANÁLISIS DE ESCENA GEMINI", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = photo.aiAnalysis ?: "",
                                    color = com.example.ui.theme.TextPureWhite,
                                    fontSize = 9.sp,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                loadedBitmap?.let { bmp ->
                                    onEnhancePhoto(bmp)
                                    selectedPhoto = null
                                }
                            },
                            enabled = loadedBitmap != null,
                            modifier = Modifier.weight(1f).testTag("gallery_enhance_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = com.example.ui.theme.PurpleRoyalMatte,
                                contentColor = com.example.ui.theme.GoldHighShineSpecular
                            ),
                            border = BorderStroke(1.dp, GoldSilverBorderGradient),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Mejorar 4K", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { onAnalyzeWithGemini(photo) },
                            modifier = Modifier.weight(1f).testTag("gallery_gemini_analysis_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SilverGoldBorderGradient),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.ChromeSpecularHighlight)
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Analizar IA", fontSize = 10.sp)
                        }

                        // Share Photo Intent button
                        IconButton(
                            onClick = {
                                try {
                                    val file = java.io.File(photo.filePath)
                                    if (!file.exists()) {
                                        Toast.makeText(context, "El archivo de imagen no existe en disco", Toast.LENGTH_SHORT).show()
                                        return@IconButton
                                    }
                                    val authority = "${context.packageName}.fileprovider"
                                    val uri = androidx.core.content.FileProvider.getUriForFile(context, authority, file)
                                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                        type = "image/*"
                                        putExtra(android.content.Intent.EXTRA_STREAM, uri)
                                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    val chooser = android.content.Intent.createChooser(shareIntent, "Compartir foto KDF")
                                    context.startActivity(chooser)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error al compartir: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("gallery_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Compartir Foto",
                                tint = KdfGoldPrimary
                            )
                        }

                        // Copy Metadata to Clipboard button
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val metadataText = """
                                    [Metadatos Foto KDF #${photo.id}]
                                    • Fecha: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(photo.timestamp))}
                                    • Escena: ${photo.sceneTag}
                                    • Estilo: ${photo.styleApplied}
                                    • ISO: ${photo.isoUsed} | Obturador: ${photo.shutterUsed}
                                    • Apertura: ${photo.apertureUsed} | Distancia: ${photo.focalLength}
                                    • Ratio: ${photo.aspectRatio}
                                    • Mejoras: ${photo.enhancementHistory}
                                    • Ubicación: ${photo.city ?: photo.locationName ?: "N/D"}
                                """.trimIndent()
                                clipboard.setPrimaryClip(ClipData.newPlainText("KDF Metadata", metadataText))
                                Toast.makeText(context, "Metadatos copiados al portapapeles", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("gallery_copy_metadata_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar Metadatos",
                                tint = com.example.ui.theme.GoldHighShineSpecular
                            )
                        }

                        IconButton(
                            onClick = {
                                onDeletePhoto(photo)
                                selectedPhoto = null
                            },
                            modifier = Modifier.testTag("gallery_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar de Room",
                                tint = Color.Red
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryStatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = com.example.ui.theme.GoldHighShineSpecular,
            fontSize = 7.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = com.example.ui.theme.TextPureWhite,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun GalleryGridItem(
    photo: PhotoEntity,
    showBadges: Boolean,
    isTwoColumnMode: Boolean,
    onLoadBitmap: suspend (PhotoEntity) -> Bitmap?,
    onClick: () -> Unit
) {
    var thumbnail by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(photo.id) {
        thumbnail = onLoadBitmap(photo)
    }

    Box(
        modifier = Modifier
            .aspectRatio(if (isTwoColumnMode) 0.85f else 1f)
            .clip(RoundedCornerShape(10.dp))
            .background(com.example.ui.theme.CanvasDarkObsidiana)
            .border(BorderStroke(1.1.dp, GoldSilverBorderGradient), RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("gallery_item_${photo.id}"),
        contentAlignment = Alignment.Center
    ) {
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail!!.asImageBitmap(),
                contentDescription = "Foto",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(
                color = KdfGoldPrimary,
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp
            )
        }

        // Overlay Metadata Badges if enabled in DataStore
        if (showBadges) {
            // Top-left: Location or Format badge
            val placeBadge = photo.city ?: photo.locationName
            if (!placeBadge.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp),
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0xD90A0614),
                    border = BorderStroke(0.6.dp, GoldSilverBorderGradient)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = com.example.ui.theme.GoldHighShineSpecular,
                            modifier = Modifier.size(9.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = placeBadge,
                            color = com.example.ui.theme.TextPureWhite,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Top-right: 4K Enhancement or Style badge
            if (photo.enhancementHistory != "[]") {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0xD9100826),
                    border = BorderStroke(0.7.dp, SilverGoldBorderGradient)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "Mejorada con IA",
                            tint = KdfAiNeonCyan,
                            modifier = Modifier.size(9.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "4K IA",
                            color = KdfAiNeonCyan,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Bottom: Scene Tag & EXIF info bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = Color(0xEB0A0614)
            ) {
                Column(modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = photo.sceneTag,
                            color = com.example.ui.theme.GoldHighShineSpecular,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "ISO ${photo.isoUsed}",
                            color = com.example.ui.theme.ChromeSpecularHighlight,
                            fontSize = 7.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (isTwoColumnMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = photo.styleApplied,
                                color = com.example.ui.theme.TextSilverGrey,
                                fontSize = 7.5.sp,
                                maxLines = 1
                            )
                            Text(
                                text = photo.shutterUsed,
                                color = com.example.ui.theme.TextSilverGrey,
                                fontSize = 7.5.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}
