package com.onelinux.s24.ui.expressive

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.onelinux.s24.R

/** Light (default) / dark switch for the Material 3 Expressive sage-emerald theme; the choice is persisted. */
object ThemeController {
    private const val PREFS = "ui_prefs"
    private const val KEY_DARK = "dark_theme"

    fun isDark(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DARK, false)

    /** Call once at process start (Application.onCreate): light unless the user chose dark. */
    fun apply(context: Context) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark(context)) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO,
        )
    }

    /** Flips the theme, persists it and lets AppCompat recreate the visible activities. Returns the new "dark" state. */
    fun toggle(context: Context): Boolean {
        val dark = !isDark(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_DARK, dark).apply()
        apply(context)
        return dark
    }

    /** Icon of the action the button performs: moon while light (go dark), sun while dark (go light). */
    fun toggleIcon(context: Context): Int = if (isDark(context)) R.drawable.ic_sun else R.drawable.ic_moon
}
