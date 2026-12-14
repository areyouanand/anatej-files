package com.anatej.filemanager.core

import org.json.JSONObject

data class ThemeSettingsSnapshot(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: ClayAccent = ClayAccent.LAVENDER,
    val dynamicColor: Boolean = false,
    val amoledDark: Boolean = false,
    val highContrast: Boolean = false,
    val shadowDepth: ShadowDepth = ShadowDepth.BALANCED,
    val scheduleStartHour: Int = 22,
    val scheduleEndHour: Int = 7,
)

/** Portable JSON backup of the theme settings. */
object ThemeBackup {
    fun encode(snapshot: ThemeSettingsSnapshot): String = JSONObject()
        .put("version", 1)
        .put("themeMode", snapshot.themeMode.name)
        .put("accent", snapshot.accent.name)
        .put("dynamicColor", snapshot.dynamicColor)
        .put("amoledDark", snapshot.amoledDark)
        .put("highContrast", snapshot.highContrast)
        .put("shadowDepth", snapshot.shadowDepth.name)
        .put("scheduleStartHour", snapshot.scheduleStartHour.coerceIn(0, 23))
        .put("scheduleEndHour", snapshot.scheduleEndHour.coerceIn(0, 23))
        .toString()

    fun decode(raw: String): Result<ThemeSettingsSnapshot> = runCatching {
        val json = JSONObject(raw)
        ThemeSettingsSnapshot(
            themeMode = enumOr(json.optString("themeMode"), ThemeMode.SYSTEM),
            accent = enumOr(json.optString("accent"), ClayAccent.LAVENDER),
            dynamicColor = json.optBoolean("dynamicColor", false),
            amoledDark = json.optBoolean("amoledDark", false),
            highContrast = json.optBoolean("highContrast", false),
            shadowDepth = enumOr(json.optString("shadowDepth"), ShadowDepth.BALANCED),
            scheduleStartHour = json.optInt("scheduleStartHour", 22).coerceIn(0, 23),
            scheduleEndHour = json.optInt("scheduleEndHour", 7).coerceIn(0, 23),
        )
    }

    private inline fun <reified T : Enum<T>> enumOr(value: String, fallback: T): T =
        runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
}
