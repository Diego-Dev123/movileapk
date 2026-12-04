package com.dogo.klotinecommercemvvm.presentation.screens.profile.info

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.User
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.users.UsersUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authUseCase: AuthUseCase,
    private val usersUseCase: UsersUseCase
): ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set

    //el usuario se pide al servidor una sola vez por apertura del perfil
    private var refreshed = false

    init {
        getSessionData()
    }

    fun getSessionData() = viewModelScope.launch {
        authUseCase.getSessionData().collect() {data ->
            user = data.user

            val id = data.user?.id
            if (!refreshed && id != null && !data.token.isNullOrBlank()) {
                refreshed = true
                refreshUser(id.toString())
            }
        }
    }

    /**
     * La sesión (nombre, teléfono, foto) se guarda en cada dispositivo al iniciar sesión o al editar el perfil
     * en ese mismo dispositivo. Si el perfil se editó desde otro (por ejemplo, la foto desde el celular), este
     * seguía mostrando los datos viejos. Se consulta el usuario al servidor y se actualiza la sesión local;
     * como [user] observa la sesión, la pantalla se refresca sola.
     * Sin conexión (o con cualquier fallo) se conserva lo que ya hay guardado.
     */
    private fun refreshUser(id: String) = viewModelScope.launch {
        try {
            when (val result = usersUseCase.getUser(id)) {
                is Resource.Success -> authUseCase.updateSession(result.data)
                is Resource.Failure -> Log.d("ProfileVM", "No se pudo refrescar el perfil: ${result.message}")
                else -> Unit
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("ProfileVM", "Error al refrescar el perfil: ${e.message}")
        }
    }


    fun logout() = viewModelScope.launch {
        authUseCase.logout()
    }
}
