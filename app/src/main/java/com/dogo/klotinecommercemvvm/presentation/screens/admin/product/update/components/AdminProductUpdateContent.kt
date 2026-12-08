package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.update.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.DialogCapturePicture
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuDateTimeField
import com.dogo.klotinecommercemvvm.presentation.components.NeuListRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.screens.admin.offer.OfferRow
import com.dogo.klotinecommercemvvm.presentation.screens.admin.offer.OfferSheet
import com.dogo.klotinecommercemvvm.presentation.components.SectionHeader
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ProductForm
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ProductFormFields
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ProductPricingFields
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.priceText
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.update.AdminProductUpdateViewModel
import com.dogo.klotinecommercemvvm.presentation.util.formatShortDateTime
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

@Composable
fun AdminProductUpdateContent(paddingValues: PaddingValues, vm: AdminProductUpdateViewModel = hiltViewModel()) {
    val state = vm.state
    vm.resultingActivityHandler.handle()
    val dialog = remember { mutableStateOf(false) }
    val imageNumber = remember { mutableIntStateOf(1) }
    val messenger = LocalAppMessenger.current
    LaunchedEffect(vm.launchMessage) {
        vm.launchMessage?.let { (text, error) ->
            messenger.show(text, if (error) MessageType.Error else MessageType.Success)
            vm.launchMessage = null
        }
    }

    DialogCapturePicture(
        state = dialog,
        takePhoto = { vm.takePhoto(imageNumber.intValue) },
        pickImage = { vm.pickImage(imageNumber.intValue) },
    )

    ProductForm(
        paddingValues = paddingValues,
        fields = ProductFormFields(state.name, state.description, priceText(state.price), state.image1, state.image2),
        onName = vm::onNameInput,
        onDescription = vm::onDescriptionInput,
        onPrice = { vm.onPriceInput(it.filter(Char::isDigit)) },
        onPickImage = {
            imageNumber.intValue = it
            dialog.value = true
        },
        submitText = "Guardar cambios",
        onSubmit = { vm.updateProduct() },
        loading = vm.productResponse is Resource.Loading,
        pricing = {
            ProductPricingFields(cost = state.cost, onCost = vm::onCostInput, taxRate = state.taxRate, onTaxRate = vm::onTaxRate, price = state.price)
        },
        extra = {
            val summary = when {
                vm.presaleStart != null -> "Preventa desde ${formatShortDateTime(vm.presaleStart!!)}"
                vm.launchAt != null -> "Lanza el ${formatShortDateTime(vm.launchAt!!)}"
                else -> "A la venta de inmediato"
            }
            NeuListRow(
                title = "Lanzamiento y preventa",
                subtitle = summary,
                icon = AppIcons.Launch,
                tone = Tone.Accent,
                onClick = { vm.showLaunch = true }
            )
            OfferRow(vm.offer)
        }
    )

    if (vm.showLaunch) LaunchSheet(vm)
    if (vm.offer.visible) OfferSheet(
        vm.offer,
        note = "El descuento se aplica solo durante las fechas que elijas: el cliente ve el precio normal tachado y el nuevo. " +
                "Los cupones siguen funcionando y se calculan sobre el precio con oferta. Si la categoría también tiene oferta, se usa la mayor.",
        preview = vm.offerPreview,
        onSave = { vm.saveOffer() },
        onRemove = { vm.saveOffer(remove = true) }
    )
}

@Composable
private fun LaunchSheet(vm: AdminProductUpdateViewModel) {
    val c = AppTheme.colors
    NeuSheet(onDismiss = { if (!vm.launchSaving) vm.showLaunch = false }, title = "Lanzamiento y preventa") {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(
                "Antes del lanzamiento el producto se muestra como «Próximamente» con cuenta regresiva y los clientes pueden pedir un recordatorio. " +
                        "Durante la preventa se vende al precio y cupo que definas.",
                style = MaterialTheme.typography.bodySmall, color = c.textSecondary
            )
            NeuDateTimeField("Fecha de lanzamiento", vm.launchAt, { vm.launchAt = it })
            SectionHeader("Preventa (opcional)")
            NeuDateTimeField("Inicio de preventa", vm.presaleStart, { vm.presaleStart = it })
            NeuDateTimeField("Fin de preventa", vm.presaleEnd, { vm.presaleEnd = it })
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                NeuTextField(vm.presalePrice, { vm.presalePrice = it.filter(Char::isDigit) }, Modifier.weight(1f),
                    label = "Precio preventa sin IVA", keyboardType = KeyboardType.Number, maxLength = 12, money = true)
                NeuTextField(vm.presaleLimit, { vm.presaleLimit = it.filter(Char::isDigit) }, Modifier.weight(1f),
                    label = "Cupo (unidades)", keyboardType = KeyboardType.Number, maxLength = 6)
            }
            NeuDateTimeField("Fecha estimada de despacho", vm.presaleShips, { vm.presaleShips = it })
            vm.launchError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.danger) }
            NeuButton(
                "Guardar lanzamiento",
                vm::saveLaunch,
                Modifier.fillMaxWidth(),
                size = ButtonSize.Large,
                enabled = vm.launchError == null,
                loading = vm.launchSaving
            )
        }
    }
}
