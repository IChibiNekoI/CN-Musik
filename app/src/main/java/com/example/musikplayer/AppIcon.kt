package com.example.musikplayer

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Start-Symbol der App: Naomi ist der Standard, das bisherige Symbol bleibt als "Klassisch" wählbar. */
enum class AppIcon { NAOMI, CLASSIC }

/** Name unter dem Symbol auf dem Startbildschirm: Naomi (Standard) oder "Musik"/"Music". */
enum class AppName { NAOMI, MUSIC }

/**
 * Jede Kombination aus Symbol und Name ist ein eigener Launcher-Eintrag (activity-alias im Manifest);
 * es ist immer genau einer aktiv. Standard: Naomi-Symbol mit dem Namen Naomi.
 */
private const val PKG = "com.example.musikplayer"

private fun aliasOf(icon: AppIcon, name: AppName): String = when (icon to name) {
    AppIcon.NAOMI to AppName.NAOMI -> "$PKG.LauncherNaomi"
    AppIcon.CLASSIC to AppName.NAOMI -> "$PKG.LauncherClassic"
    AppIcon.NAOMI to AppName.MUSIC -> "$PKG.LauncherNaomiMusic"
    else -> "$PKG.LauncherClassicMusic"
}

private fun component(ctx: Context, icon: AppIcon, name: AppName) =
    ComponentName(ctx.packageName, aliasOf(icon, name))

private val ALL = AppIcon.values().flatMap { i -> AppName.values().map { n -> i to n } }

/** Das gerade aktive Paar; ohne ausdrückliche Wahl gilt Naomi mit dem Namen Naomi */
private fun currentLauncher(ctx: Context): Pair<AppIcon, AppName> {
    val pm = ctx.packageManager
    return ALL.firstOrNull { (i, n) ->
        !(i == AppIcon.NAOMI && n == AppName.NAOMI) &&
            pm.getComponentEnabledSetting(component(ctx, i, n)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    } ?: (AppIcon.NAOMI to AppName.NAOMI)
}

fun currentAppIcon(ctx: Context): AppIcon = currentLauncher(ctx).first

fun currentAppName(ctx: Context): AppName = currentLauncher(ctx).second

/** Schaltet um. Der neue Eintrag wird zuerst aktiviert, damit die App nie ohne Launcher-Eintrag dasteht. */
private fun setLauncher(ctx: Context, icon: AppIcon, name: AppName) {
    if (currentLauncher(ctx) == (icon to name)) return
    val pm = ctx.packageManager
    try {
        pm.setComponentEnabledSetting(component(ctx, icon, name), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        ALL.filter { it != (icon to name) }.forEach { (i, n) ->
            pm.setComponentEnabledSetting(component(ctx, i, n), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
    } catch (e: Exception) { /* Umschalten nicht möglich: der bisherige Eintrag bleibt */ }
}

fun setAppIcon(ctx: Context, icon: AppIcon) = setLauncher(ctx, icon, currentAppName(ctx))

fun setAppName(ctx: Context, name: AppName) = setLauncher(ctx, currentAppIcon(ctx), name)
