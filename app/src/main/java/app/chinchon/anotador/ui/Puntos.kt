package app.chinchon.anotador.ui

import app.chinchon.anotador.core.GameEngine
import kotlin.math.abs

/**
 * Único formateador de puntajes en pantalla: el menos es siempre U+2212 ("−10") y los deltas
 * llevan signo ("+15"). El texto editable interno del borrador sigue siendo ASCII ("-10").
 */
object Puntos {
    const val MENOS = '\u2212'

    /** Total de un jugador: "88", "0", "−10". */
    fun total(n: Int): String = if (n < 0) "$MENOS${abs(n.toLong())}" else n.toString()

    /** Puntos de una ronda: "+15", "0", "−10". */
    fun delta(n: Int): String = when {
        n > 0 -> "+$n"
        n < 0 -> "$MENOS${abs(n.toLong())}"
        else -> "0"
    }

    /** Lo que se ve en el casillero para el texto ASCII del borrador: "" queda vacío, "-" es un menos solo. */
    fun casillero(ascii: String): String = when {
        ascii.none { it in '0'..'9' } -> if (ascii.startsWith('-')) MENOS.toString() else ""
        else -> delta(GameEngine.parseScoreInput(ascii))
    }

    /** Para el lector de pantalla: "más 15", "menos 10", "0". */
    fun hablado(n: Int): String = when {
        n > 0 -> "más $n"
        n < 0 -> "menos ${abs(n.toLong())}"
        else -> "0"
    }
}
