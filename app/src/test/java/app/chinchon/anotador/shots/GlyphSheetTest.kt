package app.chinchon.anotador.shots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import app.chinchon.anotador.R
import app.chinchon.anotador.ui.components.Glifo
import app.chinchon.anotador.ui.components.Marca
import app.chinchon.anotador.ui.components.PalabraDeEstado
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.theme.ChinchonTheme
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Hoja de revisión de la familia de glifos (`screenshots/current/glifos/`): los cinco palos, los
 * íconos utilitarios y la marca a 16, 24 y 96 dp, en gris (¿se distinguen sin color?) y con su
 * tinta, en los dos esquemas. Es el criterio de aceptación de DESIGN.md → Iconografía.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w520dp-h760dp-port-420dpi")
class GlyphSheetTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun oscuro() = sheet(dark = true, name = "glifos-oscuro")

    @Test
    fun claro() = sheet(dark = false, name = "glifos-claro")

    private fun sheet(dark: Boolean, name: String) {
        compose.setContent { ChinchonTheme(dark = dark) { Sheet() } }
        val file = File(File(SHOTS_DIR, "glifos"), "$name.png")
        file.parentFile?.mkdirs()
        compose.onRoot().captureRoboImage(file)
        check(file.length() > 0)
    }

    @Composable
    private fun Sheet() {
        val scheme = MaterialTheme.colorScheme
        val tintas = mapOf(
            Palo.ORO to ChinchonTheme.colors.oroTinta,
            Palo.COPA to scheme.error,
            Palo.COPA_LLENA to scheme.error,
            Palo.ESPADA to scheme.secondary,
            Palo.BASTO to scheme.tertiary,
        )
        Column(
            modifier = Modifier
                .background(scheme.surfaceContainerLow)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            listOf(16.dp, 24.dp, 96.dp).forEach { size ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Palo.entries.forEach { Glifo(it, tint = scheme.onSurface, size = size) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Palo.entries.forEach { Glifo(it, tint = tintas.getValue(it), size = size) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                PalabraDeEstado(Palo.ORO, "Puntero", ChinchonTheme.colors.oroTinta)
                PalabraDeEstado(Palo.COPA, "Al borde · le quedan 13", scheme.error)
                PalabraDeEstado(Palo.COPA_LLENA, "Afuera", scheme.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                PalabraDeEstado(Palo.ESPADA, "Reparte", scheme.secondary)
                PalabraDeEstado(Palo.BASTO, "Volvió ×1", scheme.tertiary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(
                    R.drawable.ic_deshacer, R.drawable.ic_agregar, R.drawable.ic_quitar, R.drawable.ic_borrar,
                    R.drawable.ic_reloj, R.drawable.ic_desplegar, R.drawable.ic_volver,
                ).forEach { Icon(painterResource(it), contentDescription = null, tint = scheme.onSurface) }
                Text("utilitarios 24 dp", color = scheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(16.dp, 24.dp, 40.dp, 72.dp, 96.dp).forEach { Marca(size = it) }
                Row(
                    modifier = Modifier
                        .background(ChinchonTheme.colors.oro)
                        .padding(12.dp),
                ) { Marca(size = 72.dp) }
                Row(
                    modifier = Modifier
                        .background(Color(0xFF14213D))
                        .padding(12.dp),
                ) { Icon(painterResource(R.drawable.ic_launcher_monochrome), null, Modifier.size(72.dp), tint = Color.White) }
            }
        }
    }

    private companion object {
        val SHOTS_DIR = File(System.getProperty("shots.dir") ?: "screenshots/current")
    }
}
