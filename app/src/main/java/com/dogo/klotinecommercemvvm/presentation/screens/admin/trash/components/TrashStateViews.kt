package com.dogo.klotinecommercemvvm.presentation.screens.admin.trash.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView

@Composable
fun TrashEmptyView(text: String) {
    EmptyStateView(message = text, paddingValues = PaddingValues(), icon = Icons.Outlined.Delete, title = "Papelera vacía")
}

@Composable
fun TrashErrorView(message: String, onRetry: () -> Unit) {
    ErrorStateView(message = message, onRetry = onRetry, paddingValues = PaddingValues())
}
