package com.m3.designsystem.theme

import android.content.Context
import com.m3.designsystem.components.M3DarkChoice
import com.m3.designsystem.theme.palette.ReadYouPalette

/**
 * Mémorise la palette et le mode clair/sombre choisis dans les réglages d'apparence.
 *
 * [name] est le nom du fichier de préférences : chaque application passe le sien (la calculatrice garde `m3_calculator`,
 * ce qui conserve les choix déjà enregistrés). Les clés sont les mêmes pour toutes les applications.
 */
class M3AppearanceStore(context: Context, name: String = "m3_appearance") {
    private val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)

    /** Position de la palette (voir [ReadYouPalette]) ; la palette M3 par défaut. */
    fun themeIndex(): Int = prefs.getInt("theme_index", ReadYouPalette.M3)

    fun saveThemeIndex(index: Int) {
        prefs.edit().putInt("theme_index", index).apply()
    }

    /** [M3DarkChoice.SYSTEM] (suit le téléphone), [M3DarkChoice.LIGHT] ou [M3DarkChoice.DARK]. */
    fun darkChoice(): String = prefs.getString("dark_choice", M3DarkChoice.SYSTEM) ?: M3DarkChoice.SYSTEM

    fun saveDarkChoice(choice: String) {
        prefs.edit().putString("dark_choice", choice).apply()
    }
}
