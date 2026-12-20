package app.chinchon.anotador.core

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Oráculo de paridad con el anotador web original.
 *
 * Los archivos `parity/games-XX.json` los genera `tools/parity/generate.mjs`
 * ejecutando el `<script>` ORIGINAL en Node con clicks simulados. Cada paso
 * trae la acción, el "ahora" y el estado que guardó el JS. Acá se repite la
 * misma acción con [GameEngine] y se exige el mismo estado, paso a paso.
 */
class ParityOracleTest {

    private val files = listOf("games-01.json", "games-02.json", "games-03.json", "games-04.json")

    private fun load(name: String): JsonObject {
        val stream = javaClass.getResourceAsStream("/parity/$name") ?: error("Falta el fixture /parity/$name")
        return Json.parseToJsonElement(stream.use { it.readBytes().toString(Charsets.UTF_8) }).jsonObject
    }

    @Test
    fun `los fixtures existen y tienen cientos de guiones`() {
        val scripts = files.sumOf { load(it).getValue("scripts").jsonArray.size }
        val steps = files.sumOf { f -> load(f).getValue("scripts").jsonArray.sumOf { it.jsonObject.getValue("steps").jsonArray.size } }
        assertTrue("guiones=$scripts", scripts >= 200)
        assertTrue("pasos=$steps", steps >= 3000)
    }

    @Test
    fun `GameEngine reproduce paso a paso las partidas del script original`() {
        var steps = 0
        val seenOps = HashSet<String>()
        var pendings = 0
        var allOut = 0
        for (file in files) {
            for (scriptEl in load(file).getValue("scripts").jsonArray) {
                val script = scriptEl.jsonObject
                val id = script.getValue("id").jsonPrimitive.int
                var state = GameEngine.freshState()
                script.getValue("steps").jsonArray.forEachIndexed { i, stepEl ->
                    val step = stepEl.jsonObject
                    val op = step.getValue("op").jsonPrimitive.content
                    val now = step.getValue("now").jsonPrimitive.long
                    val where = "$file guion=$id paso=$i op=$op"
                    seenOps += op
                    state = apply(state, op, step, now)

                    assertSameState(where, step.getValue("state").jsonObject, slim(state))
                    assertView(where, step.getValue("view").jsonObject, state, now)

                    // Persistencia: cada estado alcanzable sobrevive a guardar y volver a leer.
                    assertEquals(where, state, GameStateJson.decode(GameStateJson.encode(state)))

                    if (state.pending != null) pendings++
                    if (state.phase == Phase.FINISHED && state.players.all { it.status == PlayerStatus.OUT }) allOut++
                    steps++
                }
                // Estado final completo, con todas las rondas.
                assertSameState("$file guion=$id final", normalizeJs(script.getValue("final").jsonObject), encodeTree(state))
            }
        }
        // El fixture tiene que ejercitar de verdad todos los caminos.
        assertEquals(
            setOf("addPlayer", "removePlayer", "startGame", "chooseDealer", "sumRound", "confirmReentry", "cancelPending", "undo", "rematch", "newGame", "noop"),
            seenOps,
        )
        assertTrue("pasos=$steps", steps >= 3000)
        assertTrue("pendientes=$pendings", pendings >= 100)
        assertTrue("todos afuera=$allOut", allOut >= 20)
    }

    // ---------------------------------------------------------------- replay

    private fun apply(s: GameState, op: String, step: JsonObject, now: Long): GameState = when (op) {
        "addPlayer" -> GameEngine.addSetupPlayer(typeNames(s, step))
        "removePlayer" -> GameEngine.removeSetupPlayer(typeNames(s, step), step.getValue("index").jsonPrimitive.int)
        "startGame" -> typeNames(s, step).let { typed -> GameEngine.startGame(typed) ?: typed }
        "chooseDealer" -> GameEngine.chooseFirstDealer(s, step.getValue("id").jsonPrimitive.content, now)
        "sumRound" -> {
            // Igual que sumRound(): un valor por cada jugador activo, parseado del casillero.
            val inputs = step.getValue("inputs").jsonObject
            val scores = LinkedHashMap<String, Int>()
            for (p in GameEngine.activePlayers(s)) {
                scores[p.id] = GameEngine.parseScoreInput(inputs[p.id]?.jsonPrimitive?.content ?: "")
            }
            GameEngine.applyRound(s, scores, now)
        }
        "confirmReentry" -> GameEngine.confirmReentry(
            s,
            step.getValue("decisions").jsonObject.mapValues { it.value.jsonPrimitive.boolean },
            now,
        )
        "cancelPending" -> GameEngine.cancelPending(s)
        "undo" -> GameEngine.undo(s, now)
        "rematch" -> GameEngine.rematch(s)
        "newGame" -> GameEngine.newGame(s)
        "noop" -> s
        else -> error("op desconocida: $op")
    }

