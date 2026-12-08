package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

// tarjeta de lista (productos, categorías, papelera): relieve medio; si es tocable se hunde al presionar
@Composable
fun ItemCard(
    image: String?,
    title: String,
    description: String,
    price: Double? = null,
    imageOnSide: Boolean = false,
    onClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val c = AppTheme.colors
    NeuSurface(
        modifier = Modifier
            .padding(horizontal = Spacing.screenH, vertical = 7.dp)
            .fillMaxWidth(),
        shape = Radius.lg,
        depth = NeuDepth.Medium,
        onClick = onClick
    ) {
        if (imageOnSide) {
            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                // la imagen va dentro de un marco hundido: se lee como pieza encastrada
                Box(Modifier.size(90.dp).neumorphic(c, Radius.md, NeuDepth.Inset(3.dp)).padding(4.dp)) {
                    AppAsyncImage(
                        modifier = Modifier.size(82.dp).clip(RoundedCornerShape(12.dp)),
                        model = image,
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        description,
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (price != null) {
                        Text(
                            formatPrice(price),
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = c.primary
                        )
                    }
                }
                actions()
            }
        } else Column {
            Box(Modifier.fillMaxWidth().padding(10.dp).height(130.dp).neumorphic(c, Radius.md, NeuDepth.Inset(3.dp)).padding(4.dp)) {
                AppAsyncImage(
                    modifier = Modifier.fillMaxWidth().height(122.dp).clip(RoundedCornerShape(12.dp)),
                    model = image,
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
                if (price != null) {
                    Text(
                        formatPrice(price),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(Radius.pill)
                            .background(c.elevated)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textPrimary
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 12.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(description, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                actions()
            }
        }
    }
}
