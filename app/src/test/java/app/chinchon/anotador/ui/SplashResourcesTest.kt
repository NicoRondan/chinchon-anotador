package app.chinchon.anotador.ui

import android.content.Context
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.VectorDrawable
import androidx.core.content.ContextCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.chinchon.anotador.MainActivity
import app.chinchon.anotador.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Lo que se puede verificar del splash sin un dispositivo: que los recursos resuelven a lo que
 * corresponde en cada API y que la Activity sale del tema de arranque. La animación en sí, su
 * duración y la transición de salida NO se prueban acá (hace falta un teléfono).
 */
@RunWith(RobolectricTestRunner::class)
class SplashResourcesTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    @Config(sdk = [36])
    fun desdeAndroid12_elIconoDelSplashEsAnimado() {
        assertTrue(ContextCompat.getDrawable(context, R.drawable.splash_icon) is AnimatedVectorDrawable)
    }

    @Test
    @Config(sdk = [30])
    fun antesDeAndroid12_elIconoDelSplashEsEstatico() {
        assertTrue(ContextCompat.getDrawable(context, R.drawable.splash_icon) is VectorDrawable)
    }

    @Test
    @Config(sdk = [36])
    fun elFondoDeVentana_sigueAlSistema_y_coincideConElPrimerCuadro() {
        RuntimeEnvironment.setQualifiers("notnight")
        val claro = ContextCompat.getColor(context, R.color.fondo)
        RuntimeEnvironment.setQualifiers("night")
        val oscuro = ContextCompat.getColor(context, R.color.fondo)
        assertNotEquals(claro, oscuro)
        assertEquals(0xFFEEF0F4.toInt(), claro) // = AnversoScheme.background
        assertEquals(0xFF0D1422.toInt(), oscuro) // = ReversoScheme.background
    }

    @Test
    @Config(sdk = [36])
    fun laActivity_arrancaConElTemaDeSplash_y_quedaConElTemaDeLaApp() {
        val info = context.packageManager.getActivityInfo(
            android.content.ComponentName(context, MainActivity::class.java), 0,
        )
        assertEquals(R.style.Theme_Chinchon_Starting, info.themeResource)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                // installSplashScreen() aplica postSplashScreenTheme: el fondo de ventana es el de la app.
                val out = android.util.TypedValue()
                assertTrue(activity.theme.resolveAttribute(android.R.attr.windowBackground, out, true))
                assertEquals(ContextCompat.getColor(activity, R.color.fondo), out.data)
            }
        }
    }
}
