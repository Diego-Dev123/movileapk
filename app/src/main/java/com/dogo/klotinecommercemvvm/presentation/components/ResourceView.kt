package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.ui.theme.Motion

/** Estados de una carga remota; cada uno con su forma visual. */
enum class LoadPhase { Loading, Error, Empty, Content }

fun <T> Resource<List<T>>?.phase(): LoadPhase = when (this) {
    null, Resource.Loading -> LoadPhase.Loading
    is Resource.Failure -> LoadPhase.Error
    is Resource.Success -> if (data.isEmpty()) LoadPhase.Empty else LoadPhase.Content
}

// carga (skeleton) / error con reintento / vacío / contenido, con fundido corto entre estados (sin saltos)
@Composable
fun <T> ResourceView(
    resource: Resource<List<T>>?,
    paddingValues: PaddingValues,
    emptyMessage: String,
    onRetry: () -> Unit,
    emptyIcon: ImageVector = Icons.Default.Info,
    imageOnSide: Boolean = true,
    loading: @Composable () -> Unit = { SkeletonList(paddingValues = paddingValues, imageOnSide = imageOnSide) },
    content: @Composable (List<T>) -> Unit
) {
    AnimatedContent(
        targetState = resource.phase(),
        transitionSpec = { fadeIn(Motion.enter(200)) togetherWith fadeOut(Motion.exit(120)) },
        label = "resource"
    ) { phase ->
        when (phase) {
            LoadPhase.Loading -> loading()
            LoadPhase.Error -> ErrorStateView((resource as? Resource.Failure)?.message ?: "Error", onRetry, paddingValues = paddingValues)
            LoadPhase.Empty -> EmptyStateView(emptyMessage, paddingValues = paddingValues, icon = emptyIcon)
            LoadPhase.Content -> content((resource as? Resource.Success)?.data.orEmpty())
        }
    }
}
