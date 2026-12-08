package com.dogo.klotinecommercemvvm.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode(val label: String) { SYSTEM("Automático"), LIGHT("Claro"), DARK("Oscuro") }

// tema elegido en Ajustes; DataStore propio para no mezclarlo con la sesión
@Singleton
class ThemePreferences @Inject constructor(@ApplicationContext context: Context) {

    private val store = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile("app_settings")
    }
    private val key = stringPreferencesKey("theme_mode")

    val mode: Flow<ThemeMode> = store.data.map { prefs ->
        prefs[key]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM
    }

    suspend fun set(mode: ThemeMode) {
        store.edit { it[key] = mode.name }
    }
}
