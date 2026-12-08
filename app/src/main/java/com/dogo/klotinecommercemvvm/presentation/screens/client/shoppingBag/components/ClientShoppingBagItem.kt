package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components

import com.dogo.klotinecommercemvvm.presentation.components.NeuStepper
import androidx.compose.foundation.layout.PaddingValues
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.ui.theme.neu
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.DeleteActionButton
import com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.ClientShoppingBagViewModel
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice

@Composable
fun ClientShoppingBagItem(shoppingBagProduct: ShoppingBagProduct, vm: ClientShoppingBagViewModel = hiltViewModel()) {

    NeuCard(
            modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 7.dp),
            shape = com.dogo.klotinecommercemvvm.ui.theme.Radius.lg,
            contentPadding = PaddingValues(0.dp)
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            //imagen 1 del producto
            AppAsyncImage(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp)),
                model = shoppingBagProduct.image1,
                contentDescription = "",
                contentScale = ContentScale.Crop
            )
            //weight: ocupa todo el ancho que deja libre la imagen
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                //arriba: nombre y precio por unidad, con la papelera a la derecha
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = shoppingBagProduct.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = AppTheme.colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            modifier = Modifier.padding(top = 2.dp),
                            text = "${formatPrice(shoppingBagProduct.price)} c/u",
                            color = AppTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    DeleteActionButton(
                        onClick = { vm.deleteItem(shoppingBagProduct.id) },
                        description = "Eliminar del carrito"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                //abajo: cantidad a la izquierda y subtotal a la derecha
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QuantityStepper(
                        quantity = shoppingBagProduct.quantity,
                        onSubtract = { vm.substracItem(shoppingBagProduct) },
                        onAdd = { vm.addItem(shoppingBagProduct) }
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        text = formatPrice(shoppingBagProduct.price * shoppingBagProduct.quantity),
                        textAlign = TextAlign.End,
                        color = AppTheme.colors.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// cantidad con el stepper compartido; el mínimo es 1 (para quitar está la papelera)
@Composable
private fun QuantityStepper(quantity: Int, onSubtract: () -> Unit, onAdd: () -> Unit) {
    NeuStepper(value = quantity, onChange = { if (it > quantity) onAdd() else if (it < quantity) onSubtract() })
}
