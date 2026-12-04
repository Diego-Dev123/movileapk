package com.dogo.klotinecommercemvvm.presentation.components

import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.dogo.klotinecommercemvvm.core.ImageUrl

private const val TAG = "ImageDebug"
private val ImageBackground = Color(0xFFE9ECF1)
private val ImageIconTint = Color(0xFF9CA3AF)

/**
 * Imagen remota/local de la app. Envuelve [AsyncImage] para que todas las pantallas compartan:
 *  - normalización de la URL ([ImageUrl]) antes de pedirla, también para URLs viejas guardadas en Room o sesión;
 *  - estado de carga (bloque gris neutro) y de error / URL vacía (bloque gris con icono);
 *  - el tamaño de decodificación lo resuelve Coil según el layout, así que no se carga más resolución de la necesaria.
 */
@Composable
fun AppAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val request = rememberAppImageRequest(model)
    val icon = rememberVectorPainter(Icons.Default.ShoppingCart)
    val failed = remember(icon) { StatusPainter(icon) }

    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        modifier = modifier,
        placeholder = LoadingPainter,
        error = failed,
        fallback = failed,
        contentScale = contentScale
    )
}

/** Petición de imagen con la URL ya normalizada. Compartida por [AppAsyncImage] y el slider del detalle. */
@Composable
fun rememberAppImageRequest(model: Any?, crossfade: Boolean = true): ImageRequest {
    val context = LocalContext.current
    return remember(model, crossfade) {
        val data = if (model is String) resolveForDisplay(model, context.isDebuggable()) else model
        ImageRequest.Builder(context)
            .data(data)
            .crossfade(crossfade)
            .build()
    }
}

private fun resolveForDisplay(raw: String, debug: Boolean): String {
    val resolved = ImageUrl.normalize(raw) ?: raw
    if (debug && resolved != raw) Log.d(TAG, "URL corregida: $raw -> $resolved")
    return resolved
}

private fun android.content.Context.isDebuggable(): Boolean =
    (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

//el estado de carga no tiene estado propio: una única instancia compartida por todas las imágenes
private val LoadingPainter = StatusPainter(icon = null)

/** Fondo gris que ocupa todo el espacio disponible, con un icono centrado opcional. */
private class StatusPainter(private val icon: Painter?) : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(ImageBackground)
        val painter = icon ?: return
        val side = size.minDimension * 0.35f
        translate(left = (size.width - side) / 2f, top = (size.height - side) / 2f) {
            with(painter) {
                draw(size = Size(side, side), colorFilter = ColorFilter.tint(ImageIconTint))
            }
        }
    }
}
