package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AuthButton(text: String, loading: Boolean, onClick: () -> Unit) {
    NeuButton(text = text, onClick = onClick, modifier = Modifier.fillMaxWidth(), loading = loading)
}
