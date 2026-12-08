package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

/** Datos editables comunes a crear y editar producto. */
data class ProductFormFields(
    val name: String,
    val description: String,
    val price: String,
    val image1: String?,
    val image2: String?
)

/** Formulario de producto (crear/editar): fotos en marcos hundidos, campos y secciones extra. */
@Composable
fun ProductForm(
    paddingValues: PaddingValues,
    fields: ProductFormFields,
    onName: (String) -> Unit,
    onDescription: (String) -> Unit,
    onPrice: (String) -> Unit,
    onPickImage: (Int) -> Unit,
    submitText: String,
    onSubmit: () -> Unit,
    loading: Boolean,
    header: String? = null,
    pricing: @Composable ColumnScope.() -> Unit,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    val c = AppTheme.colors
    Column(
        Modifier.padding(paddingValues).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenH, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        header?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = c.textSecondary) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.lg, Alignment.CenterHorizontally)) {
            ImageSlot(fields.image1, "Foto principal") { onPickImage(1) }
            ImageSlot(fields.image2, "Segunda foto") { onPickImage(2) }
        }
        NeuSection("Información", icon = AppIcons.Package) {
            NeuTextField(fields.name, onName, label = "Nombre del producto", capitalization = KeyboardCapitalization.Sentences, maxLength = 120)
            NeuTextField(fields.description, onDescription, label = "Descripción", singleLine = false, minLines = 3, maxLength = 2000,
                capitalization = KeyboardCapitalization.Sentences)
            NeuTextField(fields.price, onPrice, label = "Precio sin IVA", keyboardType = KeyboardType.Number, maxLength = 12, money = true)
        }
        NeuSection("Costos e impuestos", icon = AppIcons.Money, content = pricing)
        extra()
        NeuButton(submitText, onSubmit, Modifier.fillMaxWidth(), size = ButtonSize.Large, loading = loading)
        Spacer(Modifier.height(Spacing.sm))
    }
}

@Composable
// marco de foto compartido por los formularios de producto y categoría
internal fun ImageSlot(url: String?, label: String, onClick: () -> Unit) {
    val c = AppTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        NeuSurface(Modifier.size(128.dp), shape = Radius.lg, depth = if (url.isNullOrBlank()) NeuDepth.Sunken else NeuDepth.Medium, onClick = onClick) {
            Box(Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
                if (url.isNullOrBlank()) {
                    Icon(AppIcons.Photo, "Agregar $label", Modifier.size(34.dp), tint = c.textTertiary)
                } else {
                    AppAsyncImage(url, label, Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)), contentScale = ContentScale.Crop)
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
    }
}
