package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArDepthEffect
import com.example.data.model.GenerativeStyle
import com.example.ui.theme.BimetallicSkeuomorphicIcon
import com.example.ui.theme.KdfGoldDark
import com.example.ui.theme.KdfGoldPrimary
import com.example.ui.theme.GoldSilverBorderGradient
import com.example.ui.theme.GoldSilverText
import com.example.ui.theme.goldSilverBorder
import com.example.ui.theme.KdfSilverBorderDark
import com.example.ui.theme.KdfSilverPrimary

@Composable
fun FilterSelectorSheet(
    activeStyle: GenerativeStyle,
    styleIntensity: Float,
    activeArEffect: ArDepthEffect,
    isPremium: Boolean,
    onSelectStyle: (GenerativeStyle) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onSelectArEffect: (ArDepthEffect) -> Unit,
    onOpenEnhancer: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { androidx.compose.runtime.mutableStateOf("TODOS") }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("filter_selector_sheet"),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = com.example.ui.theme.ObsidianGlassDeep,
        border = BorderStroke(1.5.dp, GoldSilverBorderGradient),
        shadowElevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Drag handle bimetálico Oro con Plata / Plata con Oro
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(com.example.ui.theme.BimetallicDividerGradient)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Header with Oro con Plata & Plata con Oro
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicSkeuomorphicIcon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        size = 36.dp,
                        isActive = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        GoldSilverText(
                            text = "ESTUDIO DE FILTROS & TEMAS KDF (${GenerativeStyle.values().size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        com.example.ui.theme.SilverGoldText(
                            text = "ACTIVO: ${activeStyle.title.uppercase()} • ORO CON PLATA & PLATA CON ORO",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_filters_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = com.example.ui.theme.TextPureWhite
                    )
                }
            }

            // Tab selector (Estilos Generativos vs Capas AR)
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = KdfGoldPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = if (selectedTab == 0) KdfGoldPrimary else com.example.ui.theme.ChromeSpecularHighlight,
                        height = 2.5.dp
                    )
                },
                divider = {}
            ) {

                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = if (selectedTab == 0) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.ChromeLiquidSilver,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Catálogo de Filtros (${GenerativeStyle.values().size})",
                                color = if (selectedTab == 0) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextPureWhite,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ViewInAr,
                                contentDescription = null,
                                tint = if (selectedTab == 1) com.example.ui.theme.ChromeSpecularHighlight else com.example.ui.theme.GoldYellowPolished,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Capas Profundidad AR",
                                color = if (selectedTab == 1) com.example.ui.theme.ChromeSpecularHighlight else com.example.ui.theme.TextPureWhite,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tab 0: Generative & Launch KDF Styles
            if (selectedTab == 0) {
                val categories = listOf(
                    "TODOS" to "Todos (${GenerativeStyle.values().size})",
                    "KDF Luxury" to "👑 Launch KDF Oro/Plata",
                    "Cinematográfico" to "🎬 Cine",
                    "Analógico & Film" to "🎞️ Analógico & Film",
                    "Retrato & Moda" to "✨ Retrato & Moda",
                    "Blanco & Negro" to "⚫ Blanco & Negro",
                    "Nocturno & Neón" to "🌌 Nocturno & Neón",
                    "Naturaleza & Paisaje" to "🌿 Naturaleza",
                    "TikTok Viral" to "🔥 Virales TikTok",
                    "Generativo" to "🎨 Arte",
                    "Sacro" to "🔱 Sacro",
                    "Óptico" to "📷 Óptico"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEachIndexed { idx, (catKey, catLabel) ->
                        val isCatSelected = selectedCategory == catKey
                        val useSilverGold = idx % 2 == 1
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isCatSelected) com.example.ui.theme.PurpleRoyalMatte else com.example.ui.theme.CanvasDarkObsidiana
                                )
                                .border(
                                    BorderStroke(
                                        if (isCatSelected) 1.6.dp else 0.9.dp,
                                        if (useSilverGold) com.example.ui.theme.SilverGoldBorderGradient else GoldSilverBorderGradient
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedCategory = catKey }
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = catLabel,
                                color = if (isCatSelected) com.example.ui.theme.GoldHighShineSpecular else com.example.ui.theme.TextPureWhite,
                                fontSize = 11.sp,
                                fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val filteredStyles = GenerativeStyle.values().filter {
                    selectedCategory == "TODOS" || it.category.equals(selectedCategory, ignoreCase = true)
                }

                // Split into 2 rows when there are more than 6 filters so browsing 50 filters is fast and ergonomic
                val topRowStyles = if (filteredStyles.size > 6) {
                    filteredStyles.filterIndexed { index, _ -> index % 2 == 0 }
                } else {
                    filteredStyles
                }
                val bottomRowStyles = if (filteredStyles.size > 6) {
                    filteredStyles.filterIndexed { index, _ -> index % 2 == 1 }
                } else {
                    emptyList()
                }

                val sharedScroll = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(sharedScroll),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        topRowStyles.forEachIndexed { index, style ->
                            FilterStyleCard(
                                style = style,
                                isSelected = style == activeStyle,
                                isSilverFirst = index % 2 == 1,
                                isPremiumUnlocked = isPremium,
                                onSelect = { onSelectStyle(style) }
                            )
                        }
                    }
                    if (bottomRowStyles.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            bottomRowStyles.forEachIndexed { index, style ->
                                FilterStyleCard(
                                    style = style,
                                    isSelected = style == activeStyle,
                                    isSilverFirst = index % 2 == 0,
                                    isPremiumUnlocked = isPremium,
                                    onSelect = { onSelectStyle(style) }
                                )
                            }
                        }
                    }
                }
            } else {

                // Tab 1: AR Depth Layers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArDepthEffect.values().forEachIndexed { idx, effect ->
                        val isSelected = effect == activeArEffect
                        val isSilverFirst = idx % 2 == 1
                        Card(
                            modifier = Modifier
                                .width(148.dp)
                                .clickable { onSelectArEffect(effect) }
                                .testTag("ar_${effect.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) com.example.ui.theme.PurpleImperialDeep else com.example.ui.theme.CanvasDarkObsidiana
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                brush = if (isSilverFirst) com.example.ui.theme.SilverGoldBorderGradient else GoldSilverBorderGradient
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "CAPA PROFUNDIDAD",
                                        color = if (isSilverFirst) com.example.ui.theme.ChromeSpecularHighlight else com.example.ui.theme.GoldHighShineSpecular,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = com.example.ui.theme.GoldHighShineSpecular,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = effect.title,
                                    color = com.example.ui.theme.TextPureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = effect.description,
                                    color = com.example.ui.theme.TextSilverGrey,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Control de Capas (Layer Intensity Slider)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = com.example.ui.theme.CanvasDarkObsidiana,
                border = BorderStroke(1.dp, GoldSilverBorderGradient)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = com.example.ui.theme.GoldHighShineSpecular,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Intensidad Óptica del Filtro",
                                color = com.example.ui.theme.TextPureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${(styleIntensity * 100).toInt()}% • ${if (styleIntensity < 0.3f) "Sutil" else if (styleIntensity < 0.75f) "Equilibrado" else "Máximo"}",
                            color = com.example.ui.theme.GoldHighShineSpecular,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Slider(
                        value = styleIntensity,
                        onValueChange = onIntensityChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = com.example.ui.theme.GoldHighShineSpecular,
                            activeTrackColor = KdfGoldPrimary,
                            inactiveTrackColor = KdfSilverPrimary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("layer_control_slider")
                    )
                }
            }

            if (onOpenEnhancer != null) {
                Spacer(modifier = Modifier.height(10.dp))
                com.example.ui.theme.HorologyWatchButton(
                    text = "✨ APLICAR MEJORAS ÓPTICAS 4K CON ESTE FILTRO",
                    onClick = onOpenEnhancer,
                    icon = Icons.Default.AutoAwesome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_enhancer_from_filters_button"),
                    isPrimary = true
                )
            }
        }
    }
}

