package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kabar_linggau_prefs")

enum class ThemePreference(val value: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromValue(value: String?): ThemePreference =
            entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}

class UserPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val READER_LARGE_TEXT = booleanPreferencesKey("reader_large_text")
    }

    val themePreference: Flow<ThemePreference> = context.dataStore.data.map { prefs ->
        ThemePreference.fromValue(prefs[Keys.THEME_MODE])
    }

    val readerLargeText: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.READER_LARGE_TEXT] ?: false
    }

    suspend fun setThemePreference(mode: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.value
        }
    }

    suspend fun setReaderLargeText(large: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.READER_LARGE_TEXT] = large
        }
    }
}
