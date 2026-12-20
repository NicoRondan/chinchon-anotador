package app.chinchon.anotador.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/** Tokens de movimiento (DESIGN.md → Motion). Sin rebote ni elástico; las salidas son más cortas. */
object Motion {
    const val Instant = 100
    const val Quick = 150
    const val Standard = 250
    const val Settle = 450
    const val Focal = 350

    /** Fade-through entre pantallas: sale 90 ms, entra 210 ms con 90 ms de retardo. */
    const val FadeOut = 90
    const val FadeIn = 210

    val Enter = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val SettleEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    /** Especificación para un valor que "se asienta" (total que rueda, raya que avanza). */
    @Composable
    @ReadOnlyComposable
    fun <T> settle(): FiniteAnimationSpec<T> =
        if (LocalReduceMotion.current) snap() else tween(Settle, easing = SettleEasing)

    /** Cambio de estado rutinario (color de fila, giro del desplegar). */
    @Composable
    @ReadOnlyComposable
    fun <T> quick(): FiniteAnimationSpec<T> =
        if (LocalReduceMotion.current) snap() else tween(Quick)
}

/**
 * `true` si el sistema tiene "quitar animaciones" (escala de animación en 0). Con esto los cambios
 * de pantalla, el teclado, la hoja, los totales y el ganador pasan a corte instantáneo; color,
 * estado y háptica se conservan.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

internal fun animacionesApagadas(context: Context): Boolean =
    try {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    } catch (e: Exception) {
        false
    }
