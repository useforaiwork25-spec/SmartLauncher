package com.smart.launcher

import android.content.Context

enum class IconShapeOption(val label: String, val cornerRadiusDp: Int) {
    ROUNDED("Rounded", 18),
    SQUIRCLE("Squircle", 28),
    CIRCLE("Circle", 50)
}

class LauncherPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("smart_launcher_prefs", Context.MODE_PRIVATE)

    var drawerMode: DrawerMode
        get() {
            val name = prefs.getString("drawer_mode", DrawerMode.SMART_BETA.name)
            return runCatching { DrawerMode.valueOf(name ?: DrawerMode.SMART_BETA.name) }
                .getOrDefault(DrawerMode.SMART_BETA)
        }
        set(value) = prefs.edit().putString("drawer_mode", value.name).apply()

    var hiddenPackages: Set<String>
        get() = prefs.getStringSet("hidden_packages", emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet("hidden_packages", value).apply()

    var iconShape: IconShapeOption
        get() {
            val name = prefs.getString("icon_shape", IconShapeOption.ROUNDED.name)
            return runCatching { IconShapeOption.valueOf(name ?: IconShapeOption.ROUNDED.name) }
                .getOrDefault(IconShapeOption.ROUNDED)
        }
        set(value) = prefs.edit().putString("icon_shape", value.name).apply()

    var iconSizeDp: Float
        get() = prefs.getFloat("icon_size_dp", 48f)
        set(value) = prefs.edit().putFloat("icon_size_dp", value).apply()
}
