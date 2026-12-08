package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.ui.theme.Blue_500
import com.dogo.klotinecommercemvvm.ui.theme.Teal_500
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class MessageType { Success, Error, Info }

private class AppSnackbarVisuals(
    override val message: String,
    val type: MessageType
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

class AppMessenger(
    private val hostState: SnackbarHostState,
    private val scope: CoroutineScope
) {
    fun show(message: String, type: MessageType = MessageType.Info) {
        if (hostState.currentSnackbarData?.visuals?.message == message) return
        scope.launch { hostState.showSnackbar(AppSnackbarVisuals(message, type)) }
    }
}

val LocalAppMessenger = staticCompositionLocalOf<AppMessenger> {
    error("AppMessenger no disponible")
}

@Composable
fun AppSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        val type = (data.visuals as? AppSnackbarVisuals)?.type ?: MessageType.Info
        AppSnackbar(message = data.visuals.message, type = type)
    }
}

@Composable
private fun AppSnackbar(message: String, type: MessageType) {
    val c = AppTheme.colors
    val tone = when (type) {
        MessageType.Success -> Tone.Success
        MessageType.Error -> Tone.Danger
        MessageType.Info -> Tone.Info
    }
    val icon = when (type) {
        MessageType.Success -> Icons.Default.CheckCircle
        MessageType.Error -> Icons.Default.Warning
        MessageType.Info -> Icons.Default.Info
    }
    NeuSurface(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = Radius.md,
        depth = NeuDepth.Medium,
        color = c.elevated
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ToneIcon(icon, tone, size = 36.dp)
            Text(
                modifier = Modifier.padding(horizontal = 12.dp),
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = c.textPrimary
            )
        }
    }
}