@Composable
private fun FilterStyleCard(
    style: GenerativeStyle,
    isSelected: Boolean,
    isSilverFirst: Boolean,
    isPremiumUnlocked: Boolean,
    onSelect: () -> Unit
) {
    val (swatchPrimary, swatchSecondary) = remember(style) {
        com.example.data.processing.ImageFilterEngine.getStylePreviewSwatches(style)
    }

    Card(
        modifier = Modifier
            .width(156.dp)
            .clickable(enabled = !style.isPremium || isPremiumUnlocked) { onSelect() }
            .testTag("style_${style.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) com.example.ui.theme.PurpleImperialDeep else com.example.ui.theme.CanvasDarkObsidiana
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.1.dp,
            brush = if (isSilverFirst) com.example.ui.theme.SilverGoldBorderGradient else GoldSilverBorderGradient
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Orbe cromático de vista previa del filtro
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(swatchPrimary), Color(swatchSecondary))
                                )
                            )
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (isSilverFirst) com.example.ui.theme.SilverGoldBorderGradient else GoldSilverBorderGradient
                                ),
                                CircleShape
                            )
                    )
                    Text(
                        text = style.category.uppercase(),
                        color = if (isSilverFirst) com.example.ui.theme.ChromeSpecularHighlight else com.example.ui.theme.GoldHighShineSpecular,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
                if (style.isPremium && !isPremiumUnlocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Bloqueado",
                        tint = com.example.ui.theme.ChromeLiquidSilver,
                        modifier = Modifier.size(14.dp)
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = com.example.ui.theme.GoldHighShineSpecular,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            if (isSilverFirst) {
                com.example.ui.theme.SilverGoldText(
                    text = style.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            } else {
                GoldSilverText(
                    text = style.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = style.description,
                color = com.example.ui.theme.TextPureWhite.copy(alpha = 0.85f),
                fontSize = 9.sp,
                lineHeight = 11.sp,
                maxLines = 2
            )
        }
    }
}

