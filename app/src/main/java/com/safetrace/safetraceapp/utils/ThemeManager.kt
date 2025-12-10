package com.safetrace.safetraceapp.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object ThemeManager {
    private const val THEME_PREFS = "theme_prefs"
    private const val DARK_MODE_KEY = "dark_mode"

    fun isDarkModeEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(THEME_PREFS, Context.MODE_PRIVATE)
        return prefs.getBoolean(DARK_MODE_KEY, false)
    }

    fun setDarkMode(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(THEME_PREFS, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(DARK_MODE_KEY, enabled).apply()
        
        // Apply theme immediately
        if (enabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    fun toggleDarkMode(context: Context) {
        val currentMode = isDarkModeEnabled(context)
        setDarkMode(context, !currentMode)
    }
}
