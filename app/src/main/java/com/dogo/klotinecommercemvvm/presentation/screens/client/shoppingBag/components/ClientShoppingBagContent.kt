package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct

@Composable
fun ClientShoppingBagContent(paddingValues: PaddingValues, shoppingBag : List<ShoppingBagProduct>, vm: com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.ClientShoppingBagViewModel) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        //aire arriba y abajo para que la sombra de la primera y la última tarjeta no se corte
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(
            items = shoppingBag,
            key = { it.id }
        ){
            ClientShoppingBagItem(shoppingBagProduct = it, vm = vm)
        }
    }
}
