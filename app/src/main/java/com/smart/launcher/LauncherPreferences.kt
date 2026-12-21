package com.smart.launcher

import android.content.Context

enum class IconShapeOption(val label: String, val cornerRadiusDp: Int) {
    ROUNDED("Rounded", 18),
    SQUIRCLE("Squircle", 28),
    CIRCLE("Circle", 50)
}

enum class IconThemeOption(val label: String) {
    DEFAULT("Default"),
    DARK_GLASS("Glass"),
    MONOCHROME("Mono")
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

    var iconTheme: IconThemeOption
        get() {
            val name = prefs.getString("icon_theme", IconThemeOption.DEFAULT.name)
            return runCatching { IconThemeOption.valueOf(name ?: IconThemeOption.DEFAULT.name) }
                .getOrDefault(IconThemeOption.DEFAULT)
        }
        set(value) = prefs.edit().putString("icon_theme", value.name).apply()

    var iconSizeDp: Float
        get() = prefs.getFloat("icon_size_dp", 48f)
        set(value) = prefs.edit().putFloat("icon_size_dp", value).apply()

    var showLabels: Boolean
        get() = prefs.getBoolean("show_labels", true)
        set(value) = prefs.edit().putBoolean("show_labels", value).apply()

    var labelSizeSp: Float
        get() = prefs.getFloat("label_size_sp", 11f)
        set(value) = prefs.edit().putFloat("label_size_sp", value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean("haptics_enabled", true)
        set(value) = prefs.edit().putBoolean("haptics_enabled", value).apply()

    fun getCustomLabel(packageName: String): String? {
        return prefs.getString("custom_label_$packageName", null)
    }

    fun setCustomLabel(packageName: String, label: String?) {
        if (label.isNullOrBlank()) {
            prefs.edit().remove("custom_label_$packageName").apply()
        } else {
            prefs.edit().putString("custom_label_$packageName", label.trim()).apply()
        }
    }
}
