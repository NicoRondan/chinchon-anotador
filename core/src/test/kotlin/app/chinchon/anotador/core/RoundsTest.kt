package app.chinchon.anotador.core

import app.chinchon.anotador.core.T.player
import app.chinchon.anotador.core.T.round
import app.chinchon.anotador.core.T.totals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class RoundsTest {

    private val t0 = T.T0

    // ------------------------------------------------------------ ronda común

    @Test
    fun `una ronda comun suma y registra la ronda`() {
        val start = T.playing("Ana", "Beto", "Caro", now = t0)
        val s = start.round(12, 0, 30, now = t0 + 90_000)

        assertEquals(listOf(12, 0, 30), s.totals())
        assertEquals(Phase.PLAYING, s.phase)
        assertNull(s.pending); assertNull(s.winnerId); assertNull(s.finishedAt)
        assertEquals(
            Round(
                n = 1,
                scores = mapOf("p0" to 12, "p1" to 0, "p2" to 30),
                before = start.players,
                reentries = emptyMap(),
                outs = emptyList(),
                dealerId = "p0",
                startedAt = t0,
                durationMs = 90_000,
            ),
            s.rounds.single(),
        )
    }

    @Test
    fun `al cerrar la ronda arranca el reloj de la siguiente y rota el reparto`() {
        val s = T.playing("Ana", "Beto", "Caro", dealer = "p1", now = t0).round(1, 2, 3, now = t0 + 60_000)
        assertEquals(t0 + 60_000, s.roundStartedAt)
        assertEquals(t0, s.startedAt)
        assertEquals("p2", s.dealerId)
    }

    @Test
    fun `las rondas se numeran y cada una guarda su reparto, inicio y duracion`() {
        val s = T.playing("Ana", "Beto", now = t0)
            .round(5, 5, now = t0 + 1_000)
            .round(5, 5, now = t0 + 4_000)
            .round(5, 5, now = t0 + 4_000)
        assertEquals(listOf(1, 2, 3), s.rounds.map { it.n })
        assertEquals(listOf<String?>("p0", "p1", "p0"), s.rounds.map { it.dealerId })
        assertEquals(listOf<Long?>(t0, t0 + 1_000, t0 + 4_000), s.rounds.map { it.startedAt })
        assertEquals(listOf<Long?>(1_000, 3_000, 0), s.rounds.map { it.durationMs })
        assertEquals("p1", s.dealerId)
    }

    @Test
    fun `chinchon de menos 10 deja el total en negativo`() {
        val s = T.playing("Ana", "Beto").round(-10, 20).round(-10, 0)
        assertEquals(listOf(-20, 20), s.totals())
        assertEquals(Phase.PLAYING, s.phase)
    }

    @Test
    fun `llegar justo a 100 no es pasarse`() {
        val s = T.playing("Ana", "Beto", "Caro").round(100, 99, 0)
        assertNull(s.pending)
        assertEquals(Phase.PLAYING, s.phase)
        assertEquals(listOf(PlayerStatus.ACTIVE, PlayerStatus.ACTIVE, PlayerStatus.ACTIVE), s.players.map { it.status })
        assertEquals(1, s.rounds.size)
    }

    @Test
    fun `solo se suma a los activos que figuran en el mapa`() {
        val s = GameEngine.applyRound(T.playing("Ana", "Beto", "Caro"), mapOf("p0" to 7, "zz" to 50), t0)
        assertEquals(listOf(7, 0, 0), s.totals())
        assertEquals(mapOf("p0" to 7, "zz" to 50), s.rounds.single().scores) // se guarda tal cual llegó
    }

    @Test
    fun `los puntos cargados a un jugador que esta afuera se ignoran`() {
        var s = T.playing("Ana", "Beto", "Caro").round(101, 1, 2)
        s = GameEngine.confirmReentry(s, mapOf("p0" to false), t0)
        s = GameEngine.applyRound(s, mapOf("p0" to 50, "p1" to 1, "p2" to 1), t0)
        assertEquals(listOf(101, 2, 3), s.totals())
    }

    @Test
    fun `applyRound fuera de una partida en juego no cambia nada`() {
        val setup = T.setup("Ana", "Beto")
        assertSame(setup, GameEngine.applyRound(setup, mapOf("p0" to 5), t0))
        val noDealer = T.started("Ana", "Beto")
        assertSame(noDealer, GameEngine.applyRound(noDealer, mapOf("p0" to 5), t0))
        val finished = T.playing("Ana", "Beto").round(101, 0)
        assertEquals(Phase.FINISHED, finished.phase)
        assertSame(finished, GameEngine.applyRound(finished, mapOf("p1" to 5), t0))
    }

    @Test
    fun `la suma satura en vez de desbordar`() {
        val s = T.playing("Ana", "Beto", "Caro").round(Int.MIN_VALUE, 0, 0).round(-5, 0, 0)
        assertEquals(Int.MIN_VALUE, s.player("p0").total)
    }

    // ------------------------------------------------- se pasan sin reenganche

    @Test
    fun `mano a mano - el que se pasa queda afuera y gana el otro`() {
        val s = T.playing("Ana", "Beto", now = t0).round(101, 5, now = t0 + 30_000)
        assertEquals(Phase.FINISHED, s.phase)
        assertEquals("p1", s.winnerId)
        assertEquals(t0 + 30_000, s.finishedAt)
        assertEquals(PlayerStatus.OUT, s.player("p0").status)
        assertEquals(1, s.player("p0").outOrder)
        assertEquals(1, s.outCounter)
        assertEquals(listOf("p0"), s.rounds.single().outs)
        assertEquals(emptyMap<String, Int>(), s.rounds.single().reentries)
        assertNull(s.pending)
        // Al terminar no rota el reparto ni se reinicia el reloj de ronda.
        assertEquals("p0", s.dealerId)
        assertEquals(t0, s.roundStartedAt)
    }

    @Test
    fun `varios se pasan a la vez y queda uno solo - salen en orden de silla y gana el que queda`() {
        val s = T.playing("Ana", "Beto", "Caro", "Dani").round(150, 20, 101, 300)
        assertEquals(Phase.FINISHED, s.phase)
        assertEquals("p1", s.winnerId)
        assertEquals(listOf(1, null, 2, 3), s.players.map { it.outOrder })
        assertEquals(3, s.outCounter)
        assertEquals(listOf("p0", "p2", "p3"), s.rounds.single().outs)
    }

    @Test
    fun `todos se pasan a la vez - gana el de menor total`() {
        val s = T.playing("Ana", "Beto", "Caro").round(150, 120, 130)
        assertEquals(Phase.FINISHED, s.phase)
        assertEquals("p1", s.winnerId)
        assertEquals(listOf(1, 2, 3), s.players.map { it.outOrder })
        assertEquals(listOf(PlayerStatus.OUT, PlayerStatus.OUT, PlayerStatus.OUT), s.players.map { it.status })
        assertNull(s.pending)
    }

    @Test
    fun `todos se pasan a la vez con empate - gana el primero en orden de silla`() {
        val s = T.playing("Ana", "Beto", "Caro").round(130, 120, 120)
        assertEquals("p1", s.winnerId)
    }

    @Test
    fun `rareza del original - si se pasan todos puede ganar uno que ya estaba afuera con menos puntos`() {
        var s = T.playing("Ana", "Beto", "Caro").round(101, 10, 10)
        s = GameEngine.confirmReentry(s, mapOf("p0" to false), t0) // Ana afuera con 101
        s = s.round(95, 100) // Beto 105, Caro 110: se pasan los dos que quedaban
        assertEquals(Phase.FINISHED, s.phase)
        assertEquals(listOf(101, 105, 110), s.totals())
        assertEquals("p0", s.winnerId)
        assertEquals(listOf(1, 2, 3), s.players.map { it.outOrder })
    }

    @Test
    fun `el contador de afuera sigue de una ronda a la otra`() {
        var s = T.playing("Ana", "Beto", "Caro", "Dani").round(101, 0, 0, 0)
        s = GameEngine.confirmReentry(s, mapOf("p0" to false), t0)
        s = s.round(0, 200, 0)
        s = GameEngine.confirmReentry(s, mapOf("p2" to false), t0)
        assertEquals(listOf(1, null, 2, null), s.players.map { it.outOrder })
        assertEquals(2, s.outCounter)
        assertEquals(Phase.PLAYING, s.phase)
    }

    // --------------------------------------------------------- reenganche

    @Test
    fun `si alguien se pasa y quedan dos o mas en juego la ronda queda pendiente`() {
        val start = T.playing("Ana", "Beto", "Caro", now = t0)
        val s = start.round(105, 40, 60, now = t0 + 10_000)

        val pg = s.pending
        assertNotNull(pg)
        assertEquals(listOf("p0"), pg!!.bustees)
        assertEquals(60, pg.target)
        assertEquals(mapOf("p0" to 105, "p1" to 40, "p2" to 60), pg.scores)
        assertEquals(start.players, pg.before)
        assertEquals(listOf(105, 40, 60), pg.working.map { it.total })
        assertEquals(PlayerStatus.ACTIVE, pg.working[0].status) // todavía no se decidió
        // Nada más cambia hasta confirmar.
        assertEquals(s.copy(pending = null), start)
    }

    @Test
    fun `el target es el puntaje mas alto entre los que siguen, aunque sea negativo`() {
        val s = T.playing("Ana", "Beto", "Caro").round(-10, -10, 0).round(-10, 0, 200)
        assertEquals(-10, s.pending!!.target)
        assertEquals(listOf("p2"), s.pending.bustees)
    }

    @Test
    fun `quien tiene justo 100 sigue en juego y define el target`() {
        val s = T.playing("Ana", "Beto", "Caro").round(100, 3, 101)
        assertEquals(100, s.pending!!.target)
        val r = GameEngine.confirmReentry(s, mapOf("p2" to true), t0)
        assertEquals(listOf(100, 3, 100), r.totals())
        assertEquals(Phase.PLAYING, r.phase)
    }

    @Test
    fun `se engancha - vuelve con el target y suma un reenganche`() {
        val pending = T.playing("Ana", "Beto", "Caro", now = t0).round(105, 40, 60, now = t0 + 10_000)
        val s = GameEngine.confirmReentry(pending, mapOf("p0" to true), t0 + 15_000)

        assertNull(s.pending)
        assertEquals(Phase.PLAYING, s.phase)
        assertEquals(Player("p0", "Ana", 60, PlayerStatus.ACTIVE, null, 1), s.player("p0"))
        assertEquals(0, s.outCounter)
        val r = s.rounds.single()
        assertEquals(mapOf("p0" to 60), r.reentries)
        assertEquals(emptyList<String>(), r.outs)
        assertEquals(mapOf("p0" to 105, "p1" to 40, "p2" to 60), r.scores)
        assertEquals(pending.pending!!.before, r.before)
        // El reloj de la ronda corre hasta que se confirma, no hasta que se cargó.
        assertEquals(15_000L, r.durationMs)
        assertEquals(t0 + 15_000, s.roundStartedAt)
        assertEquals("p1", s.dealerId)
    }

    @Test
    fun `queda afuera - sale con su total y el siguiente outOrder`() {
        val pending = T.playing("Ana", "Beto", "Caro").round(105, 40, 60)
        val s = GameEngine.confirmReentry(pending, mapOf("p0" to false), t0)
        assertEquals(Player("p0", "Ana", 105, PlayerStatus.OUT, 1, 0), s.player("p0"))
        assertEquals(1, s.outCounter)
        assertEquals(listOf("p0"), s.rounds.single().outs)
        assertEquals(emptyMap<String, Int>(), s.rounds.single().reentries)
        assertEquals(Phase.PLAYING, s.phase)
        assertNull(s.winnerId)
    }

    @Test
    fun `varios se pasan y cada uno decide lo suyo`() {
        val pending = T.playing("Ana", "Beto", "Caro", "Dani", "Eze").round(110, 20, 130, 55, 101)
        assertEquals(listOf("p0", "p2", "p4"), pending.pending!!.bustees)
        assertEquals(55, pending.pending.target)

        val s = GameEngine.confirmReentry(pending, mapOf("p0" to false, "p2" to true, "p4" to false), t0)
        assertEquals(listOf(110, 20, 55, 55, 101), s.totals())
        assertEquals(listOf(1, null, null, null, 2), s.players.map { it.outOrder })
        assertEquals(listOf(0, 0, 1, 0, 0), s.players.map { it.reenganches })
        assertEquals(2, s.outCounter)
        assertEquals(listOf("p0", "p4"), s.rounds.single().outs)
        assertEquals(mapOf("p2" to 55), s.rounds.single().reentries)
    }

    @Test
    fun `todos los que se pasaron se enganchan`() {
        val pending = T.playing("Ana", "Beto", "Caro", "Dani").round(110, 20, 130, 55)
        val s = GameEngine.confirmReentry(pending, mapOf("p0" to true, "p2" to true), t0)
        assertEquals(listOf(55, 20, 55, 55), s.totals())
        assertEquals(mapOf("p0" to 55, "p2" to 55), s.rounds.single().reentries)
        assertEquals(0, s.outCounter)
    }

    @Test
    fun `aunque todos los que se pasaron queden afuera la partida sigue porque quedan dos`() {
        val pending = T.playing("Ana", "Beto", "Caro", "Dani").round(110, 20, 130, 55)
        val s = GameEngine.confirmReentry(pending, mapOf("p0" to false, "p2" to false), t0)
        assertEquals(Phase.PLAYING, s.phase)
        assertEquals(listOf("p1", "p3"), GameEngine.activePlayers(s).map { it.id })
    }

    @Test
    fun `los reenganches se acumulan`() {
        var s = T.playing("Ana", "Beto", "Caro").round(101, 10, 20)
        s = GameEngine.confirmReentry(s, mapOf("p0" to true), t0)
        s = s.round(90, 0, 0)
        s = GameEngine.confirmReentry(s, mapOf("p0" to true), t0)
        assertEquals(2, s.player("p0").reenganches)
        assertEquals(20, s.player("p0").total)
    }

    @Test
    fun `confirmReentry sin decision para alguno no cambia nada`() {
        val pending = T.playing("Ana", "Beto", "Caro", "Dani").round(110, 20, 130, 55)
        assertSame(pending, GameEngine.confirmReentry(pending, mapOf("p0" to true), t0))
        assertSame(pending, GameEngine.confirmReentry(pending, emptyMap(), t0))
    }

    @Test
    fun `confirmReentry ignora decisiones de jugadores que no se pasaron`() {
        val pending = T.playing("Ana", "Beto", "Caro").round(105, 40, 60)
        val s = GameEngine.confirmReentry(pending, mapOf("p0" to true, "p1" to false, "zz" to true), t0)
        assertEquals(listOf(PlayerStatus.ACTIVE, PlayerStatus.ACTIVE, PlayerStatus.ACTIVE), s.players.map { it.status })
    }

    @Test
    fun `confirmReentry sin ronda pendiente no cambia nada`() {
        val s = T.playing("Ana", "Beto")
        assertSame(s, GameEngine.confirmReentry(s, mapOf("p0" to true), t0))
    }

    @Test
    fun `cancelPending descarta la carga y deja todo como antes`() {
        val start = T.playing("Ana", "Beto", "Caro")
        val s = GameEngine.cancelPending(start.round(105, 40, 60))
        assertEquals(start, s)
    }

    @Test
    fun `cancelPending sin ronda pendiente no cambia nada`() {
        val s = T.playing("Ana", "Beto")
        assertSame(s, GameEngine.cancelPending(s))
    }

    @Test
    fun `volver a sumar con una ronda pendiente la reemplaza`() {
        val start = T.playing("Ana", "Beto", "Caro")
        val first = start.round(105, 40, 60)
        val second = first.round(1, 2, 300)
        assertEquals(listOf("p2"), second.pending?.bustees)
        assertEquals(2, second.pending?.target)
        assertEquals(start.players, second.players)
        val third = second.round(1, 2, 3) // y si ahora nadie se pasa, se cierra normalmente
        assertNull(third.pending)
        assertEquals(listOf(1, 2, 3), third.totals())
        assertEquals(1, third.rounds.size)
    }

    // ------------------------------------------------------------- reparto

    @Test
    fun `el reparto rota una silla por ronda y da la vuelta`() {
        var s = T.playing("Ana", "Beto", "Caro", dealer = "p1")
        val seen = mutableListOf(s.dealerId)
        repeat(4) { s = s.round(1, 1, 1); seen += s.dealerId }
        assertEquals(listOf<String?>("p1", "p2", "p0", "p1", "p2"), seen)
    }

    @Test
    fun `el reparto saltea a los que estan afuera`() {
        var s = T.playing("Ana", "Beto", "Caro", "Dani", dealer = "p0").round(0, 150, 0, 0)
        s = GameEngine.confirmReentry(s, mapOf("p1" to false), t0)
        // Repartía p0; el siguiente sería p1 pero quedó afuera en esta misma ronda.
        assertEquals("p2", s.dealerId)
        s = s.round(1, 1, 1)
        assertEquals("p3", s.dealerId)
        s = s.round(1, 1, 1)
        assertEquals("p0", s.dealerId)
    }

    @Test
    fun `si el que repartia queda afuera el reparto pasa al siguiente activo`() {
        var s = T.playing("Ana", "Beto", "Caro", dealer = "p2").round(0, 0, 150)
        s = GameEngine.confirmReentry(s, mapOf("p2" to false), t0)
        assertEquals("p0", s.dealerId)
        assertEquals("p2", s.rounds.single().dealerId)
    }

    @Test
    fun `el que se reengancha sigue en la rueda del reparto`() {
        var s = T.playing("Ana", "Beto", "Caro", dealer = "p0").round(0, 150, 0)
        s = GameEngine.confirmReentry(s, mapOf("p1" to true), t0)
        assertEquals("p1", s.dealerId)
    }

    @Test
    fun `nextDealerId - casos directos`() {
        val s = T.playing("Ana", "Beto", "Caro")
        assertEquals("p1", GameEngine.nextDealerId(s, "p0"))
        assertEquals("p0", GameEngine.nextDealerId(s, "p2"))
        // Rareza del JS: un id desconocido (o null) cuenta como silla 0, así que devuelve la silla 1.
        assertEquals("p1", GameEngine.nextDealerId(s, "zz"))
        assertEquals("p1", GameEngine.nextDealerId(s, null))
    }

    @Test
    fun `nextDealerId - un solo activo se devuelve a si mismo, ninguno devuelve el de entrada`() {
        val base = T.playing("Ana", "Beto", "Caro")
        val out = { p: Player -> p.copy(status = PlayerStatus.OUT) }
        val onlyP1 = base.copy(players = listOf(out(base.players[0]), base.players[1], out(base.players[2])))
        assertEquals("p1", GameEngine.nextDealerId(onlyP1, "p1"))
        assertEquals("p1", GameEngine.nextDealerId(onlyP1, "p0"))
        val nobody = base.copy(players = base.players.map(out))
        assertEquals("p2", GameEngine.nextDealerId(nobody, "p2"))
        assertNull(GameEngine.nextDealerId(nobody, null))
        assertEquals("p0", GameEngine.nextDealerId(GameEngine.freshState(), "p0"))
    }

    // ------------------------------------------------- veracidad de JS (0)

    @Test
    fun `con el reloj en cero la ronda queda sin inicio ni duracion como en el JS`() {
        // En JS `state.roundStartedAt ? ... : null` trata al 0 como "no hay".
        val s = T.playing("Ana", "Beto", "Caro", now = 0).round(1, 2, 3, now = 500)
        assertNull(s.rounds.single().startedAt)
        assertNull(s.rounds.single().durationMs)
        assertEquals(500L, s.roundStartedAt)
    }
}
