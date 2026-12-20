package app.chinchon.anotador.flow

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.core.PlayerStatus
import app.chinchon.anotador.testing.Fixtures
import app.chinchon.anotador.testing.assertNoTag
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.ui.TestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** (a) Una partida entera de punta a punta, manejando la app real. */
class FullMatchFlowTest : AppFlowTest() {

    @Test
    fun partidaCompleta_conReenganche_afuera_deshacer_revancha_y_nuevaPartida() {
        launch()
        assertOnSetup()

        // ---- Nombres -> empezar -> quién reparte
        startGameWith("Ana", "Beto", "Caro")
        assertOnDealerPick()
        assertEquals(listOf("Ana", "Beto", "Caro"), saved().players.map { it.name })
        assertNull(saved().dealerId)
        listOf("p0", "p1", "p2").forEach { compose.tag(TestTags.dealerOption(it)).assertExists() }

        tap(TestTags.dealerOption("p1"))
        assertOnGame()
        assertDealer("p1")
        assertEquals(Fixtures.T0, saved().startedAt)
        compose.assertNoTag(TestTags.GAME_UNDO) // todavía no hay nada que deshacer
        compose.assertNoTag(TestTags.HISTORY_TOGGLE)

        // ---- Ronda 1: se abre la carga, casilleros + chinchón con su tecla
        assertPadClosed()
        compose.assertNoTag(TestTags.ROUND_SUBMIT)
        typeScore("p0", "30")
        typeScore("p1", "45")
        compose.assertNoTag(TestTags.ROUND_SUBMIT) // falta Caro: todavía no se puede sumar
        quick("p2", PadKey.CHINCHON)
        assertScoreField("p2", "-10")
        clock.advance(4 * Fixtures.MINUTE)
        tap(TestTags.ROUND_SUBMIT)
        assertPadClosed() // ronda sumada: vuelve a la mesa

        assertTotal("p0", 30)
        assertTotal("p1", 45)
        assertTotal("p2", -10)
        assertEquals(1, saved().rounds.size)
        assertEquals(4 * Fixtures.MINUTE, saved().rounds[0].durationMs)
        assertDealer("p2") // el reparto rota una silla
        compose.tag(TestTags.GAME_UNDO).assertExists()
        compose.tag(TestTags.HISTORY_TOGGLE).assertExists()
        listOf("p0", "p1", "p2").forEach { assertScoreField(it, "") } // la ronda nueva arranca vacía

        // ---- Ronda 2: "0" con la tecla "Cerró"
        quick("p0", PadKey.CERRO)
        assertScoreField("p0", "0")
        playRound("p1" to "50", "p2" to "20")
        assertTotal("p0", 30)
        assertTotal("p1", 95)
        assertTotal("p2", 10)
        assertDealer("p0")

        // ---- Ronda 3: Beto se pasa (105) -> se reengancha
        playRound("p0" to "40", "p1" to "10", "p2" to "5")
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        assertEquals(listOf("p1"), saved().pending?.bustees)
        assertEquals(70, saved().pending?.target)
        assertEquals("la ronda todavía no se cerró", 2, saved().rounds.size)
        compose.tag(TestTags.REENTRY_CONFIRM).assertIsNotEnabled() // nada elegido
        compose.tag(TestTags.reentryIn("p1")).assertIsNotSelected()
        compose.tag(TestTags.reentryOut("p1")).assertIsNotSelected()

        tap(TestTags.reentryOut("p1"))
        tap(TestTags.reentryIn("p1")) // se arrepiente: la última elección es la que vale
        compose.tag(TestTags.reentryIn("p1")).assertIsSelected()
        compose.tag(TestTags.reentryOut("p1")).assertIsNotSelected()
        compose.tag(TestTags.REENTRY_CONFIRM).assertIsEnabled()
        tap(TestTags.REENTRY_CONFIRM)

        compose.assertNoTag(TestTags.REENTRY_SHEET)
        assertOnGame()
        assertTotal("p0", 70)
        assertTotal("p1", 70) // vuelve con el puntaje más alto que seguía en juego
        assertTotal("p2", 15)
        assertEquals(1, savedPlayer("p1").reenganches)
        assertEquals(PlayerStatus.ACTIVE, savedPlayer("p1").status)
        assertEquals(mapOf("p1" to 70), saved().rounds[2].reentries)
        assertDealer("p1")

        // ---- Ronda 4: Ana se pasa (105) -> queda afuera
        playRound("p0" to "35", "p1" to "0", "p2" to "10")
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        tap(TestTags.reentryOut("p0"))
        tap(TestTags.REENTRY_CONFIRM)

        assertOnGame()
        assertEquals(PlayerStatus.OUT, savedPlayer("p0").status)
        assertEquals(1, savedPlayer("p0").outOrder)
        assertEquals(listOf("p0"), saved().rounds[3].outs)
        assertTotal("p0", 105)
        assertTotal("p1", 70)
        assertTotal("p2", 25)
        assertNoScoreField("p0") // el que quedó afuera ya no carga puntos
        compose.tag(TestTags.playerCard("p0")).assertExists() // pero sigue en el tablero
        assertDealer("p2")

        // ---- Ronda 5: Beto se pasa y queda uno solo -> sin reenganche posible, termina
        playRound("p1" to "40", "p2" to "3", took = 2 * Fixtures.MINUTE)
        compose.assertNoTag(TestTags.REENTRY_SHEET)
        assertOnFinished()
        assertEquals(Phase.FINISHED, saved().phase)
        assertEquals("p2", saved().winnerId)
        compose.tag(TestTags.WINNER_NAME).assertTextEquals("Caro")
        (1..3).forEach { compose.tag(TestTags.standing(it)).assertExists() }
        compose.assertNoTag(TestTags.standing(4))

        // ---- Deshacer desde el final: vuelve a la ronda 5
        tap(TestTags.FINISHED_UNDO)
        assertOnGame()
        assertEquals(Phase.PLAYING, saved().phase)
        assertNull(saved().winnerId)
        assertEquals(4, saved().rounds.size)
        assertTotal("p1", 70)
        assertTotal("p2", 25)
        assertEquals(PlayerStatus.ACTIVE, savedPlayer("p1").status)
        assertDealer("p2")
        // "Corregir" reabre la carga con los puntos de la ronda deshecha: retocar un número y sumar.
        assertPadOpen()
        assertScoreField("p1", "40")
        assertScoreField("p2", "3")
        compose.tag(TestTags.ROUND_SUBMIT).assertExists()

        // ---- Se termina de nuevo, con otros números
        playRound("p1" to "31", "p2" to "0")
        assertOnFinished()
        compose.tag(TestTags.WINNER_NAME).assertTextEquals("Caro")
        assertEquals(101, savedPlayer("p1").total)
        assertEquals(5, saved().rounds.size)

        // ---- Revancha: mismos jugadores en cero, se vuelve a preguntar quién reparte
        tap(TestTags.FINISHED_REMATCH)
        assertOnDealerPick()
        assertEquals(Phase.PLAYING, saved().phase)
        assertTrue(saved().rounds.isEmpty())
        assertEquals(listOf(0, 0, 0), saved().players.map { it.total })
        assertTrue(saved().players.all { it.status == PlayerStatus.ACTIVE && it.reenganches == 0 })
        assertNull(saved().dealerId)

        clock.advance(10 * Fixtures.MINUTE)
        tap(TestTags.dealerOption("p0"))
        assertOnGame()
        assertDealer("p0")
        listOf("p0", "p1", "p2").forEach { assertTotal(it, 0) }
        playRound("p0" to "5", "p1" to "6", "p2" to "7")
        assertTotal("p2", 7)

        // ---- Nueva partida: pide confirmación porque hay rondas jugadas
        tap(TestTags.GAME_NEW)
        compose.tag(TestTags.CONFIRM_DIALOG).assertExists()
        tap(TestTags.CONFIRM_CANCEL)
        compose.assertNoTag(TestTags.CONFIRM_DIALOG)
        assertOnGame()
        assertEquals(1, saved().rounds.size) // cancelar no toca nada

        tap(TestTags.GAME_NEW)
        tap(TestTags.CONFIRM_ACCEPT)
        compose.assertNoTag(TestTags.CONFIRM_DIALOG)
        assertOnSetup()
        assertEquals(Phase.SETUP, saved().phase)
        assertEquals(listOf("Ana", "Beto", "Caro"), saved().setupNames)
        assertEquals("Ana", editableText(TestTags.setupName(0))) // los nombres quedan cargados
        assertEquals("Beto", editableText(TestTags.setupName(1)))
        assertEquals("Caro", editableText(TestTags.setupName(2)))
    }

