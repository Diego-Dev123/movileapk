package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.LocalReducedMotion
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neuGroove
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

/** Barra superior: transparente sobre el fondo, botón de volver en relieve y acciones a la derecha. */
@Composable
fun NeuTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val c = AppTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .background(c.screen)
            .windowInsetsPadding(WindowInsets.statusBars)
            .heightIn(min = 64.dp)
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (onBack != null) {
            NeuIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Volver", onBack, size = 42.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

@Immutable
data class NeuNavItem(val label: String, val icon: ImageVector, val badge: Int = 0)

/**
 * Barra inferior flotante: cápsula en relieve; la pestaña activa queda hundida con su etiqueta.
 * Sin animaciones decorativas: se usa decenas de veces al día, solo cambia color y profundidad.
 */
@Composable
fun NeuBottomBar(
    items: List<NeuNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    Box(
        modifier
            .fillMaxWidth()
            .background(c.screen)
            .navigationBarsPadding()
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(66.dp)
                .neumorphic(c, Radius.xl, NeuDepth.Medium)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items.forEachIndexed { i, item ->
                val selected = i == selectedIndex
                val tint by animateColorAsState(if (selected) c.primary else c.textTertiary, Motion.enter(), label = "navTint")
                Box(
                    Modifier
                        .weight(1f)
                        .height(52.dp)
                        .padding(horizontal = 3.dp)
                        .then(if (selected) Modifier.neumorphic(c, Radius.lg, NeuDepth.Inset(3.dp)) else Modifier)
                        .clip(Radius.lg)
                        .semantics { this.selected = selected }
                        .clickable(
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(i)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box {
                            Icon(item.icon, null, Modifier.size(22.dp), tint = tint)
                            if (item.badge > 0) CountBadge(item.badge, Modifier.align(Alignment.TopEnd).padding(start = 14.dp))
                        }
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Diálogo neumórfico. Entra desde 0.95 + opacidad (centrado, como todo modal) y sale más rápido.
 * [destructive] pinta la confirmación de rojo.
 */
@Composable
fun NeuDialog(
    onDismiss: () -> Unit,
    title: String,
    message: String? = null,
    icon: ImageVector? = null,
    tone: Tone = Tone.Brand,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = "Cancelar",
    destructive: Boolean = false,
    loading: Boolean = false,
    confirmEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val c = AppTheme.colors
    val reduced = LocalReducedMotion.current
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    Dialog(onDismissRequest = { if (!loading) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        AnimatedVisibility(
            visibleState = visible,
            enter = fadeIn(Motion.enter(200)) + if (reduced) fadeIn() else scaleIn(Motion.enter(220), initialScale = 0.95f),
            exit = fadeOut(Motion.exit(150)) + scaleOut(Motion.exit(150), targetScale = 0.97f)
        ) {
            Column(
                Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .neumorphic(c, Radius.lg, NeuDepth.High, c.elevated)
                    .clip(Radius.lg)
                    .padding(Spacing.xxl)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                if (icon != null) {
                    val (fg, bg) = tone.colors(c)
                    Box(
                        Modifier.size(52.dp).neumorphic(c, CircleShape, NeuDepth.Sunken, bg),
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, null, Modifier.size(26.dp), tint = fg) }
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, modifier = Modifier.semantics { heading() })
                if (message != null) Text(message, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                content?.invoke(this)
                if (confirmText != null || dismissText != null) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = Spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissText != null) {
                            NeuButton(dismissText, onDismiss, variant = ButtonVariant.Ghost, size = ButtonSize.Medium, enabled = !loading)
                        }
                        if (confirmText != null && onConfirm != null) {
                            NeuButton(
                                confirmText, onConfirm,
                                variant = if (destructive) ButtonVariant.Danger else ButtonVariant.Primary,
                                size = ButtonSize.Medium,
                                loading = loading,
                                enabled = confirmEnabled
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Hoja inferior: misma superficie elevada, asa grabada y padding consistente. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeuSheet(
    onDismiss: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = AppTheme.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = c.elevated,
        contentColor = c.textPrimary,
        scrimColor = c.scrim,
        shape = Radius.sheet,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 44.dp, height = 6.dp)
                    .neumorphic(c, Radius.pill, NeuDepth.Inset(2.dp))
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.xl)
                .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = c.textPrimary, modifier = Modifier.semantics { heading() })
            }
            content()
        }
    }
}

/** Divisor grabado en el material. */
@Composable
fun NeuDivider(modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Spacer(modifier.fillMaxWidth().height(2.dp).neuGroove(c))
}

// fila de opción tipo radio dentro de hojas y diálogos
@Composable
fun NeuOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null
) {
    val c = AppTheme.colors
    NeuSurface(
        modifier = modifier.fillMaxWidth(),
        shape = Radius.md,
        depth = if (selected) NeuDepth.Inset(3.dp) else NeuDepth.Low,
        onClick = onClick,
        role = Role.RadioButton
    ) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            if (icon != null) Icon(icon, null, Modifier.size(22.dp), tint = if (selected) c.primary else c.textSecondary)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = if (selected) c.primary else c.textPrimary)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            Box(
                Modifier.size(22.dp).neumorphic(c, CircleShape, NeuDepth.Inset(2.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(c.primary))
            }
        }
    }
}

@Composable
fun SheetActionRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md), content = content)
}
