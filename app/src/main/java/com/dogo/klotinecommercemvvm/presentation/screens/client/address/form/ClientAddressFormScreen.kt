package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.ClientAddressFormContent
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.SaveAddress
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.SaveAddressBar

// clave con la que la lista de direcciones sabe que debe recargarse al volver
const val ADDRESS_SAVED_KEY = "address_saved"

@Composable
fun ClientAddressFormScreen(navController: NavHostController, vm: ClientAddressFormViewModel = hiltViewModel()) {

    var mapExpanded by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val messenger = LocalAppMessenger.current

    AdjustResizeWhileVisible()

    // con el mapa ampliado, "atrás" vuelve al formulario en lugar de salir
    BackHandler(enabled = mapExpanded) { mapExpanded = false }

    LaunchedEffect(Unit) {
        vm.messages.collect { messenger.show(it, MessageType.Info) }
    }

    Scaffold(
        topBar = {
            DefaultTopBar(
                title = if (vm.isEditing) "Editar dirección" else "Nueva dirección",
                upAvailable = true,
                navController = navController,
                onBack = if (mapExpanded) ({ mapExpanded = false }) else null
            )
        },
        bottomBar = {
            SaveAddressBar(
                saving = vm.saveResponse == Resource.Loading,
                onSave = {
                    focusManager.clearFocus()
                    vm.save()
                }
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        ClientAddressFormContent(
            paddingValues = paddingValues,
            vm = vm,
            mapExpanded = mapExpanded,
            onMapExpandedChange = { mapExpanded = it }
        )
    }

    SaveAddress(vm) {
        navController.previousBackStackEntry?.savedStateHandle?.set(ADDRESS_SAVED_KEY, true)
        navController.popBackStack()
    }
}

// Mientras esta pantalla está abierta el teclado redimensiona la ventana (así el botón de guardar sube con él
// y el formulario puede desplazarse). Al salir se restaura el modo anterior para no alterar las demás pantallas.
@Composable
private fun AdjustResizeWhileVisible() {
    val activity = LocalContext.current.findActivity()
    DisposableEffect(activity) {
        val window = activity?.window
        val previousMode = window?.attributes?.softInputMode
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        onDispose {
            if (window != null && previousMode != null) window.setSoftInputMode(previousMode)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
