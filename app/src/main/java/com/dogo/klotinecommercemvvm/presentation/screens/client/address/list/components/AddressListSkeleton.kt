package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.rememberShimmer
import com.dogo.klotinecommercemvvm.presentation.components.skeleton
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

@Composable
fun AddressListSkeleton(paddingValues: PaddingValues, count: Int = 6) {
    val c = AppTheme.colors
    val shimmer = rememberShimmer()
    Column(Modifier.fillMaxSize().padding(paddingValues).padding(top = 8.dp).clipToBounds().semantics { contentDescription = "Cargando" }) {
        repeat(count) {
            NeuSurface(Modifier.padding(horizontal = Spacing.screenH, vertical = 7.dp).fillMaxWidth(), shape = Radius.lg, depth = NeuDepth.Medium) {
                Row(Modifier.padding(AddressCardPadding), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(AddressIconSize).skeleton(c, shimmer, 12.dp))
                    Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.fillMaxWidth(0.7f).height(16.dp).skeleton(c, shimmer))
                        Box(Modifier.fillMaxWidth(0.5f).height(12.dp).skeleton(c, shimmer))
                    }
                }
            }
        }
    }
}
