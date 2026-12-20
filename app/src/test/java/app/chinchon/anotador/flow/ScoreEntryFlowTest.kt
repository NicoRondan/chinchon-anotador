package app.chinchon.anotador.flow

import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTextExactly
import app.chinchon.anotador.testing.Fixtures
import app.chinchon.anotador.testing.assertNoTag
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.ui.TestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Carga de puntos: teclado propio, avance, teclas rápidas, previsualización y limpieza de lo tipeado. */
class ScoreEntryFlowTest : AppFlowTest() {

    private fun threePlayers() = Fixtures.playing(listOf("Ana", "Beto", "Caro"))

    private fun key(d: Int) = tap(TestTags.padDigit(d))

    /** La previsualización es texto solo o glifo de palo + palabra: se busca el texto en el nodo o en sus hijos. */
    private fun assertPreview(playerId: String, text: String) {
        compose.tag(TestTags.playerPreview(playerId))
            .assert(hasTextExactly(text) or hasAnyDescendant(hasTextExactly(text)))
    }

    @Test
    fun cargarRonda_abreElTeclado_enElPrimeroSinCargar_y_cerrar_vuelveALaMesa() {
        launch(threePlayers())
        assertPadClosed()
        compose.assertNoTag(TestTags.scoreField("p0")) // en la mesa no hay casilleros

        tap(TestTags.ROUND_OPEN)
        assertPadOpen()
        compose.tag(TestTags.scoreField("p0")).assertIsFocused()
        compose.assertNoTag(TestTags.GAME_NEW) // en carga, la pantalla es sólo tablero + teclado
        compose.assertNoTag(TestTags.ROUND_OPEN)

        key(7)
        tap(TestTags.PAD_CLOSE)
        assertPadClosed()
        assertTrue(saved().rounds.isEmpty())

        // El borrador queda: al volver a abrir sigue el 7 y el foco va al primero SIN valor.
        tap(TestTags.ROUND_OPEN)
        assertScoreField("p0", "7")
        compose.tag(TestTags.scoreField("p1")).assertIsFocused()
    }

    @Test
    fun tocarUnaFila_enLaMesa_abreLaCargaEnEseJugador() {
        launch(threePlayers())
        tap(TestTags.playerCard("p2"))
        assertPadOpen()
        compose.tag(TestTags.scoreField("p2")).assertIsFocused()
        compose.tag(TestTags.scoreField("p0")).assertIsNotFocused()
    }

    @Test
    fun teclado_siguiente_pasaAlProximoJugador_y_conTodoCargado_sumaLaRonda() {
        launch(threePlayers())
        openPad()
        key(1)
        key(2)
        assertScoreField("p0", "12")
        compose.tag(TestTags.scoreField("p0")).assertIsFocused() // los dígitos nunca avanzan solos
        tap(TestTags.PAD_NEXT)
        compose.tag(TestTags.scoreField("p1")).assertIsFocused()

        key(7)
        tap(TestTags.PAD_NEXT)
        compose.tag(TestTags.scoreField("p2")).assertIsFocused()
        compose.assertNoTag(TestTags.ROUND_SUBMIT) // falta Caro

        key(3)
        key(0)
        // Con todos cargados, la misma tecla pasa de "Siguiente" a "Sumar ronda 1".
        compose.assertNoTag(TestTags.PAD_NEXT)
        compose.tag(TestTags.ROUND_SUBMIT).assertExists()
        clock.advance(Fixtures.MINUTE)
        tap(TestTags.ROUND_SUBMIT)

        assertEquals(1, saved().rounds.size)
        assertTotal("p0", 12)
        assertTotal("p1", 7)
        assertTotal("p2", 30)
        assertPadClosed()
    }

    @Test
    fun siguiente_salteaALosQueYaTienenValor_y_daLaVuelta() {
        launch(threePlayers())
        setScore("p1", "5")
        tap(TestTags.scoreField("p2"))
        key(9)
        tap(TestTags.PAD_NEXT) // después de Caro sólo falta Ana
        compose.tag(TestTags.scoreField("p0")).assertIsFocused()
    }

    @Test
    fun casilleroVacio_noDejaSumar() {
        launch(threePlayers())
        typeScore("p1", "25")
        // Un valor de tres: no existe "Sumar ronda" y nada se guarda (antes, vacío contaba como 0).
        compose.assertNoTag(TestTags.ROUND_SUBMIT)
        compose.tag(TestTags.PAD_NEXT).assertExists()
        assertTrue(saved().rounds.isEmpty())
        assertTotal("p1", 0)

        quick("p0", PadKey.CERRO)
        compose.assertNoTag(TestTags.ROUND_SUBMIT) // todavía falta Caro
        quick("p2", PadKey.CERRO)
        tap(TestTags.ROUND_SUBMIT)
        assertTotal("p0", 0)
        assertTotal("p1", 25)
        assertTotal("p2", 0)
        assertEquals(mapOf("p0" to 0, "p1" to 25, "p2" to 0), saved().rounds[0].scores)
    }

    @Test
    fun unMenosSolo_noCuentaComoValor() {
        launch(threePlayers())
        setScore("p0", "5")
        setScore("p1", "5")
        tap(TestTags.scoreField("p2"))
        tap(TestTags.PAD_SIGN)
        assertScoreField("p2", "-")
        compose.assertNoTag(TestTags.ROUND_SUBMIT)
        key(4)
        assertScoreField("p2", "-4")
        compose.tag(TestTags.ROUND_SUBMIT).assertExists()
    }

    @Test
    fun negativoTipeado_resta() {
        launch(threePlayers())
        playRound("p0" to "-10", "p1" to "5")
        assertTotal("p0", -10)
    }

