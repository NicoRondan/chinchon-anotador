package app.chinchon.anotador.core

import app.chinchon.anotador.core.T.round
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameStateJsonTest {

    private val t0 = T.T0

    private fun roundTrip(s: GameState) {
        val json = GameStateJson.encode(s)
        assertEquals(s, GameStateJson.decode(json))
        assertEquals(json, GameStateJson.encode(GameStateJson.decode(json)!!))
    }

    @Test
    fun `ida y vuelta - setup inicial`() = roundTrip(GameEngine.freshState())

    @Test
    fun `ida y vuelta - setup con nombres a medio cargar`() = roundTrip(T.setup("  Ana", "", "José María", "🂠 Mazo", "<b>\"x\"</b>"))

    @Test
    fun `ida y vuelta - partida empezada sin elegir reparto`() = roundTrip(T.started("Ana", "Beto", "Caro"))

    @Test
    fun `ida y vuelta - jugando con rondas, afuera y reenganches`() {
        var s = T.playing("Ana", "Beto", "Caro", "Dani", now = t0).round(-10, 20, 30, 0, now = t0 + 1_000)
        s = s.round(0, 90, 80, 5, now = t0 + 2_000)
        s = GameEngine.confirmReentry(s, mapOf("p1" to true, "p2" to false), t0 + 3_000)
        assertEquals(Phase.PLAYING, s.phase)
        assertEquals(2, s.rounds.size)
        roundTrip(s)
    }

    @Test
    fun `ida y vuelta - la ronda pendiente sobrevive al guardado y se puede confirmar despues`() {
        val pending = T.playing("Ana", "Beto", "Caro", now = t0).round(105, 40, 60, now = t0 + 1_000)
        assertNotNull(pending.pending)
        roundTrip(pending)

        val restored = GameStateJson.decode(GameStateJson.encode(pending))!!
        assertEquals(
            GameEngine.confirmReentry(pending, mapOf("p0" to true), t0 + 2_000),
            GameEngine.confirmReentry(restored, mapOf("p0" to true), t0 + 2_000),
        )
    }

    @Test
    fun `ida y vuelta - partida terminada`() {
        val s = T.playing("Ana", "Beto", "Caro", now = t0).round(150, 120, 130, now = t0 + 5_000)
        assertEquals(Phase.FINISHED, s.phase)
        roundTrip(s)
        roundTrip(GameEngine.rematch(s))
        roundTrip(GameEngine.newGame(s))
    }

    @Test
    fun `el JSON usa las mismas claves y valores que el anotador web`() {
        val s = T.playing("Ana", "Beto", now = t0).round(101, 5, now = t0 + 1_000)
        val json = GameStateJson.encode(s)
        assertTrue(json, "\"phase\":\"finished\"" in json)
        assertTrue(json, "\"status\":\"out\"" in json)
        assertTrue(json, "\"status\":\"active\"" in json)
        assertTrue(json, "\"winnerId\":\"p1\"" in json)
        assertTrue(json, "\"pending\":null" in json) // los null se escriben
        assertTrue(json, "\"outOrder\":1" in json)
        assertTrue(json, "\"reenganches\":0" in json)
    }

    @Test
    fun `lee un estado guardado por el anotador web original`() {
        // Tal cual lo escribe JSON.stringify(state) del original (sin setupNames una vez empezada la partida).
        val js = """{"phase":"playing","players":[{"id":"p0","name":"Ana","total":60,"status":"active","outOrder":null,"reenganches":1},{"id":"p1","name":"Beto","total":40,"status":"active","outOrder":null,"reenganches":0},{"id":"p2","name":"Caro","total":160,"status":"out","outOrder":1,"reenganches":0}],"rounds":[{"n":1,"scores":{"p0":105,"p1":40,"p2":160},"before":[{"id":"p0","name":"Ana","total":0,"status":"active","outOrder":null,"reenganches":0},{"id":"p1","name":"Beto","total":0,"status":"active","outOrder":null,"reenganches":0},{"id":"p2","name":"Caro","total":0,"status":"active","outOrder":null,"reenganches":0}],"reentries":{"p0":40},"outs":["p2"],"dealerId":"p0","startedAt":1700000000000,"durationMs":15000}],"outCounter":1,"winnerId":null,"pending":null,"dealerId":"p1","startedAt":1700000000000,"roundStartedAt":1700000015000,"finishedAt":null}"""
        val s = GameStateJson.decode(js)!!
        assertEquals(Phase.PLAYING, s.phase)
        assertEquals(Player("p0", "Ana", 60, PlayerStatus.ACTIVE, null, 1), s.players[0])
        assertEquals(Player("p2", "Caro", 160, PlayerStatus.OUT, 1, 0), s.players[2])
        assertEquals(mapOf("p0" to 40), s.rounds[0].reentries)
        assertEquals(listOf("p2"), s.rounds[0].outs)
        assertEquals(15_000L, s.rounds[0].durationMs)
        assertEquals("p1", s.dealerId)
        assertEquals(listOf("", ""), s.setupNames)
        assertEquals(1_700_000_015_000L, s.roundStartedAt)
    }

    @Test
    fun `ignora claves desconocidas`() {
        val s = GameStateJson.decode("""{"phase":"setup","setupNames":["Ana","Beto","Caro"],"futuro":{"x":[1,2,3]},"v":3}""")
        assertEquals(GameEngine.freshState().copy(setupNames = listOf("Ana", "Beto", "Caro")), s)
    }

    @Test
    fun `completa con valores por defecto lo que falta`() {
        assertEquals(GameEngine.freshState(), GameStateJson.decode("{}"))
        assertEquals(GameEngine.freshState(), GameStateJson.decode("""{"phase":"setup"}"""))
    }

    @Test
    fun `normaliza setupNames - minimo dos casilleros y maximo ocho`() {
        assertEquals(listOf("", ""), GameStateJson.decode("""{"phase":"setup","setupNames":["Ana"]}""")!!.setupNames)
        assertEquals(listOf("", ""), GameStateJson.decode("""{"phase":"setup","setupNames":[]}""")!!.setupNames)
        val many = (1..12).joinToString(",") { "\"J$it\"" }
        assertEquals(8, GameStateJson.decode("""{"phase":"setup","setupNames":[$many]}""")!!.setupNames.size)
    }

    @Test
    fun `basura devuelve null`() {
        val garbage = listOf(
            "", "   ", "null", "undefined", "[]", "42", "\"hola\"", "{", "}", "{\"phase\":", "no es json",
            "<html></html>", "s2=%7B%22phase%22%3A%22setup%22%7D", "\u0000\u0001\u0002", "{\"phase\":\"setup\"} extra",
        )
        for (g in garbage) assertNull("decode(\"$g\")", GameStateJson.decode(g))
    }

    @Test
    fun `tipos o valores equivocados devuelven null`() {
        val bad = listOf(
            """{"phase":"zzz"}""",
            """{"phase":3}""",
            """{"phase":"setup","players":"nadie"}""",
            """{"phase":"setup","setupNames":[1,{"a":2}]}""",
            """{"phase":"playing","players":[{"id":"p0"}]}""",
            """{"phase":"playing","players":[{"id":"p0","name":"Ana","total":"mucho"}]}""",
            """{"phase":"playing","players":[{"id":"p0","name":"Ana","status":"dormido"}]}""",
            """{"phase":"playing","players":[{"id":"p0","name":"Ana","total":1.5}]}""",
            """{"phase":"setup","outCounter":null}""",
        )
        for (b in bad) assertNull("decode($b)", GameStateJson.decode(b))
    }

    @Test
    fun `estados incoherentes devuelven null`() {
        val ana = """{"id":"p0","name":"Ana"}"""
        val beto = """{"id":"p1","name":"Beto"}"""
        val bad = listOf(
            """{"phase":"playing","players":[]}""",
            """{"phase":"finished","players":[]}""",
            """{"phase":"playing","players":[$ana,$ana]}""",
            """{"phase":"playing","players":[$ana,$beto],"dealerId":"p7"}""",
            """{"phase":"playing","players":[$ana,$beto],"winnerId":"p7"}""",
            """{"phase":"finished","players":[$ana,$beto],"winnerId":"p0","rounds":[]}""",
            """{"phase":"playing","players":[$ana,$beto],"pending":{"scores":{},"before":[],"working":[],"bustees":["p0"],"target":5}}""",
            """{"phase":"playing","players":[$ana,$beto],"pending":{"scores":{},"before":[],"working":[$ana,$beto],"bustees":[],"target":5}}""",
            """{"phase":"setup","pending":{"scores":{},"before":[],"working":[$ana],"bustees":["p0"],"target":5}}""",
        )
        for (b in bad) assertNull("decode($b)", GameStateJson.decode(b))
    }

    @Test
    fun `un estado minimo pero coherente se acepta`() {
        val s = GameStateJson.decode("""{"phase":"playing","players":[{"id":"p0","name":"Ana"},{"id":"p1","name":"Beto"}]}""")!!
        assertEquals(listOf(Player("p0", "Ana"), Player("p1", "Beto")), s.players)
        assertNull(s.dealerId)
    }

    @Test
    fun `encode es estable y compacto`() {
        val s = T.playing("Ana", "Beto", now = t0)
        assertEquals(GameStateJson.encode(s), GameStateJson.encode(s.copy()))
        assertTrue('\n' !in GameStateJson.encode(s))
    }
}
