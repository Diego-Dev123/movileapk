package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen

// firma histórica; ahora es la barra neumórfica
@Composable
fun DefaultTopBar(
    title: String,
    upAvailable: Boolean = false,
    navController: NavHostController? = null,
    enableActions: Boolean = false,
    //acción propia del botón de regresar (p. ej. cerrar un modo de pantalla); por defecto vuelve atrás
    onBack: (() -> Unit)? = null
) {
    NeuTopBar(
        title = title,
        onBack = if (upAvailable) ({ onBack?.invoke() ?: navController?.popBackStack() }) else null,
        actions = {
            if (enableActions) {
                AnimatedCartButton(onClick = { navController?.navigate(route = ShoppingBagScreen.shoppingBag.route) })
            }
        }
    )
}
