package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map.MapCameraController
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map.MapLibreView
import com.dogo.klotinecommercemvvm.ui.theme.BeigeContainer
import com.dogo.klotinecommercemvvm.ui.theme.BeigeOutline
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import com.dogo.klotinecommercemvvm.ui.theme.WarmGray
import com.dogo.klotinecommercemvvm.ui.theme.WarmGrayOutline

// Mapa con marcador fijo en el centro: el usuario arrastra el mapa (o lo toca) y el punto bajo el marcador
// es la ubicación de la dirección. Los controles se dibujan encima del mapa para no ocupar espacio del formulario.
@Composable
fun AddressMap(
    modifier: Modifier = Modifier,
    controller: MapCameraController,
    initialPoint: GeoPoint,
    initialZoom: Double,
    confirmed: Boolean,
    moving: Boolean,
    expanded: Boolean,
    isLocating: Boolean,
    mapReady: Boolean,
    unavailable: Boolean,
    onMapReady: () -> Unit,
    onStyleLoaded: () -> Unit,
    onLoadFailed: () -> Unit,
    onRetry: () -> Unit,
    onCameraMoveStarted: () -> Unit,
    onCameraIdle: (center: GeoPoint, zoom: Double, byUser: Boolean) -> Unit,
    onMapClick: (GeoPoint) -> Unit,
    onMyLocationClick: () -> Unit,
    onToggleExpanded: () -> Unit,
    onTouchChange: (Boolean) -> Unit
) {
    val currentOnTouchChange by rememberUpdatedState(onTouchChange)
    val pinLift by animateDpAsState(targetValue = if (moving) 10.dp else 0.dp, label = "pinLift")

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BeigeContainer)
            // avisa cuando hay un dedo sobre el mapa para que el formulario no le robe el gesto al desplazarse
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    currentOnTouchChange(true)
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                    } while (event.changes.any { it.pressed })
                    currentOnTouchChange(false)
                }
            }
    ) {
        // los botones de zoom solo cuando el mapa es alto; en mapas bajos basta con pellizcar
        val showZoomControls = expanded || maxHeight >= 240.dp

        MapLibreView(
            modifier = Modifier.fillMaxSize(),
            initialPoint = initialPoint,
            initialZoom = initialZoom,
            controller = controller,
            onMapReady = onMapReady,
            onStyleLoaded = onStyleLoaded,
            onLoadFailed = onLoadFailed,
            onCameraMoveStarted = onCameraMoveStarted,
            onCameraIdle = onCameraIdle,
            onMapClick = onMapClick
        )

        if (unavailable) {
            // sin mapa base (sin conexión o límite del servicio): se puede seguir escribiendo la dirección
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No se pudo cargar el mapa",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGray,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onRetry) { Text("Reintentar", color = Blue_800) }
            }
        } else {
            // sombra del punto exacto y marcador; la punta del ícono queda sobre el centro del mapa
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.25f))
            )
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = -PIN_TIP_OFFSET - pinLift)
                    .size(PIN_SIZE),
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Marcador de la dirección",
                tint = if (confirmed) Blue_800 else WarmGrayOutline
            )
        }

        MapControlButton(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            painter = painterResource(if (expanded) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen),
            contentDescription = if (expanded) "Reducir mapa" else "Ampliar mapa",
            onClick = onToggleExpanded
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showZoomControls) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(enabled = mapReady, onClick = { controller.zoomIn(ZOOM_ANIMATION_MS) }) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Acercar", tint = Blue_800)
                        }
                        HorizontalDivider(modifier = Modifier.width(24.dp), color = BeigeOutline)
                        IconButton(enabled = mapReady, onClick = { controller.zoomOut(ZOOM_ANIMATION_MS) }) {
                            Icon(painter = painterResource(R.drawable.ic_remove), contentDescription = "Alejar", tint = Blue_800)
                        }
                    }
                }
            }
            MapControlButton(
                painter = painterResource(R.drawable.ic_my_location),
                contentDescription = "Usar mi ubicación actual",
                loading = isLocating,
                onClick = onMyLocationClick
            )
        }

        MapAttribution(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 6.dp)
                // deja libre la columna de botones de la derecha
                .widthIn(max = maxWidth - 64.dp)
        )
    }
}

// Atribuciones obligatorias del mapa base (plan gratuito de Geoapify, OpenMapTiles y OpenStreetMap)
@Composable
private fun MapAttribution(modifier: Modifier) {
    val linkStyle = TextLinkStyles(style = SpanStyle(color = WarmGray))
    val text = buildAnnotatedString {
        withLink(LinkAnnotation.Url("https://www.geoapify.com/", linkStyle)) { append("Powered by Geoapify") }
        append(" | ")
        withLink(LinkAnnotation.Url("https://openmaptiles.org/", linkStyle)) { append("© OpenMapTiles") }
        append(" ")
        withLink(LinkAnnotation.Url("https://www.openstreetmap.org/copyright", linkStyle)) { append("© OpenStreetMap") }
        append(" contributors")
    }
    Text(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
        text = text,
        fontSize = 9.sp,
        lineHeight = 11.sp,
        color = WarmGray
    )
}

@Composable
private fun MapControlButton(
    modifier: Modifier = Modifier,
    painter: Painter,
    contentDescription: String,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 3.dp,
        enabled = !loading,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Blue_800
                )
            } else {
                Icon(
                    modifier = Modifier.size(22.dp),
                    painter = painter,
                    contentDescription = contentDescription,
                    tint = Blue_800
                )
            }
        }
    }
}

private val PIN_SIZE = 44.dp
// en el ícono LocationOn la punta está a 22/24 del alto: se sube el ícono para que la punta marque el centro
private val PIN_TIP_OFFSET = PIN_SIZE * (22f / 24f) - PIN_SIZE / 2
private const val ZOOM_ANIMATION_MS = 250
