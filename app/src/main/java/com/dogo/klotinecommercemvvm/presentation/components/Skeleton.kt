package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.State
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppColors
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.LocalReducedMotion
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

/**
 * Brillo de carga compartido. El estado se lee solo en la fase de dibujo (drawBehind): la lista
 * no se recompone en cada frame. Con movimiento reducido el bloque queda estático.
 */
@Composable
fun rememberShimmer(): State<Float> {
    val reduced = LocalReducedMotion.current
    val t = rememberInfiniteTransition(label = "shimmer")
    return t.animateFloat(
        initialValue = 0f,
        targetValue = if (reduced) 0f else 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX"
    )
}

fun Modifier.skeleton(colors: AppColors, progress: State<Float>, radius: Dp = 8.dp): Modifier = drawBehind {
    val r = CornerRadius(radius.toPx())
    drawRoundRect(colors.skeletonBase, cornerRadius = r)
    val p = progress.value
    if (p > 0f) {
        val w = size.width
        val x = -w + p * 2.5f * w
        drawRoundRect(
            Brush.linearGradient(
                listOf(colors.skeletonBase, colors.skeletonHighlight, colors.skeletonBase),
                start = Offset(x, 0f), end = Offset(x + w * 0.8f, size.height)
            ),
            cornerRadius = r
        )
    }
}

@Composable
fun SkeletonBox(modifier: Modifier, radius: Dp = 8.dp, progress: State<Float> = rememberShimmer()) {
    Box(modifier.skeleton(AppTheme.colors, progress, radius))
}

@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(),
    imageOnSide: Boolean = false,
    count: Int = 6
) {
    val shimmer = rememberShimmer()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = Spacing.screenH, vertical = Spacing.md)
            .clipToBounds()
            .semantics { contentDescription = "Cargando" },
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        repeat(count) {
            if (imageOnSide) SkeletonSideCard(shimmer) else SkeletonTopCard(shimmer)
        }
    }
}

@Composable
private fun SkeletonSideCard(shimmer: State<Float>) {
    val c = AppTheme.colors
    NeuCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(84.dp).skeleton(c, shimmer, 14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth(0.75f).height(16.dp).skeleton(c, shimmer))
                Box(Modifier.fillMaxWidth(0.5f).height(12.dp).skeleton(c, shimmer))
                Box(Modifier.fillMaxWidth(0.3f).height(18.dp).skeleton(c, shimmer))
            }
        }
    }
}

@Composable
private fun SkeletonTopCard(shimmer: State<Float>) {
    val c = AppTheme.colors
    NeuCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.md)) {
        Box(Modifier.fillMaxWidth().aspectRatio(2.2f).skeleton(c, shimmer, 14.dp))
        Box(Modifier.padding(top = 12.dp).fillMaxWidth(0.6f).height(16.dp).skeleton(c, shimmer))
    }
}

// para formularios y detalles: bloques de texto
@Composable
fun SkeletonDetail(modifier: Modifier = Modifier, paddingValues: PaddingValues = PaddingValues()) {
    val c = AppTheme.colors
    val shimmer = rememberShimmer()
    Column(
        modifier.fillMaxSize().padding(paddingValues).padding(Spacing.screenH).semantics { contentDescription = "Cargando" },
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        NeuCard(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth(0.4f).height(14.dp).skeleton(c, shimmer))
            Box(Modifier.padding(top = 12.dp).fillMaxWidth(0.7f).height(24.dp).skeleton(c, shimmer))
        }
        repeat(3) {
            NeuCard(Modifier.fillMaxWidth(), shape = Radius.md) {
                Box(Modifier.fillMaxWidth().height(14.dp).skeleton(c, shimmer))
                Box(Modifier.padding(top = 10.dp).fillMaxWidth(0.8f).height(14.dp).skeleton(c, shimmer))
                Box(Modifier.padding(top = 10.dp).fillMaxWidth(0.5f).height(14.dp).skeleton(c, shimmer))
            }
        }
    }
}
