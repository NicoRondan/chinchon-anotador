package app.chinchon.anotador.core

/** Atajos para armar partidas en los tests. */
internal object T {
    const val T0 = 1_700_000_000_000L

    fun setup(vararg names: String): GameState {
        var s = GameEngine.freshState()
        while (s.setupNames.size < names.size) s = GameEngine.addSetupPlayer(s)
        names.forEachIndexed { i, n -> s = GameEngine.setSetupName(s, i, n) }
        return s
    }

    /** Partida empezada, sin elegir todavía quién reparte. */
    fun started(vararg names: String): GameState = GameEngine.startGame(setup(*names))!!

    /** Partida empezada y repartiendo [dealer] desde [now]. */
    fun playing(vararg names: String, dealer: String = "p0", now: Long = T0): GameState =
        GameEngine.chooseFirstDealer(started(*names), dealer, now)

    /** Suma una ronda: los puntos van en orden de silla y sólo para los jugadores activos. */
    fun GameState.round(vararg points: Int, now: Long = T0): GameState {
        val active = GameEngine.activePlayers(this)
        require(points.size == active.size) { "Se esperaban ${active.size} puntajes y llegaron ${points.size}" }
        return GameEngine.applyRound(this, active.mapIndexed { i, p -> p.id to points[i] }.toMap(), now)
    }

    fun GameState.totals(): List<Int> = players.map { it.total }
    fun GameState.player(id: String): Player = players.first { it.id == id }
}
