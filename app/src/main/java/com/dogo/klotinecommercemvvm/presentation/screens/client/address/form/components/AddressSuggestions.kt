package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.domain.model.GeoPlace
import com.dogo.klotinecommercemvvm.ui.theme.BeigeOutline
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800
import com.dogo.klotinecommercemvvm.ui.theme.WarmGray

// Desplegable de sugerencias: se dibuja encima del mapa, así que el formulario no se mueve al aparecer.
@Composable
fun AddressSuggestions(
    modifier: Modifier = Modifier,
    suggestions: List<GeoPlace>,
    onSelect: (GeoPlace) -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BeigeOutline),
        shadowElevation = 6.dp
    ) {
        Column {
            // weight(fill = false): la lista cede espacio a la atribución cuando el alto disponible es poco
            LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                itemsIndexed(items = suggestions, key = { index, item -> "$index|${item.label}|${item.point}" }) { index, suggestion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onSelect(suggestion) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = Blue_800
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = suggestion.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val detail = suggestion.detail
                            if (!detail.isNullOrBlank()) {
                                Text(
                                    text = detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (index < suggestions.lastIndex) HorizontalDivider(color = BeigeOutline)
                }
            }
            // los resultados vienen de datos de OpenStreetMap a través de Geoapify: ambos exigen atribución
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                text = "Powered by Geoapify · © OpenStreetMap",
                style = MaterialTheme.typography.labelSmall,
                color = WarmGray,
                textAlign = TextAlign.End
            )
        }
    }
}
