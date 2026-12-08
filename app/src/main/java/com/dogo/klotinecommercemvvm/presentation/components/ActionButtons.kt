package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme

// editar y eliminar de toda la app: botones redondos en relieve con el color de la acción
@Composable
fun EditActionButton(onClick: () -> Unit, description: String = "Editar") {
    NeuIconButton(Icons.Outlined.Edit, description, onClick, size = 38.dp, tint = AppTheme.colors.primary)
}

@Composable
fun DeleteActionButton(onClick: () -> Unit, description: String = "Eliminar") {
    NeuIconButton(Icons.Outlined.Delete, description, onClick, size = 38.dp, tint = AppTheme.colors.danger)
}
