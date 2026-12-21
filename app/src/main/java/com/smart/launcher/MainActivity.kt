package com.smart.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val allApps = getInstalledApps(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color.Black)) {
                var isDrawerOpen by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }
                var selectedDrawerMode by remember { mutableStateOf(DrawerMode.SMART_BETA) }
                var hiddenPackages by remember { mutableStateOf(setOf<String>()) }
                var homePackages by remember {
                    mutableStateOf(allApps.take(16).map { it.packageName })
                }
                var selectedAppForMenu by remember { mutableStateOf<AppItem?>(null) }

                val visibleApps = remember(allApps, hiddenPackages) {
                    allApps.filter { !hiddenPackages.contains(it.packageName) }
                }
                val homeApps = remember(visibleApps, homePackages) {
                    homePackages.mapNotNull { pkg -> visibleApps.find { it.packageName == pkg } }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (!showSettings && selectedAppForMenu == null) {
                                    if (dragAmount < -25) isDrawerOpen = true
                                    if (dragAmount > 25) isDrawerOpen = false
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
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0xFF1F1F1F))
                                        .combinedClickable(
                                            onClick = { launchApp(this@MainActivity, app.packageName) },
                                            onLongClick = { selectedAppForMenu = app }
                                        )
                                ) {
                                    DrawableImage(app.icon, Modifier.size(48.dp))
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
                            onOpenSettings = { showSettings = true },
                            onAppLongClick = { app -> selectedAppForMenu = app }
                        )
                    }

                    // Drawer Settings Screen
                    AnimatedVisibility(
                        visible = showSettings,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it })
                    ) {
                        DrawerSettingsScreen(
                            selectedMode = selectedDrawerMode,
                            onModeSelected = { selectedDrawerMode = it },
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
                                hiddenPackages = hiddenPackages + item.packageName
                            }
                        )
                    }
                }
            }
        }
    }
}
