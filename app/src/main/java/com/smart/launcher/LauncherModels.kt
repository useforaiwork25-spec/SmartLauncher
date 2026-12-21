package com.smart.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable
import android.os.Build

data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable,
    val category: String
)

fun getInstalledApps(context: Context): List<AppItem> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    val resolveInfos = pm.queryIntentActivities(intent, 0)

    return resolveInfos.mapNotNull { info ->
        val pkg = info.activityInfo.packageName
        if (pkg == context.packageName) return@mapNotNull null

        val appInfo = info.activityInfo.applicationInfo
        val category = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_SOCIAL -> "Social"
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivity"
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_GAME -> "Entertainment"
                ApplicationInfo.CATEGORY_IMAGE -> "Multimedia Tools"
                ApplicationInfo.CATEGORY_NEWS -> "News & Reading"
                ApplicationInfo.CATEGORY_MAPS -> "Travel"
                else -> "Utilities"
            }
        } else {
            "Utilities"
        }

        AppItem(
            label = info.loadLabel(pm).toString(),
            packageName = pkg,
            icon = info.loadIcon(pm),
            category = category
        )
    }.sortedBy { it.label.lowercase() }
}

fun launchApp(context: Context, packageName: String) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
    if (launchIntent != null) {
        context.startActivity(launchIntent)
    }
}
