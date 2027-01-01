package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "little_notes_settings")

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Daylight"),
    DARK("dark", "Evening"),
    ;

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val fontScale: Float = 1.0f,
    val defaultPaperStyle: String = "ruled",
    val editorFont: String = "serif", // "serif" (Lora) or "sans" (Plus Jakarta Sans)
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val DEFAULT_PAPER_STYLE = stringPreferencesKey("default_paper_style")
        val EDITOR_FONT = stringPreferencesKey("editor_font")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE]),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            defaultPaperStyle = prefs[Keys.DEFAULT_PAPER_STYLE] ?: "ruled",
            editorFont = prefs[Keys.EDITOR_FONT] ?: "serif",
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setFontScale(scale: Float) {
        context.settingsDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setDefaultPaperStyle(style: String) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_PAPER_STYLE] = style }
    }

    suspend fun setEditorFont(font: String) {
        context.settingsDataStore.edit { it[Keys.EDITOR_FONT] = font }
    }
}
