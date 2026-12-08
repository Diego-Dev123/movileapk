package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components

import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.dogo.klotinecommercemvvm.domain.model.GeoPrecision
import com.dogo.klotinecommercemvvm.domain.util.AddressText
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTextField
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.AddressFormValidator
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormState
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormViewModel
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map.MapCameraController
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map.reloadStyle
import kotlin.math.max
import kotlin.math.min

// Distribución: selectores en una fila, campo de dirección, mapa que ocupa el alto restante y una línea de ayuda.
// Sin desplazamiento en condiciones normales; solo se desplaza si el contenido no cabe (teclado abierto,
// pantalla pequeña o letra grande), y aun así el mapa conserva un alto mínimo usable.
@Composable
fun ClientAddressFormContent(
    paddingValues: PaddingValues,
    vm: ClientAddressFormViewModel,
    mapExpanded: Boolean,
    onMapExpandedChange: (Boolean) -> Unit
) {
    val state = vm.state
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val cameraController = remember { MapCameraController() }

    var showDepartmentSheet by rememberSaveable { mutableStateOf(false) }
    var showMunicipalitySheet by rememberSaveable { mutableStateOf(false) }
    var mapReady by remember { mutableStateOf(false) }
    var mapMoving by remember { mutableStateOf(false) }
    var mapTouched by remember { mutableStateOf(false) }

    // solo ubicación mientras se usa la app: precisa si el usuario la concede, aproximada si no
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) vm.onUseCurrentLocation() else vm.onLocationPermissionDenied()
    }

    // el ViewModel pide mover la cámara (sugerencia, GPS, municipio); el canal guarda la última hasta que el mapa exista
    LaunchedEffect(mapReady) {
        if (!mapReady) return@LaunchedEffect
        vm.mapTargets.collect { target ->
            cameraController.animateTo(target.point, target.zoom, CAMERA_ANIMATION_MS)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .consumeWindowInsets(paddingValues)
    ) {
        FlexibleMapLayout(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState, enabled = scrollState.maxValue > 0 && !mapTouched),
            viewportHeight = maxHeight,
            minMapHeight = MIN_MAP_HEIGHT,
            maxOverlayHeight = SUGGESTIONS_MAX_HEIGHT,
            fields = {
                AnimatedVisibility(
                    visible = !mapExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LocationSelectorField(
                                modifier = Modifier.weight(1f),
                                label = "Departamento",
                                value = state.department?.name,
                                placeholder = "Selecciona",
                                errorText = state.errors.department,
                                enabled = state.departments.isNotEmpty(),
                                onClick = {
                                    focusManager.clearFocus()
                                    showDepartmentSheet = true
                                }
                            )
                            LocationSelectorField(
                                modifier = Modifier.weight(1f),
                                label = "Municipio",
                                value = state.municipality?.name,
                                placeholder = "Selecciona",
                                errorText = state.errors.municipality,
                                enabled = state.department != null,
                                onClick = {
                                    focusManager.clearFocus()
                                    showMunicipalitySheet = true
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        DefaultTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (!it.isFocused) vm.clearSuggestions() },
                            value = state.address,
                            onValueChange = { vm.onAddressInput(it) },
                            label = "Dirección",
                            icon = Icons.Default.Place,
                            singleLine = true,
                            errorText = state.errors.address,
                            imeAction = ImeAction.Done,
                            onDone = { vm.onAddressSubmit() },
                            capitalization = KeyboardCapitalization.Sentences,
                            trailingIcon = when {
                                state.isSearching -> {
                                    {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = AppTheme.colors.primary
                                        )
                                    }
                                }
                                state.address.isNotEmpty() -> {
                                    {
                                        IconButton(onClick = { vm.onAddressInput("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Borrar dirección",
                                                tint = AppTheme.colors.textSecondary
                                            )
                                        }
                                    }
                                }
                                else -> null
                            }
                        )
                    }
                }
            },
            map = {
                AddressMap(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    controller = cameraController,
                    initialPoint = vm.initialCamera.point,
                    initialZoom = vm.initialCamera.zoom,
                    confirmed = state.location != null,
                    moving = mapMoving,
                    expanded = mapExpanded,
                    isLocating = state.isLocating,
                    mapReady = mapReady,
                    unavailable = state.mapUnavailable,
                    onMapReady = { mapReady = true },
                    onStyleLoaded = { vm.onMapLoaded() },
                    onLoadFailed = { vm.onMapLoadFailed() },
                    onRetry = {
                        vm.onMapRetry()
                        cameraController.reloadStyle { vm.onMapLoaded() }
                    },
                    onCameraMoveStarted = { mapMoving = true },
                    onCameraIdle = { center, zoom, byUser ->
                        mapMoving = false
                        vm.onCameraIdle(center, zoom, byUser)
                    },
                    onMapClick = { point ->
                        // tocar el mapa lleva el marcador a ese punto (y acerca si se ve demasiado lejos)
                        focusManager.clearFocus()
                        val zoom = cameraController.zoom ?: ClientAddressFormViewModel.TAP_ZOOM
                        val targetZoom = if (zoom < ClientAddressFormViewModel.MIN_CONFIRM_ZOOM) {
                            max(zoom, ClientAddressFormViewModel.TAP_ZOOM)
                        } else null
                        cameraController.animateTo(point, targetZoom, TAP_ANIMATION_MS, byUser = true)
                    },
                    onMyLocationClick = {
                        focusManager.clearFocus()
                        if (context.hasLocationPermission()) {
                            vm.onUseCurrentLocation()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                    },
                    onToggleExpanded = {
                        focusManager.clearFocus()
                        onMapExpandedChange(!mapExpanded)
                    },
                    onTouchChange = { mapTouched = it }
                )
            },
            hint = {
                MapHint(state = state, onUseNearby = { vm.useNearbyAddress() })
            },
            overlay = {
                if (state.suggestions.isNotEmpty() && !mapExpanded) {
                    AddressSuggestions(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        suggestions = state.suggestions,
                        onSelect = { suggestion ->
                            vm.onSuggestionSelected(suggestion)
                            focusManager.clearFocus()
                        }
                    )
                }
            }
        )
    }

    if (showDepartmentSheet) {
        SearchableSelectionSheet(
            title = "Departamento",
            items = state.departments,
            itemKey = { it.code },
            itemLabel = { it.name },
            isSelected = { it.code == state.department?.code },
            onSelect = {
                showDepartmentSheet = false
                vm.onDepartmentSelected(it)
            },
            onDismiss = { showDepartmentSheet = false }
        )
    }

    if (showMunicipalitySheet) {
        SearchableSelectionSheet(
            title = state.department?.let { "Municipio de ${it.name}" } ?: "Municipio",
            items = state.department?.municipalities.orEmpty(),
            itemKey = { it.code },
            itemLabel = { it.name },
            isSelected = { it.code == state.municipality?.code },
            onSelect = {
                showMunicipalitySheet = false
                vm.onMunicipalitySelected(it)
            },
            onDismiss = { showMunicipalitySheet = false }
        )
    }
}

