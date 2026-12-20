package app.chinchon.anotador

import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import android.view.animation.PathInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.splashscreen.SplashScreenViewProvider
import androidx.lifecycle.ViewModelProvider
import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.ui.ChinchonApp
import app.chinchon.anotador.ui.theme.ChinchonTheme
import app.chinchon.anotador.ui.theme.animacionesApagadas

/** Única pantalla de la app: todo el anotador vive en Compose. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash: lo dibuja el sistema con Theme.Chinchon.Starting (fondo del esquema + el as de oros).
        // No se retiene (sin setKeepOnScreenCondition): la partida se lee sincrónicamente y el primer
        // frame ya es la pantalla correcta.
        val splash = installSplashScreen()
        // Barras transparentes; los íconos siguen al tema claro/oscuro del sistema, igual que la app.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        // El ViewModel lee la partida guardada de forma sincrónica en su init.
        val viewModel = ViewModelProvider(this)[GameViewModel::class.java]

        splash.setOnExitAnimationListener { provider ->
            // En el primer arranque (setup) se deja terminar "se da vuelta la carta"; al retomar una
            // partida no se espera nada.
            salirDelSplash(provider, esperarIcono = viewModel.state.value.phase == Phase.SETUP)
        }

        setContent {
            ChinchonTheme {
                ChinchonApp(viewModel)
            }
        }
    }

    /**
     * Salida del splash: fundido de 220 ms mientras el ícono se achica a 0.92 y sube 24 dp.
     * Espera a que termine la animación del ícono como mucho [ESPERA_MAXIMA_MS] (sólo API 31+ y
     * sólo si [esperarIcono]). Con "quitar animaciones" se saca de una. Un seguro garantiza que
     * el splash nunca quede pegado.
     */
    private fun salirDelSplash(provider: SplashScreenViewProvider, esperarIcono: Boolean) {
        var quitado = false
        val quitar = Runnable {
            if (!quitado) {
                quitado = true
                provider.remove()
            }
        }
        if (animacionesApagadas(this)) {
            quitar.run()
            return
        }
        val restante = if (esperarIcono) {
            (provider.iconAnimationStartMillis + provider.iconAnimationDurationMillis - SystemClock.uptimeMillis())
                .coerceIn(0L, ESPERA_MAXIMA_MS)
        } else {
            0L
        }
        val salida = PathInterpolator(0.3f, 0f, 0.8f, 0.15f)
        val view = provider.view
        view.animate()
            .alpha(0f)
            .setStartDelay(restante)
            .setDuration(SALIDA_MS)
            .setInterpolator(salida)
            .withEndAction(quitar)
            .start()
        // En algunas versiones el ícono no existe como vista aparte: si falla, sólo queda el fundido.
        runCatching { provider.iconView }.getOrNull()?.animate()
            ?.scaleX(0.92f)
            ?.scaleY(0.92f)
            ?.translationY(-24f * resources.displayMetrics.density)
            ?.setStartDelay(restante)
            ?.setDuration(SALIDA_MS)
            ?.setInterpolator(salida)
            ?.start()
        view.postDelayed(quitar, restante + SEGURO_MS)
    }

    private companion object {
        const val SALIDA_MS = 220L
        const val ESPERA_MAXIMA_MS = 300L
        const val SEGURO_MS = 500L
    }
}
