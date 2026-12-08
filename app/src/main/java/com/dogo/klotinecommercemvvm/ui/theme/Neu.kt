package com.dogo.klotinecommercemvvm.ui.theme

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tokens de color de Dievapp. Neumorfismo "suave": las superficies salen del mismo material que el fondo
 * y se separan con dos sombras (luz arriba-izquierda, sombra abajo-derecha). Las acciones usan el azul de marca.
 */
@Immutable
data class AppColors(
    val screen: Color,            // fondo de pantallas
    val card: Color,              // superficies en relieve (tarjetas, barras, botones neutros)
    val sunken: Color,            // superficies hundidas (campos, pistas, seleccionados)
    val elevated: Color,          // diálogos y hojas (un poco más claras para separarse del fondo)
    val neuLight: Color,          // sombra clara (arriba-izquierda)
    val neuDark: Color,           // sombra oscura (abajo-derecha)
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,      // pistas y metadatos (solo tamaños medianos o grandes)
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,       // fondo de chips/insignias de marca
    val onPrimarySoft: Color,
    val accent: Color,            // verde Dievapp (éxito de compra, ofertas)
    val accentSoft: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val info: Color,
    val infoSoft: Color,
    val border: Color,            // bordes de apoyo (hairlines)
    val divider: Color,
    val disabledContent: Color,
    val disabledContainer: Color,
    val skeletonBase: Color,
    val skeletonHighlight: Color,
    val scrim: Color,
    val chart: List<Color>,       // series de gráficos, en orden
    val isDark: Boolean
)

val LightAppColors = AppColors(
    screen = Color(0xFFE4E8EF),
    card = Color(0xFFEAEEF4),
    sunken = Color(0xFFDDE2EA),
    elevated = Color(0xFFEEF1F6),
    neuLight = Color(0xFFFBFCFE),
    neuDark = Color(0xFFC9CDD5),   // gris cálido suave: sombras amplias y poco profundas
    textPrimary = Color(0xFF1F2638),
    textSecondary = Color(0xFF515A70),
    textTertiary = Color(0xFF6E7689),
    primary = Color(0xFF1767A8),
    onPrimary = Color(0xFFFFFFFF),
    primarySoft = Color(0xFFD3E3F3),
    onPrimarySoft = Color(0xFF0D4775),
    accent = Color(0xFF1E8B66),
    accentSoft = Color(0xFFD2EDE3),
    success = Color(0xFF1B7F4E),
    successSoft = Color(0xFFD5EEDF),
    warning = Color(0xFF9A5B00),
    warningSoft = Color(0xFFF6E6C8),
    danger = Color(0xFFC0313A),
    dangerSoft = Color(0xFFF6D9DB),
    info = Color(0xFF4B4FB8),
    infoSoft = Color(0xFFE0E1F6),
    border = Color(0xFFCDD3DD),
    divider = Color(0xFFD5DAE3),
    disabledContent = Color(0xFF9BA2B1),
    disabledContainer = Color(0xFFD9DDE5),
    skeletonBase = Color(0xFFDADFE7),
    skeletonHighlight = Color(0xFFEDF0F5),
    scrim = Color(0x661A2030),
    chart = listOf(Color(0xFF1767A8), Color(0xFF1E8B66), Color(0xFFD08A1E), Color(0xFF7A5AC8), Color(0xFFC94E66), Color(0xFF2E98B5)),
    isDark = false
)

