package app.chinchon.anotador.flow

import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.testing.Fixtures
import app.chinchon.anotador.testing.assertNoTag
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.ui.TestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** (c) Botón Atrás del sistema en cada modal y en "quién reparte". */
class BackButtonFlowTest : AppFlowTest() {

    @Test
    fun atras_enQuienReparte_vuelveAlSetup_conLosNombres_sinPreguntar() {
        launch(Fixtures.dealerPick(listOf("Ana", "Beto", "Caro")))
        assertOnDealerPick()
        pressBack()
        compose.assertNoTag(TestTags.CONFIRM_DIALOG) // no hay rondas: no hay nada que perder
        assertOnSetup()
        assertAppOpen()
        assertEquals(listOf("Ana", "Beto", "Caro"), saved().setupNames)
        assertEquals("Beto", editableText(TestTags.setupName(1)))
    }

    @Test
    fun salir_enQuienReparte_haceLoMismoQueAtras() {
        launch(Fixtures.dealerPick(listOf("Ana", "Beto")))
        tap(TestTags.DEALER_EXIT)
        assertOnSetup()
        assertEquals(listOf("Ana", "Beto"), saved().setupNames)
    }

    @Test
    fun atras_enElModalDeReenganche_cancelaLaCarga_y_conservaLoTipeado() {
        launch(Fixtures.fourAfterTwo())
        playRound("p0" to "8", "p1" to "22", "p2" to "30", "p3" to "20")
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        assertNotNull(saved().pending)

        pressBack()
        compose.assertNoTag(TestTags.REENTRY_SHEET)
        assertOnGame()
        assertAppOpen()
        assertNull(saved().pending)
        assertEquals(2, saved().rounds.size) // la ronda no se sumó
        assertTotal("p2", 78)
        // Lo tipeado queda para corregir sólo el número mal cargado.
        assertScoreField("p0", "8")
        assertScoreField("p2", "30")
    }

    @Test
    fun cancelarCarga_haceLoMismoQueAtras() {
        launch(Fixtures.fourAfterTwo())
        playRound("p2" to "30")
        tap(TestTags.REENTRY_CANCEL)
        compose.assertNoTag(TestTags.REENTRY_SHEET)
        assertNull(saved().pending)
        assertEquals(2, saved().rounds.size)
        assertScoreField("p2", "30")
    }

    @Test
    fun atras_enLaConfirmacionDeNuevaPartida_laCierra_sinBorrarNada() {
        val state = Fixtures.fourMid()
        launch(state)
        tap(TestTags.GAME_NEW)
        compose.tag(TestTags.CONFIRM_DIALOG).assertExists()

        pressBack()
        compose.assertNoTag(TestTags.CONFIRM_DIALOG)
        assertOnGame()
        assertAppOpen()
        assertEquals(state, saved())
    }

    @Test
    fun atras_enLaConfirmacion_desdeElFinal_laCierra() {
        val state = Fixtures.fourFinished()
        launch(state)
        tap(TestTags.FINISHED_NEW)
        compose.tag(TestTags.CONFIRM_DIALOG).assertExists()

        pressBack()
        compose.assertNoTag(TestTags.CONFIRM_DIALOG)
        assertOnFinished()
        assertEquals(state, saved())

        tap(TestTags.FINISHED_NEW)
        tap(TestTags.CONFIRM_ACCEPT)
        assertOnSetup()
        assertEquals(Phase.SETUP, saved().phase)
    }

    @Test
    fun nuevaPartida_sinRondasJugadas_noPideConfirmacion() {
        launch(Fixtures.playing(listOf("Ana", "Beto")))
        tap(TestTags.GAME_NEW)
        compose.assertNoTag(TestTags.CONFIRM_DIALOG)
        assertOnSetup()
    }

    @Test
    fun atras_enLaPartida_noLoAtajaLaApp_y_noSePierdeNada() {
        val state = Fixtures.fourMid()
        launch(state)
        assertFalse(appHandlesBack()) // lo resuelve el sistema (sale / manda la app al fondo)
        pressBack()
        assertEquals(state, saved())
        compose.assertNoTag(TestTags.CONFIRM_DIALOG)
    }

    @Test
    fun atras_conElTecladoDePuntosAbierto_loCierra_y_conservaElBorrador() {
        val state = Fixtures.fourMid()
        launch(state)
        typeScore("p0", "7")
        assertPadOpen()
        assertTrue(appHandlesBack())

        pressBack()
        assertPadClosed()
        assertOnGame()
        assertAppOpen()
        assertEquals(state, saved()) // nada se sumó
        assertFalse(appHandlesBack()) // con el teclado cerrado, Atrás vuelve a ser del sistema

        // "Cargar ronda" retoma el borrador donde estaba.
        assertScoreField("p0", "7")
    }

    @Test
    fun atras_enElSetup_y_enElFinal_noLoAtajaLaApp() {
        launch()
        assertFalse(appHandlesBack())
        killAndRelaunch(Fixtures.fourFinished())
        assertOnFinished()
        assertFalse(appHandlesBack())
        pressBack()
        assertEquals(Fixtures.fourFinished(), saved())
    }

    @Test
    fun atras_loAtajaLaApp_soloEnQuienReparte_y_conModalAbierto() {
        launch(Fixtures.dealerPick(listOf("Ana", "Beto")))
        assertTrue(appHandlesBack())

        killAndRelaunch(Fixtures.fourPendingOne())
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        assertTrue(appHandlesBack())

        killAndRelaunch(Fixtures.fourMid())
        assertFalse(appHandlesBack())
        tap(TestTags.GAME_NEW)
        assertTrue(appHandlesBack())
    }
}
