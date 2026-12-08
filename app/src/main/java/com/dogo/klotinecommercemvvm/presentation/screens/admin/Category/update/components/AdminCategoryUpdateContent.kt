package com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.update.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DialogCapturePicture
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.screens.admin.offer.OfferRow
import com.dogo.klotinecommercemvvm.presentation.screens.admin.offer.OfferSheet
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.components.CategoryForm
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.update.AdminCategoryUpdateViewModel

@Composable
fun AdminCategoryUpdateContent(paddingValues: PaddingValues, vm: AdminCategoryUpdateViewModel = hiltViewModel()) {
    val state = vm.state
    vm.resultingActivityHandler.handle()
    val stateDialog = remember { mutableStateOf(false) }
    val messenger = LocalAppMessenger.current
    LaunchedEffect(vm.offerMessage) {
        vm.offerMessage?.let { (text, error) ->
            messenger.show(text, if (error) MessageType.Error else MessageType.Success)
            vm.offerMessage = null
        }
    }

    DialogCapturePicture(
        state = stateDialog,
        takePhoto = { vm.takePhoto() },
        pickImage = { vm.pickImage() },
    )

    CategoryForm(
        paddingValues = paddingValues,
        name = state.name,
        description = state.description,
        image = state.image,
        onName = vm::onNameInput,
        onDescription = vm::onDescriptionInput,
        onPickImage = { stateDialog.value = true },
        submitText = "Guardar cambios",
        onSubmit = { vm.onUpdate() },
        loading = vm.categoryResponse is Resource.Loading,
        extra = { OfferRow(vm.offer) }
    )

    if (vm.offer.visible) OfferSheet(
        vm.offer,
        note = "Se aplica sola a todos los productos de esta categoría durante las fechas que elijas: el cliente ve el precio normal " +
                "tachado y el nuevo. Si un producto tiene su propia oferta, se usa la mayor. La preventa mantiene su precio. " +
                "Los cupones siguen funcionando sobre el precio con oferta.",
        preview = vm.offer.percentValue?.let { "Todos los productos de la categoría quedarán un ${vm.offer.percent} % más baratos" },
        onSave = { vm.saveOffer() },
        onRemove = { vm.saveOffer(remove = true) }
    )
}
