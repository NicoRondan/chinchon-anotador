package app.chinchon.anotador.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import app.chinchon.anotador.MainActivity
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.testing.AppEnvironmentRule
import app.chinchon.anotador.testing.Device
import app.chinchon.anotador.testing.Fixtures
import app.chinchon.anotador.testing.tap
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Todo lo que se puede tocar mide al menos 48×48 dp (zona de toque), en el teléfono principal,
 * en 320 dp y con letra al 130 %, pantalla por pantalla.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TouchTargetTest(private val device: Device, private val caso: Caso) {

    class Caso(val nombre: String, val state: GameState?, val arrange: (Tocar) -> Unit = {}) {
        override fun toString() = nombre
    }

    fun interface Tocar {
        fun tap(tag: String)
    }

    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(AppEnvironmentRule(device = device, savedState = caso.state, reduceMotion = true))
        .around(compose)

    @Test
    fun todoLoTocable_mideAlMenos48dp() {
        compose.waitForIdle()
        caso.arrange(Tocar { compose.tap(it); compose.waitForIdle() })
        val clickeables = SemanticsMatcher("tiene OnClick") {
            it.config.getOrNull(SemanticsActions.OnClick) != null && it.layoutInfo.isPlaced &&
                it.config.getOrNull(SemanticsProperties.Disabled) == null
        }
        val nodos = compose.onAllNodes(clickeables, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("no hay nada tocable en ${caso.nombre}", nodos.isNotEmpty())
        val density = compose.density.density
        val chicos = nodos.mapNotNull { n ->
            // Tamaño de layout (lo que queda scrolleado fuera de la vista se mide igual, sin recorte).
            val w = n.size.width / density
            val h = n.size.height / density
            if (w < 47.9f || h < 47.9f) {
                "${n.config.getOrNull(SemanticsProperties.TestTag) ?: n.config.getOrNull(SemanticsProperties.Text) ?: n.id}: %.1f×%.1f dp".format(w, h)
            } else {
                null
            }
        }
        assertTrue("zonas de toque < 48 dp en ${caso.nombre} ($device): $chicos", chicos.isEmpty())
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} · {1}")
        fun data(): List<Array<Any>> {
            val casos = listOf(
                Caso("setup", null),
                Caso("setup-8", null) { t -> repeat(6) { t.tap(TestTags.SETUP_ADD) } },
                Caso("elegir-quien-reparte", Fixtures.dealerPick(Fixtures.FOUR)),
                Caso("mesa", Fixtures.fourMid()),
                Caso("carga", Fixtures.fourMid()) { t -> t.tap(TestTags.ROUND_OPEN) },
                Caso("carga-8", Fixtures.eightMid()) { t -> t.tap(TestTags.ROUND_OPEN) },
                Caso("reenganche", Fixtures.fourPendingOne()),
                Caso("confirmar-nueva", Fixtures.fourMid()) { t -> t.tap(TestTags.GAME_NEW) },
                Caso("final", Fixtures.fourFinished()),
                Caso("final-con-anotador", Fixtures.eightFinished()) { t -> t.tap(TestTags.HISTORY_TOGGLE) },
            )
            return listOf(Device.PHONE, Device.SMALL, Device.FONT_130).flatMap { d ->
                casos.map { arrayOf<Any>(d, it) }
            }
        }
    }
}
