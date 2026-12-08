package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * Se coloca en las pantallas desde las que se abre el formulario de dirección (lista de direcciones, carrito):
 * cuando la pantalla ya se dibujó, deja MapLibre inicializado y el estilo, íconos y fuentes en caché.
 */
@Composable
fun PrewarmAddressMap() {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        withFrameNanos { } // primero se dibuja la pantalla actual
        delay(PREWARM_DELAY_MS)
        MapLibreSetup.prewarm(context)
    }
}

private const val PREWARM_DELAY_MS = 300L
