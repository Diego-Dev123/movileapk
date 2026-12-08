package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius

/**
 * Campo de texto neumórfico: etiqueta arriba, canal hundido y un borde de marca al enfocar.
 * Errores con texto (no solo color) y anunciados a lectores de pantalla.
 */
@Composable
fun NeuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    errorText: String? = null,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    password: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    onDone: (() -> Unit)? = null,
    maxLength: Int? = null,
    // monto en pesos: se ve con separador de miles; el valor sigue siendo solo dígitos
    money: Boolean = false
) {
    val c = AppTheme.colors
    val focusManager = LocalFocusManager.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var visible by remember { mutableStateOf(false) }
    val ring by animateColorAsState(
        when {
            errorText != null -> c.danger
            focused -> c.primary.copy(alpha = 0.7f)
            else -> Color.Transparent
        }, Motion.enter(), label = "ring"
    )
    val iconTint by animateColorAsState(
        when {
            errorText != null -> c.danger
            focused -> c.primary
            else -> c.textTertiary
        }, Motion.enter(), label = "icon"
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (errorText != null) c.danger else c.textSecondary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
        NeuSurface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .border(1.5.dp, ring, Radius.md),
            shape = Radius.md,
            depth = NeuDepth.Sunken,
            color = if (enabled) c.sunken else c.disabledContainer
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 12.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(leadingIcon, null, Modifier.size(20.dp).padding(top = if (singleLine) 0.dp else 2.dp), tint = iconTint)
                }
                Box(Modifier.weight(1f).defaultMinSize(minHeight = if (singleLine) 52.dp else 0.dp), contentAlignment = Alignment.CenterStart) {
                    BasicTextField(
                        value = value,
                        onValueChange = { if (maxLength == null || it.length <= maxLength) onValueChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                if (label != null) contentDescription = label
                                if (errorText != null) error(errorText)
                            },
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = if (enabled) c.textPrimary else c.disabledContent),
                        cursorBrush = SolidColor(c.primary),
                        interactionSource = interaction,
                        visualTransformation = when {
                            password && !visible -> PasswordVisualTransformation()
                            money -> com.dogo.klotinecommercemvvm.presentation.util.ThousandsTransformation
                            else -> VisualTransformation.None
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = capitalization,
                            keyboardType = if (password) KeyboardType.Password else keyboardType,
                            imeAction = imeAction
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = {
                                focusManager.clearFocus()
                                onDone?.invoke()
                            },
                            onSearch = {
                                focusManager.clearFocus()
                                onDone?.invoke()
                            }
                        ),
                        decorationBox = { inner ->
                            if (value.isEmpty() && placeholder != null) {
                                Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.textTertiary, maxLines = maxLines)
                            }
                            inner()
                        }
                    )
                }
                if (password) PasswordToggle(visible) { visible = !visible } else trailing?.invoke()
            }
        }
        val helper = errorText ?: supportingText
        AnimatedVisibility(
            visible = helper != null,
            enter = fadeIn(Motion.enter()) + expandVertically(Motion.enter()),
            exit = fadeOut(Motion.exit()) + shrinkVertically(Motion.exit())
        ) {
            Text(
                helper.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (errorText != null) c.danger else c.textTertiary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun PasswordToggle(visible: Boolean, onToggle: () -> Unit) {
    val c = AppTheme.colors
    androidx.compose.material3.IconButton(onClick = onToggle, modifier = Modifier.size(40.dp)) {
        Icon(
            painter = painterResource(if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
            contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
            tint = c.textTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** Buscador: canal hundido en forma de píldora con botón para limpiar. */
@Composable
fun NeuSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar",
    onSearch: (() -> Unit)? = null
) {
    val c = AppTheme.colors
    val focusManager = LocalFocusManager.current
    NeuSurface(modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp), shape = Radius.pill, depth = NeuDepth.Sunken) {
        Row(Modifier.padding(start = 16.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, null, Modifier.size(20.dp), tint = c.textTertiary)
            Box(Modifier.weight(1f).padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
                    cursorBrush = SolidColor(c.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focusManager.clearFocus()
                        onSearch?.invoke()
                    }),
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = placeholder },
                    decorationBox = { inner ->
                        if (value.isEmpty()) Text(placeholder, color = c.textTertiary, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                        inner()
                    }
                )
            }
            AnimatedVisibility(visible = value.isNotEmpty(), enter = fadeIn(Motion.enter()), exit = fadeOut(Motion.exit())) {
                NeuIconButton(Icons.Default.Clear, "Limpiar búsqueda", { onValueChange("") }, size = 36.dp, depth = NeuDepth.Flat)
            }
        }
    }
}
