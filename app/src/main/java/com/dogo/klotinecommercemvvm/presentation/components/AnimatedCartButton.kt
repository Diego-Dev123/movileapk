package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.LocalReducedMotion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

//espera a que termine la transición de la pantalla, para que la entrada del carrito se vea completa
private const val StartDelayMillis = 300L
private const val ArrivalMillis = 700

private val ArrivalDistance = 140.dp   // desde cuánto más a la izquierda llega rodando
private val HopHeight = 3.dp           // salto muy pequeño

/** Producto que cae dentro del carrito. Las medidas van en una cuadrícula de 24x24. */
private class CartProduct(val left: Float, val top: Float, val width: Float, val height: Float)

//en el orden en que caen: los dos del fondo y uno encima, que sobresale para que se vea lleno.
//Quedan separados entre sí y de las líneas del carrito: pegados se veían como una mancha
private val CartProducts = listOf(
    CartProduct(left = 8.6f, top = 9.9f, width = 4.4f, height = 4f),
    CartProduct(left = 14f, top = 9.9f, width = 4.4f, height = 4f),
    CartProduct(left = 11f, top = 1.4f, width = 5f, height = 4.6f)
)

//altura desde la que cae cada producto, en unidades de la cuadrícula
private const val DropHeight = 10f

/**
 * Botón del carrito de la barra superior. Al entrar a la pantalla, un carrito vacío llega rodando y se llena;
 * después se queda en su sitio dando saltos muy pequeños.
 */
@Composable
fun AnimatedCartButton(onClick: () -> Unit) {
    val arrival = remember { Animatable(0f) }   // 0 = fuera de su sitio, 1 = en su sitio
    val drops = remember { CartProducts.map { Animatable(0f) } }
    val hop = remember { Animatable(0f) }       // 0 = apoyado, 1 = arriba

    LaunchedEffect(Unit) {
        delay(StartDelayMillis)
        arrival.animateTo(1f, tween(ArrivalMillis, easing = FastOutSlowInEasing))
        drops.forEach { drop ->
            drop.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 600f))
        }
        //un único saltito al llenarse: se ve decenas de veces al día, no debe moverse sin parar
        hop.animateTo(1f, tween(160, easing = LinearOutSlowInEasing))
        hop.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }

    val colors = AppTheme.colors
    val reduced = LocalReducedMotion.current
    LaunchedEffect(reduced) { if (reduced) { arrival.snapTo(1f); drops.forEach { it.snapTo(1f) } } }
    NeuSurface(
        onClick = onClick,
        shape = CircleShape,
        depth = NeuDepth.Low,
        //los valores se leen dentro de la capa: animar no recompone la barra.
        //Se mueve el botón entero porque IconButton recorta lo que se salga de él
        modifier = Modifier.graphicsLayer {
            //en píxeles enteros: a medio píxel los bordes se ven borrosos
            translationX = ((arrival.value - 1f) * ArrivalDistance.toPx()).roundToInt().toFloat()
            translationY = (-hop.value * HopHeight.toPx()).roundToInt().toFloat()
            alpha = (arrival.value * 4f).coerceIn(0f, 1f)
        }
    ) {
        Canvas(
            modifier = Modifier
                .padding(8.dp)
                .size(26.dp)
                .semantics { contentDescription = "Ver carrito" }
        ) {
            val unit = size.width / 24f
            drops.forEachIndexed { index, drop ->
                drawProduct(CartProducts[index], progress = drop.value, unit = unit, color = if (index == 1) colors.primary else colors.accent)
            }
            //el carrito se dibuja encima para que los productos queden dentro
            drawEmptyCart(unit, colors.primary)
        }
    }
}

private fun DrawScope.drawProduct(product: CartProduct, progress: Float, unit: Float, color: Color) {
    if (progress <= 0f) return
    //con el rebote, progress pasa un poco de 1: el producto se hunde apenas y vuelve
    val fall = (1f - progress) * DropHeight
    //bordes ajustados a píxeles enteros para que se vean definidos
    fun snap(value: Float) = (value * unit).roundToInt().toFloat()
    drawRoundRect(
        color = color,
        topLeft = Offset(snap(product.left), snap(product.top - fall)),
        size = Size(snap(product.width), snap(product.height)),
        cornerRadius = CornerRadius(1.1f * unit),
        alpha = (progress * 5f).coerceIn(0f, 1f)
    )
}

private fun DrawScope.drawEmptyCart(unit: Float, ink: Color) {
    val stroke = Stroke(width = 1.7f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)

    //mango y base de la canasta
    val handle = Path().apply {
        moveTo(1.6f * unit, 3.8f * unit)
        lineTo(4.6f * unit, 3.8f * unit)
        lineTo(7.4f * unit, 16f * unit)
        lineTo(19.4f * unit, 16f * unit)
    }
    //borde superior y frente de la canasta
    val basket = Path().apply {
        moveTo(5.5f * unit, 7.8f * unit)
        lineTo(22.2f * unit, 7.8f * unit)
        lineTo(19.4f * unit, 16f * unit)
    }
    drawPath(path = handle, color = ink, style = stroke)
    drawPath(path = basket, color = ink, style = stroke)

    //ruedas
    drawCircle(color = ink, radius = 1.9f * unit, center = Offset(9f * unit, 20.4f * unit))
    drawCircle(color = ink, radius = 1.9f * unit, center = Offset(17.8f * unit, 20.4f * unit))
}
