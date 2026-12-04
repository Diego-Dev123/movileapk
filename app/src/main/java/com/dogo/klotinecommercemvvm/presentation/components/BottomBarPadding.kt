package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

//altura de NavigationBar según Material 3
private val NavigationBarHeight = 80.dp


@Composable
fun bottomBarContentPadding(extra: Dp = 12.dp): PaddingValues {
    val systemBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(bottom = NavigationBarHeight + systemBar + extra)
}
