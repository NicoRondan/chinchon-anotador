package app.chinchon.anotador.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Tema de la app: Reverso (oscuro) / Anverso (claro), siguiendo al sistema.
 *
 * Sin color dinámico a propósito: las cuatro tintas de los palos tienen significado fijo.
 */
@Composable
fun ChinchonTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalChinchonColors provides if (dark) ReversoExt else AnversoExt) {
        MaterialTheme(
            colorScheme = if (dark) ReversoScheme else AnversoScheme,
            typography = ChinchonTypography,
            shapes = ChinchonShapes,
            content = content,
        )
    }
}

/** Atajo para los roles extendidos: `ChinchonTheme.colors.oro`. */
object ChinchonTheme {
    val colors: ChinchonColors
        @Composable
        @ReadOnlyComposable
        get() = LocalChinchonColors.current
}
