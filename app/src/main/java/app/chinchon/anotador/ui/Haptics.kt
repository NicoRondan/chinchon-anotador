package app.chinchon.anotador.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Mapa háptico de la app (DESIGN.md → Háptica). Va por `View.performHapticFeedback`: no pide el
 * permiso VIBRATE y respeta el ajuste de vibración al tocar del sistema. Cada evento usa la
 * constante moderna donde existe y una equivalente anterior donde no.
 */
enum class Haptico {
    /** Tecla del teclado de puntos. */
    TECLA,

    /** Tecla inválida, error del setup, ronda con alguien pasado. */
    RECHAZO,

    /** Elegir un segmento, agregar o quitar jugador, corregir. */
    TIC,

    /** Empezar, elegir quién reparte, ronda sumada, confirmar ronda. */
    CONFIRMAR,

    /** Ganador: una sola vez. */
    GANADOR,
}

private fun constante(h: Haptico): Int = when (h) {
    Haptico.TECLA -> HapticFeedbackConstants.KEYBOARD_TAP
    Haptico.RECHAZO ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT
        else HapticFeedbackConstants.LONG_PRESS
    Haptico.TIC ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) HapticFeedbackConstants.SEGMENT_TICK
        else HapticFeedbackConstants.CLOCK_TICK
    Haptico.CONFIRMAR ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
        else HapticFeedbackConstants.VIRTUAL_KEY
    Haptico.GANADOR -> HapticFeedbackConstants.LONG_PRESS
}

fun View.haptico(h: Haptico) {
    performHapticFeedback(constante(h))
}

/** `haptico(Haptico.TECLA)` listo para usar en un `onClick`. */
@Composable
fun rememberHaptico(): (Haptico) -> Unit {
    val view = LocalView.current
    return remember(view) { { h: Haptico -> view.haptico(h) } }
}
