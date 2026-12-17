package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.creatorPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "creator_preferences"
)

class PreferencesRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val creatorNameKey = stringPreferencesKey("creator_name")

    val themeModeFlow: Flow<ThemeMode> = context.creatorPrefsDataStore.data.map { prefs ->
        val saved = prefs[themeKey] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(saved) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val creatorNameFlow: Flow<String> = context.creatorPrefsDataStore.data.map { prefs ->
        prefs[creatorNameKey] ?: ""
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.creatorPrefsDataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }

    suspend fun setCreatorName(name: String) {
        context.creatorPrefsDataStore.edit { prefs ->
            prefs[creatorNameKey] = name.trim()
        }
    }
}