// Mide primero los campos y la línea de ayuda; el mapa recibe el alto que sobra de la pantalla visible
// (nunca menos de minMapHeight). Las sugerencias se colocan justo debajo del campo de dirección, encima del mapa.
@Composable
private fun FlexibleMapLayout(
    modifier: Modifier,
    viewportHeight: Dp,
    minMapHeight: Dp,
    maxOverlayHeight: Dp,
    fields: @Composable () -> Unit,
    map: @Composable () -> Unit,
    hint: @Composable () -> Unit,
    overlay: @Composable () -> Unit
) {
    Layout(
        contents = listOf(fields, map, hint, overlay),
        modifier = modifier
    ) { (fieldsMeasurables, mapMeasurables, hintMeasurables, overlayMeasurables), constraints ->
        val width = constraints.maxWidth
        val loose = Constraints(maxWidth = width)

        val fieldsPlaceables = fieldsMeasurables.map { it.measure(loose) }
        val hintPlaceables = hintMeasurables.map { it.measure(loose) }
        val fieldsHeight = fieldsPlaceables.sumOf { it.height }
        val hintHeight = hintPlaceables.sumOf { it.height }

        val mapHeight = (viewportHeight.roundToPx() - fieldsHeight - hintHeight)
            .coerceAtLeast(minMapHeight.roundToPx())
        val mapPlaceables = mapMeasurables.map { it.measure(Constraints.fixed(width, mapHeight)) }

        val overlayGap = 4.dp.roundToPx()
        val overlayMaxHeight = min(maxOverlayHeight.roundToPx(), mapHeight + hintHeight - overlayGap)
            .coerceAtLeast(0)
        val overlayPlaceables = overlayMeasurables.map {
            it.measure(Constraints(maxWidth = width, maxHeight = overlayMaxHeight))
        }

        layout(width, fieldsHeight + mapHeight + hintHeight) {
            var y = 0
            fieldsPlaceables.forEach { it.placeRelative(0, y); y += it.height }
            mapPlaceables.forEach { it.placeRelative(0, y) }
            y += mapHeight
            hintPlaceables.forEach { it.placeRelative(0, y); y += it.height }
            // se coloca al final para que se dibuje encima del mapa
            overlayPlaceables.forEach { it.placeRelative(0, fieldsHeight + overlayGap) }
        }
    }
}

private fun Context.hasLocationPermission(): Boolean =
    listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

// Línea de ayuda bajo el mapa: siempre de una sola línea para que el alto del mapa no salte
@Composable
private fun MapHint(state: ClientAddressFormState, onUseNearby: () -> Unit) {
    val error = state.errors.location
    val nearby = state.nearby
    // solo se ofrece si aporta: distinta de lo escrito y sin menos detalle (no cambia "Carrera 4 # 5-72" por "Carrera 4")
    val nearbyAddress = nearby?.address?.takeIf {
        nearby.precision != GeoPrecision.AREA &&
            AddressFormValidator.normalize(it) != AddressFormValidator.normalize(state.address) &&
            (state.address.isBlank() || AddressText.afterSuggestion(state.address, it, nearby.houseNumber) != state.address)
    }
    val text = when {
        error != null -> error
        state.geoUnavailable -> "Búsqueda no disponible: escribe la dirección y ajusta el marcador"
        state.needsZoom -> "Acerca el mapa para ubicar el marcador sobre tu casa"
        state.isResolvingPoint -> "Buscando la dirección del marcador…"
        nearbyAddress != null -> "Cerca de $nearbyAddress"
        else -> "Ajusta el marcador para confirmar tu ubicación"
    }
    val showUse = error == null && !state.geoUnavailable && !state.needsZoom && !state.isResolvingPoint && nearbyAddress != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(16.dp),
            imageVector = if (error != null || state.geoUnavailable) Icons.Default.Info else Icons.Default.LocationOn,
            contentDescription = null,
            tint = if (error != null) AppTheme.colors.danger else AppTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (error != null) AppTheme.colors.danger else AppTheme.colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showUse) {
            // botón de texto compacto: un TextButton haría más alta la línea
            Text(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clickable(onClickLabel = "Usar esta dirección", onClick = onUseNearby)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                text = "Usar",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.primary
            )
        }
    }
}

private val MIN_MAP_HEIGHT = 170.dp
private val SUGGESTIONS_MAX_HEIGHT = 280.dp
private const val CAMERA_ANIMATION_MS = 700
private const val TAP_ANIMATION_MS = 300
