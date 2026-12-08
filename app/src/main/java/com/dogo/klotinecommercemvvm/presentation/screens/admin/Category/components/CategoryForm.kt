package com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components.ImageSlot
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

/** Formulario de categoría (crear/editar) con el mismo diseño que el de producto: foto en marco, sección y botón. */
@Composable
fun CategoryForm(
    paddingValues: PaddingValues,
    name: String,
    description: String,
    image: String?,
    onName: (String) -> Unit,
    onDescription: (String) -> Unit,
    onPickImage: () -> Unit,
    submitText: String,
    onSubmit: () -> Unit,
    loading: Boolean,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        Modifier.padding(paddingValues).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenH, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            ImageSlot(image, "Imagen de la categoría", onPickImage)
        }
        NeuSection("Información", icon = AppIcons.Category) {
            NeuTextField(name, onName, label = "Nombre de la categoría", capitalization = KeyboardCapitalization.Sentences, maxLength = 80)
            NeuTextField(description, onDescription, label = "Descripción", singleLine = false, minLines = 3, maxLength = 500,
                capitalization = KeyboardCapitalization.Sentences)
        }
        extra()
        NeuButton(submitText, onSubmit, Modifier.fillMaxWidth(), size = ButtonSize.Large, loading = loading)
        Spacer(Modifier.height(Spacing.sm))
    }
}
