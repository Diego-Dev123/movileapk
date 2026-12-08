package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list

import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.domain.model.PickupPoint
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.model.Quote
import com.dogo.klotinecommercemvvm.domain.model.QuoteRequest
import com.dogo.klotinecommercemvvm.domain.useCase.store.StoreUseCases
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.model.CheckoutProduct
import com.dogo.klotinecommercemvvm.domain.model.CheckoutRequest
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ShoppingBagUseCase
import com.dogo.klotinecommercemvvm.notification.AppDeepLinks
import com.dogo.klotinecommercemvvm.notification.OrderDeepLink
import com.dogo.klotinecommercemvvm.domain.model.CheckoutResponse
import com.dogo.klotinecommercemvvm.domain.useCase.address.AddressUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service.MercadoPagoCheckoutUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    data class Info(val message: String) : AddressListEvent
    data class Success(val message: String) : AddressListEvent
}

@HiltViewModel
class ClientAddressListViewModel @Inject constructor(
    private val addressUseCase: AddressUseCase,
    private val authUseCase: AuthUseCase,
    private val mercadoPagoCheckoutUseCases: MercadoPagoCheckoutUseCases,
    private val shoppingBagUseCase: ShoppingBagUseCase,
    private val storeUseCases: StoreUseCases,
    private val postSale: PostSaleUseCases
) : ViewModel() {

    // ---------- envío a domicilio o recogida en tienda ----------
    var pickup by mutableStateOf(false)
        private set
    var pickupPoints by mutableStateOf<List<PickupPoint>>(emptyList())
        private set
    var selectedPointId by mutableStateOf<Long?>(null)
        private set
    // estado de la carga de puntos: la opción de recoger se muestra siempre y explica si no hay puntos
    var pickupLoading by mutableStateOf(true)
        private set
    var pickupError by mutableStateOf<String?>(null)
        private set

    fun setPickupMode(value: Boolean) {
        pickup = value
        if (value && selectedPointId == null) selectedPointId = pickupPoints.firstOrNull()?.id
    }

    fun selectPoint(id: Long?) {
        selectedPointId = id
    }

    // solo se ofrece la recogida si la tienda tiene puntos activos. Antes un fallo de red al entrar dejaba la
    // opción oculta toda la visita: ahora se reintenta y se vuelve a cargar al reintentar o volver a la pantalla
    private var pickupJob: Job? = null

    fun retryPickupPoints() = loadPickupPoints()

    private fun loadPickupPoints() {
        if (pickupJob?.isActive == true) return
        pickupJob = viewModelScope.launch {
            pickupLoading = pickupPoints.isEmpty()
            pickupError = null
            repeat(PICKUP_LOAD_ATTEMPTS) { attempt ->
                val result = postSale.pickupPoints()
                if (result is Resource.Failure && attempt == PICKUP_LOAD_ATTEMPTS - 1) {
                    pickupError = result.message
                    pickupLoading = false
                    return@launch
                }
                if (result is Resource.Success) {
                    pickupLoading = false
                    val points = result.data.filter { it.active && it.id != null }
                    pickupPoints = points
                    // el punto elegido dejó de existir o se desactivó: se toma otro
                    if (selectedPointId != null && points.none { it.id == selectedPointId }) {
                        selectedPointId = points.firstOrNull()?.id
                    }
                    if (pickup && selectedPointId == null) selectedPointId = points.firstOrNull()?.id
                    return@launch
                }
                delay(PICKUP_RETRY_MS * (attempt + 1))
            }
        }
    }

    // resumen calculado por el backend: IVA, cupón y stock reales
    var quote by mutableStateOf<Quote?>(null)
        private set
    var quoteLoading by mutableStateOf(false)
        private set
    var couponInput by mutableStateOf("")
        private set
    var appliedCoupon by mutableStateOf<String?>(null)
        private set
    var couponError by mutableStateOf<String?>(null)
        private set

    fun onCouponInput(value: String) {
        couponInput = value.uppercase().filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(30)
        couponError = null
    }

    fun applyCoupon() {
        if (couponInput.isBlank() || quoteLoading) return
        loadQuote(couponInput, announce = true)
    }

    fun removeCoupon() {
        couponInput = ""
        couponError = null
        loadQuote(null)
        viewModelScope.launch { _events.send(AddressListEvent.Info("Cupón quitado")) }
    }

    fun loadQuote(code: String? = appliedCoupon, announce: Boolean = false) = viewModelScope.launch {
        val products = cartProducts()
        if (products.isEmpty()) {
            quote = null
            if (announce) couponError = "Tu carrito está vacío"
            return@launch
        }
        quoteLoading = true
        when (val result = storeUseCases.quote(QuoteRequest(products, code))) {
            is Resource.Success -> {
                val data = result.data
                quote = data
                appliedCoupon = data.couponCode
                couponError = data.couponError
                // si el cupón dejó de valer (p. ej. cambió el carrito), se avisa y se deja escrito para reintentar
                if (code != null && data.couponCode == null && !announce && data.couponError != null) {
                    _events.send(AddressListEvent.Error("El cupón $code ya no aplica: ${data.couponError}"))
                }
                if (announce) when {
                    data.couponCode != null && data.discountTotal > 0 ->
                        _events.send(AddressListEvent.Success("Cupón ${data.couponCode} aplicado: ahorras ${formatPrice(data.discountTotal)}"))
                    data.couponCode != null -> {
                        _events.send(AddressListEvent.Info("El cupón ${data.couponCode} es válido, pero no descuenta nada en este carrito"))
                    }
                    else -> _events.send(AddressListEvent.Error(data.couponError ?: "No se pudo aplicar el cupón"))
                }
            }
            is Resource.Failure -> {
                if (announce) couponError = "No se pudo validar el cupón. Revisa tu conexión e inténtalo de nuevo"
                _events.send(AddressListEvent.Error(result.message))
            }
            else -> Unit
        }
        quoteLoading = false
    }

    private suspend fun cartProducts() = shoppingBagUseCase.findAll().first()
        .mapNotNull { item -> item.id.toLongOrNull()?.let { CheckoutProduct(it, item.quantity) } }

    var addressReponse by mutableStateOf<Resource<List<Address>>?>(null)
        private set

    // dirección de entrega elegida: se guarda en la sesión (AuthDataStore), dentro del usuario
    var selectedId by mutableStateOf<String?>(null)
        private set

    var mercadoPagoCheckoutResponse by mutableStateOf<Resource<CheckoutResponse>?>(null)
        private set

    var deleteCandidate by mutableStateOf<AddressDeleteCandidate?>(null)
        private set

    // creando la preferencia: deshabilita "Pagar"
    var checkoutLoading by mutableStateOf(false)
        private set

    // pedido que se está pagando en la pestaña de Mercado Pago
    private var pendingOrderId: Long? = null
    var checkoutOpened = false

    private val _events = Channel<AddressListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var selectedAddress: Address? = null
    private var addressJob: Job? = null
    private var sessionJob: Job? = null

    init {
        getSessionData() // también carga los puntos de recogida
    }

    fun getSessionData() = viewModelScope.launch {
        loadPickupPoints()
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

    // pedido con la dirección elegida y lo que hay en el carrito; el backend pone los precios
    fun createCheckoutPreference() = viewModelScope.launch {
        if (checkoutLoading) return@launch
        val addressId = if (pickup) null else selectedId?.toLongOrNull()
        if (!pickup && addressId == null) {
            _events.send(AddressListEvent.Error("Elige o agrega una dirección de entrega"))
            return@launch
        }
        if (pickup && selectedPointId == null) {
            _events.send(AddressListEvent.Error(
                if (pickupPoints.isEmpty()) "La tienda aún no tiene puntos de recogida. Elige envío a domicilio."
                else "Elige el punto de recogida"
            ))
            return@launch
        }
        val products = cartProducts()
        if (products.isEmpty()) {
            _events.send(AddressListEvent.Error("Tu carrito está vacío"))
            return@launch
        }

        checkoutLoading = true
        val result = mercadoPagoCheckoutUseCases.createCheckoutPreference(CheckoutRequest(
                addressId, products, appliedCoupon,
                deliveryMethod = if (pickup) "RECOGIDA" else "ENVIO",
                idPickupPoint = if (pickup) selectedPointId else null
            ))
        checkoutLoading = false
        if (result is Resource.Success) pendingOrderId = result.data.idOrder
        mercadoPagoCheckoutResponse = result
    }

    // se llama tras manejar la respuesta para no volver a abrir el checkout al recomponer
    fun clearCheckoutResponse() {
        mercadoPagoCheckoutResponse = null
    }

    // al volver de Mercado Pago (aunque no llegue el enlace de retorno) se abre el pedido
    fun onReturnFromCheckout() {
        if (!checkoutOpened) return
        checkoutOpened = false
        val id = pendingOrderId ?: return
        pendingOrderId = null
        AppDeepLinks.post(OrderDeepLink(id, forAdmin = false, fromPayment = true))
    }
}

private const val PICKUP_LOAD_ATTEMPTS = 3
private const val PICKUP_RETRY_MS = 1_500L
