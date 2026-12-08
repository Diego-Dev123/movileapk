package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.list.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.presentation.components.DeleteActionButton
import com.dogo.klotinecommercemvvm.presentation.components.EditActionButton
import com.dogo.klotinecommercemvvm.presentation.components.ItemCard
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminCategoryScreen

@Composable
fun AdminProductListItem(navController: NavHostController, product: Product, onDelete: (Product) -> Unit){
    ItemCard(
        image = product.image1,
        title = product.name,
        description = product.description,
        price = product.salePrice,
        originalPrice = product.listPrice.takeIf { product.hasDiscount },
        badge = product.offerBadge,
        imageOnSide = true,
        actions = {
            Column(
                modifier = Modifier.padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                //editar
                EditActionButton(
                    onClick = {
                        navController.navigate(route = AdminCategoryScreen.ProductUpdate.passProduct(product.toJson()))
                    }
                )
                //eliminar
                DeleteActionButton(
                    onClick = {
                        onDelete(product)
                    }
                )
            }
        }
    )
}
