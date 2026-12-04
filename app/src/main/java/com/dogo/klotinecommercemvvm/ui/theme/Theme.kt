package com.dogo.klotinecommercemvvm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

//La app tiene un único tema: el claro con la paleta azul de la marca. No sigue el modo oscuro del dispositivo
//ni los colores dinámicos (Material You) del sistema, que cambiaban el diseño según el teléfono.
private val LightColorScheme = lightColorScheme(
    //paleta de la app: azules para acciones, verde (Teal) como acento secundario
    primary = Blue_800,
    onPrimary = AppWhite,
    primaryContainer = BlueTint,
    onPrimaryContainer = BlueDeep,
    secondary = Blue_600,
    onSecondary = AppWhite,
    tertiary = Teal_500,
    onTertiary = InkDark,

    //fondos y contenedores neutros: blanco y beige suave en lugar del tono rosado por defecto de Material 3
    background = AppWhite,
    surface = AppWhite,
    onBackground = InkDark,
    onSurface = InkDark,
    onSurfaceVariant = WarmGray,
    surfaceVariant = BeigeContainer,
    surfaceTint = Color.Transparent, //sin tinte rosado en superficies elevadas
    surfaceContainerLowest = AppWhite,
    surfaceContainerLow = BeigeLow,
    surfaceContainer = BeigeContainer,   //barra de navegación
    surfaceContainerHigh = BeigeHigh,    //diálogos
    surfaceContainerHighest = BeigeHighest,
    secondaryContainer = BlueTint,       //indicador del ítem seleccionado en la barra de navegación
    onSecondaryContainer = BlueDeep,
    outline = WarmGrayOutline,
    outlineVariant = BeigeOutline
)

@Composable
fun KlotinEcommerceMVVMTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
