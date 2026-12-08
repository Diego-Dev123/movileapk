package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTextField
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme

// tarifas de IVA en Colombia; null = la general configurada en la tienda
val TaxOptions: List<Double?> = listOf(null, 19.0, 5.0, 0.0)

fun taxLabel(rate: Double?) = when (rate) {
    null -> "General"
    0.0 -> "Excluido"
    else -> "${rate.toInt()} %"
}

// costo, IVA y (al crear) stock inicial del producto
@Composable
fun ProductPricingFields(
    cost: String,
    onCost: (String) -> Unit,
    taxRate: Double?,
    onTaxRate: (Double?) -> Unit,
    stock: String? = null,
    onStock: ((String) -> Unit)? = null,
    // precio sin IVA escrito arriba: muestra cuánto pagará el cliente
    price: Double? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (stock != null && onStock != null) {
            DefaultTextField(
                modifier = Modifier.fillMaxWidth(),
                value = stock,
                onValueChange = { onStock(it.filter(Char::isDigit).take(6)) },
                label = "Cantidad en stock (unidades)",
                icon = com.dogo.klotinecommercemvvm.presentation.components.AppIcons.Inventory,
                keyboardType = KeyboardType.Number,
                singleLine = true
            )
            Text(
                "Unidades que tienes para vender. Luego puedes sumar más desde Inventario. " +
                        "Déjalo vacío si no quieres controlar inventario de este producto.",
                fontSize = 12.sp,
                color = AppTheme.colors.textSecondary
            )
        }
        DefaultTextField(
            modifier = Modifier.fillMaxWidth(),
            value = cost,
            onValueChange = { onCost(it.filter { c -> c.isDigit() || c == '.' }) },
            label = "Costo (opcional)",
            icon = Icons.Outlined.Info,
            keyboardType = KeyboardType.Decimal,
            singleLine = true,
            money = true
        )
        Text("IVA (se suma al precio)", style = androidx.compose.material3.MaterialTheme.typography.labelLarge, color = AppTheme.colors.textSecondary)
        NeuSegmented(
            options = TaxOptions,
            selected = taxRate,
            label = ::taxLabel,
            onSelect = onTaxRate,
            modifier = Modifier.fillMaxWidth()
        )
        if (price != null && price > 0) {
            val rate = taxRate
            Text(
                if (rate == null) "El cliente paga el precio + el IVA general de la tienda (Ajustes)"
                else {
                    val total = Math.round(price * (100 + rate) / 100).toDouble()
                    "El cliente paga ${com.dogo.klotinecommercemvvm.presentation.util.formatPrice(total)}" +
                            if (rate > 0) " (IVA ${com.dogo.klotinecommercemvvm.presentation.util.formatPrice(total - price)})" else " (sin IVA)"
                },
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = AppTheme.colors.primary
            )
        }
    }
}