    @Test
    fun deshacer_enPartida_restauraTotales_reparto_y_dejaCargarDeNuevo() {
        launch(Fixtures.fourAfterTwo())
        assertOnGame()
        assertTotal("p0", 2)
        assertDealer("p3")

        tap(TestTags.GAME_UNDO)
        assertEquals(1, saved().rounds.size)
        assertTotal("p0", 12)
        assertTotal("p1", 35)
        assertDealer("p2") // vuelve a repartir quien repartía la ronda deshecha
        // La carga queda abierta con la ronda deshecha (−10 / 30 / 38 / 25) lista para corregir.
        assertPadOpen()
        assertScoreField("p0", "-10")
        assertScoreField("p3", "25")

        // Para deshacer otra ronda más: cerrar la carga y corregir de nuevo.
        tap(TestTags.PAD_CLOSE)
        assertPadClosed()
        tap(TestTags.GAME_UNDO)
        assertTrue(saved().rounds.isEmpty())
        listOf("p0", "p1", "p2", "p3").forEach { assertTotal(it, 0) }
        assertDealer("p1")
        assertScoreField("p0", "12")
        tap(TestTags.PAD_CLOSE)
        compose.assertNoTag(TestTags.GAME_UNDO)
        compose.assertNoTag(TestTags.HISTORY_TOGGLE)
    }

