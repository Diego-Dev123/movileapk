package com.dogo.klotinecommercemvvm.notification

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.core.content.edit

// preferencias de notificación; SharedPreferences porque el servicio de push las lee sin corrutinas
class NotificationSettings(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_ENABLED, value) }

    // cambiar vibración o tono crea un canal nuevo: Android no deja editar el de uno existente
    var vibrate: Boolean
        get() = prefs.getBoolean(KEY_VIBRATE, true)
        set(value) = prefs.edit {
            putBoolean(KEY_VIBRATE, value)
            putInt(KEY_CHANNEL_VERSION, channelVersion + 1)
        }

    // null = silencio; sin elegir = tono por defecto del celular
    var soundUri: Uri?
        get() {
            if (!prefs.contains(KEY_SOUND)) return Settings.System.DEFAULT_NOTIFICATION_URI
            val raw = prefs.getString(KEY_SOUND, "").orEmpty()
            return if (raw.isEmpty()) null else Uri.parse(raw)
        }
        set(value) = prefs.edit {
            putString(KEY_SOUND, value?.toString() ?: "")
            putInt(KEY_CHANNEL_VERSION, channelVersion + 1)
        }

    val channelVersion: Int get() = prefs.getInt(KEY_CHANNEL_VERSION, 1)

    private companion object {
        const val PREFS = "notification_settings"
        const val KEY_ENABLED = "enabled"
        const val KEY_VIBRATE = "vibrate"
        const val KEY_SOUND = "sound_uri"
        const val KEY_CHANNEL_VERSION = "channel_version"
    }
}
