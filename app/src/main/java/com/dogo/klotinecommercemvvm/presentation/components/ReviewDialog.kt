package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Motion

// estrellas de solo lectura
@Composable
fun Stars(rating: Double, size: Int = 16) {
    val c = AppTheme.colors
    Row {
        (1..5).forEach { i ->
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint = if (rating >= i - 0.25) c.warning else c.disabledContent,
                modifier = Modifier.size(size.dp)
            )
        }
    }
}

// calificar de 1 a 5 con comentario opcional; "Ahora no" permite hacerlo después
@Composable
fun ReviewDialog(productName: String, sending: Boolean, onDismiss: () -> Unit, onSend: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }
    val c = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    NeuDialog(
        onDismiss = onDismiss,
        title = "Califica $productName",
        confirmText = "Enviar",
        onConfirm = { onSend(rating, comment.trim()) },
        dismissText = "Ahora no",
        loading = sending,
        confirmEnabled = rating > 0
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            (1..5).forEach { i ->
                val scale by animateFloatAsState(if (i <= rating) 1.1f else 1f, Motion.playful(), label = "star")
                IconButton(onClick = {
                    rating = i
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "$i estrellas",
                        tint = if (i <= rating) c.warning else c.disabledContent,
                        modifier = Modifier.size(34.dp).graphicsLayer { scaleX = scale; scaleY = scale }
                    )
                }
            }
        }
        NeuTextField(
            value = comment,
            onValueChange = { comment = it },
            placeholder = "Cuéntanos tu experiencia (opcional)",
            singleLine = false,
            minLines = 3,
            maxLength = 1000
        )
        Text(
            "Tu calificación será pública con tu nombre y la inicial de tu apellido.",
            style = MaterialTheme.typography.bodySmall, color = c.textSecondary
        )
    }
}
