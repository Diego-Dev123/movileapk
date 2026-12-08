package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppColors
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.LocalReducedMotion
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

/** Variantes de botón: cada una resuelve sus colores a partir de la paleta activa. */
@Immutable
sealed class ButtonVariant {
    abstract fun container(c: AppColors): Color
    abstract fun content(c: AppColors): Color
    open val depth: NeuDepth = NeuDepth.Medium

    // acción principal: azul de marca en relieve
    data object Primary : ButtonVariant() {
        override fun container(c: AppColors) = c.primary
        override fun content(c: AppColors) = c.onPrimary
    }

    // acción secundaria: mismo material de la superficie, texto de marca
    data object Secondary : ButtonVariant() {
        override fun container(c: AppColors) = c.card
        override fun content(c: AppColors) = c.primary
    }

    data object Accent : ButtonVariant() {
        override fun container(c: AppColors) = c.accent
        override fun content(c: AppColors) = if (c.isDark) Color(0xFF062A1E) else Color.White
    }

    data object Danger : ButtonVariant() {
        override fun container(c: AppColors) = c.danger
        override fun content(c: AppColors) = if (c.isDark) Color(0xFF3A0A10) else Color.White
    }

    // sin relieve: acciones terciarias dentro de tarjetas o diálogos
    data object Ghost : ButtonVariant() {
        override fun container(c: AppColors) = Color.Transparent
        override fun content(c: AppColors) = c.primary
        override val depth: NeuDepth = NeuDepth.Flat
    }
}

enum class ButtonSize(val height: Dp, val horizontal: Dp, val icon: Dp) {
    Small(40.dp, 14.dp, 18.dp), Medium(48.dp, 20.dp, 20.dp), Large(56.dp, 24.dp, 22.dp)
}

@Composable
fun NeuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    size: ButtonSize = ButtonSize.Large,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = Radius.md
) {
    val c = AppTheme.colors
    val active = enabled && !loading
    val container by animateColorAsState(
        if (enabled || variant == ButtonVariant.Ghost) variant.container(c) else c.disabledContainer,
        Motion.enter(), label = "btnBg"
    )
    val content = if (enabled) variant.content(c) else c.disabledContent
    NeuSurface(
        modifier = modifier.defaultMinSize(minHeight = size.height).semantics { if (loading) contentDescription = "$text, cargando" },
        shape = shape,
        depth = if (enabled) variant.depth else NeuDepth.Flat,
        color = container,
        onClick = if (active) onClick else null,
        enabled = active,
        haptic = variant != ButtonVariant.Ghost
    ) {
        Box(Modifier.padding(horizontal = size.horizontal), contentAlignment = Alignment.Center) {
            // el texto se mantiene medido debajo del indicador: el botón no cambia de tamaño al cargar
            AnimatedContent(
                targetState = loading,
                transitionSpec = { fadeIn(Motion.enter(160)) togetherWith fadeOut(Motion.exit(120)) },
                label = "btnLoading"
            ) { isLoading ->
                if (isLoading) {
                    Box(Modifier.height(size.height), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = content, strokeWidth = 2.5.dp)
                    }
                } else {
                    Row(
                        Modifier.height(size.height),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (icon != null) {
                            Icon(icon, null, Modifier.size(size.icon), tint = content)
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            text = text,
                            color = content,
                            style = if (size == ButtonSize.Small) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (trailingIcon != null) {
                            Spacer(Modifier.width(8.dp))
                            Icon(trailingIcon, null, Modifier.size(size.icon), tint = content)
                        }
                    }
                }
            }
        }
    }
}