    /** El usuario tipea los nombres en los casilleros (en el JS: `syncNames()` los lee del DOM). */
    private fun typeNames(s: GameState, step: JsonObject): GameState {
        var out = s
        step.getValue("names").jsonArray.forEachIndexed { i, n -> out = GameEngine.setSetupName(out, i, n.jsonPrimitive.content) }
        return out
    }

    // ------------------------------------------------------------- comparar

    private fun encodeTree(s: GameState): JsonObject = Json.parseToJsonElement(GameStateJson.encode(s)).jsonObject

    /** Misma forma "liviana" que escribe el generador: sin rondas viejas. */
    private fun slim(s: GameState): JsonObject {
        val tree = encodeTree(s).toMutableMap()
        val rounds = tree.remove("rounds") as JsonArray
        tree["roundCount"] = JsonPrimitive(rounds.size)
        tree["lastRound"] = rounds.lastOrNull() ?: JsonNull
        return JsonObject(tree)
    }

    /** El JS no guarda `setupNames` una vez empezada la partida; en Kotlin vale el default. */
    private fun normalizeJs(js: JsonObject): JsonObject =
        if ("setupNames" in js) js
        else JsonObject(js + ("setupNames" to JsonArray(listOf(JsonPrimitive(""), JsonPrimitive("")))))

    private fun assertSameState(where: String, expectedJs: JsonObject, actual: JsonObject) {
        val expected = normalizeJs(expectedJs)
        if (expected == actual) return
        val keys = (expected.keys + actual.keys).toSortedSet()
        val diff = keys.filter { expected[it] != actual[it] }
            .joinToString("\n") { "  $it:\n    JS     = ${expected[it]}\n    Kotlin = ${actual[it]}" }
        fail("Estado distinto al del original en $where\n$diff")
    }

    private fun esc(s: String): String = buildString {
        for (c in s) when (c) {
            '&' -> append("&amp;"); '<' -> append("&lt;"); '>' -> append("&gt;"); '"' -> append("&quot;"); '\'' -> append("&#39;")
            else -> append(c)
        }
    }

    /** Compara con lo que el original mostró en pantalla en ese paso. */
    private fun assertView(where: String, view: JsonObject, s: GameState, now: Long) {
        fun str(e: JsonElement?) = e?.jsonPrimitive?.content

        view["board"]?.let { board ->
            val leaders = GameEngine.leaderIds(s)
            val expected = board.jsonArray.map {
                val o = it.jsonObject
                listOf(str(o["name"]), o.getValue("total").jsonPrimitive.int, o.getValue("lead").jsonPrimitive.boolean, o.getValue("out").jsonPrimitive.boolean)
            }
            val actual = GameEngine.boardOrder(s).map { listOf(esc(it.name), it.total, it.id in leaders, it.status == PlayerStatus.OUT) }
            assertEquals("tablero en $where", expected, actual)
        }
        view["standings"]?.let { st ->
            val expected = st.jsonArray.map { listOf(str(it.jsonObject["name"]), it.jsonObject.getValue("total").jsonPrimitive.int) }
            val actual = GameEngine.standings(s).map { listOf(esc(it.name), it.total) }
            assertEquals("posiciones en $where", expected, actual)
        }
        view["winner"]?.let { assertEquals("ganador en $where", str(it), esc(GameEngine.winnerOf(s)!!.name)) }
        view["tTotal"]?.let { assertEquals("reloj total en $where", str(it), GameEngine.formatDuration(GameEngine.totalElapsedMs(s, now))) }
        view["tRound"]?.let { assertEquals("reloj de ronda en $where", str(it), GameEngine.formatDuration(GameEngine.roundElapsedMs(s, now))) }
        view["winTime"]?.let { assertEquals("duración final en $where", str(it), GameEngine.formatDuration(GameEngine.totalElapsedMs(s, now + 123_456))) }
        view["dealer"]?.let { d ->
            val name = s.players.firstOrNull { it.id == s.dealerId }?.name
            assertEquals("reparte en $where", str(d), if (name != null) esc(name) else "\u2014")
        }
    }
}
