package com.example.musikplayer

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Start-Symbol der App. Jedes Symbol ist ein eigener Launcher-Eintrag (activity-alias im Manifest); es ist immer genau
 * einer aktiv. Naomi ist der Standard, das bisherige Symbol bleibt als "Klassisch" wählbar.
 */
enum class AppIcon(val alias: String) {
    NAOMI("com.example.musikplayer.LauncherNaomi"),
    CLASSIC("com.example.musikplayer.LauncherClassic")
}

private fun aliasName(ctx: Context, icon: AppIcon) = ComponentName(ctx.packageName, icon.alias)

/** Das gerade aktive Symbol; ohne ausdrückliche Wahl gilt Naomi */
fun currentAppIcon(ctx: Context): AppIcon {
    val state = ctx.packageManager.getComponentEnabledSetting(aliasName(ctx, AppIcon.CLASSIC))
    return if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) AppIcon.CLASSIC else AppIcon.NAOMI
}

/** Schaltet das Symbol um. Das neue wird zuerst aktiviert, damit die App nie ohne Launcher-Eintrag dasteht. */
fun setAppIcon(ctx: Context, icon: AppIcon) {
    if (currentAppIcon(ctx) == icon) return
    val pm = ctx.packageManager
    val other = if (icon == AppIcon.NAOMI) AppIcon.CLASSIC else AppIcon.NAOMI
    try {
        pm.setComponentEnabledSetting(aliasName(ctx, icon), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        pm.setComponentEnabledSetting(aliasName(ctx, other), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
    } catch (e: Exception) { /* Umschalten nicht möglich: das bisherige Symbol bleibt */ }
}
