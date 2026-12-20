package app.chinchon.anotador.core

import app.chinchon.anotador.core.T.round
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Funciones puras agregadas en el rediseño: no cambian reglas, sólo las leen. */
class GameEngineHelpersTest {

    private val t0 = T.T0

    // ---------- previewRound

    @Test
    fun `previewRound con mapa vacio da lista vacia`() {
        assertEquals(emptyList<RoundPreview>(), GameEngine.previewRound(T.playing("Ana", "Beto"), emptyMap()))
    }

    @Test
    fun `previewRound ignora ids desconocidos y jugadores afuera, y respeta el orden de silla`() {
        // Ana 50, Beto 101 (afuera, sin reenganche posible... hay 2 abajo => pendiente), Caro 10
        val pending = T.playing("Ana", "Beto", "Caro").round(50, 101, 10)
        val s = GameEngine.confirmReentry(pending, mapOf("p1" to false), t0)
        assertEquals(PlayerStatus.OUT, s.players[1].status)

        val preview = GameEngine.previewRound(s, linkedMapOf("p2" to 5, "zz" to 9, "p1" to 3, "p0" to 7))
        assertEquals(listOf("p0", "p2"), preview.map { it.playerId })
        assertEquals(RoundPreview("p0", before = 50, delta = 7, after = 57, busts = false), preview[0])
        assertEquals(RoundPreview("p2", before = 10, delta = 5, after = 15, busts = false), preview[1])
    }

    @Test
    fun `previewRound - 100 justo no se pasa y 101 si`() {
        val s = T.playing("Ana", "Beto", "Caro").round(60, 60, 0)
        val preview = GameEngine.previewRound(s, mapOf("p0" to 40, "p1" to 41))
        assertEquals(100, preview[0].after)
        assertFalse(preview[0].busts)
        assertEquals(101, preview[1].after)
        assertTrue(preview[1].busts)
    }

    @Test
    fun `previewRound con delta negativo resta`() {
        val s = T.playing("Ana", "Beto").round(5, 20)
        val p = GameEngine.previewRound(s, mapOf("p0" to -10)).single()
        assertEquals(-5, p.after)
        assertEquals(-10, p.delta)
        assertFalse(p.busts)
    }

    @Test
    fun `previewRound satura igual que applyRound`() {
        val s = T.playing("Ana", "Beto").round(Int.MAX_VALUE - 1, 0)
        // Ana quedó afuera (un solo activo => terminó): se arma otro caso con negativos.
        assertEquals(Phase.FINISHED, s.phase)

        val low = T.playing("Ana", "Beto").round(Int.MIN_VALUE + 1, 0)
        val p = GameEngine.previewRound(low, mapOf("p0" to -5)).single()
        assertEquals(Int.MIN_VALUE, p.after)
        val applied = GameEngine.applyRound(low, mapOf("p0" to -5), t0)
        assertEquals(applied.players[0].total, p.after)

        val high = GameEngine.previewRound(T.playing("Ana", "Beto").round(90, 0), mapOf("p0" to Int.MAX_VALUE)).single()
        assertEquals(Int.MAX_VALUE, high.after)
        assertTrue(high.busts)
    }

    @Test
    fun `previewRound fuera de PLAYING o sin repartidor da lista vacia`() {
        val scores = mapOf("p0" to 5)
        assertEquals(emptyList<RoundPreview>(), GameEngine.previewRound(GameEngine.freshState(), scores))
        assertEquals(emptyList<RoundPreview>(), GameEngine.previewRound(T.started("Ana", "Beto"), scores))
        val finished = T.playing("Ana", "Beto").round(101, 5)
        assertEquals(Phase.FINISHED, finished.phase)
        assertEquals(emptyList<RoundPreview>(), GameEngine.previewRound(finished, scores))
    }

    @Test
    fun `previewRound coincide con lo que despues hace applyRound (propiedad)`() {
        val rnd = Random(20261220)
        var checked = 0
        repeat(200) {
            var s = T.playing(*Array(rnd.nextInt(2, 9)) { "J$it" }, dealer = "p0")
            // Avanza la partida unas rondas al azar, resolviendo reenganches al azar.
            repeat(rnd.nextInt(0, 6)) {
                if (s.phase == Phase.PLAYING) {
                    val scores = GameEngine.activePlayers(s).associate { it.id to rnd.nextInt(-10, 60) }
                    s = GameEngine.applyRound(s, scores, t0)
                    s.pending?.let { pg ->
                        s = GameEngine.confirmReentry(s, pg.bustees.associateWith { rnd.nextBoolean() }, t0)
                    }
                }
            }
            if (s.phase != Phase.PLAYING) return@repeat

            // Puntajes para un subconjunto de los activos (el resto no figura en el mapa).
            val scores = GameEngine.activePlayers(s).filter { rnd.nextInt(5) > 0 }.associate { it.id to rnd.nextInt(-10, 70) }
            val preview = GameEngine.previewRound(s, scores)
            val applied = GameEngine.applyRound(s, scores, t0)

            assertEquals(scores.keys, preview.map { it.playerId }.toSet())
            val pg = applied.pending
            val busted = preview.filter { it.busts }.map { it.playerId }
            if (pg != null) {
                preview.forEach { p -> assertEquals(pg.working.first { it.id == p.playerId }.total, p.after) }
                assertEquals(pg.bustees, busted)
            } else {
                val last = applied.rounds.last()
                preview.forEach { p ->
                    assertEquals(last.before.first { it.id == p.playerId }.total + p.delta, p.after)
                    assertEquals(p.before, last.before.first { it.id == p.playerId }.total)
                }
                assertEquals(last.outs, busted)
            }
            checked++
        }
        assertTrue("pocos casos útiles: $checked", checked > 100)
    }

