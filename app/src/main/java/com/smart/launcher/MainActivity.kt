package com.smart.launcher

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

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
                var isDrawerOpen by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                var selectedDrawerMode by remember { mutableStateOf(prefs.drawerMode) }
                var selectedIconShape by remember { mutableStateOf(prefs.iconShape) }
                var iconSizeDp by remember { mutableFloatStateOf(prefs.iconSizeDp) }
                var hiddenPackages by remember { mutableStateOf(prefs.hiddenPackages) }
                var homePackages by remember {
                    mutableStateOf(allApps.take(12).map { it.packageName })
                }
                var selectedAppForMenu by remember { mutableStateOf<AppItem?>(null) }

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

                // Grid ke upar se swipe karne par bhi drawer khulega
                val nestedScrollConnection = remember {
                    object : NestedScrollConnection {
                        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                            if (!showSettings && selectedAppForMenu == null && !isDrawerOpen) {
                                if (available.y < -18f) {
                                    isDrawerOpen = true
                                    return available
                                } else if (available.y > 18f) {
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
                        .pointerInput(isDrawerOpen, showSettings) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (!showSettings && selectedAppForMenu == null) {
                                    if (dragAmount < -18f) isDrawerOpen = true
                                    if (dragAmount > 18f) {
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
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                        .background(Color(0xB31F1F1F))
                                        .combinedClickable(
                                            onClick = { launchApp(this@MainActivity, app.packageName) },
                                            onLongClick = { selectedAppForMenu = app }
                                        )
                                ) {
                                    DrawableImage(
                                        drawable = app.icon,
                                        modifier = Modifier
                                            .size(iconSizeDp.dp)
                                            .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                    )
                                }
                            }
                        }

                        // Chhota Drawer Handle Arrow (Tap ya Swipe Up dono se khulega)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDrawerOpen = true }
                                .padding(vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Open App Drawer",
                                tint = Color.White.copy(alpha = 0.8f),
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
                                            onClick = { launchApp(this@MainActivity, app.packageName) },
                                            onLongClick = { selectedAppForMenu = app }
                                        )
                                ) {
                                    DrawableImage(
                                        drawable = app.icon,
                                        modifier = Modifier
                                            .size(iconSizeDp.dp)
                                            .clip(RoundedCornerShape(selectedIconShape.cornerRadiusDp.dp))
                                    )
                                }
                            }
                        }
                    }

                    // Slide-Up Smart App Drawer
                    AnimatedVisibility(
                        visible = isDrawerOpen,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
                    ) {
                        SmartAppDrawer(
                            apps = visibleApps,
                            drawerMode = selectedDrawerMode,
                            iconShape = selectedIconShape,
                            iconSizeDp = iconSizeDp,
                            onOpenSettings = { showSettings = true },
                            onAppLongClick = { app -> selectedAppForMenu = app }
                        )
                    }

                    // Settings Screen
                    AnimatedVisibility(
                        visible = showSettings,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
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
                            iconSizeDp = iconSizeDp,
                            onIconSizeChange = {
                                iconSizeDp = it
                                prefs.iconSizeDp = it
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
                            context = this@MainActivity,
                            onDismiss = { selectedAppForMenu = null },
                            onAddToHome = { item ->
                                if (!homePackages.contains(item.packageName)) {
                                    homePackages = homePackages + item.packageName
                                }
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
