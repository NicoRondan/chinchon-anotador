package app.chinchon.anotador.flow

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.testing.Fixtures
import app.chinchon.anotador.testing.Storage
import app.chinchon.anotador.testing.assertNoTag
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.ui.TestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * (b) Persistencia: la partida se guarda después de cada cambio y vuelve
 * igual, tanto si el sistema recrea la Activity ([recreate]) como si mata el
 * proceso ([killAndRelaunch]: Activity y ViewModel nuevos, sólo queda lo guardado).
 */
class PersistenceFlowTest : AppFlowTest() {

    @Test
    fun setup_losNombresTipeados_vuelvenDespuesDeMatarElProceso() {
        launch()
        tap(TestTags.SETUP_ADD)
        typeName(0, "Ana")
        typeName(2, "Caro")
        assertEquals(listOf("Ana", "", "Caro"), saved().setupNames) // se guarda mientras se tipea

        killAndRelaunch()
        assertOnSetup()
        assertEquals("Ana", editableText(TestTags.setupName(0)))
        assertEquals("", editableText(TestTags.setupName(1)))
        assertEquals("Caro", editableText(TestTags.setupName(2)))
    }

    @Test
    fun quienReparte_vuelveDespuesDeMatarElProceso() {
        launch()
        startGameWith("Ana", "Beto")
        assertOnDealerPick()

        killAndRelaunch()
        assertOnDealerPick()
        tap(TestTags.dealerOption("p1"))
        assertOnGame()
        assertDealer("p1")
    }

    @Test
    fun enPartida_recrearLaActivity_conservaTablero_y_loTipeado() {
        val state = Fixtures.fourMid()
        launch(state)
        typeScore("p0", "7")
        quick("p3", PadKey.CHINCHON) // escribe −10 y pasa al que falta: Maximiliano (p2)
        compose.tag(TestTags.scoreField("p2")).assertIsFocused()

        recreate()
        assertOnGame()
        assertEquals(state, saved())
        assertTotal("p0", 15)
        assertTotal("p1", 107)
        assertTotal("p2", 87)
        assertTotal("p3", 88)
        assertDealer(state.dealerId!!)
        // El borrador sobrevive a la recreación (estado de instancia): valores, teclado abierto y jugador activo.
        assertPadOpen()
        assertScoreField("p0", "7")
        assertScoreField("p2", "")
        assertScoreField("p3", "-10")
        compose.tag(TestTags.scoreField("p2")).assertIsFocused()
        compose.assertNoTag(TestTags.ROUND_SUBMIT) // falta uno

        quick("p2", PadKey.CERRO)
        tap(TestTags.ROUND_SUBMIT)
        assertTotal("p0", 22)
        assertTotal("p3", 78)
    }

    @Test
    fun enPartida_matarElProceso_devuelveLaMismaPartida_y_losRelojesSiguen() {
        launch()
        startGameWith("Ana", "Beto", "Caro")
        tap(TestTags.dealerOption("p0"))
        playRound("p0" to "12", "p1" to "40", "p2" to "33", took = 5 * Fixtures.MINUTE)
        playRound("p0" to "20", "p1" to "-10", "p2" to "9", took = 3 * Fixtures.MINUTE)
        val before = saved()
        assertEquals(2, before.rounds.size)

        clock.advance(30 * Fixtures.MINUTE) // el celular quedó tirado media hora
        killAndRelaunch()

        assertOnGame()
        assertEquals(before, saved())
        assertTotal("p0", 32)
        assertTotal("p1", 30)
        assertTotal("p2", 42)
        assertDealer("p2")
        compose.tag(TestTags.GAME_UNDO).assertExists()
        // Los relojes salen de las marcas de tiempo guardadas, no de un contador en memoria.
        compose.tag(TestTags.TIMER_GAME).assertTextEquals("38:00")
        compose.tag(TestTags.TIMER_ROUND).assertTextEquals("30:00")

        // Y se puede seguir jugando y deshacer rondas anteriores a la "muerte".
        tap(TestTags.GAME_UNDO)
        assertTotal("p1", 40)
        assertEquals(1, saved().rounds.size)
        assertPadOpen() // con la ronda deshecha precargada
        assertScoreField("p1", "-10")
    }

    @Test
    fun reenganchePendiente_recrearLaActivity_conservaElModal_y_laEleccion() {
        launch(Fixtures.fourAfterTwo())
        playRound("p0" to "8", "p1" to "22", "p2" to "30", "p3" to "20")
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        tap(TestTags.reentryIn("p2"))
        compose.tag(TestTags.REENTRY_CONFIRM).assertIsEnabled()

        recreate()
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        compose.tag(TestTags.reentryIn("p2")).assertIsSelected()
        compose.tag(TestTags.REENTRY_CONFIRM).assertIsEnabled()

        tap(TestTags.REENTRY_CONFIRM)
        compose.assertNoTag(TestTags.REENTRY_SHEET)
        assertTotal("p2", 87)
        assertEquals(1, savedPlayer("p2").reenganches)
    }

    @Test
    fun reenganchePendiente_matarElProceso_vuelveAPreguntar() {
        launch(Fixtures.fourAfterTwo())
        playRound("p0" to "8", "p1" to "22", "p2" to "30", "p3" to "20")
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        tap(TestTags.reentryIn("p2")) // elegido pero sin confirmar
        val pending = saved().pending
        assertEquals(listOf("p2"), pending?.bustees)

        killAndRelaunch()
        compose.tag(TestTags.REENTRY_SHEET).assertExists() // la ronda sigue pendiente
        assertEquals(pending, saved().pending)
        assertEquals(2, saved().rounds.size)
        // La elección sin confirmar no se guarda: hay que volver a elegir antes de confirmar.
        compose.tag(TestTags.REENTRY_CONFIRM).assertIsNotEnabled()

        tap(TestTags.reentryOut("p2"))
        tap(TestTags.REENTRY_CONFIRM)
        assertOnGame()
        assertNull(saved().pending)
        assertEquals(3, saved().rounds.size)
        assertEquals(listOf("p2"), saved().rounds[2].outs)
        assertTotal("p2", 108)
    }

    @Test
    fun confirmacionDeNuevaPartida_sobreviveARecrearLaActivity() {
        launch(Fixtures.fourMid())
        tap(TestTags.GAME_NEW)
        compose.tag(TestTags.CONFIRM_DIALOG).assertExists()
        recreate()
        compose.tag(TestTags.CONFIRM_DIALOG).assertExists()
        tap(TestTags.CONFIRM_CANCEL)
        assertOnGame()
    }

    @Test
    fun final_vuelveDespuesDeMatarElProceso_y_sePuedeDeshacer() {
        val state = Fixtures.fourFinished()
        launch(state)
        assertOnFinished()

        killAndRelaunch()
        assertOnFinished()
        assertEquals(state, saved())
        compose.tag(TestTags.WINNER_NAME).assertTextEquals("Caro")

        tap(TestTags.FINISHED_UNDO)
        assertOnGame()
        assertEquals(Phase.PLAYING, saved().phase)
        assertEquals(Fixtures.fourMid().players, saved().players)
        assertPadOpen()
        assertScoreField("p0", "10")
        assertScoreField("p2", "20")
        assertScoreField("p3", "14")
    }

    @Test
    fun datosGuardadosRotos_arrancanDeCero_sinRomperse() {
        Storage.seedRaw("{esto no es json")
        launch()
        assertOnSetup()
        compose.assertNoTag(TestTags.SETUP_ERROR)
        assertEquals(GameEngine.freshState().setupNames.size, 2)
        compose.tag(TestTags.setupName(1)).assertExists()
    }
}
