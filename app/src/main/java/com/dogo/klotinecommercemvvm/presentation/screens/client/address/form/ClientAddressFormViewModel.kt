package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.model.Department
import com.dogo.klotinecommercemvvm.domain.model.GeoPlace
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.GeoPrecision
import com.dogo.klotinecommercemvvm.domain.model.Municipality
import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import com.dogo.klotinecommercemvvm.domain.useCase.address.AddressUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.LocationUseCase
import com.dogo.klotinecommercemvvm.domain.util.AddressText
import com.dogo.klotinecommercemvvm.domain.util.GeoFailure
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils.center
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils.rounded
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.mapper.toAddress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Un solo formulario para crear y editar: si la ruta trae una dirección ("address") se edita esa.
@HiltViewModel
class ClientAddressFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addressUseCase: AddressUseCase,
    private val locationUseCase: LocationUseCase,
    private val authUseCase: AuthUseCase
) : ViewModel() {

    // Navigation ya entrega el argumento decodificado; el segundo intento cubre el caso en que no lo haga
    private val editingAddress: Address? = savedStateHandle.get<String>(ADDRESS_ARG)?.let { raw ->
        runCatching { Address.fromJson(raw) }
            .recoverCatching { Address.fromJson(Uri.decode(raw)) }
            .getOrNull()
    }

    val isEditing: Boolean = editingAddress?.id != null

    // modo "solo elegir ubicación" (punto de recogida del admin): no guarda una dirección del usuario,
    // devuelve la ubicación validada a la pantalla anterior
    var pickOnly: Boolean = false
    var picked by mutableStateOf<Address?>(null)
        private set

    private val savedPoint: GeoPoint? = editingAddress?.let { address ->
        val lat = address.latitude
        val lng = address.longitude
        if (lat != null && lng != null) GeoPoint(lat, lng).takeIf(GeoUtils::isInsideColombia) else null
    }

    var state by mutableStateOf(
        ClientAddressFormState(
            id = editingAddress?.id,
            address = editingAddress?.address.orEmpty(),
            addressSource = if (editingAddress?.address.isNullOrBlank()) AddressSource.NONE else AddressSource.SAVED,
            neighborhood = editingAddress?.neighborhood.orEmpty(),
            location = savedPoint
        )
    )
        private set

    var saveResponse by mutableStateOf<Resource<Address>?>(null)
        private set

    // cámara al abrir: la ubicación guardada o una vista de todo el país
    val initialCamera: MapTarget = savedPoint?.let { MapTarget(it, ZOOM_STREET) }
        ?: MapTarget(GeoUtils.COLOMBIA_CENTER, ZOOM_COUNTRY)

    private val _mapTargets = Channel<MapTarget>(Channel.CONFLATED)
    val mapTargets = _mapTargets.receiveAsFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private var searchJob: Job? = null
    private var geocodeJob: Job? = null
    private var reverseJob: Job? = null
    private var municipalityJob: Job? = null
    private var lastQuery: String? = null
    private val shownFailures = mutableSetOf<Int>()

    init {
        getSessionData()
        loadDepartments()
    }

    private fun getSessionData() = viewModelScope.launch {
        val user = authUseCase.getSessionData().first().user
        state = state.copy(idUser = user?.id?.toString())
    }

    private fun loadDepartments() = viewModelScope.launch {
        when (val result = locationUseCase.getDepartments()) {
            is Resource.Success -> {
                val departments = result.data
                // al editar se recuperan departamento y municipio por su código DANE
                val department = departments.firstOrNull { it.code == editingAddress?.departmentCode }
                val municipality = department?.municipalities?.firstOrNull { it.code == editingAddress?.municipalityCode }
                state = state.copy(departments = departments, department = department, municipality = municipality)
                if (state.location == null && municipality != null) moveCamera(municipality.center(), ZOOM_CITY)
            }
            is Resource.Failure -> _messages.send(result.message)
            Resource.Loading -> Unit
        }
    }

    fun onDepartmentSelected(department: Department) {
        if (department.code == state.department?.code) return
        val onlyMunicipality = department.municipalities.singleOrNull() // Bogotá, D.C. tiene un solo municipio
        state = state.copy(
            department = department,
            municipality = null,
            suggestions = emptyList(),
            errors = state.errors.copy(department = null, municipality = null)
        )
        if (onlyMunicipality != null) {
            onMunicipalitySelected(onlyMunicipality)
        } else if (state.location == null) {
            moveCamera(department.center(), ZOOM_DEPARTMENT)
        }
    }

    fun onMunicipalitySelected(municipality: Municipality) {
        if (municipality.code == state.municipality?.code) return
        val center = municipality.center().takeIf(GeoUtils::isInsideColombia)
        // un marcador ya ubicado se conserva si está cerca; si quedó en otra ciudad hay que volver a ubicarlo
        val keepLocation = state.location?.let { loc -> center != null && GeoUtils.distanceKm(loc, center) <= MAX_KM_FROM_MUNICIPALITY } == true
        state = state.copy(
            municipality = municipality,
            location = if (keepLocation) state.location else null,
            locationApproximate = keepLocation && state.locationApproximate,
            nearby = if (keepLocation) state.nearby else null,
            suggestions = emptyList(),
            errors = state.errors.copy(municipality = null)
        )
        if (!keepLocation) {
            reverseJob?.cancel()
            center?.let { moveCamera(it, ZOOM_CITY) }
            refineMunicipalityCenter(municipality)
        }
    }

    // DIVIPOLA trae el centro geográfico del municipio, que en algunos queda lejos del casco urbano (Yumbo: 5 km):
    // el geocodificador devuelve el centro urbano. Si DIVIPOLA no tuviera coordenadas, este es el único centro.
    private fun refineMunicipalityCenter(municipality: Municipality) {
        val department = state.department ?: return
        if (state.geoUnavailable) return
        municipalityJob?.cancel()
        municipalityJob = viewModelScope.launch {
            val near = municipality.center().takeIf(GeoUtils::isInsideColombia)
            when (val result = locationUseCase.geocodeMunicipality(municipality.name, department.name, near)) {
                is Resource.Success -> {
                    val place = result.data
                    if (place != null && state.municipality?.code == municipality.code && state.location == null) {
                        moveCamera(place.point, ZOOM_CITY)
                    }
                }
                is Resource.Failure -> handleGeoFailure(result, silent = true)
                Resource.Loading -> Unit
            }
        }
    }

    fun onAddressInput(value: String) {
        val address = AddressFormValidator.sanitizeInput(value)
        if (address == state.address) return
        state = state.copy(
            address = address,
            addressSource = if (address.isBlank()) AddressSource.NONE else AddressSource.TYPED,
            errors = state.errors.copy(address = null)
        )

        searchJob?.cancel() // cancela la búsqueda anterior (y su solicitud HTTP) si aún no terminó
        val query = AddressFormValidator.normalize(address)
        if (query.length < MIN_QUERY_LENGTH || state.geoUnavailable) {
            lastQuery = null
            state = state.copy(suggestions = emptyList(), isSearching = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            if (query == lastQuery && state.suggestions.isNotEmpty()) return@launch
            state = state.copy(isSearching = true)
            when (val result = locationUseCase.searchAddress(query, searchArea())) {
                is Resource.Success -> {
                    lastQuery = query
                    state = state.copy(suggestions = result.data.take(MAX_SUGGESTIONS), isSearching = false)
                }
                is Resource.Failure -> {
                    state = state.copy(suggestions = emptyList(), isSearching = false)
                    handleGeoFailure(result)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun clearSuggestions() {
        searchJob?.cancel()
        if (state.suggestions.isNotEmpty() || state.isSearching) {
            state = state.copy(suggestions = emptyList(), isSearching = false)
        }
    }

    // tecla "Listo" del teclado: si el marcador aún no está confirmado, se busca en el mapa lo que se escribió
    fun onAddressSubmit() {
        clearSuggestions()
        val query = AddressFormValidator.normalize(state.address)
        if (query.length < AddressFormValidator.ADDRESS_MIN_LENGTH || state.geoUnavailable) return
        if (state.location != null && !state.locationApproximate) return
        if (state.addressSource != AddressSource.TYPED && state.addressSource != AddressSource.SAVED) return
        geocodeJob?.cancel()
        geocodeJob = viewModelScope.launch {
            state = state.copy(isSearching = true)
            when (val result = locationUseCase.geocodeAddress(query, searchArea())) {
                is Resource.Success -> {
                    val place = result.data
                    if (place == null) {
                        state = state.copy(isSearching = false)
                        _messages.send("No encontramos esa dirección en el mapa. Ajusta el marcador manualmente.")
                    } else {
                        // se conserva el texto escrito: el resultado solo ubica el marcador
                        applyPlace(place, approximate = true)
                    }
                }
                is Resource.Failure -> {
                    state = state.copy(isSearching = false)
                    handleGeoFailure(result)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun onSuggestionSelected(place: GeoPlace) {
        searchJob?.cancel()
        geocodeJob?.cancel()
        val suggestionText = when {
            place.name != null && place.address != null -> "${place.name}, ${place.address}"
            place.name != null -> place.name
            else -> place.address
        }?.let(AddressFormValidator::sanitizeInput)

        val typed = state.address
        val newAddress = AddressText.afterSuggestion(typed, suggestionText, place.houseNumber)
        val keptTyped = newAddress == typed && suggestionText != typed
        lastQuery = AddressFormValidator.normalize(newAddress)
        state = state.copy(
            address = newAddress,
            addressSource = if (keptTyped) state.addressSource else AddressSource.SUGGESTION,
            suggestions = emptyList(),
            errors = state.errors.copy(address = null)
        )
        // sin placa (o con menos detalle que lo escrito) el punto es aproximado: se pide ajustar el marcador
        applyPlace(place, approximate = place.precision != GeoPrecision.BUILDING || keptTyped)
    }

    // botón "Mi ubicación": el permiso ya fue concedido por la pantalla
    fun onUseCurrentLocation() {
        if (state.isLocating) return
        state = state.copy(isLocating = true)
        viewModelScope.launch {
            when (val result = locationUseCase.getCurrentLocation()) {
                is Resource.Success -> {
                    val device = result.data
                    val point = device.point.rounded()
                    state = state.copy(
                        location = point,
                        locationApproximate = device.isApproximate,
                        nearby = null,
                        needsZoom = false,
                        isLocating = false,
                        errors = state.errors.copy(location = null)
                    )
                    moveCamera(point, if (device.isApproximate) ZOOM_APPROXIMATE else ZOOM_STREET)
                    if (device.isApproximate) {
                        _messages.send("Ubicación aproximada: mueve el mapa para poner el marcador sobre tu casa")
                    }
                    // con una ubicación aproximada no se escribe una dirección que puede ser de otra cuadra
                    resolvePoint(point, autofill = !device.isApproximate, delayMs = 0)
                }
                is Resource.Failure -> {
                    state = state.copy(isLocating = false)
                    _messages.send(result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    /**
     * La cámara se detuvo. Solo cuenta si la movió el usuario (arrastrar, pellizcar o tocar): los movimientos
     * que pide el ViewModel no vuelven a disparar la geocodificación, así no hay ciclos.
     */
    fun onCameraIdle(center: GeoPoint, zoom: Double, byUser: Boolean) {
        if (!byUser) return
        if (zoom < MIN_CONFIRM_ZOOM) {
            state = state.copy(needsZoom = true)
            return
        }
        val point = center.rounded()
        val current = state.location
        // un pellizco que no movió el centro no cambia la dirección ni gasta una consulta
        if (current != null && !state.needsZoom && !state.locationApproximate &&
            GeoUtils.distanceKm(current, point) * 1000 < MIN_MOVE_METERS
        ) return

        state = state.copy(
            location = point,
            locationApproximate = false,
            needsZoom = false,
            errors = state.errors.copy(location = null)
        )
        resolvePoint(point, autofill = true, delayMs = REVERSE_DELAY_MS)
    }

    // "Usar": el usuario acepta la dirección encontrada para el punto del marcador
    fun useNearbyAddress() {
        val place = state.nearby ?: return
        val address = place.address?.let(AddressFormValidator::sanitizeInput) ?: return
        lastQuery = AddressFormValidator.normalize(address)
        state = state.copy(
            address = address,
            addressSource = AddressSource.REVERSE,
            neighborhood = place.neighborhood.orEmpty(),
            errors = state.errors.copy(address = null)
        )
    }

    fun onMapLoaded() {
        if (state.mapUnavailable) state = state.copy(mapUnavailable = false)
    }

    fun onMapRetry() {
        state = state.copy(mapUnavailable = false)
    }

    fun onMapLoadFailed() {
        if (state.mapUnavailable) return
        state = state.copy(mapUnavailable = true)
        viewModelScope.launch {
            _messages.send("No se pudo cargar el mapa. Escribe la dirección; se usará la ubicación del municipio.")
        }
    }

    fun onLocationPermissionDenied() {
        viewModelScope.launch { _messages.send("Sin permiso de ubicación: busca la dirección o mueve el mapa") }
    }

    fun save() {
        if (saveResponse == Resource.Loading) return
        clearSuggestions()
        var current = state
        // sin mapa ni servicio de direcciones se guarda la ubicación aproximada del municipio
        if (current.location == null && current.manualMode) {
            current.municipality?.center()?.takeIf(GeoUtils::isInsideColombia)?.let {
                current = current.copy(location = it, locationApproximate = true)
            }
        }
        val errors = AddressFormValidator.validate(current)
        state = current.copy(errors = errors)
        if (errors.hasErrors) return

        val address = state.toAddress()
        if (pickOnly) {
            picked = address
            return
        }
        viewModelScope.launch {
            saveResponse = Resource.Loading
            val id = state.id
            saveResponse = if (id != null) {
                addressUseCase.updateAddress(id, address)
            } else {
                addressUseCase.createAddress(address)
            }
        }
    }

    fun onSaveErrorShown() {
        if (saveResponse is Resource.Failure) saveResponse = null
    }

    private fun searchArea() = SearchArea(
        near = state.location ?: state.municipality?.center()?.takeIf(GeoUtils::isInsideColombia),
        municipality = state.municipality?.name,
        department = state.department?.name
    )

    // geocodificación inversa del punto del marcador; solo se aplica si el marcador sigue en ese punto
    private fun resolvePoint(point: GeoPoint, autofill: Boolean, delayMs: Long) {
        reverseJob?.cancel()
        if (state.geoUnavailable) {
            state = state.copy(isResolvingPoint = false)
            return
        }
        // LAZY: el trabajo queda registrado antes de arrancar, así el finally sabe si sigue siendo el vigente
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val self = coroutineContext[Job]
            try {
                // la espera evita consultar si el usuario vuelve a mover el mapa enseguida
                if (delayMs > 0) delay(delayMs)
                state = state.copy(isResolvingPoint = true)
                val result = locationUseCase.reverseGeocode(point)
                if (state.location != point) return@launch // el marcador se movió: la respuesta ya no aplica
                when (result) {
                    is Resource.Success -> applyReverse(result.data, autofill)
                    is Resource.Failure -> handleGeoFailure(result, silent = result.code == GeoFailure.TEMPORARY)
                    Resource.Loading -> Unit
                }
            } finally {
                if (reverseJob === self) state = state.copy(isResolvingPoint = false)
            }
        }
        reverseJob = job
        job.start()
    }

    private fun applyReverse(place: GeoPlace?, autofill: Boolean) {
        if (place == null) {
            state = state.copy(nearby = null)
            return
        }
        val point = state.location ?: place.point
        val (department, municipality) = matchDivipola(place, point)
        // nunca se reemplaza lo escrito a mano ni una sugerencia elegida: solo un campo vacío o autollenado
        val fill = autofill && place.address != null && place.precision != GeoPrecision.AREA &&
            AddressText.canAutofill(state.address, state.addressSource == AddressSource.REVERSE)
        val newAddress = if (fill) place.address?.let(AddressFormValidator::sanitizeInput) else null
        if (newAddress != null) lastQuery = AddressFormValidator.normalize(newAddress)

        state = state.copy(
            department = if (municipality != null) department else state.department ?: department,
            municipality = municipality ?: state.municipality,
            address = newAddress ?: state.address,
            addressSource = if (newAddress != null) AddressSource.REVERSE else state.addressSource,
            neighborhood = when {
                newAddress != null -> place.neighborhood.orEmpty()
                state.neighborhood.isBlank() -> place.neighborhood.orEmpty()
                else -> state.neighborhood
            },
            nearby = place,
            errors = state.errors.copy(
                department = if (municipality != null) null else state.errors.department,
                municipality = if (municipality != null) null else state.errors.municipality,
                address = if (newAddress != null) null else state.errors.address
            )
        )
    }

    // ubica el marcador en un lugar elegido o encontrado y completa departamento y municipio con DIVIPOLA
    private fun applyPlace(place: GeoPlace, approximate: Boolean) {
        val point = place.point.rounded()
        val (matchedDepartment, matchedMunicipality) = matchDivipola(place, point)
        val department = matchedDepartment ?: state.department
        val municipality = matchedMunicipality
            ?: state.municipality?.takeIf { current -> department?.municipalities?.any { it.code == current.code } == true }
        val replaced = state.addressSource == AddressSource.SUGGESTION

        state = state.copy(
            department = department,
            municipality = municipality,
            neighborhood = when {
                replaced -> place.neighborhood.orEmpty()
                state.neighborhood.isBlank() -> place.neighborhood.orEmpty()
                else -> state.neighborhood
            },
            location = point,
            locationApproximate = approximate,
            // la dirección elegida ya está en el campo: "Cerca de…" queda para la que se encuentre al mover el marcador
            nearby = null,
            needsZoom = false,
            isSearching = false,
            errors = state.errors.copy(
                department = if (department != null) null else state.errors.department,
                municipality = if (municipality != null) null else state.errors.municipality,
                location = null
            )
        )
        moveCamera(point, if (place.precision == GeoPrecision.AREA) ZOOM_CITY else ZOOM_STREET)
    }

    private fun matchDivipola(place: GeoPlace, point: GeoPoint): Pair<Department?, Municipality?> =
        GeoUtils.matchDivipola(
            departments = state.departments,
            departmentName = place.department,
            localityNames = listOfNotNull(place.municipality) + place.localityNames,
            point = point
        )

    // cada tipo de error se muestra una sola vez por pantalla para no repetirlo mientras se escribe
    private suspend fun handleGeoFailure(failure: Resource.Failure, silent: Boolean = false) {
        when (failure.code) {
            GeoFailure.UNAVAILABLE -> if (!state.geoUnavailable) {
                state = state.copy(geoUnavailable = true, suggestions = emptyList(), isSearching = false)
                _messages.send(failure.message)
            }
            GeoFailure.INVALID -> Unit
            else -> if (!silent && shownFailures.add(failure.code ?: 0)) _messages.send(failure.message)
        }
    }

    private fun moveCamera(point: GeoPoint, zoom: Double) {
        _mapTargets.trySend(MapTarget(point, zoom))
    }

    companion object {
        const val ADDRESS_ARG = "address"

        // niveles de zoom de MapLibre (teselas de 512 px: un nivel menos que Google para la misma escala)
        const val ZOOM_COUNTRY = 4.0
        const val ZOOM_DEPARTMENT = 7.0
        const val ZOOM_CITY = 12.5
        const val ZOOM_APPROXIMATE = 14.5
        const val ZOOM_STREET = 16.5
        // por debajo de este zoom un arrastre no fija la ubicación: el marcador cubriría varias cuadras
        const val MIN_CONFIRM_ZOOM = 14.0
        const val TAP_ZOOM = 16.0

        private const val MIN_QUERY_LENGTH = 3
        private const val MAX_SUGGESTIONS = 5
        private const val SEARCH_DEBOUNCE_MS = 450L
        private const val REVERSE_DELAY_MS = 700L
        private const val MIN_MOVE_METERS = 5.0
        private const val MAX_KM_FROM_MUNICIPALITY = 30.0
    }
}
