package com.kj33unlock.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kj33_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LOCALE_CODE = stringPreferencesKey("locale_code")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val localeCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOCALE_CODE] ?: "fa"
    }

    val darkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: true
    }

    suspend fun setLocaleCode(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOCALE_CODE] = code
        }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = dark
        }
    }
}
