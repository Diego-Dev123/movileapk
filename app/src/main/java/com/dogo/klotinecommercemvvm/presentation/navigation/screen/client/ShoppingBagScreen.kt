package com.dogo.klotinecommercemvvm.presentation.navigation.screen.client

import android.net.Uri

sealed class ShoppingBagScreen(val route: String) {


    object shoppingBag: ShoppingBagScreen("client/shoppping_bag")
    // checkout=false: solo administrar direcciones (desde Ajustes), sin botón de pagar
    object addressList: ShoppingBagScreen("client/address/list?checkout={checkout}") {
        const val ARG_CHECKOUT = "checkout"
        fun checkout() = "client/address/list?checkout=true"
        fun manage() = "client/address/list?checkout=false"
    }
    object addressCreate: ShoppingBagScreen("client/addres/create")
    object addressUpdate: ShoppingBagScreen("client/address/update/{address}") {
        // codificado: las direcciones llevan "#" y "/", que romperían la ruta
        fun passAddress(address: String) = "client/address/update/${Uri.encode(address)}"
    }
}