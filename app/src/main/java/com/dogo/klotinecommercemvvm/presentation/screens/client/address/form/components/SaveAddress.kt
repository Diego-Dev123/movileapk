package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components

import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DefaultButton
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormViewModel

// Botón principal anclado abajo: sube con el teclado para que siempre quede visible.
@Composable
fun SaveAddressBar(saving: Boolean, onSave: () -> Unit, text: String? = null) {
    Surface(color = AppTheme.colors.screen) {
        Box(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            DefaultButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                text = if (saving) "Guardando…" else text ?: "Guardar dirección",
                icon = Icons.Default.Check,
                enabled = !saving,
                onClick = onSave
            )
        }
    }
}

// Resultado de guardar: mensaje y regreso a la lista, o el error del servidor.
@Composable
fun SaveAddress(vm: ClientAddressFormViewModel, onSaved: () -> Unit) {
    val messenger = LocalAppMessenger.current
    when (val response = vm.saveResponse) {
        is Resource.Success -> LaunchedEffect(response) {
            messenger.show(if (vm.isEditing) "Dirección actualizada" else "Dirección guardada", MessageType.Success)
            onSaved()
        }
        is Resource.Failure -> LaunchedEffect(response) {
            messenger.show(response.message, MessageType.Error)
            vm.onSaveErrorShown()
        }
        else -> Unit
    }
}
