package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppColors
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.LocalReducedMotion
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic
import kotlinx.coroutines.delay

/** Tono semántico: un solo lugar decide los colores de insignias, iconos y alertas. */
enum class Tone {
    Neutral, Brand, Accent, Success, Warning, Danger, Info;

    // (contenido, fondo)
    fun colors(c: AppColors): Pair<Color, Color> = when (this) {
        Neutral -> c.textSecondary to c.sunken
        Brand -> c.onPrimarySoft to c.primarySoft
        Accent -> c.accent to c.accentSoft
        Success -> c.success to c.successSoft
        Warning -> c.warning to c.warningSoft
        Danger -> c.danger to c.dangerSoft
        Info -> c.info to c.infoSoft
    }
}

@Composable
fun StatusBadge(text: String, tone: Tone, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val (fg, bg) = tone.colors(AppTheme.colors)
    Row(
        modifier.clip(Radius.pill).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(14.dp), tint = fg)
        else Box(Modifier.size(6.dp).clip(CircleShape).background(fg))
        Text(text, color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val c = AppTheme.colors
    Row(modifier.fillMaxWidth().padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = c.textPrimary,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        if (actionText != null && onAction != null) NeuTextAction(actionText, onAction)
    }
}

/** Icono dentro de un pozo hundido con color de tono (filas, métricas, encabezados). */
@Composable
fun ToneIcon(icon: ImageVector, tone: Tone, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 40.dp) {
    val c = AppTheme.colors
    val (fg, bg) = tone.colors(c)
    Box(modifier.size(size).neumorphic(c, Radius.sm, NeuDepth.Inset(2.dp), bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(size * 0.5f), tint = fg)
    }
}

/** Fila de menú/ajustes: icono + textos + acción a la derecha (por defecto, chevron). */
@Composable
fun NeuListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    tone: Tone = Tone.Brand,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = if (onClick != null) {
        { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = AppTheme.colors.textTertiary) }
    } else null
) {
    val c = AppTheme.colors
    NeuSurface(modifier.fillMaxWidth(), shape = Radius.md, depth = NeuDepth.Low, onClick = onClick) {
        Row(
            Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (icon != null) ToneIcon(icon, tone)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            trailing?.invoke()
        }
    }
}

/** Métrica de tablero: etiqueta, valor grande y nota opcional. */
@Composable
fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tone: Tone = Tone.Brand,
    note: String? = null,
    onClick: (() -> Unit)? = null
) {
    val c = AppTheme.colors
    NeuSurface(modifier, shape = Radius.md, depth = NeuDepth.Medium, onClick = onClick) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                if (icon != null) ToneIcon(icon, tone, size = 30.dp)
                Text(label, style = MaterialTheme.typography.labelMedium, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(value, style = MaterialTheme.typography.headlineSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = c.textTertiary, maxLines = 2)
        }
    }
}

/** Línea etiqueta-valor (resúmenes de pago, detalles). */
@Composable
fun KeyValueRow(label: String, value: String, modifier: Modifier = Modifier, emphasize: Boolean = false, valueColor: Color? = null) {
    val c = AppTheme.colors
    Row(modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) c.textPrimary else c.textSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = valueColor ?: c.textPrimary,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium
        )
    }
}

/** Grupo con título dentro de una tarjeta (secciones de detalle y formularios). */
@Composable
fun NeuSection(
    title: String?,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit
) {
    val c = AppTheme.colors
    NeuCard(modifier.fillMaxWidth(), contentPadding = contentPadding) {
        if (title != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.padding(bottom = Spacing.md)) {
                if (icon != null) Icon(icon, null, Modifier.size(18.dp), tint = c.primary)
                Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, modifier = Modifier.semantics { heading() })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm), content = content)
    }
}

/**
 * Entrada escalonada para la primera aparición de una lista (30-60 ms entre elementos, máx. 8).
 * Solo opacidad + 8 dp de desplazamiento; con movimiento reducido, solo opacidad.
 */
@Composable
fun Modifier.enterStagger(index: Int): Modifier {
    val reduced = LocalReducedMotion.current
    val progress = remember { Animatable(if (index > 8) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay((index.coerceAtMost(8) * 40L))
            progress.animateTo(1f, Motion.enter(280))
        }
    }
    return this.graphicsLayer {
        alpha = progress.value
        if (!reduced) translationY = (1f - progress.value) * 8.dp.toPx()
    }
}
