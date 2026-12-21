package com.smart.launcher

import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun SmartAppDrawer(
    apps: List<AppItem>,
    drawerMode: DrawerMode,
    iconShape: IconShapeOption,
    iconTheme: IconThemeOption,
    iconSizeDp: Float,
    showLabels: Boolean,
    labelSizeSp: Float,
    hapticsEnabled: Boolean,
    labelProvider: (AppItem) -> String,
    onOpenSettings: () -> Unit,
    onAppLongClick: (AppItem) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) apps
        else apps.filter { labelProvider(it).contains(searchQuery, ignoreCase = true) }
    }

    val groupedApps = remember(filteredApps) {
        filteredApps.groupBy { it.category }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6000000))
    ) {
        if (filteredApps.isEmpty() && searchQuery.isNotBlank()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    color = Color(0xFF1F1F1F),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .clickable {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val url = "https://www.google.com/search?q=${Uri.encode(searchQuery)}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Search \"$searchQuery\" on Google",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else if (drawerMode == DrawerMode.SMART_BETA) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 24.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(groupedApps.entries.toList()) { (categoryName, categoryApps) ->
                    CategoryCard(
                        title = categoryName,
                        apps = categoryApps,
                        iconShape = iconShape,
                        iconTheme = iconTheme,
                        iconSizeDp = iconSizeDp,
                        onAppClick = { pkg ->
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            launchApp(context, pkg)
                        },
                        onAppLongClick = { app ->
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAppLongClick(app)
                        }
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    DefaultAppGridItem(
                        app = app,
                        displayLabel = labelProvider(app),
                        iconShape = iconShape,
                        iconTheme = iconTheme,
                        iconSizeDp = iconSizeDp,
                        showLabels = showLabels,
                        labelSizeSp = labelSizeSp,
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            launchApp(context, app.packageName)
                        },
                        onLongClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAppLongClick(app)
                        }
                    )
                }
            }
        }

        // Bottom Search Bar
        Surface(
            color = Color(0xFF1A1A1A),
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .height(54.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.White.copy(alpha = 0.7f)
                )
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search apps or web...", color = Color.White.copy(alpha = 0.6f)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSettings()
                }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Settings",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DefaultAppGridItem(
    app: AppItem,
    displayLabel: String,
    iconShape: IconShapeOption,
    iconTheme: IconThemeOption,
    iconSizeDp: Float,
    showLabels: Boolean,
    labelSizeSp: Float,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp)
    ) {
        DrawableImage(
            drawable = app.icon,
            iconTheme = iconTheme,
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(RoundedCornerShape(iconShape.cornerRadiusDp.dp))
        )
        if (showLabels) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = displayLabel,
                color = Color.White,
                fontSize = labelSizeSp.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CategoryCard(
    title: String,
    apps: List<AppItem>,
    iconShape: IconShapeOption,
    iconTheme: IconThemeOption,
    iconSizeDp: Float,
    onAppClick: (String) -> Unit,
    onAppLongClick: (AppItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF161616))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                AppSlot(apps.getOrNull(0), iconShape, iconTheme, iconSizeDp, Modifier.weight(1f), onAppClick, onAppLongClick)
                AppSlot(apps.getOrNull(1), iconShape, iconTheme, iconSizeDp, Modifier.weight(1f), onAppClick, onAppLongClick)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                AppSlot(apps.getOrNull(2), iconShape, iconTheme, iconSizeDp, Modifier.weight(1f), onAppClick, onAppLongClick)
                if (apps.size > 4) {
                    MiniGridSlot(
                        miniApps = apps.subList(3, minOf(7, apps.size)),
                        iconTheme = iconTheme,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    AppSlot(apps.getOrNull(3), iconShape, iconTheme, iconSizeDp, Modifier.weight(1f), onAppClick, onAppLongClick)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppSlot(
    app: AppItem?,
    iconShape: IconShapeOption,
    iconTheme: IconThemeOption,
    iconSizeDp: Float,
    modifier: Modifier = Modifier,
    onAppClick: (String) -> Unit,
    onAppLongClick: (AppItem) -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(iconShape.cornerRadiusDp.dp))
            .background(if (app != null) Color(0xFF2B2B2B) else Color.Transparent)
            .combinedClickable(
                enabled = app != null,
                onClick = { app?.let { onAppClick(it.packageName) } },
                onLongClick = { app?.let { onAppLongClick(it) } }
            )
    ) {
        app?.let {
            DrawableImage(
                drawable = it.icon,
                iconTheme = iconTheme,
                modifier = Modifier
                    .size((iconSizeDp * 0.9f).dp)
                    .clip(RoundedCornerShape(iconShape.cornerRadiusDp.dp))
            )
        }
    }
}

@Composable
fun MiniGridSlot(
    miniApps: List<AppItem>,
    iconTheme: IconThemeOption,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).padding(2.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            miniApps.getOrNull(0)?.let {
                DrawableImage(it.icon, iconTheme, Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(8.dp)))
            }
            miniApps.getOrNull(1)?.let {
                DrawableImage(it.icon, iconTheme, Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(8.dp)))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            miniApps.getOrNull(2)?.let {
                DrawableImage(it.icon, iconTheme, Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(8.dp)))
            }
            miniApps.getOrNull(3)?.let {
                DrawableImage(it.icon, iconTheme, Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(8.dp)))
            }
        }
    }
}

@Composable
fun DrawableImage(
    drawable: Drawable,
    iconTheme: IconThemeOption = IconThemeOption.DEFAULT,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(drawable) { drawable.toBitmap().asImageBitmap() }

    if (iconTheme == IconThemeOption.DARK_GLASS) {
        val glassFilter = remember {
            val matrix = ColorMatrix().apply { setToSaturation(0f) }
            ColorFilter.colorMatrix(matrix)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.35f)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(6.dp)
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                colorFilter = glassFilter,
                alpha = 0.90f,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        val colorFilter = remember(iconTheme) {
            when (iconTheme) {
                IconThemeOption.DEFAULT -> null
                IconThemeOption.MONOCHROME -> ColorFilter.colorMatrix(
                    ColorMatrix().apply { setToSaturation(0f) }
                )
                else -> null
            }
        }
        Image(
            bitmap = bitmap,
            contentDescription = null,
            colorFilter = colorFilter,
            modifier = modifier
        )
    }
}
