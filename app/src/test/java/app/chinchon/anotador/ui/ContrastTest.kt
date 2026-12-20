package app.chinchon.anotador.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import app.chinchon.anotador.ui.theme.AnversoExt
import app.chinchon.anotador.ui.theme.AnversoScheme
import app.chinchon.anotador.ui.theme.ChinchonColors
import app.chinchon.anotador.ui.theme.ReversoExt
import app.chinchon.anotador.ui.theme.ReversoScheme
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mide de nuevo, en cada build, los pares de color que la interfaz usa de verdad (WCAG 2.x):
 * texto >= 4.5:1; contornos, glifos de palo y bordes de control >= 3:1. Los dos esquemas.
 */
class ContrastTest {

    private fun ratio(fg: Color, bg: Color): Double {
        val f = fg.compositeOver(bg).luminance().toDouble()
        val b = bg.luminance().toDouble()
        return (maxOf(f, b) + 0.05) / (minOf(f, b) + 0.05)
    }

    private fun check(nombre: String, fg: Color, bg: Color, minimo: Double) {
        val r = ratio(fg, bg)
        assertTrue("$nombre: %.2f:1 < %.1f:1".format(r, minimo), r >= minimo)
    }

    private fun esquema(nombre: String, s: ColorScheme, x: ChinchonColors) {
        val superficies = mapOf(
            "background" to s.background,
            "surface" to s.surface,
            "surfaceContainerLow" to s.surfaceContainerLow,
            "surfaceContainer" to s.surfaceContainer,
            "surfaceContainerHigh" to s.surfaceContainerHigh,
            "surfaceContainerHighest" to s.surfaceContainerHighest,
        )
        for ((n, bg) in superficies) {
            check("$nombre onSurface/$n", s.onSurface, bg, 4.5)
            check("$nombre onSurfaceVariant/$n", s.onSurfaceVariant, bg, 4.5)
            check("$nombre error (copa)/$n", s.error, bg, 4.5)
            check("$nombre secondary (espada)/$n", s.secondary, bg, 4.5)
            check("$nombre tertiary (basto)/$n", s.tertiary, bg, 4.5)
            check("$nombre oroTinta/$n", x.oroTinta, bg, 4.5)
            check("$nombre tintaDeAccion/$n", x.tintaDeAccion, bg, 4.5)
            check("$nombre outline/$n", s.outline, bg, 3.0)
        }
        check("$nombre onOro/oro", x.onOro, x.oro, 4.5)
        check("$nombre onPrimary/primary", s.onPrimary, s.primary, 4.5)
        check("$nombre onPrimaryContainer/primaryContainer", s.onPrimaryContainer, s.primaryContainer, 4.5)
        check("$nombre onSecondaryContainer/secondaryContainer", s.onSecondaryContainer, s.secondaryContainer, 4.5)
        check("$nombre onTertiaryContainer/tertiaryContainer", s.onTertiaryContainer, s.tertiaryContainer, 4.5)
        check("$nombre onErrorContainer/errorContainer", s.onErrorContainer, s.errorContainer, 4.5)
        check("$nombre onError/error", s.onError, s.error, 4.5)
        check("$nombre inverseOnSurface/inverseSurface", s.inverseOnSurface, s.inverseSurface, 4.5)
        // El filete del Anverso es lo que separa el oro de la cartulina (el amarillo solo no llega).
        if (x.keyline.alpha > 0f) {
            check("$nombre keyline/surface", x.keyline, s.surface, 3.0)
            check("$nombre keyline/oro", x.keyline, x.oro, 3.0)
        } else {
            check("$nombre oro/background", x.oro, s.background, 3.0)
        }
    }

    @Test
    fun reverso() = esquema("Reverso", ReversoScheme, ReversoExt)

    @Test
    fun anverso() = esquema("Anverso", AnversoScheme, AnversoExt)
}
