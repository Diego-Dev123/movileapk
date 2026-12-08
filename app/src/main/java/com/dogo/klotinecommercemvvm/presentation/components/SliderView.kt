package com.optic.ecommerceappmvvm.presentation.components

import com.dogo.klotinecommercemvvm.core.ImageVariant
import com.dogo.klotinecommercemvvm.presentation.components.drawImageSkeleton
import com.dogo.klotinecommercemvvm.presentation.components.rememberShimmer

import androidx.compose.ui.draw.drawBehind
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.rememberAppImageRequest

private val PhotoShape = RoundedCornerShape(20.dp)
private val PlaceholderText
    @Composable get() = AppTheme.colors.textSecondary

/**
 * Carrusel de fotos del producto.
 *
 * Las fotos de catálogo llegan con proporciones y fondos muy distintos (cuadradas, apaisadas, PNG con
 * transparencia, fotos de estudio oscuras), así que no se recortan ni se estiran: cada foto se muestra
 * completa, con su proporción real, centrada y con esquinas redondeadas sobre el fondo del contenedor.
 * El fondo lo pone quien usa el slider (en el detalle, un degradado azul muy suave).
 *
 * @param contentPadding espacio alrededor de la foto (para dejar libres los botones superiores y los puntos).
 */
@Composable
fun SliderView(
    state: PagerState,
    images: List<String>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    HorizontalPager(
        state = state,
        modifier = modifier
    ) { page ->
        ProductPhoto(
            url = images[page],
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        )
    }
}

@Composable
private fun ProductPhoto(url: String, modifier: Modifier) {
    if (url.isBlank()) {
        PhotoPlaceholder(modifier, "Sin imagen")
        return
    }

    //sin crossfade de Coil: el fundido de entrada se hace aquí, sobre la foto ya medida
    val request = rememberAppImageRequest(url, crossfade = false, variant = ImageVariant.Large)

    SubcomposeAsyncImage(
        model = request,
        contentDescription = "Foto del producto",
        modifier = modifier,
        loading = {
            val c = AppTheme.colors
            val shimmer = rememberShimmer()
            Box(Modifier.fillMaxSize().drawBehind { drawImageSkeleton(c, shimmer) })
        },
        error = { PhotoPlaceholder(Modifier.fillMaxSize(), "Imagen no disponible") },
        success = { success ->
            val size = success.painter.intrinsicSize
            val ratio = if (size.isSpecified && size.width > 0f && size.height > 0f) size.width / size.height else 1f
            val fade = remember { Animatable(0f) }
            LaunchedEffect(Unit) { fade.animateTo(1f, tween(250)) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = fade.value },
                contentAlignment = Alignment.Center
            ) {
                //la caja toma exactamente la proporción de la foto, así las esquinas redondeadas
                //quedan sobre la foto y no sobre el espacio vacío que sobraría con ContentScale.Fit
                Image(
                    painter = success.painter,
                    contentDescription = "Foto del producto",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .aspectRatio(ratio)
                        .clip(PhotoShape)
                )
            }
        }
    )
}

@Composable
private fun PhotoPlaceholder(modifier: Modifier, message: String) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(AppTheme.colors.card.copy(alpha = 0.75f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(36.dp),
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = AppTheme.colors.info
            )
        }
        Text(
            text = message,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = PlaceholderText
        )
    }
}
