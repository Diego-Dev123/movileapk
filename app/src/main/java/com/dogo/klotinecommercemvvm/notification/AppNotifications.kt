package com.dogo.klotinecommercemvvm.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.presentation.MainActivity

// canal "Pedidos" con el tono y la vibración elegidos en Ajustes
object AppNotifications {

    private const val CHANNEL_PREFIX = "orders_v"
    private val VIBRATION = longArrayOf(0, 250, 150, 250)

    const val EXTRA_ORDER_ID = "order_id"
    const val EXTRA_AUDIENCE = "audience"
    const val EXTRA_ROUTE = "route"

    fun canPost(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    // crea el canal actual y borra los de versiones anteriores
    fun ensureChannel(context: Context, settings: NotificationSettings = NotificationSettings(context)): String {
        val id = CHANNEL_PREFIX + settings.channelVersion
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.notificationChannels
                .filter { it.id.startsWith(CHANNEL_PREFIX) && it.id != id }
                .forEach { manager.deleteNotificationChannel(it.id) }
            if (manager.getNotificationChannel(id) == null) {
                val channel = NotificationChannel(id, "Pedidos", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Pagos, envíos y entregas de pedidos"
                    val sound = settings.soundUri
                    if (sound == null) {
                        setSound(null, null)
                    } else {
                        setSound(
                            sound,
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                    }
                    enableVibration(settings.vibrate)
                    vibrationPattern = if (settings.vibrate) VIBRATION else longArrayOf(0)
                }
                manager.createNotificationChannel(channel)
            }
        }
        return id
    }

    fun show(context: Context, title: String, body: String, orderId: Long?, audience: String?, route: String? = null) {
        val settings = NotificationSettings(context)
        if (!settings.enabled || !canPost(context)) return
        val channelId = ensureChannel(context, settings)

        // al tocarla abre el pedido
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            orderId?.let { putExtra(EXTRA_ORDER_ID, it) }
            putExtra(EXTRA_AUDIENCE, audience ?: "client")
            route?.let { putExtra(EXTRA_ROUTE, it) }
        }
        // un chat o una devolución reemplaza su aviso anterior en vez de apilarlos
        val notificationId = orderId?.toInt() ?: route?.hashCode() ?: System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        // Android 7 o menos no tiene canales: tono y vibración van en la notificación
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            settings.soundUri?.let { builder.setSound(it) }
            if (settings.vibrate) builder.setVibrate(VIBRATION)
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // permiso retirado justo ahora
        }
    }
}
