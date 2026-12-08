package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.create.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DialogCapturePicture
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ProductForm
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ProductFormFields
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ProductPricingFields
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.priceText
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.create.AdminProductCreateViewModel

@Composable
fun AdminProductCreateContent(paddingValues: PaddingValues, vm: AdminProductCreateViewModel = hiltViewModel()) {
    val state = vm.state
    vm.resultingActivityHandler.handle()
    val dialog = remember { mutableStateOf(false) }
    val imageNumber = remember { mutableIntStateOf(1) }

    DialogCapturePicture(
        state = dialog,
        takePhoto = { vm.takePhoto(imageNumber.intValue) },
        pickImage = { vm.pickImage(imageNumber.intValue) },
    )

    ProductForm(
        paddingValues = paddingValues,
        header = "Categoría: ${vm.category.name}",
        fields = ProductFormFields(state.name, state.description, priceText(state.price), state.image1, state.image2),
        onName = vm::onNameInput,
        onDescription = vm::onDescriptionInput,
        onPrice = { vm.onPriceInput(it.filter(Char::isDigit)) },
        onPickImage = {
            imageNumber.intValue = it
            dialog.value = true
        },
        submitText = "Crear producto",
        onSubmit = { vm.createProduct() },
        loading = vm.productResponse is Resource.Loading,
        pricing = {
            ProductPricingFields(
                cost = state.cost,
                onCost = vm::onCostInput,
                taxRate = state.taxRate,
                onTaxRate = vm::onTaxRate,
                stock = state.stock,
                onStock = vm::onStockInput,
                price = state.price
            )
        }
    )
}
