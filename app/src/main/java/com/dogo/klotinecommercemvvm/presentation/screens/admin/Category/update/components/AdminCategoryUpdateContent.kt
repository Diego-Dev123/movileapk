package com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.update.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DialogCapturePicture
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.components.CategoryForm
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.update.AdminCategoryUpdateViewModel

@Composable
fun AdminCategoryUpdateContent(paddingValues: PaddingValues, vm: AdminCategoryUpdateViewModel = hiltViewModel()) {
    val state = vm.state
    vm.resultingActivityHandler.handle()
    val stateDialog = remember { mutableStateOf(false) }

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
        loading = vm.categoryResponse is Resource.Loading
    )
}
