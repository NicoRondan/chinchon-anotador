package app.chinchon.anotador.flow

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import app.chinchon.anotador.MainActivity
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.Player
import app.chinchon.anotador.core.PlayerStatus
import app.chinchon.anotador.testing.AppEnvironmentRule
import app.chinchon.anotador.testing.FakeClock
import app.chinchon.anotador.testing.Storage
import app.chinchon.anotador.testing.assertNoTag
import app.chinchon.anotador.testing.hasPlacedTag
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.testing.tap
import app.chinchon.anotador.ui.Puntos
import app.chinchon.anotador.ui.TestTags
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Base de los tests de flujo: abren la app REAL ([MainActivity] con su
 * ViewModel y sus SharedPreferences) bajo Robolectric y la manejan por
 * semántica (etiquetas de [TestTags]), como haría una persona.
 *
 * Afirman comportamiento y estado (qué pantalla hay, qué totales, qué quedó
 * guardado), nunca posiciones ni colores: son la red de regresión del rediseño.
 *
 * Las animaciones del sistema van "apagadas" (reduceMotion): los cambios de pantalla, el teclado
 * de puntos, la hoja y los totales pasan a corte instantáneo y cada afirmación ve el estado final.
 *
 * Carga de puntos: la partida tiene dos estados, Mesa y Carga. Los casilleros (`score-field-<id>`)
 * y `round-submit` sólo existen con el teclado de puntos abierto, y `round-submit` sólo cuando
 * TODOS los jugadores en juego tienen valor. Los ayudantes de acá abren el teclado si hace falta.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class AppFlowTest {

    protected val clock = FakeClock()
    protected val compose = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(AppEnvironmentRule(clock = clock, reduceMotion = true))
        .around(compose)

    protected lateinit var scenario: ActivityScenario<MainActivity>

    @After
    fun closeScenario() {
        if (::scenario.isInitialized) scenario.close()
    }

    /** Abre la app. Con [saved], como si ya hubiera esa partida guardada de antes. */
    protected fun launch(saved: GameState? = null) {
        if (saved != null) Storage.seed(saved)
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.waitForIdle()
    }

    /**
     * El sistema destruye y recrea la Activity conservando el estado de
     * instancia (giro, cambio de tamaño de letra, etc.). El ViewModel sobrevive.
     */
    protected fun recreate() {
        scenario.recreate()
        compose.waitForIdle()
    }

    /**
     * "Proceso muerto": se cierra todo y se abre de nuevo. Activity y ViewModel
     * NUEVOS, sin estado de instancia: lo único que queda es lo guardado en
     * SharedPreferences.
     */
    protected fun killAndRelaunch(saved: GameState? = null) {
        scenario.close()
        if (saved != null) Storage.seed(saved)
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.waitForIdle()
    }

    /** Botón Atrás del sistema. */
    protected fun pressBack() {
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /**
     * ¿La app ataja el botón Atrás en este momento? Si no, lo resuelve el sistema: en Android 12+
     * manda la app al fondo sin destruirla (antes la cerraba). En los dos casos la partida ya está guardada.
     */
    protected fun appHandlesBack(): Boolean {
        var handles = false
        scenario.onActivity { handles = it.onBackPressedDispatcher.hasEnabledCallbacks() }
        return handles
    }

    protected fun assertAppOpen() {
        assertEquals(Lifecycle.State.RESUMED, scenario.state)
    }

    // ---------- Estado guardado

    /** Lo que la app tiene persistido en este momento. */
    protected fun saved(): GameState = assertNotNull("no hay partida guardada", Storage.saved()).let { Storage.saved()!! }

    protected fun savedPlayer(id: String): Player = saved().players.first { it.id == id }

    // ---------- Qué pantalla se ve

    protected fun assertOnSetup() = assertOnly(TestTags.SETUP_SCREEN)
    protected fun assertOnDealerPick() = assertOnly(TestTags.DEALER_SCREEN)
    protected fun assertOnGame() = assertOnly(TestTags.GAME_SCREEN)
    protected fun assertOnFinished() = assertOnly(TestTags.FINISHED_SCREEN)

    private fun assertOnly(screen: String) {
        // Con un modal abierto la pantalla de atrás sale del árbol de semántica: primero hay que cerrarlo.
        compose.tag(screen).assertExists()
        SCREENS.filter { it != screen }.forEach { compose.assertNoTag(it) }
    }

    // ---------- Acciones

    protected fun tap(tag: String) {
        compose.tap(tag)
        compose.waitForIdle()
    }

    protected fun typeName(index: Int, name: String) {
        compose.tag(TestTags.setupName(index)).performTextReplacement(name)
        compose.waitForIdle()
    }

    /** Teclas del teclado de puntos que escriben un valor fijo y pasan al siguiente jugador. */
    protected enum class PadKey(val tag: String) {
        CERRO(TestTags.PAD_ZERO),
        CHINCHON(TestTags.PAD_CHINCHON),
    }

    /** Pasa de Mesa a Carga si hace falta ("Cargar ronda N"). Con el teclado ya abierto no hace nada. */
    protected fun openPad() {
        if (compose.hasPlacedTag(TestTags.ROUND_OPEN)) tap(TestTags.ROUND_OPEN)
    }

    /**
     * Tipea en el casillero por el camino semántico (el mismo que usan TalkBack, el dictado o un
     * teclado físico): el texto se AGREGA a lo que hubiera y pasa por el saneado del motor.
     */
    protected fun typeScore(playerId: String, text: String) {
        openPad()
        compose.tag(TestTags.scoreField(playerId)).performTextInput(text)
        compose.waitForIdle()
    }

    /** Reemplaza el contenido del casillero (camino semántico). */
    protected fun setScore(playerId: String, text: String) {
        openPad()
        compose.tag(TestTags.scoreField(playerId)).performTextReplacement(text)
        compose.waitForIdle()
    }

    /** Elige la fila del jugador y toca "Cerró" (0) o "Chinchón" (−10). */
    protected fun quick(playerId: String, key: PadKey) {
        openPad()
        tap(TestTags.scoreField(playerId))
        tap(key.tag)
    }

    /** Carga los nombres en el setup (agregando casilleros si hacen falta) y empieza. */
    protected fun startGameWith(vararg names: String) {
        names.forEachIndexed { i, name ->
            if (i >= 2) tap(TestTags.SETUP_ADD)
            typeName(i, name)
        }
        tap(TestTags.SETUP_START)
    }

    /**
     * Carga una ronda completa y toca "Sumar ronda". [scores]: id -> texto; a cada jugador en juego
     * que no figure se le carga un "0" EXPLÍCITO (ya no existe "vacío = 0"). Siempre reemplaza lo
     * que hubiera en el casillero (después de "Corregir" hay valores precargados).
     * [took] = cuánto duró la ronda según el reloj.
     */
    protected fun playRound(vararg scores: Pair<String, String>, took: Long = 3 * 60_000L) {
        val given = scores.toMap()
        saved().players.filter { it.status == PlayerStatus.ACTIVE }.forEach { p ->
            setScore(p.id, given[p.id] ?: "0")
        }
        clock.advance(took)
        tap(TestTags.ROUND_SUBMIT)
    }

    // ---------- Afirmaciones sobre el tablero

    protected fun assertTotal(playerId: String, total: Int) {
        // Lo que se ve usa el menos tipográfico (U+2212): "−10".
        compose.tag(TestTags.playerTotal(playerId)).assertTextEquals(Puntos.total(total))
        assertEquals("total guardado de $playerId", total, savedPlayer(playerId).total)
    }

    /** Texto ASCII del casillero (abre el teclado si estaba cerrado). */
    protected fun assertScoreField(playerId: String, text: String) {
        openPad()
        if (text.isEmpty()) {
            // Vacío: el campo sólo expone su texto editable "".
            compose.tag(TestTags.scoreField(playerId)).assertTextContains("")
            assertEquals("", editableText(TestTags.scoreField(playerId)))
        } else {
            assertEquals(text, editableText(TestTags.scoreField(playerId)))
        }
    }

    /** Ese jugador no carga puntos: ni siquiera con el teclado abierto tiene casillero. */
    protected fun assertNoScoreField(playerId: String) {
        openPad()
        compose.tag(TestTags.PAD).assertExists()
        compose.assertNoTag(TestTags.scoreField(playerId))
    }

    protected fun assertPadOpen() = compose.tag(TestTags.PAD).assertExists()

    protected fun assertPadClosed() {
        compose.assertNoTag(TestTags.PAD)
        compose.tag(TestTags.ROUND_OPEN).assertExists()
    }

    protected fun editableText(tag: String): String =
        compose.tag(tag).fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.EditableText].text

    protected fun assertDealer(playerId: String) {
        assertEquals("reparte (guardado)", playerId, saved().dealerId)
        compose.tag(TestTags.DEALER_NAME).assertTextEquals(savedPlayer(playerId).name)
    }

    private companion object {
        val SCREENS = listOf(
            TestTags.SETUP_SCREEN,
            TestTags.DEALER_SCREEN,
            TestTags.GAME_SCREEN,
            TestTags.FINISHED_SCREEN,
        )
    }
}
