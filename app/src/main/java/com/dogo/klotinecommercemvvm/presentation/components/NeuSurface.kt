package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.LocalReducedMotion
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

/**
 * Progreso de presión 0..1 animado (rápido al hundir, un poco más lento al soltar). Interrumpible:
 * si el dedo se levanta a mitad, la animación se revierte desde donde va.
 */
@Composable
fun rememberPressProgress(interaction: MutableInteractionSource, enabled: Boolean = true): State<Float> {
    val pressed by interaction.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    return animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = if (reduced) Motion.release() else if (pressed) Motion.press() else Motion.release(),
        label = "press"
    )
}

/**
 * Superficie base de todo el sistema. Sin [onClick] es estática; con [onClick] se hunde al presionar
 * (sombra externa -> interna + escala 0.98) y da un toque háptico suave.
 */
@Composable
fun NeuSurface(
    modifier: Modifier = Modifier,
    shape: Shape = Radius.md,
    depth: NeuDepth = NeuDepth.Medium,
    color: Color? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    haptic: Boolean = false,
    role: Role = Role.Button,
    interaction: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit
) {
    val colors = AppTheme.colors
    val press = rememberPressProgress(interaction, enabled && onClick != null)
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val fill = color ?: if (depth is NeuDepth.Inset) colors.sunken else colors.card
    Box(
        modifier = modifier
            .graphicsLayer {
                if (!reduced && onClick != null) {
                    val s = 1f - 0.02f * press.value
                    scaleX = s; scaleY = s
                }
            }
            .neumorphic(colors, shape, depth, fill) { press.value }
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = role
                ) {
                    if (haptic) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                } else Modifier
            ),
        propagateMinConstraints = true
    ) { content() }
}

// tarjeta neumórfica base de la app; si es clicable se "hunde" al presionarla
@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    shape: Shape = Radius.md,
    elevation: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(Spacing.lg),
    onClick: (() -> Unit)? = null,
    color: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    NeuSurface(
        modifier = modifier,
        shape = shape,
        depth = if (elevation <= 0.dp) NeuDepth.Flat else NeuDepth.Raised(elevation),
        color = color,
        onClick = onClick
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}

// panel hundido: agrupa contenido secundario (resúmenes, notas, totales)
@Composable
fun NeuWell(
    modifier: Modifier = Modifier,
    shape: Shape = Radius.md,
    contentPadding: PaddingValues = PaddingValues(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit
) {
    NeuSurface(modifier = modifier, shape = shape, depth = NeuDepth.Sunken) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}

// selector segmentado: pista hundida con un "botón" en relieve que se desliza con resorte
@Composable
fun <T> NeuSegmented(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val index = options.indexOf(selected).coerceAtLeast(0)
    NeuSurface(modifier = modifier.fillMaxWidth().height(48.dp), shape = Radius.pill, depth = NeuDepth.Sunken) {
        BoxWithConstraints(Modifier.padding(4.dp)) {
            val segment = maxWidth / options.size.coerceAtLeast(1)
            val x by animateDpAsState(
                targetValue = segment * index,
                animationSpec = if (reduced) Motion.release() else Motion.settle(),
                label = "segment"
            )
            Box(
                Modifier
                    .offset(x = x)
                    .width(segment)
                    .height(40.dp)
                    .neumorphic(colors, Radius.pill, NeuDepth.Low)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                options.forEachIndexed { i, option ->
                    val isSelected = i == index
                    val textColor by animateColorAsState(
                        if (isSelected) colors.primary else colors.textSecondary, Motion.enter(), label = "segText"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(Radius.pill)
                            .semantics { this.selected = isSelected }
                            .clickable(role = Role.Tab, indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                if (!isSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label(option),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
