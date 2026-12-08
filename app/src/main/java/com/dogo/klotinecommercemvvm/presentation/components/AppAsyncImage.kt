package com.dogo.klotinecommercemvvm.presentation.components

import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.dogo.klotinecommercemvvm.core.ImageUrl
import com.dogo.klotinecommercemvvm.core.ImageVariant
import com.dogo.klotinecommercemvvm.ui.theme.AppColors

private const val TAG = "ImageDebug"

/**
 * Imagen remota/local de la app. Envuelve [AsyncImage] para que todas las pantallas compartan:
 *  - la variante pedida al backend ([ImageVariant]): miniatura WebP en listados, mayor resolución en detalle;
 *  - normalización de la URL ([ImageUrl]), también para URLs viejas guardadas en Room o sesión;
 *  - skeleton neumórfico con brillo mientras carga y bloque con icono si falla o no hay URL;
 *  - caché en memoria y disco del ImageLoader global (ImageModule): una imagen ya vista no se descarga otra vez.
 */
@Composable
fun AppAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    variant: ImageVariant = ImageVariant.Medium
) {
    val request = rememberAppImageRequest(model, variant = variant)
    val icon = rememberVectorPainter(Icons.Default.ShoppingCart)
    val c = AppTheme.colors
    val failed = remember(icon, c) { StatusPainter(icon, c.sunken, c.textTertiary) }

    // el estado se lee en la fase de dibujo: al terminar de cargar solo se redibuja, no se recompone la lista
    val loading = remember(request) { mutableStateOf(model != null) }
    val shimmer = if (loading.value) rememberShimmer() else null

    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        modifier = modifier.drawBehind { if (loading.value) drawImageSkeleton(c, shimmer) },
        error = failed,
        fallback = failed,
        contentScale = contentScale,
        onLoading = { loading.value = true },
        onSuccess = { loading.value = false },
        onError = { loading.value = false }
    )
}

/** Petición de imagen con la URL ya normalizada. Compartida por [AppAsyncImage] y el slider del detalle. */
@Composable
fun rememberAppImageRequest(
    model: Any?,
    crossfade: Boolean = true,
    variant: ImageVariant = ImageVariant.Medium
): ImageRequest {
    val context = LocalContext.current
    return remember(model, crossfade, variant) {
        val data = if (model is String) resolveForDisplay(model, variant, context.isDebuggable()) else model
        ImageRequest.Builder(context)
            .data(data)
            .crossfade(crossfade)
            .build()
    }
}

/** Bloque hundido (neumórfico) con brillo: mismo estilo que los skeletons de las listas, en claro y oscuro. */
internal fun DrawScope.drawImageSkeleton(c: AppColors, shimmer: State<Float>?) {
    drawRect(c.skeletonBase)
    val p = shimmer?.value ?: 0f
    if (p > 0f) {
        val w = size.width
        val x = -w + p * 2.5f * w
        drawRect(
            Brush.linearGradient(
                listOf(c.skeletonBase, c.skeletonHighlight, c.skeletonBase),
                start = Offset(x, 0f), end = Offset(x + w * 0.8f, size.height)
            )
        )
    }
    // bordes interiores: sombra arriba-izquierda y luz abajo-derecha, como una superficie hundida
    val edge = minOf(8.dp.toPx(), size.minDimension / 4f)
    val shade = Color.Black.copy(alpha = 0.07f)
    val light = c.skeletonHighlight.copy(alpha = 0.55f)
    drawRect(Brush.verticalGradient(listOf(shade, Color.Transparent), 0f, edge), size = Size(size.width, edge))
    drawRect(Brush.horizontalGradient(listOf(shade, Color.Transparent), 0f, edge), size = Size(edge, size.height))
    drawRect(
        Brush.verticalGradient(listOf(Color.Transparent, light), size.height - edge, size.height),
        topLeft = Offset(0f, size.height - edge), size = Size(size.width, edge)
    )
    drawRect(
        Brush.horizontalGradient(listOf(Color.Transparent, light), size.width - edge, size.width),
        topLeft = Offset(size.width - edge, 0f), size = Size(edge, size.height)
    )
}

private fun resolveForDisplay(raw: String, variant: ImageVariant, debug: Boolean): String {
    val resolved = ImageUrl.variant(raw, variant) ?: raw
    if (debug && resolved != raw) Log.d(TAG, "URL: $raw -> $resolved")
    return resolved
}

private fun android.content.Context.isDebuggable(): Boolean =
    (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0


/** Fondo gris que ocupa todo el espacio disponible, con un icono centrado opcional. */
private class StatusPainter(
    private val icon: Painter?,
    private val background: androidx.compose.ui.graphics.Color,
    private val tint: androidx.compose.ui.graphics.Color
) : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(background)
        val painter = icon ?: return
        val side = size.minDimension * 0.35f
        translate(left = (size.width - side) / 2f, top = (size.height - side) / 2f) {
            with(painter) {
                draw(size = Size(side, side), colorFilter = ColorFilter.tint(tint))
            }
        }
    }
}
