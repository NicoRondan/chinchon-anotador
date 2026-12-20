package app.chinchon.anotador.core

import app.chinchon.anotador.core.T.player
import app.chinchon.anotador.core.T.round
import app.chinchon.anotador.core.T.totals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class UndoRematchTest {

    private val t0 = T.T0

    @Test
    fun `undo sin rondas no cambia nada`() {
        val s = T.playing("Ana", "Beto")
        assertSame(s, GameEngine.undo(s, t0))
        val setup = GameEngine.freshState()
        assertSame(setup, GameEngine.undo(setup, t0))
    }

    @Test
    fun `undo restaura jugadores, reparto de esa ronda y reinicia el reloj de ronda`() {
        val start = T.playing("Ana", "Beto", "Caro", dealer = "p1", now = t0)
        val after = start.round(10, 20, 30, now = t0 + 60_000)
        assertEquals("p2", after.dealerId)

        val s = GameEngine.undo(after, t0 + 70_000)
        assertEquals(start.players, s.players)
        assertEquals(emptyList<Round>(), s.rounds)
        assertEquals("p1", s.dealerId)
        assertEquals(t0 + 70_000, s.roundStartedAt)
        assertEquals(t0, s.startedAt) // el reloj total no se toca
        assertEquals(Phase.PLAYING, s.phase)
    }

    @Test
    fun `undo solo saca la ultima ronda`() {
        val one = T.playing("Ana", "Beto").round(10, 20, now = t0 + 1_000)
        val two = one.round(5, 5, now = t0 + 2_000)
        val s = GameEngine.undo(two, t0 + 3_000)
        assertEquals(one.rounds, s.rounds)
        assertEquals(one.players, s.players)
        assertEquals(one.dealerId, s.dealerId)
    }

    @Test
    fun `undo desde una partida terminada la reabre`() {
        val start = T.playing("Ana", "Beto", now = t0)
        val finished = start.round(101, 5, now = t0 + 30_000)
        assertEquals(Phase.FINISHED, finished.phase)

        val s = GameEngine.undo(finished, t0 + 40_000)
        assertEquals(Phase.PLAYING, s.phase)
        assertNull(s.winnerId)
        assertNull(s.finishedAt)
        assertEquals(0, s.outCounter)
        assertEquals(start.players, s.players)
        assertEquals("p0", s.dealerId)
        assertEquals(t0 + 40_000, s.roundStartedAt)
    }

    @Test
    fun `undo recalcula el contador de afuera con los que quedan afuera`() {
        var s = T.playing("Ana", "Beto", "Caro", "Dani").round(101, 0, 0, 0)
        s = GameEngine.confirmReentry(s, mapOf("p0" to false), t0)
        s = s.round(0, 200, 0)
        s = GameEngine.confirmReentry(s, mapOf("p2" to false), t0)
        assertEquals(2, s.outCounter)

        s = GameEngine.undo(s, t0)
        assertEquals(1, s.outCounter)
        assertEquals(listOf(1, null, null, null), s.players.map { it.outOrder })
        // Y el próximo que sale vuelve a recibir el 2.
        s = s.round(0, 0, 200)
        s = GameEngine.confirmReentry(s, mapOf("p3" to false), t0)
        assertEquals(2, s.player("p3").outOrder)

        s = GameEngine.undo(GameEngine.undo(s, t0), t0)
        assertEquals(0, s.outCounter)
    }

    @Test
    fun `undo deshace un reenganche`() {
        var s = T.playing("Ana", "Beto", "Caro").round(101, 10, 20)
        s = GameEngine.confirmReentry(s, mapOf("p0" to true), t0)
        assertEquals(1, s.player("p0").reenganches)
        s = GameEngine.undo(s, t0)
        assertEquals(0, s.player("p0").reenganches)
        assertEquals(listOf(0, 0, 0), s.totals())
    }

    @Test
    fun `undo con una ronda pendiente descarta la pendiente y ademas saca la ultima cerrada`() {
        val one = T.playing("Ana", "Beto", "Caro", now = t0).round(10, 20, 30, now = t0 + 1_000)
        val pending = one.round(100, 0, 0, now = t0 + 2_000)
        assertEquals(listOf("p0"), pending.pending!!.bustees)

        val s = GameEngine.undo(pending, t0 + 3_000)
        assertNull(s.pending)
        assertEquals(emptyList<Round>(), s.rounds)
        assertEquals(listOf(0, 0, 0), s.totals())
    }

    @Test
    fun `undo y volver a cargar la misma ronda da el mismo resultado`() {
        val start = T.playing("Ana", "Beto", "Caro", now = t0)
        val after = start.round(10, 20, 30, now = t0 + 5_000)
        val redo = GameEngine.undo(after, t0 + 5_000).round(10, 20, 30, now = t0 + 5_000)
        // Lo único distinto es el reloj de la ronda, que se reinició al deshacer.
        assertEquals(after.players, redo.players)
        assertEquals(after.dealerId, redo.dealerId)
        assertEquals(after.rounds.single().copy(startedAt = t0 + 5_000, durationMs = 0), redo.rounds.single())
    }

    @Test
    fun `undo conserva el reparto actual si la ronda no tenia reparto guardado`() {
        val after = T.playing("Ana", "Beto", "Caro").round(1, 2, 3)
        val legacy = after.copy(rounds = after.rounds.map { it.copy(dealerId = null) })
        assertEquals("p1", GameEngine.undo(legacy, t0).dealerId)
    }

    @Test
    fun `se puede deshacer todo hasta el principio`() {
        val start = T.playing("Ana", "Beto", "Caro", now = t0)
        var s = start
        repeat(5) { s = s.round(7, 8, 9, now = t0 + 1) }
        repeat(5) { s = GameEngine.undo(s, t0) }
        assertEquals(start, s)
        assertSame(s, GameEngine.undo(s, t0))
    }

    // ----------------------------------------------------------- revancha

    @Test
    fun `revancha - mismos jugadores en cero y vuelve a preguntar quien reparte`() {
        var s = T.playing("Ana", "Beto", "Caro", now = t0).round(101, 10, 20, now = t0 + 1_000)
        s = GameEngine.confirmReentry(s, mapOf("p0" to true), t0 + 2_000)
        s = s.round(0, 150, 150, now = t0 + 3_000)
        assertEquals(Phase.FINISHED, s.phase)

        val r = GameEngine.rematch(s)
        assertEquals(
            listOf(Player("p0", "Ana"), Player("p1", "Beto"), Player("p2", "Caro")),
            r.players,
        )
        assertEquals(Phase.PLAYING, r.phase)
        assertEquals(emptyList<Round>(), r.rounds)
        assertEquals(0, r.outCounter)
        assertNull(r.winnerId); assertNull(r.pending); assertNull(r.dealerId)
        assertNull(r.startedAt); assertNull(r.roundStartedAt); assertNull(r.finishedAt)
    }

    @Test
    fun `despues de la revancha se elige reparto y arranca todo de nuevo`() {
        val finished = T.playing("Ana", "Beto", now = t0).round(101, 5, now = t0 + 1_000)
        val r = GameEngine.chooseFirstDealer(GameEngine.rematch(finished), "p1", t0 + 9_000)
        assertEquals("p1", r.dealerId)
        assertEquals(t0 + 9_000, r.startedAt)
        val next = r.round(3, 4, now = t0 + 10_000)
        assertEquals(1, next.rounds.single().n)
        assertEquals(1_000L, next.rounds.single().durationMs)
        assertEquals(emptySet<String>(), GameEngine.leaderIds(r))
    }

    @Test
    fun `no se puede sumar una ronda entre la revancha y elegir quien reparte`() {
        val r = GameEngine.rematch(T.playing("Ana", "Beto").round(101, 5))
        assertSame(r, GameEngine.applyRound(r, mapOf("p0" to 1, "p1" to 1), t0))
    }
}
