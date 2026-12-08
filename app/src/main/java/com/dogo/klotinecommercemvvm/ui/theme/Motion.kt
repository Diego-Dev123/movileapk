package com.dogo.klotinecommercemvvm.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Movimiento de Dievapp: ease-out fuerte para entrar/salir, ease-in-out para mover en pantalla,
 * resortes para lo interrumpible. Nada de ease-in en UI. Botones < 160 ms; hojas y diálogos < 400 ms.
 */
object Motion {
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)
    val Drawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    const val PRESS = 120
    const val RELEASE = 180
    const val SHORT = 180
    const val MEDIUM = 240
    const val SHEET = 360
    const val SCREEN = 300

    fun <T> press(): FiniteAnimationSpec<T> = tween(PRESS, easing = EaseOut)
    fun <T> release(): FiniteAnimationSpec<T> = tween(RELEASE, easing = EaseOut)
    fun <T> enter(duration: Int = MEDIUM): FiniteAnimationSpec<T> = tween(duration, easing = EaseOut)
    fun <T> exit(duration: Int = SHORT): FiniteAnimationSpec<T> = tween(duration, easing = EaseOut)
    fun <T> move(duration: Int = MEDIUM): FiniteAnimationSpec<T> = tween(duration, easing = EaseInOut)

    // resorte sin rebote para estados (interrumpible: conserva la velocidad)
    fun <T> settle(): FiniteAnimationSpec<T> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 500f)

    // rebote sutil para confirmaciones poco frecuentes (favorito, agregado al carrito)
    fun <T> playful(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.55f, stiffness = 420f)
}

/** true si el usuario desactivó o redujo las animaciones del sistema. */
val LocalReducedMotion = staticCompositionLocalOf { false }

object MotionPrefs {
    val reduced: Boolean
        @Composable @ReadOnlyComposable get() = LocalReducedMotion.current
}

@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        scale == 0f
    }
}

// con movimiento reducido: sin desplazamientos ni escalas, solo cambios instantáneos u opacidad
@Composable
@ReadOnlyComposable
fun <T> motionOr(spec: AnimationSpec<T>): AnimationSpec<T> = if (LocalReducedMotion.current) snap() else spec
