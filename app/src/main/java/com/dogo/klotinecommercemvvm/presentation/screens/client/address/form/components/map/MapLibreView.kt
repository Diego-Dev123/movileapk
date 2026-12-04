package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/** Controla la cámara del mapa desde Compose sin exponer los tipos de MapLibre al resto de la pantalla. */
class MapCameraController {
    internal var map: MapLibreMap? = null
    // la siguiente animación la pidió el usuario (tocar el mapa): al terminar cuenta como un ajuste manual
    internal var nextMoveByUser = false

    val isReady: Boolean get() = map != null

    val zoom: Double? get() = map?.cameraPosition?.zoom

    fun animateTo(point: GeoPoint, zoom: Double?, durationMs: Int, byUser: Boolean = false) {
        val map = map ?: return
        nextMoveByUser = byUser
        val target = LatLng(point.latitude, point.longitude)
        val update = if (zoom != null) CameraUpdateFactory.newLatLngZoom(target, zoom) else CameraUpdateFactory.newLatLng(target)
        map.animateCamera(update, durationMs)
    }

    // los botones de zoom son un ajuste del usuario, igual que pellizcar
    fun zoomIn(durationMs: Int) {
        val map = map ?: return
        nextMoveByUser = true
        map.animateCamera(CameraUpdateFactory.zoomIn(), durationMs)
    }

    fun zoomOut(durationMs: Int) {
        val map = map ?: return
        nextMoveByUser = true
        map.animateCamera(CameraUpdateFactory.zoomOut(), durationMs)
    }
}

/**
 * MapView de MapLibre dentro de Compose, atado al ciclo de vida de la pantalla: se pausa al salir, se
 * reanuda al volver y se destruye al cerrarla. Usa TextureView para respetar las esquinas redondeadas y las
 * animaciones de Compose. Sin rotación ni inclinación: el mapa de una dirección siempre mira al norte.
 */
@Composable
fun MapLibreView(
    modifier: Modifier = Modifier,
    initialPoint: GeoPoint,
    initialZoom: Double,
    controller: MapCameraController,
    onMapReady: () -> Unit,
    onStyleLoaded: () -> Unit,
    onLoadFailed: () -> Unit,
    onCameraMoveStarted: () -> Unit,
    onCameraIdle: (center: GeoPoint, zoom: Double, byUser: Boolean) -> Unit,
    onMapClick: (GeoPoint) -> Unit
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val currentOnMapReady by rememberUpdatedState(onMapReady)
    val currentOnStyleLoaded by rememberUpdatedState(onStyleLoaded)
    val currentOnLoadFailed by rememberUpdatedState(onLoadFailed)
    val currentOnMoveStarted by rememberUpdatedState(onCameraMoveStarted)
    val currentOnIdle by rememberUpdatedState(onCameraIdle)
    val currentOnClick by rememberUpdatedState(onMapClick)

    val mapView = remember {
        MapLibreSetup.ensureInitialized(context)
        val options = MapLibreMapOptions.createFromAttributes(context)
            .textureMode(true)
            .camera(
                CameraPosition.Builder()
                    .target(LatLng(initialPoint.latitude, initialPoint.longitude))
                    .zoom(initialZoom)
                    .build()
            )
            .minZoomPreference(MIN_ZOOM)
            .maxZoomPreference(MAX_ZOOM)
            .rotateGesturesEnabled(false)
            .tiltGesturesEnabled(false)
            .compassEnabled(false)
            .logoEnabled(false)
            // las atribuciones se dibujan en Compose, siempre visibles (ver AddressMap)
            .attributionEnabled(false)
        MapView(context, options)
    }

    DisposableEffect(lifecycle, mapView) {
        // al agregar el observador se reciben de una vez los eventos hasta el estado actual (create, start, resume)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit // ON_DESTROY se atiende en onDispose
            }
        }
        lifecycle.addObserver(observer)

        val failListener = MapView.OnDidFailLoadingMapListener { currentOnLoadFailed() }
        mapView.addOnDidFailLoadingMapListener(failListener)

        mapView.getMapAsync { map ->
            map.setLatLngBoundsForCameraTarget(COLOMBIA_BOUNDS)
            map.uiSettings.apply {
                isAttributionEnabled = false
                isLogoEnabled = false
                isCompassEnabled = false
                isRotateGesturesEnabled = false
                isTiltGesturesEnabled = false
                setDisableRotateWhenScaling(true)
            }
            var movedByUser = false
            map.addOnCameraMoveStartedListener { reason ->
                // gestos (arrastrar, pellizcar, doble toque) o animación pedida por un toque/botón del usuario.
                // Las animaciones del ViewModel y los ajustes internos del mapa al cargar no cuentan: así no hay ciclos
                movedByUser = movedByUser ||
                    reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE ||
                    controller.nextMoveByUser
                currentOnMoveStarted()
            }
            map.addOnCameraIdleListener {
                val position = map.cameraPosition
                val target = position.target
                if (target != null) currentOnIdle(GeoPoint(target.latitude, target.longitude), position.zoom, movedByUser)
                movedByUser = false
                controller.nextMoveByUser = false
            }
            map.addOnMapClickListener { latLng ->
                currentOnClick(GeoPoint(latLng.latitude, latLng.longitude))
                true
            }
            controller.map = map
            currentOnMapReady()
            map.setStyle(Style.Builder().fromUri(MapLibreSetup.STYLE_URL)) { currentOnStyleLoaded() }
        }

        onDispose {
            lifecycle.removeObserver(observer)
            mapView.removeOnDidFailLoadingMapListener(failListener)
            controller.map = null
            // se baja el mapa en orden según el estado en que quedó la pantalla
            val state = lifecycle.currentState
            if (state.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (state.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            mapView.onDestroy()
        }
    }

    AndroidView(modifier = modifier, factory = { mapView })
}

/** Vuelve a pedir el estilo (p. ej. después de un error de red). */
fun MapCameraController.reloadStyle(onLoaded: () -> Unit) {
    map?.setStyle(Style.Builder().fromUri(MapLibreSetup.STYLE_URL)) { onLoaded() }
}

const val MIN_ZOOM = 3.5
const val MAX_ZOOM = 19.0

private val COLOMBIA_BOUNDS: LatLngBounds = LatLngBounds.from(
    GeoUtils.COLOMBIA_MAX_LAT, GeoUtils.COLOMBIA_MAX_LNG, GeoUtils.COLOMBIA_MIN_LAT, GeoUtils.COLOMBIA_MIN_LNG
)
