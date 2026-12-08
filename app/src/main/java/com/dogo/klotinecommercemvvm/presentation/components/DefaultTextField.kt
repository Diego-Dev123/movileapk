package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

// firma histórica; ahora es el campo neumórfico hundido
@Composable
fun DefaultTextField(
    modifier: Modifier,
    value: String,
    onValueChange: (value: String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    hideText: Boolean = false,
    singleLine: Boolean = false,
    @Suppress("UNUSED_PARAMETER") shape: Shape = OutlinedTextFieldDefaults.shape,
    errorText: String? = null,
    imeAction: ImeAction = ImeAction.Default,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    @Suppress("UNUSED_PARAMETER") showPasswordToggle: Boolean = false,
    onDone: (() -> Unit)? = null,
    //ícono al final del campo (p. ej. borrar o un indicador de carga); no se usa en los campos de contraseña
    trailingIcon: (@Composable () -> Unit)? = null,
    placeholder: String? = null,
    money: Boolean = false
) {
    NeuTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        leadingIcon = icon,
        trailing = trailingIcon,
        errorText = errorText,
        singleLine = singleLine || hideText,
        password = hideText,
        keyboardType = keyboardType,
        imeAction = if (imeAction == ImeAction.Default) (if (singleLine || hideText) ImeAction.Next else ImeAction.Default) else imeAction,
        capitalization = capitalization,
        onDone = onDone,
        money = money
    )
}
