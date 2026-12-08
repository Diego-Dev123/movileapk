package com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DialogCapturePicture
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.components.CategoryForm
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.AdminCategoryCreateViewModel

@Composable
fun AdminCategoryCreateContent(paddingValues: PaddingValues, vm: AdminCategoryCreateViewModel = viewModel()) {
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
        submitText = "Crear categoría",
        onSubmit = { vm.createCategory() },
        loading = vm.categoryResponse is Resource.Loading
    )
}
