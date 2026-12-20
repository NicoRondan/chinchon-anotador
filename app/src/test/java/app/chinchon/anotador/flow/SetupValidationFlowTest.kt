package app.chinchon.anotador.flow

import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.testing.assertNoTag
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.ui.TestTags
import org.junit.Assert.assertEquals
import org.junit.Test

/** (d) Validaciones del setup. */
class SetupValidationFlowTest : AppFlowTest() {

    @Test
    fun empezar_sinNombres_muestraElError_y_noArranca() {
        launch()
        compose.assertNoTag(TestTags.SETUP_ERROR)
        tap(TestTags.SETUP_START)
        compose.tag(TestTags.SETUP_ERROR).assertExists()
        assertOnSetup()
    }

    @Test
    fun empezar_conUnSoloNombre_oConEspacios_muestraElError() {
        launch()
        typeName(0, "Ana")
        typeName(1, "   ") // sólo espacios no cuenta como jugador
        tap(TestTags.SETUP_START)
        compose.tag(TestTags.SETUP_ERROR).assertExists()
        assertOnSetup()
        assertEquals(Phase.SETUP, saved().phase)
    }

    @Test
    fun elError_seVa_alAgregarJugador_y_conDosNombres_arranca() {
        launch()
        typeName(0, "Ana")
        tap(TestTags.SETUP_START)
        compose.tag(TestTags.SETUP_ERROR).assertExists()

        tap(TestTags.SETUP_ADD)
        compose.assertNoTag(TestTags.SETUP_ERROR)
        typeName(2, "Caro") // el casillero del medio queda vacío: se saltea
        tap(TestTags.SETUP_START)
        assertOnDealerPick()
        assertEquals(listOf("Ana", "Caro"), saved().players.map { it.name })
    }

    @Test
    fun conOchoJugadores_desaparece_agregarJugador_y_vuelveAlQuitarUno() {
        launch()
        compose.assertNoTag(TestTags.setupRemove(0)) // con dos no se puede quitar
        repeat(GameEngine.MAX_PLAYERS - 2) { tap(TestTags.SETUP_ADD) }

        (0 until GameEngine.MAX_PLAYERS).forEach { compose.tag(TestTags.setupName(it)).assertExists() }
        compose.assertNoTag(TestTags.setupName(GameEngine.MAX_PLAYERS))
        compose.assertNoTag(TestTags.SETUP_ADD)
        assertEquals(GameEngine.MAX_PLAYERS, saved().setupNames.size)

        tap(TestTags.setupRemove(3))
        compose.tag(TestTags.SETUP_ADD).assertExists()
        compose.assertNoTag(TestTags.setupName(GameEngine.MAX_PLAYERS - 1))
        assertEquals(GameEngine.MAX_PLAYERS - 1, saved().setupNames.size)
    }

    @Test
    fun quitarJugador_sacaEseCasillero_y_conservaLosDemas() {
        launch()
        tap(TestTags.SETUP_ADD)
        typeName(0, "Ana")
        typeName(1, "Beto")
        typeName(2, "Caro")
        tap(TestTags.setupRemove(1))

        assertEquals("Ana", editableText(TestTags.setupName(0)))
        assertEquals("Caro", editableText(TestTags.setupName(1)))
        compose.assertNoTag(TestTags.setupName(2))
        compose.assertNoTag(TestTags.setupRemove(0)) // otra vez quedaron dos
        assertEquals(listOf("Ana", "Caro"), saved().setupNames)
    }

    @Test
    fun elNombre_seCortaEnVeinteCaracteres() {
        launch()
        typeName(0, "Maximiliano Fernández") // 21
        assertEquals("Maximiliano Fernánde", editableText(TestTags.setupName(0)))
        assertEquals("Maximiliano Fernánde", saved().setupNames[0])
    }

    @Test
    fun ochoJugadores_juegan_y_cadaUnoTieneSuCasillero() {
        launch()
        startGameWith("A", "B", "C", "D", "E", "F", "G", "H")
        assertOnDealerPick()
        (0..7).forEach { compose.tag(TestTags.dealerOption("p$it")).assertExists() }
        tap(TestTags.dealerOption("p7"))
        assertOnGame()
        openPad() // los casilleros sólo existen con el teclado de puntos abierto
        (0..7).forEach {
            compose.tag(TestTags.playerCard("p$it")).assertExists()
            compose.tag(TestTags.scoreField("p$it")).assertExists()
        }
        playRound("p0" to "1", "p7" to "8")
        assertTotal("p0", 1)
        assertTotal("p7", 8)
        assertDealer("p0") // después de la última silla vuelve a la primera
    }
}
