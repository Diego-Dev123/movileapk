package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.AddressDeleteCandidate

@Composable
fun DeleteAddressDialog(candidate: AddressDeleteCandidate, onConfirm: () -> Unit, onCancel: () -> Unit) {
    NeuDialog(
        onDismiss = onCancel,
        title = "Eliminar dirección",
        message = "¿Deseas eliminar \"${candidate.address.address}\"? Esta acción no se puede deshacer.",
        icon = Icons.Outlined.Delete,
        tone = Tone.Danger,
        confirmText = "Eliminar",
        onConfirm = onConfirm,
        destructive = true,
        loading = candidate.deleting
    )
}