    @Test
    fun negativoPorTeclas_unoCeroYSigno_resta() {
        launch(threePlayers())
        openPad()
        key(1)
        key(0)
        tap(TestTags.PAD_SIGN)
        assertScoreField("p0", "-10")
        tap(TestTags.PAD_SIGN) // el signo va y vuelve
        assertScoreField("p0", "10")
        tap(TestTags.PAD_SIGN)
        quick("p1", PadKey.CERRO)
        quick("p2", PadKey.CERRO)
        tap(TestTags.ROUND_SUBMIT)
        assertTotal("p0", -10)
    }

    @Test
    fun loTipeado_seLimpia_letrasAfuera_decimalRedondea() {
        launch(threePlayers())
        typeScore("p0", "1a2b")
        assertScoreField("p0", "12")
        typeScore("p1", "7,5")
        assertScoreField("p1", "7.5")
        typeScore("p2", "123456")
        assertScoreField("p2", "1234") // tope de cifras del motor (camino semántico)
        setScore("p2", "3")
        clock.advance(Fixtures.MINUTE)
        tap(TestTags.ROUND_SUBMIT)
        assertTotal("p0", 12)
        assertTotal("p1", 8) // 7.5 redondea para arriba, como el original
        assertTotal("p2", 3)
    }

    @Test
    fun porTeclas_elCuartoDigitoSeIgnora_y_borrarSacaDeAUno() {
        launch(threePlayers())
        openPad()
        key(1)
        key(2)
        key(3)
        key(4) // tope de tres cifras por las teclas
        assertScoreField("p0", "123")
        tap(TestTags.PAD_BACK)
        assertScoreField("p0", "12")
        tap(TestTags.PAD_BACK)
        tap(TestTags.PAD_BACK)
        assertScoreField("p0", "")
        tap(TestTags.PAD_BACK) // nada que borrar: no rompe
        assertScoreField("p0", "")
        key(0)
        key(5) // el cero inicial se reemplaza
        assertScoreField("p0", "5")
    }

    @Test
    fun teclaRapida_reemplazaLoTipeado_y_avanzaAlSiguienteSinCargar() {
        launch(threePlayers())
        typeScore("p1", "45")
        tap(TestTags.PAD_ZERO) // "Cerró" sobre Beto
        assertScoreField("p1", "0")
        compose.tag(TestTags.scoreField("p2")).assertIsFocused() // pasó al próximo sin valor

        quick("p1", PadKey.CHINCHON)
        assertScoreField("p1", "-10")
        compose.tag(TestTags.scoreField("p2")).assertIsFocused()

        tap(TestTags.PAD_ZERO) // Caro cerró: el único que falta es Ana
        compose.tag(TestTags.scoreField("p0")).assertIsFocused()
        tap(TestTags.PAD_ZERO)
        tap(TestTags.ROUND_SUBMIT)
        assertTotal("p1", -10)
    }

    @Test
    fun previsualizacion_muestraDondeQueda_y_quienSePasa_sinTocarElTotal() {
        launch(Fixtures.fourMid()) // Caro 15 · Nacho afuera · Maximiliano 87 · Sole 88
        openPad()
        compose.assertNoTag(TestTags.playerPreview("p0")) // sin valor no hay previsualización

        setScore("p0", "7")
        assertPreview("p0", "queda en 22")
        setScore("p2", "13")
        assertPreview("p2", "justo en 100")
        setScore("p3", "15")
        assertPreview("p3", "se pasa: 103")
        setScore("p3", "-10")
        assertPreview("p3", "queda en 78")

        // El total grande sigue siendo el confirmado hasta que se suma.
        assertTotal("p0", 15)
        assertTotal("p3", 88)
        compose.assertNoTag(TestTags.playerPreview("p1")) // el que está afuera no juega
        assertEquals(Fixtures.fourMid(), saved())
    }

    @Test
    fun pasarseDeCienJusto_noEsPasarse() {
        launch(threePlayers())
        playRound("p0" to "100", "p1" to "50", "p2" to "50")
        compose.assertNoTag(TestTags.REENTRY_SHEET) // 100 clavado sigue en juego
        assertTotal("p0", 100)
        playRound("p0" to "1")
        compose.tag(TestTags.REENTRY_SHEET).assertExists() // 101 sí
        assertEquals(50, saved().pending?.target)
    }

    @Test
    fun variosPasados_hayQueElegirParaTodos_antesDeConfirmar() {
        launch(Fixtures.playing(Fixtures.FIVE, dealerSeat = 2))
        playRound("p0" to "50", "p1" to "60", "p2" to "70", "p3" to "20", "p4" to "30")
        playRound("p0" to "55", "p1" to "45", "p2" to "35", "p3" to "10", "p4" to "20")
        compose.tag(TestTags.REENTRY_SHEET).assertExists()
        assertEquals(listOf("p0", "p1", "p2"), saved().pending?.bustees)

        tap(TestTags.reentryIn("p0"))
        tap(TestTags.reentryOut("p1"))
        compose.tag(TestTags.REENTRY_CONFIRM).assertIsNotEnabled() // falta uno
        tap(TestTags.reentryIn("p2"))
        tap(TestTags.REENTRY_CONFIRM)

        assertOnGame()
        assertTotal("p0", 50) // volvieron con el más alto en juego
        assertTotal("p2", 50)
        assertTotal("p1", 105)
        assertEquals(mapOf("p0" to 50, "p2" to 50), saved().rounds[1].reentries)
        assertEquals(listOf("p1"), saved().rounds[1].outs)
        assertNoScoreField("p1")
    }
}
