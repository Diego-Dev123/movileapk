package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import com.dogo.klotinecommercemvvm.ui.theme.DangerRed

//Botones de editar y eliminar de toda la app. Usan íconos vectoriales (nítidos a cualquier tamaño)
//sobre un único círculo suave del mismo color.

@Composable
fun EditActionButton(onClick: () -> Unit, description: String = "Editar") {
    ActionButton(icon = Icons.Outlined.Edit, description = description, tint = Blue_800, onClick = onClick)
}

@Composable
fun DeleteActionButton(onClick: () -> Unit, description: String = "Eliminar") {
    ActionButton(icon = Icons.Outlined.Delete, description = description, tint = DangerRed, onClick = onClick)
}

@Composable
private fun ActionButton(icon: ImageVector, description: String, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.10f))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = icon,
            contentDescription = description,
            tint = tint
        )
    }
}
