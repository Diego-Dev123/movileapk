package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

/**
 * Fondo de login y registro: degradado de marca que se intensifica hacia abajo, donde va la tarjeta del
 * formulario, para que esta (color card) se distinga claramente del fondo en tema claro y oscuro.
 * Dos discos neumórficos decorativos arriba.
 */
@Composable
fun AuthBackground(content: @Composable BoxScope.() -> Unit) {
    val c = AppTheme.colors
    val backdrop = remember(c) {
        val dark = c.screen.luminance() < 0.5f
        // claro: azul medio bajo la tarjeta clara; oscuro: azul profundo, más claro que la tarjeta oscura
        val deep = if (dark) lerp(c.primarySoft, c.primary, 0.22f) else lerp(c.primarySoft, c.primary, 0.55f)
        Brush.verticalGradient(0f to c.primarySoft, 0.35f to lerp(c.primarySoft, deep, 0.5f), 1f to deep)
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(backdrop)
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 70.dp, y = (-50).dp)
                .size(220.dp)
                .neumorphic(c, CircleShape, NeuDepth.Raised(4.dp), c.primarySoft)
        )
        Box(
            Modifier
                .align(Alignment.TopStart)
                .offset(x = (-60).dp, y = 150.dp)
                .size(140.dp)
                .neumorphic(c, CircleShape, NeuDepth.Inset(3.dp), c.primarySoft)
        )
        content()
    }
}
