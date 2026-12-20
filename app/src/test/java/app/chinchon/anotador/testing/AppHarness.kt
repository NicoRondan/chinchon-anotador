package app.chinchon.anotador.testing

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import app.chinchon.anotador.AppClock
import app.chinchon.anotador.GameViewModel
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.GameStateJson
import org.junit.rules.ExternalResource
import org.robolectric.RuntimeEnvironment

/** Reloj de mentira: la app lee la hora de acá a través de [AppClock]. */
class FakeClock(var now: Long = Fixtures.T0) {
    fun advance(ms: Long) {
        now += ms
    }
}

/** Acceso al almacenamiento real de la app (SharedPreferences) desde los tests. */
object Storage {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private val prefs get() = context.getSharedPreferences(GameViewModel.PREFS_NAME, Context.MODE_PRIVATE)

    /** Deja guardada [state] como si la app la hubiera persistido: al abrir, la restaura. */
    fun seed(state: GameState?) {
        val editor = prefs.edit()
        if (state == null) editor.remove(GameViewModel.KEY) else editor.putString(GameViewModel.KEY, GameStateJson.encode(state))
        editor.commit()
    }

    /** Guarda un texto cualquiera en la clave de la partida (para probar datos rotos). */
    fun seedRaw(raw: String) {
        prefs.edit().putString(GameViewModel.KEY, raw).commit()
    }

    /** Lo que hay guardado ahora (`null` si no hay nada o está roto). */
    fun saved(): GameState? = prefs.getString(GameViewModel.KEY, null)?.let { GameStateJson.decode(it) }
}

/**
 * Regla que prepara el entorno ANTES de que se lance la Activity: pantalla,
 * tamaño de letra, reloj fijo, animaciones del sistema y partida guardada.
 * Tiene que ir por fuera de la regla de Compose (`RuleChain.outerRule`).
 */
class AppEnvironmentRule(
    private val device: Device = Device.PHONE,
    private val savedState: GameState? = null,
    val clock: FakeClock = FakeClock(),
    /** `true` = "quitar animaciones" del sistema: la app pasa todas sus transiciones a corte instantáneo. */
    private val reduceMotion: Boolean = false,
) : ExternalResource() {

    override fun before() {
        resetViewModelFactorySingleton()
        RuntimeEnvironment.setQualifiers(device.qualifiers)
        RuntimeEnvironment.setFontScale(device.fontScale)
        val context = ApplicationProvider.getApplicationContext<Context>()
        Settings.Global.putFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            if (reduceMotion) 0f else 1f,
        )
        AppClock.setForTest { clock.now }
        Storage.seed(savedState)
    }

    override fun after() {
        AppClock.setForTest(null)
    }

    /**
     * Artefacto de Robolectric, no de la app: `AndroidViewModelFactory.getInstance()` guarda en un
     * estático la primera `Application` que ve. En un proceso real hay una sola; acá cada test crea
     * una nueva, y sin este reset el ViewModel del test N leería las SharedPreferences del test 1.
     */
    private fun resetViewModelFactorySingleton() {
        val field = ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance")
        field.isAccessible = true
        field.set(null, null)
    }
}