// oscuro propio: superficies azul-carbón profundas, sombras casi negras y una luz tenue (no es el claro invertido)
val DarkAppColors = AppColors(
    screen = Color(0xFF1B1F27),
    card = Color(0xFF21262F),
    sunken = Color(0xFF171A21),
    elevated = Color(0xFF262C36),
    neuLight = Color(0xFF2A303A),
    neuDark = Color(0xFF12151B),
    textPrimary = Color(0xFFE7EAF1),
    textSecondary = Color(0xFFAAB1C0),
    textTertiary = Color(0xFF8A92A3),
    primary = Color(0xFF63B0EC),
    onPrimary = Color(0xFF06223A),
    primarySoft = Color(0xFF1C3850),
    onPrimarySoft = Color(0xFFBFDDF6),
    accent = Color(0xFF4FCB9C),
    accentSoft = Color(0xFF173A30),
    success = Color(0xFF5BD08F),
    successSoft = Color(0xFF173726),
    warning = Color(0xFFF2B957),
    warningSoft = Color(0xFF3B2E15),
    danger = Color(0xFFF2777E),
    dangerSoft = Color(0xFF41202A),
    info = Color(0xFFA2A6F5),
    infoSoft = Color(0xFF282B4D),
    border = Color(0xFF323946),
    divider = Color(0xFF2B313C),
    disabledContent = Color(0xFF5E6575),
    disabledContainer = Color(0xFF2A2F38),
    skeletonBase = Color(0xFF282D36),
    skeletonHighlight = Color(0xFF333945),
    scrim = Color(0x99050608),
    chart = listOf(Color(0xFF63B0EC), Color(0xFF4FCB9C), Color(0xFFF2B957), Color(0xFFAE90F2), Color(0xFFF07F92), Color(0xFF5CC9E0)),
    isDark = true
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

// espaciados y radios únicos de la app (escala de 4)
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val screen = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    val screenH = 20.dp
}

object Radius {
    val xs = RoundedCornerShape(8.dp)
    val sm = RoundedCornerShape(12.dp)
    val md = RoundedCornerShape(18.dp)
    val lg = RoundedCornerShape(24.dp)
    val xl = RoundedCornerShape(32.dp)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val pill = RoundedCornerShape(50)
}

object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current
}

/** Profundidad de una superficie. Polimórfica: cada variante sabe cómo se dibuja. */
@Stable
sealed interface NeuDepth {
    data object Flat : NeuDepth
    data class Raised(val elevation: Dp) : NeuDepth
    data class Inset(val depth: Dp) : NeuDepth

    companion object {
        val Low: NeuDepth = Raised(3.dp)
        val Medium: NeuDepth = Raised(6.dp)
        val High: NeuDepth = Raised(8.dp)
        val Sunken: NeuDepth = Inset(4.dp)
    }
}

// sombras con desenfoque solo desde Android 9: antes el canvas acelerado ignora BlurMaskFilter
private val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

private fun blurPaint(color: Color, radius: Float, stroke: Float = 0f) = Paint().also {
    it.isAntiAlias = true
    if (stroke > 0f) {
        it.style = PaintingStyle.Stroke
        it.strokeWidth = stroke
    }
    it.asFrameworkPaint().apply {
        this.color = color.toArgb()
        if (radius > 0f) maskFilter = BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL)
    }
}

/**
 * Pinta fondo + sombras neumórficas. [pressed] (0..1) mezcla el relieve con el hundido: así un botón se
 * "hunde" de forma continua e interrumpible cuando el valor viene de una animación.
 * Las pinturas se crean una vez por tamaño (drawWithCache), no en cada frame.
 */
