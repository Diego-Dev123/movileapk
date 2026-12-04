package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils
import com.dogo.klotinecommercemvvm.ui.theme.BeigeOutline
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import com.dogo.klotinecommercemvvm.ui.theme.DangerRed
import com.dogo.klotinecommercemvvm.ui.theme.WarmGray
import com.dogo.klotinecommercemvvm.ui.theme.WarmGrayOutline
import kotlinx.coroutines.launch

// Campo compacto de selección (departamento o municipio) con el mismo aspecto de los OutlinedTextField de la app.
// Muestra el nombre completo con puntos suspensivos cuando no cabe, algo que un TextField de una línea no hace.
@Composable
fun LocationSelectorField(
    modifier: Modifier = Modifier,
    label: String,
    value: String?,
    placeholder: String,
    errorText: String?,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val borderColor = when {
        errorText != null -> DangerRed
        else -> WarmGrayOutline
    }
    Column(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .alpha(if (enabled) 1f else 0.5f)
                .semantics {
                    contentDescription = "$label: ${value ?: placeholder}"
                    if (errorText != null) error(errorText)
                },
            shape = OutlinedTextFieldDefaults.shape,
            color = Color.White,
            border = BorderStroke(1.dp, borderColor),
            enabled = enabled,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (errorText != null) DangerRed else WarmGray,
                        maxLines = 1
                    )
                    Text(
                        text = value ?: placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (value != null) Color.Black else WarmGrayOutline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Blue_800
                )
            }
        }
        if (errorText != null) {
            Text(
                modifier = Modifier.padding(start = 12.dp, top = 2.dp),
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = DangerRed,
                maxLines = 2
            )
        }
    }
}

// Hoja inferior con buscador (sin importar tildes ni mayúsculas) para elegir un departamento o un municipio.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SearchableSelectionSheet(
    title: String,
    items: List<T>,
    itemKey: (T) -> String,
    itemLabel: (T) -> String,
    isSelected: (T) -> Boolean,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }

    val normalizedItems = remember(items) { items.map { it to GeoUtils.normalizeName(itemLabel(it)) } }
    val filtered = remember(normalizedItems, query) {
        val wanted = GeoUtils.normalizeName(query)
        if (wanted.isEmpty()) items else normalizedItems.filter { (_, name) -> name.contains(wanted) }.map { it.first }
    }

    fun closeWith(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) action()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.size(8.dp))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = query,
                onValueChange = { query = it.take(60) },
                placeholder = { Text("Buscar") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Blue_800) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda", tint = WarmGray)
                        }
                    }
                } else null,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Blue_800
                )
            )
            Spacer(modifier = Modifier.size(8.dp))

            if (filtered.isEmpty()) {
                Text(
                    modifier = Modifier.padding(vertical = 16.dp),
                    text = "Sin resultados para \"$query\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGray
                )
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items = filtered, key = itemKey) { item ->
                    val selected = isSelected(item)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { closeWith { onSelect(item) } }
                            .padding(horizontal = 4.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            modifier = Modifier.weight(1f),
                            text = itemLabel(item),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (selected) Blue_800 else Color.Black,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Seleccionado",
                                tint = Blue_800
                            )
                        }
                    }
                    HorizontalDivider(color = BeigeOutline)
                }
            }
        }
    }
}
