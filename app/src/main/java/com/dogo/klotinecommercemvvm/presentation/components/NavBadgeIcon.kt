package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// ícono con contador (p. ej. pedidos por empacar)
@Composable
fun NavBadgeIcon(icon: ImageVector, badge: Int) {
    Box {
        Icon(imageVector = icon, contentDescription = null)
        if (badge > 0) CountBadge(badge, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-4).dp))
    }
}
