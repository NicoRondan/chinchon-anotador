package app.chinchon.anotador.core

import app.chinchon.anotador.core.T.round
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ViewsAndClockTest {

    private val t0 = T.T0

    private fun p(id: String, total: Int, out: Int? = null) =
        Player(id, id.uppercase(), total, if (out == null) PlayerStatus.ACTIVE else PlayerStatus.OUT, out, 0)

    private fun state(vararg players: Player, rounds: Int = 1, winner: String? = null) = GameState(
        phase = Phase.PLAYING,
        players = players.toList(),
        rounds = List(rounds) { Round(n = it + 1, scores = emptyMap(), before = emptyList()) },
        winnerId = winner,
        dealerId = players.first().id,
    )

    // ------------------------------------------------------------ tablero

    @Test
    fun `activePlayers devuelve los que siguen en juego en orden de silla`() {
        val s = state(p("a", 50), p("b", 120, out = 1), p("c", 10))
        assertEquals(listOf("a", "c"), GameEngine.activePlayers(s).map { it.id })
        assertEquals(emptyList<Player>(), GameEngine.activePlayers(GameEngine.freshState()))
    }

    @Test
    fun `boardOrder - activos de menor a mayor y despues los de afuera de menor a mayor`() {
        val s = state(p("a", 50), p("b", 130, out = 2), p("c", 10), p("d", 105, out = 1), p("e", -10))
        assertEquals(listOf("e", "c", "a", "d", "b"), GameEngine.boardOrder(s).map { it.id })
    }

    @Test
    fun `boardOrder es estable - en empate respeta el orden de silla`() {
        val s = state(p("a", 30), p("b", 10), p("c", 30), p("d", 10), p("e", 110, out = 2), p("f", 110, out = 1))
        assertEquals(listOf("b", "d", "a", "c", "e", "f"), GameEngine.boardOrder(s).map { it.id })
    }

    @Test
    fun `boardOrder antes de la primera ronda es el orden de silla`() {
        val s = T.playing("Ana", "Beto", "Caro")
        assertEquals(listOf("p0", "p1", "p2"), GameEngine.boardOrder(s).map { it.id })
    }

    @Test
    fun `leaderIds esta vacio hasta que se juega una ronda`() {
        val s = T.playing("Ana", "Beto", "Caro")
        assertEquals(emptySet<String>(), GameEngine.leaderIds(s))
        assertEquals(setOf("p1"), GameEngine.leaderIds(s.round(5, 0, 9)))
    }

    @Test
    fun `leaderIds incluye a todos los empatados en el minimo`() {
        assertEquals(setOf("a", "c"), GameEngine.leaderIds(state(p("a", 10), p("b", 40), p("c", 10))))
    }

    @Test
    fun `leaderIds ignora a los que estan afuera y entiende negativos`() {
        assertEquals(setOf("c"), GameEngine.leaderIds(state(p("a", 10), p("b", 5, out = 1), p("c", -10))))
        assertEquals(emptySet<String>(), GameEngine.leaderIds(state(p("a", 110, out = 1), p("b", 120, out = 2))))
    }

    // ---------------------------------------------------------- posiciones

    @Test
    fun `standings - ganador primero y despues los que mas aguantaron`() {
        val s = state(p("a", 130, out = 1), p("b", 60), p("c", 105, out = 3), p("d", 150, out = 2), winner = "b")
        assertEquals(listOf("b", "c", "d", "a"), GameEngine.standings(s).map { it.id })
    }

    @Test
    fun `standings - el ganador va primero aunque no tenga el menor total`() {
        val s = state(p("a", 101, out = 1), p("b", 105, out = 2), p("c", 99), winner = "c")
        assertEquals(listOf("c", "b", "a"), GameEngine.standings(s).map { it.id })
    }

    @Test
    fun `standings - sin outOrder cuenta como cero y desempata el menor total`() {
        // Caso artificial (dos activos además del ganador) para fijar el criterio del sort del JS.
        val s = state(p("a", 50), p("b", 20), p("c", 120, out = 1), p("d", 30), winner = "a")
        assertEquals(listOf("a", "c", "b", "d"), GameEngine.standings(s).map { it.id })
    }

    @Test
    fun `standings - partida real donde se pasan todos`() {
        val s = T.playing("Ana", "Beto", "Caro").round(150, 120, 130)
        // Gana Beto (menor total); después por outOrder descendente: Caro (3), Ana (1).
        assertEquals(listOf("p1", "p2", "p0"), GameEngine.standings(s).map { it.id })
    }

    @Test
    fun `standings - si winnerId no existe se toma al primer jugador y sin jugadores queda vacio`() {
        val s = state(p("a", 50), p("b", 120, out = 1), winner = "zz")
        assertEquals(listOf("a", "b"), GameEngine.standings(s).map { it.id })
        assertEquals("a", GameEngine.winnerOf(s)!!.id)
        assertEquals(emptyList<Player>(), GameEngine.standings(GameEngine.freshState()))
        assertNull(GameEngine.winnerOf(GameEngine.freshState()))
    }

    // -------------------------------------------------------------- relojes

    @Test
    fun `totalElapsedMs - cero si no arranco, corre mientras se juega y se congela al terminar`() {
        assertEquals(0L, GameEngine.totalElapsedMs(T.started("Ana", "Beto"), t0 + 5_000))
        val playing = T.playing("Ana", "Beto", now = t0)
        assertEquals(5_000L, GameEngine.totalElapsedMs(playing, t0 + 5_000))
        val finished = playing.round(101, 0, now = t0 + 60_000)
        assertEquals(60_000L, GameEngine.totalElapsedMs(finished, t0 + 999_999))
    }

    @Test
    fun `totalElapsedMs vuelve a correr si se deshace el final`() {
        val finished = T.playing("Ana", "Beto", now = t0).round(101, 0, now = t0 + 60_000)
        val reopened = GameEngine.undo(finished, t0 + 70_000)
        assertEquals(80_000L, GameEngine.totalElapsedMs(reopened, t0 + 80_000))
    }

    @Test
    fun `roundElapsedMs - solo corre mientras se juega`() {
        assertEquals(0L, GameEngine.roundElapsedMs(GameEngine.freshState(), t0))
        assertEquals(0L, GameEngine.roundElapsedMs(T.started("Ana", "Beto"), t0))
        val playing = T.playing("Ana", "Beto", now = t0)
        assertEquals(7_000L, GameEngine.roundElapsedMs(playing, t0 + 7_000))
        val next = playing.round(1, 2, now = t0 + 10_000)
        assertEquals(2_000L, GameEngine.roundElapsedMs(next, t0 + 12_000))
        val finished = next.round(101, 0, now = t0 + 20_000)
        assertEquals(0L, GameEngine.roundElapsedMs(finished, t0 + 30_000))
    }

    @Test
    fun `relojes con timestamp cero valen cero como en el JS`() {
        val s = T.playing("Ana", "Beto", now = 0)
        assertEquals(0L, GameEngine.totalElapsedMs(s, 9_000))
        assertEquals(0L, GameEngine.roundElapsedMs(s, 9_000))
    }

    @Test
    fun `formatDuration - minutos y segundos`() {
        assertEquals("00:00", GameEngine.formatDuration(0))
        assertEquals("00:00", GameEngine.formatDuration(999))
        assertEquals("00:01", GameEngine.formatDuration(1_000))
        assertEquals("00:59", GameEngine.formatDuration(59_999))
        assertEquals("01:00", GameEngine.formatDuration(60_000))
        assertEquals("09:05", GameEngine.formatDuration(545_000))
        assertEquals("59:59", GameEngine.formatDuration(3_599_999))
    }

    @Test
    fun `formatDuration - con horas`() {
        assertEquals("1:00:00", GameEngine.formatDuration(3_600_000))
        assertEquals("1:01:01", GameEngine.formatDuration(3_661_000))
        assertEquals("10:00:00", GameEngine.formatDuration(36_000_000))
        assertEquals("100:00:09", GameEngine.formatDuration(360_009_000))
    }

    @Test
    fun `formatDuration - null y negativos dan cero`() {
        assertEquals("00:00", GameEngine.formatDuration(null))
        assertEquals("00:00", GameEngine.formatDuration(-1))
        assertEquals("00:00", GameEngine.formatDuration(-3_600_000))
    }
}
