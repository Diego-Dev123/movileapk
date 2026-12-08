package com.dogo.klotinecommercemvvm.presentation.screens.settings

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.dogo.klotinecommercemvvm.notification.AppNotifications
import com.dogo.klotinecommercemvvm.notification.NotificationSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.ui.theme.ThemeMode
import com.dogo.klotinecommercemvvm.ui.theme.ThemePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    // tema persistido en DataStore
    val themeMode = themePreferences.mode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    fun changeTheme(mode: ThemeMode) = viewModelScope.launch { themePreferences.set(mode) }

    private val settings = NotificationSettings(context)

    var enabled by mutableStateOf(settings.enabled)
        private set
    var vibrate by mutableStateOf(settings.vibrate)
        private set
    var soundUri by mutableStateOf(settings.soundUri)
        private set
    var soundName by mutableStateOf(nameOf(settings.soundUri))
        private set

    // permiso de Android 13+ o notificaciones bloqueadas en el sistema
    var systemAllowed by mutableStateOf(AppNotifications.canPost(context))
        private set

    fun refreshPermission() {
        systemAllowed = AppNotifications.canPost(context)
    }

    fun changeEnabled(value: Boolean) {
        settings.enabled = value
        enabled = value
    }

    fun changeVibrate(value: Boolean) {
        settings.vibrate = value
        vibrate = value
        AppNotifications.ensureChannel(context, settings)
    }

    fun changeSound(uri: Uri?) {
        settings.soundUri = uri
        soundUri = uri
        soundName = nameOf(uri)
        AppNotifications.ensureChannel(context, settings)
    }

    fun test() {
        AppNotifications.show(context, "Notificación de prueba", "Así sonarán los avisos de tus pedidos", null, null)
    }

    private fun nameOf(uri: Uri?): String {
        if (uri == null) return "Silencio"
        return try {
            RingtoneManager.getRingtone(context, uri)?.getTitle(context) ?: "Predeterminado"
        } catch (e: Exception) {
            "Predeterminado"
        }
    }
}
