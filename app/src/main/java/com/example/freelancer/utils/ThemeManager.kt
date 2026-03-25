package com.example.freelancer.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

/**
 * Manages theme preferences for the app
 * Supports Light, Dark, and System Default themes
 */
object ThemeManager {
    
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME = "selected_theme"
    
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"
    const val THEME_SYSTEM = "system"
    
    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Save theme preference
     */
    fun saveTheme(context: Context, theme: String) {
        getPreferences(context).edit().putString(KEY_THEME, theme).apply()
    }
    
    /**
     * Get saved theme preference
     */
    fun getSavedTheme(context: Context): String {
        return getPreferences(context).getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM
    }
    
    /**
     * Apply theme to the app
     */
    fun applyTheme(theme: String) {
        when (theme) {
            THEME_LIGHT -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            THEME_DARK -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            THEME_SYSTEM -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
    
    /**
     * Apply saved theme from preferences
     */
    fun applySavedTheme(context: Context) {
        val savedTheme = getSavedTheme(context)
        applyTheme(savedTheme)
    }
    
    /**
     * Get theme display name
     */
    fun getThemeDisplayName(theme: String): String {
        return when (theme) {
            THEME_LIGHT -> "Light Mode"
            THEME_DARK -> "Dark Mode"
            THEME_SYSTEM -> "System Default"
            else -> "System Default"
        }
    }
}
