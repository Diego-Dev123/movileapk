package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val SkeletonColor = Color(0xFFD9DCE3)

// Skeleton con las medidas exactas de ClientAddressListItem (mismo marco, padding, ícono y botones)
@Composable
fun AddressListSkeleton(paddingValues: PaddingValues, count: Int = 6) {
    val transition = rememberInfiniteTransition(label = "addressSkeleton")
    val alpha = transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "addressSkeletonAlpha"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(top = 8.dp)
            .clipToBounds()
            .semantics { contentDescription = "Cargando direcciones" }
    ) {
        repeat(count) { AddressSkeletonCard(alpha) }
    }
}

@Composable
private fun AddressSkeletonCard(alpha: State<Float>) {
    Card(
        modifier = Modifier
            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 6.dp)
            .fillMaxWidth(),
        shape = AddressCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AddressCardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonBlock(alpha, Modifier.size(AddressIconSize), 12.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 8.dp)
            ) {
                // título de una línea (interlínea 22) + 2 dp + detalle de una línea (interlínea 16), como la tarjeta real
                SkeletonBlock(alpha, Modifier.padding(vertical = 3.dp).fillMaxWidth(0.7f).height(16.dp))
                SkeletonBlock(alpha, Modifier.padding(top = 4.dp, bottom = 2.dp).fillMaxWidth(0.85f).height(12.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(alpha, Modifier.size(36.dp), 18.dp)
                SkeletonBlock(alpha, Modifier.size(36.dp), 18.dp)
            }
        }
    }
}

// el estado se lee solo al dibujar: la animación no recompone la lista
@Composable
private fun SkeletonBlock(alpha: State<Float>, modifier: Modifier, radius: Dp = 8.dp) {
    Spacer(
        modifier = modifier.drawBehind {
            drawRoundRect(
                color = SkeletonColor.copy(alpha = alpha.value),
                cornerRadius = CornerRadius(radius.toPx())
            )
        }
    )
}
