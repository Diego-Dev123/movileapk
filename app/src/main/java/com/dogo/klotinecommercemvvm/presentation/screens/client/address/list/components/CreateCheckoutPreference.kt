package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.ClientAddressListViewModel

@Composable
fun CreateCheckoutPreference(vm: ClientAddressListViewModel) {
    val context = LocalContext.current
    val response = vm.mercadoPagoCheckoutResponse

    // cuando se cierra la pestaña de pago la pantalla vuelve al frente
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.onReturnFromCheckout()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(response) {
        when (response) {
            is Resource.Success -> {
                val initPoint = response.data.init_point
                if (!initPoint.isNullOrBlank()) {
                    vm.checkoutOpened = true
                    CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(initPoint))
                } else {
                    Toast.makeText(context, "No hay respuesta del servidor", Toast.LENGTH_LONG).show()
                }
                vm.clearCheckoutResponse()
            }
            is Resource.Failure -> {
                Toast.makeText(context, response.message, Toast.LENGTH_LONG).show()
                vm.clearCheckoutResponse()
            }
            else -> Unit
        }
    }
}