    // ---------- totalsAfterEachRound

    @Test
    fun `totalsAfterEachRound sin rondas es vacia`() {
        assertEquals(emptyList<Map<String, Int>>(), GameEngine.totalsAfterEachRound(T.playing("Ana", "Beto")))
        assertEquals(emptyList<Map<String, Int>>(), GameEngine.totalsAfterEachRound(GameEngine.freshState()))
    }

    @Test
    fun `totalsAfterEachRound - cada elemento es la foto de despues de esa ronda`() {
        val s = T.playing("Ana", "Beto", "Caro").round(10, 20, 30).round(5, -10, 7).round(1, 2, 3)
        val totals = GameEngine.totalsAfterEachRound(s)
        assertEquals(s.rounds.size, totals.size)
        for (i in 0 until s.rounds.size - 1) {
            assertEquals(s.rounds[i + 1].before.associate { it.id to it.total }, totals[i])
        }
        assertEquals(s.players.associate { it.id to it.total }, totals.last())
        assertEquals(mapOf("p0" to 10, "p1" to 20, "p2" to 30), totals[0])
        assertEquals(mapOf("p0" to 15, "p1" to 10, "p2" to 37), totals[1])
    }

    @Test
    fun `totalsAfterEachRound - el reenganchado figura con el objetivo y el undo saca la ultima`() {
        val pending = T.playing("Ana", "Beto", "Caro").round(40, 60, 20).round(10, 50, 5)
        assertEquals(listOf("p1"), pending.pending?.bustees)
        // Con la ronda pendiente todavía hay una sola ronda cerrada.
        assertEquals(1, GameEngine.totalsAfterEachRound(pending).size)

        val s = GameEngine.confirmReentry(pending, mapOf("p1" to true), t0)
        val totals = GameEngine.totalsAfterEachRound(s)
        assertEquals(2, totals.size)
        assertEquals(50, totals[1]["p1"]) // volvió con el más alto en juego
        assertEquals(mapOf("p0" to 50, "p1" to 50, "p2" to 25), totals[1])

        val undone = GameEngine.undo(s, t0)
        assertEquals(totals.dropLast(1), GameEngine.totalsAfterEachRound(undone))
    }

    // ---------- eliminationRounds

    @Test
    fun `eliminationRounds - activos y nunca afuera no figuran`() {
        val s = T.playing("Ana", "Beto", "Caro").round(10, 20, 30)
        assertEquals(emptyMap<String, Int>(), GameEngine.eliminationRounds(s))
        assertEquals(emptyMap<String, Int>(), GameEngine.eliminationRounds(GameEngine.freshState()))
    }

    @Test
    fun `eliminationRounds - reenganchado en la 2 y afuera en la 4 da 4, y el undo lo saca`() {
        var s = T.playing("Ana", "Beto", "Caro", "Dani").round(40, 60, 20, 10) // r1
        s = s.round(10, 50, 5, 5) // r2: Beto 110 -> se reengancha con 50
        s = GameEngine.confirmReentry(s, mapOf("p1" to true), t0)
        assertEquals(emptyMap<String, Int>(), GameEngine.eliminationRounds(s))
        s = s.round(5, 5, 5, 5) // r3
        val beforeOut = s
        s = s.round(0, 60, 0, 0) // r4: Beto 115 -> afuera
        s = GameEngine.confirmReentry(s, mapOf("p1" to false), t0)
        assertEquals(mapOf("p1" to 4), GameEngine.eliminationRounds(s))

        val undone = GameEngine.undo(s, t0)
        assertEquals(beforeOut.players, undone.players)
        assertEquals(emptyMap<String, Int>(), GameEngine.eliminationRounds(undone))
    }

    @Test
    fun `eliminationRounds - partida terminada, todos menos el ganador`() {
        var s = T.playing("Ana", "Beto", "Caro").round(50, 101, 10) // r1: Beto pendiente
        s = GameEngine.confirmReentry(s, mapOf("p1" to false), t0)
        s = s.round(60, 5) // r2: Ana 110, queda Caro sola
        assertEquals(Phase.FINISHED, s.phase)
        assertEquals("p2", s.winnerId)
        assertEquals(mapOf("p0" to 2, "p1" to 1), GameEngine.eliminationRounds(s))
    }
}
