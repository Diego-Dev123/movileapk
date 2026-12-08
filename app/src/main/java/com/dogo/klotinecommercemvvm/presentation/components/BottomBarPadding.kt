package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// barra inferior flotante: 66 dp + 8 dp arriba y abajo
private val NavigationBarHeight = 82.dp

@Composable
fun bottomBarContentPadding(extra: Dp = 12.dp): PaddingValues {
    val systemBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(bottom = NavigationBarHeight + systemBar + extra)
}
