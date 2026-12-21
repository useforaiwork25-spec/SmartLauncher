package com.smart.launcher

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    @SuppressLint("WrongConstant")
    private fun expandNotificationShade() {
        runCatching {
            val service = getSystemService("statusbar")
            val statusbarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusbarManager.getMethod("expandNotificationsPanel")
            expand.invoke(service)
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)

        val prefs = LauncherPreferences(this)
        val allApps = getInstalledApps(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color.Transparent)) {
                val haptic = LocalHapticFeedback.current

                var isDrawerOpen by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                var selectedDrawerMode by remember { mutableStateOf(prefs.drawerMode) }
                var selectedIconShape by remember { mutableStateOf(prefs.iconShape) }
                var selectedIconTheme by remember { mutableStateOf(prefs.iconTheme) }
                var iconSizeDp by remember { mutableFloatStateOf(prefs.iconSizeDp) }
                var showLabels by remember { mutableStateOf(prefs.showLabels) }
                var labelSizeSp by remember { mutableFloatStateOf(prefs.labelSizeSp) }
                var hapticsEnabled by remember { mutableStateOf(prefs.hapticsEnabled) }
                var hiddenPackages by remember { mutableStateOf(prefs.hiddenPackages) }
                var labelVersion by remember { mutableIntStateOf(0) }
                var homePackages by remember {
                    mutableStateOf(allApps.take(12).map { it.packageName })
                }
                var selectedAppForMenu by remember { mutableStateOf<AppItem?>(null) }

                val getDisplayLabel: (AppItem) -> String = { app ->
                    val unused = labelVersion
                    prefs.getCustomLabel(app.packageName) ?: app.label
                }

                val visibleApps = remember(allApps, hiddenPackages) {
                    allApps.filter { !hiddenPackages.contains(it.packageName) }
                }
                val hiddenApps = remember(allApps, hiddenPackages) {
                    allApps.filter { hiddenPackages.contains(it.packageName) }
                }
                val homeApps = remember(visibleApps, homePackages) {
                    homePackages.mapNotNull { pkg -> visibleApps.find { it.packageName == pkg } }
                }
                val dockApps = remember(visibleApps) {
                    visibleApps.take(4)
                }

                val nestedScrollConnection = remember(hapticsEnabled, isDrawerOpen, showSettings) {
                    object : NestedScrollConnection {
                        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                            if (!showSettings && selectedAppForMenu == null && !isDrawerOpen) {
                                if (available.y < -18f) {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isDrawerOpen = true
                                    return available
                                } else if (available.y > 18f) {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    expandNotificationShade()
                                    return available
                                }
                            }
                            return Offset.Zero
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent)
                        .nestedScroll(nestedScrollConnection)
                        .pointerInput(isDrawerOpen, showSettings, hapticsEnabled) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (!showSettings && selectedAppForMenu == null) {
                                    if (dragAmount < -18f) {
                                        if (!isDrawerOpen && hapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        isDrawerOpen = true
                                    }
                                    if (dragAmount > 18f) {
                                        if (hapticsEnabled) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        if (isDrawerOpen) isDrawerOpen = false
                                        else expandNotificationShade()
                                    }
                                }
                            }
                        }
                ) {
                    // Home Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 28.dp)
                    ) {
                        QuickTogglePills()
                        Spacer(modifier = Modifier.weight(1f))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(homeApps, key = { it.packageName }) { app ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                        .combinedClickable(
                                            onClick = {
                                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                launchApp(this@MainActivity, app.packageName)
                                            },
                                            onLongClick = {
                                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selectedAppForMenu = app
                                            }
                                        )
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size((iconSizeDp + 10f).dp)
                                            .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                            .background(
                                                if (selectedIconTheme == IconThemeOption.DARK_GLASS) Color(0x661F1F1F)
                                                else Color(0xB31F1F1F)
                                            )
                                    ) {
                                        DrawableImage(
                                            drawable = app.icon,
                                            iconTheme = selectedIconTheme,
                                            modifier = Modifier
                                                .size(iconSizeDp.dp)
                                                .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                        )
                                    }
                                    if (showLabels) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = getDisplayLabel(app),
                                            color = Color.White,
                                            fontSize = labelSizeSp.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Drawer Handle Arrow
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isDrawerOpen = true
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Open App Drawer",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // Frosted Glass Bottom Dock
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color(0x99161616))
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            dockApps.forEach { app ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                        .combinedClickable(
                                            onClick = {
                                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                launchApp(this@MainActivity, app.packageName)
                                            },
                                            onLongClick = {
                                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selectedAppForMenu = app
                                            }
                                        )
                                ) {
                                    DrawableImage(
                                        drawable = app.icon,
                                        iconTheme = selectedIconTheme,
                                        modifier = Modifier
                                            .size(iconSizeDp.dp)
                                            .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                    )
                                }
                            }
                        }
                    }

                    // Slide-Up Smart App Drawer (Spring Animation)
                    AnimatedVisibility(
                        visible = isDrawerOpen,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                        ) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        SmartAppDrawer(
                            apps = visibleApps,
                            drawerMode = selectedDrawerMode,
                            iconShape = selectedIconShape,
                            iconTheme = selectedIconTheme,
                            iconSizeDp = iconSizeDp,
                            showLabels = showLabels,
                            labelSizeSp = labelSizeSp,
                            hapticsEnabled = hapticsEnabled,
                            labelProvider = getDisplayLabel,
                            onOpenSettings = { showSettings = true },
                            onAppLongClick = { app -> selectedAppForMenu = app }
                        )
                    }

                    // Settings Screen
                    AnimatedVisibility(
                        visible = showSettings,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        DrawerSettingsScreen(
                            selectedMode = selectedDrawerMode,
                            onModeSelected = {
                                selectedDrawerMode = it
                                prefs.drawerMode = it
                            },
                            selectedShape = selectedIconShape,
                            onShapeSelected = {
                                selectedIconShape = it
                                prefs.iconShape = it
                            },
                            selectedTheme = selectedIconTheme,
                            onThemeSelected = {
                                selectedIconTheme = it
                                prefs.iconTheme = it
                            },
                            iconSizeDp = iconSizeDp,
                            onIconSizeChange = {
                                iconSizeDp = it
                                prefs.iconSizeDp = it
                            },
                            showLabels = showLabels,
                            onShowLabelsChange = {
                                showLabels = it
                                prefs.showLabels = it
                            },
                            labelSizeSp = labelSizeSp,
                            onLabelSizeChange = {
                                labelSizeSp = it
                                prefs.labelSizeSp = it
                            },
                            hapticsEnabled = hapticsEnabled,
                            onHapticsChange = {
                                hapticsEnabled = it
                                prefs.hapticsEnabled = it
                            },
                            hiddenApps = hiddenApps,
                            onUnhideApp = { app ->
                                val updated = hiddenPackages - app.packageName
                                hiddenPackages = updated
                                prefs.hiddenPackages = updated
                            },
                            onBack = { showSettings = false }
                        )
                    }

                    // Long-Press Context Menu
                    selectedAppForMenu?.let { app ->
                        AppContextMenuDialog(
                            app = app,
                            displayLabel = getDisplayLabel(app),
                            context = this@MainActivity,
                            onDismiss = { selectedAppForMenu = null },
                            onAddToHome = { item ->
                                if (!homePackages.contains(item.packageName)) {
                                    homePackages = homePackages + item.packageName
                                }
                            },
                            onRenameApp = { item, newName ->
                                prefs.setCustomLabel(item.packageName, newName)
                                labelVersion++
                            },
                            onHideApp = { item ->
                                val updated = hiddenPackages + item.packageName
                                hiddenPackages = updated
                                prefs.hiddenPackages = updated
                            }
                        )
                    }
                }
            }
        }
    }
}
