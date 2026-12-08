package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

@Composable
fun EmptyStateView(
    message: String,
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(),
    icon: ImageVector = Icons.Default.ShoppingCart,
    title: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    StateLayout(modifier, paddingValues, icon, Tone.Brand, title, message, actionText, onAction, ButtonVariant.Secondary)
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues()
) {
    StateLayout(modifier, paddingValues, Icons.Default.Warning, Tone.Danger, "Algo salió mal", message, "Reintentar", onRetry,
        ButtonVariant.Primary, Icons.Default.Refresh)
}

@Composable
private fun StateLayout(
    modifier: Modifier,
    paddingValues: PaddingValues,
    icon: ImageVector,
    tone: Tone,
    title: String?,
    message: String,
    actionText: String?,
    onAction: (() -> Unit)?,
    variant: ButtonVariant,
    actionIcon: ImageVector? = null
) {
    val c = AppTheme.colors
    val (fg, bg) = tone.colors(c)
    Box(modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .widthIn(max = 360.dp)
                .padding(Spacing.xxxl)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // pozo hundido con el icono: el estado vacío también es parte del material
            Box(Modifier.size(104.dp).neumorphic(c, CircleShape, NeuDepth.Inset(3.dp), c.sunken), contentAlignment = Alignment.Center) {
                Box(Modifier.size(64.dp).neumorphic(c, CircleShape, NeuDepth.Low, bg), contentAlignment = Alignment.Center) {
                    Icon(icon, null, Modifier.size(30.dp), tint = fg)
                }
            }
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, textAlign = TextAlign.Center)
            }
            Text(message, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, textAlign = TextAlign.Center)
            if (actionText != null && onAction != null) {
                NeuButton(actionText, onAction, variant = variant, size = ButtonSize.Medium, icon = actionIcon)
            }
        }
    }
}
