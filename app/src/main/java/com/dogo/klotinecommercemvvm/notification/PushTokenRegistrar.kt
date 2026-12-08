package com.dogo.klotinecommercemvvm.notification

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.UsersService
import com.dogo.klotinecommercemvvm.domain.model.NotificationTokenRequest
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

// sube al backend el token FCM de este celular; scope propio para que cerrar una pantalla no lo corte
@Singleton
class PushTokenRegistrar @Inject constructor(
    private val usersService: UsersService,
    private val authDataStore: AuthDataStore,
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun register(newToken: String? = null) {
        scope.launch {
            try {
                if (authDataStore.getData().first().token.isNullOrBlank()) return@launch
                val token = newToken ?: FirebaseMessaging.getInstance().token.await()
                usersService.saveNotificationToken(NotificationTokenRequest(token))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // sin google-services.json o sin red: la app sigue sin push
                Log.w(TAG, "No se pudo registrar el token push: ${e.message}")
            }
        }
    }

    // se llama antes de borrar la sesión: guarda el JWT para poder autenticar el borrado
    suspend fun unregister() {
        // la próxima cuenta empieza sin avisos ni contador heredados
        OrderStatusStore(context).clear()
        OrderBadges.set(0)
        SupportBadges.set(0)
        ReturnBadges.set(0)
        UserLists.clear()
        val auth = try {
            authDataStore.getData().first().token
        } catch (e: Exception) {
            null
        }
        if (auth.isNullOrBlank()) return
        scope.launch {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                usersService.deleteNotificationToken(auth, token)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo borrar el token push: ${e.message}")
            }
        }
    }

    private companion object {
        const val TAG = "PushToken"
    }
}
