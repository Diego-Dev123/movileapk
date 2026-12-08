package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonBox
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.ClientAddressListViewModel
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp

// cupón y desglose (base, IVA, descuento, total) calculados por el backend
@Composable
fun CheckoutSummary(vm: ClientAddressListViewModel) {
    val c = AppTheme.colors
    val quote = vm.quote
    NeuCard(modifier = Modifier.fillMaxWidth(), shape = Radius.lg, contentPadding = PaddingValues(Spacing.lg)) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            NeuTextField(
                value = vm.couponInput,
                onValueChange = vm::onCouponInput,
                modifier = Modifier.weight(1f),
                placeholder = "Cupón de descuento",
                leadingIcon = AppIcons.Ticket,
                enabled = vm.appliedCoupon == null,
                errorText = vm.couponError,
                capitalization = KeyboardCapitalization.Characters,
                onDone = vm::applyCoupon
            )
            if (vm.appliedCoupon == null) {
                NeuButton("Aplicar", vm::applyCoupon, variant = ButtonVariant.Secondary, size = ButtonSize.Medium,
                    enabled = vm.couponInput.isNotBlank(), loading = vm.quoteLoading)
            } else {
                NeuButton("Quitar", vm::removeCoupon, variant = ButtonVariant.Secondary, size = ButtonSize.Medium)
            }
        }
        if (quote == null) {
            if (vm.quoteLoading) SkeletonBox(Modifier.fillMaxWidth().height(60.dp))
            return@NeuCard
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            // productos que ya no alcanzan: aviso antes de pagar
            quote.lines.filter { it.available != null && it.available < it.quantity }.forEach {
                Text(
                    if (it.available == 0) "${it.name} está agotado" else "Solo quedan ${it.available} de ${it.name}",
                    color = c.danger, style = MaterialTheme.typography.bodySmall
                )
            }
            // el backend reparte el descuento antes de separar el IVA: subtotal e IVA ya vienen con el descuento.
            // Mostrarlos junto a "- descuento" no cuadraba (parecía que el cupón no se aplicaba). Se muestra
            // productos (precio con IVA, como en el catálogo) - descuento = total, y el IVA incluido aparte.
            val products = quote.total + quote.discountTotal
            KeyValueRow("Productos", formatPrice(products))
            if (quote.discountTotal > 0) {
                KeyValueRow("Descuento ${quote.couponCode.orEmpty()}".trim(), "- " + formatPrice(quote.discountTotal), valueColor = c.success)
            }
            KeyValueRow("Total a pagar", formatPrice(quote.total), emphasize = true, valueColor = c.primary)
            if (quote.taxTotal > 0) {
                Text(
                    "Incluye IVA ${formatPrice(quote.taxTotal)} (base ${formatPrice(quote.subtotal)})",
                    color = c.textSecondary, style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
