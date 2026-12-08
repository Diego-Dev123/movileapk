package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth

/** Acción principal flotante: botón en relieve con el color de marca. */
@Composable
fun NeuFab(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    NeuIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = 58.dp,
        tint = c.onPrimary,
        container = c.primary,
        depth = NeuDepth.High
    )
}
