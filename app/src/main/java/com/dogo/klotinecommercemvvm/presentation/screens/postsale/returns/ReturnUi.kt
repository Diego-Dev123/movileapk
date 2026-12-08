package com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns

import com.dogo.klotinecommercemvvm.core.ImageVariant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import com.dogo.klotinecommercemvvm.domain.model.ReturnItem
import com.dogo.klotinecommercemvvm.domain.model.ReturnStatus
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

fun ReturnStatus.tone(): Tone = when (this) {
    ReturnStatus.SOLICITADA -> Tone.Warning
    ReturnStatus.APROBADA -> Tone.Success
    ReturnStatus.RECHAZADA -> Tone.Neutral
    ReturnStatus.REEMBOLSO_FALLIDO -> Tone.Danger
}

@Composable
fun ReturnStatusBadge(status: ReturnStatus, modifier: Modifier = Modifier) = StatusBadge(status.label, status.tone(), modifier)

@Composable
fun ReturnItemRow(item: ReturnItem, trailing: @Composable () -> Unit = {}) {
    val c = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Box(Modifier.size(52.dp).neumorphic(c, Radius.sm, NeuDepth.Inset(2.dp)).padding(3.dp)) {
            AppAsyncImage(item.image, null, Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop, variant = ImageVariant.Small)
        }
        Column(Modifier.weight(1f)) {
            Text(item.name ?: "Producto", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            item.unitPaid?.let { Text("Pagaste ${formatPrice(it)} c/u", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
        }
        trailing()
    }
}