    @Test
    fun corregir_accidental_seReparaConUnToque() {
        val state = Fixtures.fourAfterTwo()
        launch(state)
        tap(TestTags.GAME_UNDO)
        assertEquals(1, saved().rounds.size)
        // Sin tocar nada más: la tecla de acción ya dice "Sumar ronda 2".
        tap(TestTags.ROUND_SUBMIT)
        assertEquals(2, saved().rounds.size)
        assertEquals(state.players, saved().players)
        assertEquals(state.rounds[1].scores, saved().rounds[1].scores)
        assertEquals(state.dealerId, saved().dealerId)
        assertPadClosed()
    }

    @Test
    fun finDePartida_conVariosPasadosALaVez_sinReenganchePosible() {
        launch(Fixtures.fourMid())
        // Activos: Caro 15, Maximiliano 87, Sole 88. Se pasan los dos de arriba: queda una sola.
        playRound("p0" to "10", "p2" to "20", "p3" to "14")
        compose.assertNoTag(TestTags.REENTRY_SHEET)
        assertOnFinished()
        compose.tag(TestTags.WINNER_NAME).assertTextEquals("Caro")
        assertEquals(Fixtures.fourFinished().players, saved().players)
        (1..4).forEach { compose.tag(TestTags.standing(it)).assertExists() }
    }

    @Test
    fun historial_seDespliega_y_muestraUnaFilaPorRonda() {
        launch(Fixtures.fourMid())
        compose.assertNoTag(TestTags.historyRound(1))
        tap(TestTags.HISTORY_TOGGLE)
        (1..4).forEach { compose.tag(TestTags.historyRound(it)).assertExists() }
        compose.assertNoTag(TestTags.historyRound(5))
        tap(TestTags.HISTORY_TOGGLE)
        compose.assertNoTag(TestTags.historyRound(1))
    }

    @Test
    fun relojes_cuentanDesdeLasMarcasDeTiempoGuardadas() {
        launch(Fixtures.playing(listOf("Ana", "Beto")))
        clock.now = Fixtures.T0 + 65 * Fixtures.SECOND
        compose.mainClock.advanceTimeBy(1_100) // un tic del reloj en pantalla
        compose.waitForIdle()
        compose.tag(TestTags.TIMER_GAME).assertTextEquals("01:05")
        compose.tag(TestTags.TIMER_ROUND).assertTextEquals("01:05")

        playRound(took = 0) // todos cerraron en 0
        clock.advance(20 * Fixtures.SECOND)
        compose.mainClock.advanceTimeBy(1_100)
        compose.waitForIdle()
        compose.tag(TestTags.TIMER_GAME).assertTextEquals("01:25") // el de partida sigue
        compose.tag(TestTags.TIMER_ROUND).assertTextEquals("00:20") // el de ronda arrancó de nuevo
    }
}
