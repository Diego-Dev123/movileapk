package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components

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
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import com.dogo.klotinecommercemvvm.ui.theme.grisOscuro

@Composable
fun ClientShoppingBagItem(shoppingBagProduct: ShoppingBagProduct, vm: ClientShoppingBagViewModel = hiltViewModel()) {

    //la misma tarjeta (color, esquinas y sombra) que las de categorías y productos (ItemCard)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp)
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
                            color = Color(0xFF1A1A2E),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            modifier = Modifier.padding(top = 2.dp),
                            text = "${formatPrice(shoppingBagProduct.price)} c/u",
                            color = Color(0xFF6B7280),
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
                        color = Blue_800,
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

// - # +
@Composable
private fun QuantityStepper(quantity: Int, onSubtract: () -> Unit, onAdd: () -> Unit) {
    Row(
        //los textos son blancos: necesitan un fondo oscuro para verse
        modifier = Modifier
            .width(100.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(grisOscuro),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onSubtract() }
                .padding(horizontal = 12.dp),
            text = "-",
            fontSize = 24.sp,
            color = Color.White
        )
        Text(
            text = quantity.toString(),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onAdd() }
                .padding(horizontal = 12.dp),
            text = "+",
            fontSize = 24.sp,
            color = Color.White
        )
    }
}
