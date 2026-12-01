package com.m3.calculator

import android.content.Context
import com.m3.designsystem.theme.palette.ReadYouPalette

/** Conserve la palette de couleurs et le mode clair/sombre choisis. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("m3_calculator", Context.MODE_PRIVATE)

    /** Position de la palette (voir [ReadYouPalette]) ; la palette M3 par défaut. */
    fun themeIndex(): Int = prefs.getInt("theme_index", ReadYouPalette.M3)

    fun saveThemeIndex(index: Int) {
        prefs.edit().putInt("theme_index", index).apply()
    }

    /** « system » (suit le téléphone), « light » ou « dark ». */
    fun darkChoice(): String = prefs.getString("dark_choice", "system") ?: "system"

    fun saveDarkChoice(choice: String) {
        prefs.edit().putString("dark_choice", choice).apply()
    }
}