fun Modifier.neumorphic(
    colors: AppColors,
    shape: Shape,
    depth: NeuDepth = NeuDepth.Medium,
    color: Color = if (depth is NeuDepth.Inset) colors.sunken else colors.card,
    pressed: () -> Float = { 0f }
): Modifier = drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = Path().apply {
        when (outline) {
            is Outline.Rectangle -> addRect(outline.rect)
            is Outline.Rounded -> addRoundRect(outline.roundRect)
            is Outline.Generic -> addPath(outline.path)
        }
    }
    val raisedDp = (depth as? NeuDepth.Raised)?.elevation?.toPx() ?: 0f
    val insetDp = when (depth) {
        is NeuDepth.Inset -> depth.depth.toPx()
        is NeuDepth.Raised -> (depth.elevation * 0.6f).toPx() // al presionar
        NeuDepth.Flat -> 0f
    }
    // sombras cálidas: desenfoque amplio, desplazamiento corto y opacidad contenida (nada de halos duros)
    val outBlur = raisedDp * 1.4f
    val outOffset = raisedDp * 0.4f
    val inBlur = insetDp * 1.1f
    val inOffset = insetDp * 0.45f
    val outDark = if (raisedDp > 0f) blurPaint(colors.neuDark, outBlur) else null
    val outLight = if (raisedDp > 0f) blurPaint(colors.neuLight, outBlur) else null
    val inDark = if (insetDp > 0f) blurPaint(colors.neuDark, inBlur, stroke = inBlur * 2f) else null
    val inLight = if (insetDp > 0f) blurPaint(colors.neuLight, inBlur, stroke = inBlur * 2f) else null
    val darkK = if (colors.isDark) 0.75f else 0.6f
    val lightK = if (colors.isDark) 0.35f else 0.7f
    val hairline = Stroke(width = 1.dp.toPx())
    val alwaysInset = depth is NeuDepth.Inset

    onDrawBehind {
        val p = if (alwaysInset) 1f else pressed().coerceIn(0f, 1f)
        val raisedAlpha = 1f - p
        if (blurSupported) {
            if (outDark != null && outLight != null && raisedAlpha > 0.01f) {
                drawIntoCanvas { canvas ->
                    outDark.alpha = raisedAlpha * darkK
                    outLight.alpha = raisedAlpha * lightK
                    canvas.save(); canvas.translate(outOffset, outOffset); canvas.drawPath(path, outDark); canvas.restore()
                    canvas.save(); canvas.translate(-outOffset, -outOffset); canvas.drawPath(path, outLight); canvas.restore()
                }
            }
            drawOutline(outline, color)
            if (inDark != null && inLight != null && p > 0.01f) {
                clipPath(path) {
                    drawIntoCanvas { canvas ->
                        inDark.alpha = p * darkK
                        inLight.alpha = p * lightK
                        canvas.save(); canvas.translate(inOffset, inOffset); canvas.drawPath(path, inDark); canvas.restore()
                        canvas.save(); canvas.translate(-inOffset, -inOffset); canvas.drawPath(path, inLight); canvas.restore()
                    }
                }
            }
        } else {
            // Android 7-8: sin desenfoque; relieve sugerido con color y un borde fino
            drawOutline(outline, if (p > 0.5f) colors.sunken else color)
            drawOutline(outline, colors.border, style = hairline)
        }
    }
}

/** Solo sombra externa (compatibilidad con pantallas que pintan su propio fondo). */
fun Modifier.neu(
    colors: AppColors,
    shape: Shape = Radius.md,
    elevation: Dp = 6.dp,
    pressed: Boolean = false
): Modifier = if (pressed || elevation <= 0.dp || !blurSupported) this else drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = Path().apply {
        when (outline) {
            is Outline.Rectangle -> addRect(outline.rect)
            is Outline.Rounded -> addRoundRect(outline.roundRect)
            is Outline.Generic -> addPath(outline.path)
        }
    }
    val blur = elevation.toPx() * 1.4f
    val offset = elevation.toPx() * 0.4f
    val dark = blurPaint(colors.neuDark, blur).also { it.alpha = if (colors.isDark) 0.75f else 0.6f }
    val light = blurPaint(colors.neuLight, blur).also { it.alpha = if (colors.isDark) 0.35f else 0.7f }
    onDrawBehind {
        drawIntoCanvas { canvas ->
            canvas.save(); canvas.translate(offset, offset); canvas.drawPath(path, dark); canvas.restore()
            canvas.save(); canvas.translate(-offset, -offset); canvas.drawPath(path, light); canvas.restore()
        }
    }
}

/** Línea divisoria grabada: oscura + clara, como un surco en el material. */
fun Modifier.neuGroove(colors: AppColors): Modifier = drawBehind {
    val y = size.height / 2f
    drawLine(colors.neuDark.copy(alpha = if (colors.isDark) 0.9f else 0.55f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
    translate(top = 1.dp.toPx()) {
        drawLine(colors.neuLight.copy(alpha = if (colors.isDark) 0.35f else 0.9f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
    }
}
