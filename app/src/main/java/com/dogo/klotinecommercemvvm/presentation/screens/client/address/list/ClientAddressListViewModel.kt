package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.useCase.address.AddressUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Dirección que el usuario quiere eliminar; deleting mientras se espera al servidor
data class AddressDeleteCandidate(
    val address: Address,
    val deleting: Boolean = false
)

sealed interface AddressListEvent {
    data class Deleted(val message: String) : AddressListEvent
    data class Error(val message: String) : AddressListEvent
}

@HiltViewModel
class ClientAddressListViewModel @Inject constructor(
    private val addressUseCase: AddressUseCase,
    private val authUseCase: AuthUseCase
) : ViewModel() {

    var addressReponse by mutableStateOf<Resource<List<Address>>?>(null)
        private set

    // dirección de entrega elegida: se guarda en la sesión (AuthDataStore), dentro del usuario
    var selectedId by mutableStateOf<String?>(null)
        private set

    var deleteCandidate by mutableStateOf<AddressDeleteCandidate?>(null)
        private set

    private val _events = Channel<AddressListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var selectedAddress: Address? = null
    private var addressJob: Job? = null
    private var sessionJob: Job? = null

    init {
        getSessionData()
    }

    fun getSessionData() = viewModelScope.launch {
        val user = authUseCase.getSessionData().first().user
        // se lee la elección de la sesión antes de cargar la lista, para no reemplazarla por la primera
        selectedAddress = user?.address
        selectedId = user?.address?.id
        observeSession()
        getAddress(user?.id?.toString() ?: "")
    }

    fun getAddress(idUser: String) {
        // con Room el Flow no termina: al recargar se cancela la lectura anterior para no tener dos activas
        addressJob?.cancel()
        addressJob = viewModelScope.launch {
            if (addressReponse !is Resource.Success) addressReponse = Resource.Loading
            addressUseCase.findByUserAddress(idUser).collect { response ->
                addressReponse = response
                if (response is Resource.Success) keepSelectionValid(response.data)
            }
        }
    }

    fun select(address: Address) {
        if (address.id == null || address.id == selectedId) return
        selectedId = address.id
        selectedAddress = address
        viewModelScope.launch { authUseCase.updateAddressSession(address) }
    }

    fun askDelete(address: Address) {
        deleteCandidate = AddressDeleteCandidate(address)
    }

    fun cancelDelete() {
        if (deleteCandidate?.deleting != true) deleteCandidate = null
    }

    // el repositorio la quita de Room (la lista se actualiza sola) y de la sesión si era la elegida
    fun confirmDelete() {
        val candidate = deleteCandidate ?: return
        val id = candidate.address.id ?: return
        if (candidate.deleting) return
        deleteCandidate = candidate.copy(deleting = true)
        viewModelScope.launch {
            when (val result = addressUseCase.deleteAddress(id)) {
                is Resource.Success -> {
                    deleteCandidate = null
                    _events.send(AddressListEvent.Deleted("Dirección eliminada"))
                }
                is Resource.Failure -> {
                    deleteCandidate = null
                    _events.send(AddressListEvent.Error(result.message))
                }
                Resource.Loading -> Unit
            }
        }
    }

    // la sesión puede cambiar desde el repositorio (dirección editada o eliminada)
    private fun observeSession() {
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            authUseCase.getSessionData().collect { session ->
                val address = session.user?.address
                selectedAddress = address
                selectedId = address?.id
                (addressReponse as? Resource.Success)?.let { keepSelectionValid(it.data) }
            }
        }
    }

    /**
     * La sesión siempre guarda una dirección que existe y está al día:
     * - si la elegida ya no existe (eliminada aquí o en otro dispositivo) se elige la primera de la lista;
     * - si cambió en el servidor, la sesión guarda la versión nueva.
     * Solo escribe cuando hay diferencia, así la observación de la sesión no entra en ciclo.
     */
    private suspend fun keepSelectionValid(addresses: List<Address>) {
        val current = selectedId?.let { id -> addresses.firstOrNull { it.id == id } }
        val target = current ?: addresses.firstOrNull()
        if (target?.id == selectedId && (target == null || target == selectedAddress)) return
        selectedId = target?.id
        selectedAddress = target
        authUseCase.updateAddressSession(target)
    }
}
