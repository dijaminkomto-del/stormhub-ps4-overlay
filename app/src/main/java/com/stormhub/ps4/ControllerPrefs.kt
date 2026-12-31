package com.stormhub.ps4

import android.content.Context

object ControllerPrefs {
    private const val PREFS_NAME = "stormhub_ps4_prefs"
    private const val KEY_ALPHA = "overlay_alpha"
    private const val KEY_SCALE = "button_scale"
    private const val KEY_PRESET = "storm_preset"

    fun getAlpha(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_ALPHA, 0.78f)

    fun setAlpha(context: Context, value: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_ALPHA, value.coerceIn(0.25f, 1.0f))
            .apply()
    }

    fun getScale(context: Context): Float =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_SCALE, 1.0f)

    fun setScale(context: Context, value: Float) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_SCALE, value.coerceIn(0.75f, 1.35f))
            .apply()
    }

    fun getPreset(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PRESET, "PS4 Storm Default") ?: "PS4 Storm Default"

    fun setPreset(context: Context, preset: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PRESET, preset)
            .apply()
    }
}
