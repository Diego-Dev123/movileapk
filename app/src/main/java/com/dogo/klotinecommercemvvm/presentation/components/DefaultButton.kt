package com.dogo.klotinecommercemvvm.presentation.components

import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import com.dogo.klotinecommercemvvm.ui.theme.Radius

// firma histórica de la app; ahora es un NeuButton (el color decide la variante)
@Composable
fun DefaultButton(
    modifier: Modifier,
    text: String,
    onClick: () -> Unit,
    color: Color = Color.Unspecified,
    icon: ImageVector = Icons.AutoMirrored.Filled.ArrowForward,
    @Suppress("UNUSED_PARAMETER") contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    enabled: Boolean = true,
    shape: Shape = Radius.md,
    loading: Boolean = false
) {
    NeuButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        variant = if (color == AppTheme.colors.danger) ButtonVariant.Danger else ButtonVariant.Primary,
        icon = icon,
        enabled = enabled,
        loading = loading,
        shape = shape
    )
}
