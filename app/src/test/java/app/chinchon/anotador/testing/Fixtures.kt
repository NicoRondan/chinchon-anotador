package app.chinchon.anotador.testing

import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.PlayerStatus

/**
 * Estados de partida para los tests, construidos SIEMPRE llamando al motor
 * real ([GameEngine]) con marcas de tiempo fijas: nada de estados armados a
 * mano que la app no pueda producir.
 */
object Fixtures {

    /** 2025-12-20 22:00:00 (-03:00): un sábado a la noche. */
    const val T0: Long = 1_766_278_800_000L

    const val MINUTE: Long = 60_000L
    const val SECOND: Long = 1_000L

    /** Nombres de mesa. "Maximiliano Fernández" tiene 21 letras: el motor lo corta a 20 (límite del original). */
    val FOUR = listOf("Caro", "Nacho", "Maximiliano Fernández", "Sole")
    val EIGHT = FOUR + listOf("María de los Ángeles", "Tincho", "Juan Cruz", "Flor")
    val FIVE = listOf("Caro", "Nacho", "Maximiliano Fernández", "Sole", "María de los Ángeles")
    val THREE_LONG_WINNER = listOf("Maximiliano Fernández", "Caro", "Nacho")

    /** Pantalla de setup con estos nombres tipeados (pasa por el recorte y los topes del motor). */
    fun setup(names: List<String>): GameState {
        var s = GameEngine.freshState()
        while (s.setupNames.size < names.size) s = GameEngine.addSetupPlayer(s)
        names.forEachIndexed { i, n -> s = GameEngine.setSetupName(s, i, n) }
        return s
    }

    /** Partida empezada, todavía sin elegir quién reparte. */
    fun dealerPick(names: List<String>): GameState =
        checkNotNull(GameEngine.startGame(setup(names))) { "hacen falta al menos dos nombres" }

    /** Partida en la ronda 1, reparte la silla [dealerSeat] (0 = primera). */
    fun playing(names: List<String>, dealerSeat: Int = 0): GameState =
        GameEngine.chooseFirstDealer(dealerPick(names), "p$dealerSeat", T0)

    /** Momento en que se carga la próxima ronda: [after] ms después de que arrancó su reloj. */
    private fun GameState.at(after: Long): Long = (roundStartedAt ?: T0) + after

    /**
     * Carga una ronda: [scores] va en orden de silla, sólo para los jugadores
     * activos. Si alguien se pasa y puede reengancharse, el estado queda con
     * `pending` (usar [decide]).
     */
    fun GameState.round(vararg scores: Int, took: Long = 4 * MINUTE + 12 * SECOND): GameState {
        val active = players.filter { it.status == PlayerStatus.ACTIVE }
        require(active.size == scores.size) { "hay ${active.size} activos y ${scores.size} puntajes" }
        val map = LinkedHashMap<String, Int>()
        active.forEachIndexed { i, p -> map[p.id] = scores[i] }
        return GameEngine.applyRound(this, map, at(took))
    }

    /** Resuelve la ronda pendiente: [reenters] = ids que se reenganchan; el resto de los pasados queda afuera. */
    fun GameState.decide(vararg reenters: String, took: Long = 4 * MINUTE + 40 * SECOND): GameState {
        val p = checkNotNull(pending) { "no hay ronda pendiente" }
        return GameEngine.confirmReentry(this, p.bustees.associateWith { it in reenters }, at(took))
    }

    // ------------------------------------------------------------------
    // Partida de 4 "de libro": Caro (p0), Nacho (p1), Maximiliano (p2), Sole (p3)
    // ------------------------------------------------------------------

    /** Tras 2 rondas: 2 / 65 / 78 / 53 (Caro hizo chinchón en la segunda). */
    fun fourAfterTwo(): GameState = playing(FOUR, dealerSeat = 1)
        .round(12, 35, 40, 28, took = 5 * MINUTE + 3 * SECOND)
        .round(-10, 30, 38, 25, took = 3 * MINUTE + 48 * SECOND)

    /** Ronda 3 cargada y pendiente: Maximiliano llegó a 108; puede volver con 87. */
    fun fourPendingOne(): GameState = fourAfterTwo().round(8, 22, 30, 20)

    /**
     * Mitad de partida (ronda 5 en pantalla): Caro puntera con 15; Nacho AFUERA
     * (107); Maximiliano reenganchado y al borde (87); Sole al borde (88).
     * La última ronda dejó deltas +5 / +20 / +0 / +15.
     */
    fun fourMid(): GameState = fourPendingOne().decide("p2")
        .round(5, 20, 0, 15, took = 6 * MINUTE + 31 * SECOND).decide()

    /** Final: Maximiliano y Sole se pasan juntos, no hay reenganche posible, gana Caro con 25. */
    fun fourFinished(): GameState = fourMid().round(10, 20, 14, took = 2 * MINUTE + 59 * SECOND)

    /** Ronda 2 de un mano a mano; Caro arrancó con chinchón (total negativo). */
    fun twoNegative(): GameState = playing(listOf("Caro", "Nacho"), dealerSeat = 0).round(-10, 23)

    // ------------------------------------------------------------------
    // Mesas grandes
    // ------------------------------------------------------------------

    /** 8 jugadores, ronda 3 en pantalla. */
    fun eightMid(): GameState = playing(EIGHT, dealerSeat = 6)
        .round(22, 41, 9, 35, 50, 0, 18, 27)
        .round(31, 47, -10, 12, 38, 25, 40, 8)

    /**
     * 8 jugadores, partida terminada en 5 rondas: gana Maximiliano con 7.
     * Ronda 3: se pasan cuatro; Nacho se reengancha (91) y tres quedan afuera.
     * Ronda 4: se pasan tres y quedan afuera. Ronda 5: Sole se pasa y termina.
     */
    fun eightFinished(): GameState = eightMid()
        .round(20, 30, 5, 44, 15, 60, 50, 70).decide("p1")
        .round(30, 12, 3, 5, 20).decide()
        .round(0, 9, took = 2 * MINUTE + 5 * SECOND)

    /** 5 jugadores, ronda 2 cargada y pendiente con TRES pasados (105 / 105 / 105), vuelven con 50. */
    fun fivePendingThree(): GameState = playing(FIVE, dealerSeat = 2)
        .round(50, 60, 70, 20, 30)
        .round(55, 45, 35, 10, 20)

    /** Gana el del nombre más largo. */
    fun longWinnerFinished(): GameState = playing(THREE_LONG_WINNER, dealerSeat = 0)
        .round(7, 48, 52)
        .round(-10, 39, 30)
        .round(12, 30, 25)
}
