package app.chinchon.anotador.shots

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule
import app.chinchon.anotador.MainActivity
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.testing.AppEnvironmentRule
import app.chinchon.anotador.testing.Device
import app.chinchon.anotador.testing.FakeClock
import app.chinchon.anotador.testing.Fixtures
import app.chinchon.anotador.testing.activate
import app.chinchon.anotador.testing.isVerticalScrollable
import app.chinchon.anotador.testing.tag
import app.chinchon.anotador.ui.TestTags
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private typealias AppRule = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

/**
 * Una entrada del catálogo: la app REAL ([MainActivity]) abierta con una
 * partida guardada construida por el motor, más los toques necesarios para
 * llegar al estado de UI (abrir un modal, tipear, desplegar el historial).
 */
class Shot(
    val name: String,
    val state: GameState?,
    /** Cuánto hace que arrancó la ronda en curso: es lo que muestra el reloj "Ronda". */
    val roundClock: Long = 3 * Fixtures.MINUTE + 27 * Fixtures.SECOND,
    /** Se usa el teclado DEL SISTEMA: también se captura en [Device.PHONE_IME] (ventana achicada). */
    val typing: Boolean = false,
    val arrange: AppRule.() -> Unit = {},
) {
    override fun toString(): String = name
}

/**
 * CATÁLOGO DE CAPTURAS — todas las pantallas y estados, en cada [Device].
 *
 * Son renders de Robolectric (gráficos nativos, sin emulador ni dispositivo).
 * Salida: `<shots.dir>/<device>/<nn>-<estado>.png`; si la pantalla tiene más
 * contenido debajo, se agregan `…~p2.png`, `…~p3.png` scrolleando de a una
 * pantalla. Ver docs/CAPTURAS.md.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotCatalogTest(private val device: Device, private val index: Int, private val shot: Shot) {

    private val clock = FakeClock(
        now = (shot.state?.roundStartedAt ?: Fixtures.T0) + shot.roundClock,
    )

    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(AppEnvironmentRule(device = device, savedState = shot.state, clock = clock))
        .around(compose)

    @Test
    fun capture() {
        // Reloj de Compose manual: cada captura cae siempre en el mismo instante, con todas las
        // animaciones (cambio de pantalla, teclado, hoja, totales) ya asentadas.
        compose.mainClock.autoAdvance = false
        settle()
        shot.arrange(compose)
        settle()

        val base = "%02d-%s".format(index, shot.name)
        snap(base)

        // Páginas siguientes mientras quede contenido debajo (pantalla o modal scrolleable).
        var page = 2
        while (page <= MAX_PAGES && scrollOnePage()) {
            settle()
            snap("$base~p$page")
            page++
        }
    }

    /** Avanza 1400 ms: más que la animación más larga de la app (450 ms). */
    private fun settle() {
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        compose.waitForIdle()
    }

    private fun snap(fileName: String) {
        val file = File(File(SHOTS_DIR, device.id), "$fileName.png")
        file.parentFile?.mkdirs()
        compose.onRoot().captureRoboImage(file)
        check(file.length() > 0) { "no se escribió $file" }
    }

    /** Scrollea ~una pantalla el contenedor vertical visible; `false` si ya estaba al final. */
    private fun scrollOnePage(): Boolean {
        val nodes = compose.onAllNodes(isVerticalScrollable).fetchSemanticsNodes()
        val node = nodes.lastOrNull { n ->
            val range = n.config[SemanticsProperties.VerticalScrollAxisRange]
            range.maxValue() - range.value() > 1f
        } ?: return false
        val step = node.size.height * 0.85f
        compose.onAllNodes(isVerticalScrollable)[nodes.indexOf(node)]
            .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, step) }
        return true
    }

    companion object {
        private const val SETTLE_MS = 1_400L
        private const val MAX_PAGES = 6

        private val SHOTS_DIR = File(System.getProperty("shots.dir") ?: "screenshots/current")

        /** Activa por semántica, sin mover el scroll (la captura sale desde donde quedó la pantalla). */
        private fun AppRule.tap(tag: String) {
            activate(tag)
            mainClock.advanceTimeBy(SETTLE_MS)
            waitForIdle()
        }

        private fun AppRule.type(tag: String, text: String) {
            tag(tag).performTextInput(text)
            // El casillero de puntos toma su valor del borrador: hay que recomponer antes del próximo toque.
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }

        /** El orden define el número del archivo: agregar estados nuevos AL FINAL para no renumerar. */
        val SHOTS: List<Shot> = listOf(
            // ---- Setup
            Shot("setup-empty", state = null),
            Shot("setup-error", state = null) { tap(TestTags.SETUP_START) },
            Shot("setup-4-names", Fixtures.setup(Fixtures.FOUR)),
            Shot("setup-8-names", Fixtures.setup(Fixtures.EIGHT)),
            Shot("setup-typing-focused", Fixtures.setup(listOf("Caro", "")), typing = true) {
                type(TestTags.setupName(1), "Nach")
            },
            // ---- Quién reparte
            Shot("dealer-pick-4", Fixtures.dealerPick(Fixtures.FOUR)),
            Shot("dealer-pick-8", Fixtures.dealerPick(Fixtures.EIGHT)),
            // ---- Partida
            Shot("game-round1-empty", Fixtures.playing(Fixtures.FOUR, dealerSeat = 1), roundClock = 42 * Fixtures.SECOND),
            Shot("game-2-players-negative-total", Fixtures.twoNegative()),
            Shot("game-mid-leader-risk-out-reentry", Fixtures.fourMid()),
            Shot("game-8-players", Fixtures.eightMid()),
            Shot("game-entry-typed", Fixtures.fourMid()) {
                tap(TestTags.ROUND_OPEN)
                type(TestTags.scoreField("p0"), "7")
                tap(TestTags.scoreField("p2"))
                tap(TestTags.PAD_CHINCHON)
                type(TestTags.scoreField("p3"), "12")
            },
            Shot("game-history-open", Fixtures.fourMid()) { tap(TestTags.HISTORY_TOGGLE) },
            Shot("game-8-players-history-open", Fixtures.eightMid()) { tap(TestTags.HISTORY_TOGGLE) },
            Shot("game-long-match-timer", Fixtures.fourMid(), roundClock = 68 * Fixtures.MINUTE + 5 * Fixtures.SECOND),
            // ---- Reenganche
            Shot("reentry-1-none-chosen", Fixtures.fourPendingOne()),
            Shot("reentry-1-chosen-in", Fixtures.fourPendingOne()) { tap(TestTags.reentryIn("p2")) },
            Shot("reentry-3-none-chosen", Fixtures.fivePendingThree()),
            Shot("reentry-3-all-chosen", Fixtures.fivePendingThree()) {
                tap(TestTags.reentryIn("p0"))
                tap(TestTags.reentryOut("p1"))
                tap(TestTags.reentryIn("p2"))
            },
            // ---- Confirmación
            Shot("confirm-new-game", Fixtures.fourMid()) { tap(TestTags.GAME_NEW) },
            Shot("confirm-new-game-from-finished", Fixtures.fourFinished()) { tap(TestTags.FINISHED_NEW) },
            // ---- Final
            Shot("finished-normal", Fixtures.fourFinished()),
            Shot("finished-long-winner-name", Fixtures.longWinnerFinished()),
            Shot("finished-8-players", Fixtures.eightFinished()),
            // ---- Estados nuevos del rediseño (siempre al final)
            Shot("game-pad-open-empty", Fixtures.fourMid()) { tap(TestTags.ROUND_OPEN) },
            Shot("game-pad-preview-bust", Fixtures.fourMid()) {
                tap(TestTags.ROUND_OPEN)
                type(TestTags.scoreField("p0"), "7")
                type(TestTags.scoreField("p3"), "15")
                tap(TestTags.scoreField("p2"))
            },
            Shot("game-pad-complete", Fixtures.fourMid()) {
                tap(TestTags.ROUND_OPEN)
                type(TestTags.scoreField("p0"), "7")
                type(TestTags.scoreField("p2"), "0")
                type(TestTags.scoreField("p3"), "12")
            },
            Shot("game-pad-8-players", Fixtures.eightMid()) {
                tap(TestTags.ROUND_OPEN)
                type(TestTags.scoreField("p0"), "14")
                type(TestTags.scoreField("p1"), "30")
                type(TestTags.scoreField("p2"), "-10")
                type(TestTags.scoreField("p3"), "0")
                type(TestTags.scoreField("p4"), "22")
                tap(TestTags.scoreField("p5"))
            },
            Shot("game-after-corregir", Fixtures.fourMid()) { tap(TestTags.GAME_UNDO) },
            Shot("finished-history-open", Fixtures.fourFinished()) { tap(TestTags.HISTORY_TOGGLE) },
            Shot("setup-name-limit", Fixtures.setup(listOf("Caro", "María de los Ángeles"))),
            Shot("reentry-1-chosen-out", Fixtures.fourPendingOne()) { tap(TestTags.reentryOut("p2")) },
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1} {2}")
        fun parameters(): List<Array<Any>> =
            Device.entries.flatMap { device ->
                SHOTS.mapIndexed { i, shot -> arrayOf<Any>(device, i + 1, shot) }
                    .filter { !device.imeOnly || (it[2] as Shot).typing }
            }
    }
}
