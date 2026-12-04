package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.AddressDeleteCandidate

// Mismo patrón que el diálogo de eliminar categoría
@Composable
fun DeleteAddressDialog(
    candidate: AddressDeleteCandidate,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!candidate.deleting) onCancel() },
        title = { Text("Eliminar dirección") },
        text = {
            Text(
                if (candidate.deleting) "Eliminando la dirección..."
                else "¿Deseas eliminar \"${candidate.address.address}\"? Esta acción no se puede deshacer."
            )
        },
        confirmButton = {
            TextButton(
                enabled = !candidate.deleting,
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFDC2626))
            ) { Text("Eliminar") }
        },
        dismissButton = {
            TextButton(enabled = !candidate.deleting, onClick = onCancel) { Text("Cancelar") }
        }
    )
}
