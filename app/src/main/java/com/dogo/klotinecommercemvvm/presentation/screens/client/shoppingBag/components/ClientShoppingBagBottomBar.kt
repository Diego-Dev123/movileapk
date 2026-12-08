package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

// total y botón de pago, en una barra en relieve que flota sobre la lista
@Composable
fun ClientShoppingBagBottomBar(total: Double, onCheckout: () -> Unit) {
    val c = AppTheme.colors
    NeuSurface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        shape = Radius.xl,
        depth = NeuDepth.High
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Total · IVA incluido", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                Text(formatPrice(total), style = MaterialTheme.typography.titleLarge, color = c.primary, maxLines = 1)
            }
            NeuButton("Finalizar compra", onCheckout, Modifier.weight(1f), icon = Icons.Default.ShoppingCart)
        }
    }
}
