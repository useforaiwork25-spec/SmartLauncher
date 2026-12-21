package com.smart.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class DrawerMode {
    DEFAULT, SMART_BETA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerSettingsScreen(
    selectedMode: DrawerMode,
    onModeSelected: (DrawerMode) -> Unit,
    selectedShape: IconShapeOption,
    onShapeSelected: (IconShapeOption) -> Unit,
    selectedTheme: IconThemeOption,
    onThemeSelected: (IconThemeOption) -> Unit,
    iconSizeDp: Float,
    onIconSizeChange: (Float) -> Unit,
    showLabels: Boolean,
    onShowLabelsChange: (Boolean) -> Unit,
    labelSizeSp: Float,
    onLabelSizeChange: (Float) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsChange: (Boolean) -> Unit,
    hiddenApps: List<AppItem>,
    onUnhideApp: (AppItem) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("Launcher settings", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // 1. App Drawer Layout
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "App drawer layout",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DrawerOptionCard(
                            title = "Default",
                            subtitle = "Alphabetical grid",
                            isSelected = selectedMode == DrawerMode.DEFAULT,
                            onClick = { onModeSelected(DrawerMode.DEFAULT) },
                            modifier = Modifier.weight(1f)
                        )
                        DrawerOptionCard(
                            title = "Smart (Beta)",
                            subtitle = "Category cards",
                            isSelected = selectedMode == DrawerMode.SMART_BETA,
                            onClick = { onModeSelected(DrawerMode.SMART_BETA) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Icon Theme, Shape & Size
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF141414))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Icon theme",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconThemeOption.entries.forEach { theme ->
                            val isSelected = selectedTheme == theme
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color.White else Color(0xFF242424))
                                    .clickable { onThemeSelected(theme) }
                                    .padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = theme.label,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Text(
                        text = "Icon shape",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconShapeOption.entries.forEach { shape ->
                            val isSelected = selectedShape == shape
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color.White else Color(0xFF242424))
                                    .clickable { onShapeSelected(shape) }
                                    .padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = shape.label,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Text(
                        text = "Icon size: ${iconSizeDp.toInt()} dp",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Slider(
                        value = iconSizeDp,
                        onValueChange = onIconSizeChange,
                        valueRange = 36f..60f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color(0xFF333333)
                        )
                    )
                }
            }

            // 3. Labels & Haptic Feedback
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF141414))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Show app labels", color = Color.White, fontSize = 15.sp)
                        Switch(
                            checked = showLabels,
                            onCheckedChange = onShowLabelsChange
                        )
                    }

                    if (showLabels) {
                        Text(
                            text = "Label size: ${labelSizeSp.toInt()} sp",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Slider(
                            value = labelSizeSp,
                            onValueChange = onLabelSizeChange,
                            valueRange = 9f..16f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color(0xFF333333)
                            )
                        )
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Haptic feedback", color = Color.White, fontSize = 15.sp)
                        Switch(
                            checked = hapticsEnabled,
                            onCheckedChange = onHapticsChange
                        )
                    }
                }
            }

            // 4. Hidden Apps Section
            item {
                Text(
                    text = "Hidden apps (${hiddenApps.size})",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (hiddenApps.isEmpty()) {
                item {
                    Text(
                        text = "Koi bhi app hidden nahi hai. Kisi app par long-press karke Hide karein.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp
                    )
                }
            } else {
                items(hiddenApps, key = { it.packageName }) { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF161616))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        DrawableImage(
                            drawable = app.icon,
                            iconTheme = selectedTheme,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(selectedShape.cornerRadiusDp.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.label,
                            color = Color.White,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onUnhideApp(app) }) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Unhide",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerOptionCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Color.White else Color(0xFF2C2C2C)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF141414))
            .border(width = 1.5.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp
        )
    }
}
