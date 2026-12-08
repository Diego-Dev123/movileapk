package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier

@Composable
fun DialogCapturePicture(
    state: MutableState<Boolean>,
    takePhoto: () -> Unit,
    pickImage: () -> Unit,
) {
    if (state.value) {
        NeuSheet(onDismiss = { state.value = false }, title = "Selecciona una imagen") {
            NeuListRow("Galería", subtitle = "Elegir una foto guardada", icon = AppIcons.Photo, onClick = {
                state.value = false
                pickImage()
            }, modifier = Modifier.fillMaxWidth())
            NeuListRow("Cámara", subtitle = "Tomar una foto ahora", icon = AppIcons.Camera, tone = Tone.Accent, onClick = {
                state.value = false
                takePhoto()
            }, modifier = Modifier.fillMaxWidth())
        }
    }
}