/** Botón redondo de icono (volver, cerrar, favoritos, acciones de tarjeta). */
@Composable
fun NeuIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    depth: NeuDepth = NeuDepth.Low,
    badge: Int = 0,
    // botón de acción principal (p. ej. enviar): relleno de marca
    container: Color? = null
) {
    val c = AppTheme.colors
    Box(modifier) {
        NeuSurface(
            modifier = Modifier.size(size).semantics { if (contentDescription != null) this.contentDescription = contentDescription },
            shape = CircleShape,
            depth = if (selected) NeuDepth.Sunken else depth,
            color = if (enabled) container else null,
            onClick = onClick,
            enabled = enabled,
            haptic = true
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(size * 0.48f),
                    tint = when {
                        !enabled -> c.disabledContent
                        tint != null -> tint
                        selected -> c.primary
                        else -> c.textSecondary
                    }
                )
            }
        }
        if (badge > 0) CountBadge(badge, Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-2).dp))
    }
}

@Composable
fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Box(
        modifier
            .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
            .clip(Radius.pill)
            .background(c.danger)
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            color = if (c.isDark) Color(0xFF3A0A10) else Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Chip de filtro: en relieve sin elegir, hundido y con color de marca al elegirlo. */
@Composable
fun NeuChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    count: Int? = null
) {
    val c = AppTheme.colors
    val content by animateColorAsState(if (selected) c.primary else c.textSecondary, Motion.enter(), label = "chip")
    NeuSurface(
        modifier = modifier.height(38.dp),
        shape = Radius.pill,
        depth = if (selected) NeuDepth.Inset(3.dp) else NeuDepth.Low,
        onClick = onClick,
        role = Role.Tab
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(16.dp), tint = content)
            Text(text, color = content, style = MaterialTheme.typography.labelLarge, maxLines = 1,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
            if (count != null) {
                Text(count.toString(), color = if (selected) c.primary else c.textTertiary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/** Interruptor: pista hundida y perilla en relieve que se desliza con resorte. */
@Composable
fun NeuSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null
) {
    val c = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val x by animateDpAsState(if (checked) 22.dp else 0.dp, if (reduced) Motion.release() else Motion.settle(), label = "thumb")
    val track by animateColorAsState(if (checked) c.primarySoft else c.sunken, Motion.enter(), label = "track")
    val knob by animateColorAsState(if (checked) c.primary else c.card, Motion.enter(), label = "knob")
    Box(
        modifier
            .size(width = 52.dp, height = 30.dp)
            .neumorphic(c, Radius.pill, NeuDepth.Inset(3.dp), track)
            .clip(Radius.pill)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            }
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription }
            .padding(4.dp)
    ) {
        Box(
            Modifier
                .offset(x = x)
                .size(22.dp)
                .neumorphic(c, CircleShape, NeuDepth.Raised(2.dp), if (enabled) knob else c.disabledContainer)
        )
    }
}

/** Selector de cantidad (carrito, devoluciones). */
@Composable
fun NeuStepper(
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 1,
    max: Int = 99
) {
    val c = AppTheme.colors
    NeuSurface(modifier = modifier.height(40.dp), shape = Radius.pill, depth = NeuDepth.Sunken) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
            StepperButton(AppIcons.Remove, "Quitar uno", value > min) { onChange(value - 1) }
            AnimatedContent(
                targetState = value,
                transitionSpec = { fadeIn(Motion.enter(140)) togetherWith fadeOut(Motion.exit(100)) },
                label = "qty"
            ) { v ->
                Text(
                    v.toString(),
                    modifier = Modifier.widthIn(min = 28.dp),
                    color = c.textPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            StepperButton(Icons.Default.Add, "Agregar uno", value < max) { onChange(value + 1) }
        }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    NeuIconButton(icon, description, onClick, size = 32.dp, enabled = enabled, depth = NeuDepth.Raised(2.dp))
}

// botón de texto mínimo (enlaces dentro de formularios)
@Composable
fun NeuTextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color? = null) {
    val c = AppTheme.colors
    Text(
        text = text,
        color = color ?: c.primary,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
            .clip(Radius.xs)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    )
}

val NoPadding = PaddingValues(0.dp)
