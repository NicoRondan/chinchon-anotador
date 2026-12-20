package app.chinchon.anotador.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * "Anverso / Reverso" (DESIGN.md): el mundo es la baraja española.
 *
 *  - Reverso (oscuro): el azul noche del dorso del naipe.
 *  - Anverso (claro): cartulina blanca fría con tinta de imprenta azul.
 *
 * Cuatro tintas, un trabajo cada una: Oro = puntero / ganador / acción principal;
 * Copa = peligro / afuera / destructivo; Espada = quién reparte; Basto = en carrera / reenganche.
 *
 * Éste es el ÚNICO archivo de la app con colores en hexadecimal. Sin color dinámico
 * (Material You) a propósito: las tintas de los palos tienen significado fijo y un fondo de
 * pantalla no puede cambiarlo. `ContrastTest` vuelve a medir todos los pares en cada build.
 */

// ---- Reverso
private val ReversoFondo = Color(0xFF0D1422)
private val ReversoContenedorMinimo = Color(0xFF0A101B)
private val ReversoContenedorBajo = Color(0xFF121A2A)
private val ReversoContenedor = Color(0xFF172033)
private val ReversoContenedorAlto = Color(0xFF1D283D)
private val ReversoContenedorMaximo = Color(0xFF253149)
private val ReversoTinta = Color(0xFFEEF1F6)
private val ReversoTintaSuave = Color(0xFFB3BCCB)
private val ReversoContorno = Color(0xFF7C879A)
private val ReversoDivisor = Color(0xFF303B50)

// ---- Anverso
private val AnversoFondo = Color(0xFFEEF0F4)
private val AnversoCartulina = Color(0xFFFCFCFA)
private val AnversoContenedorMinimo = Color(0xFFFFFFFF)
private val AnversoContenedorBajo = Color(0xFFF6F7F9)
private val AnversoContenedor = Color(0xFFF0F2F5)
private val AnversoContenedorAlto = Color(0xFFE9ECF1)
private val AnversoContenedorMaximo = Color(0xFFE2E6EC)
private val AnversoTinta = Color(0xFF111A2B)
private val AnversoTintaSuave = Color(0xFF465066)
private val AnversoContorno = Color(0xFF667085)
private val AnversoDivisor = Color(0xFFC5CBD6)
private val TintaDeImprenta = Color(0xFF14213D)

// ---- Los palos
private val Oro = Color(0xFFF2C230)
private val OroClaro = Color(0xFFFFCB2E)
private val SobreOro = Color(0xFF241A00)
private val OroTinta = Color(0xFF7A5A00)

/** Esquema oscuro: Reverso. */
internal val ReversoScheme: ColorScheme = darkColorScheme(
    primary = Oro,
    onPrimary = SobreOro,
    primaryContainer = Color(0xFF4A3800),
    onPrimaryContainer = Color(0xFFFFE08A),
    inversePrimary = OroTinta,
    secondary = Color(0xFF9DBEFF),
    onSecondary = Color(0xFF0B2A5E),
    secondaryContainer = Color(0xFF213B6B),
    onSecondaryContainer = Color(0xFFD6E3FF),
    tertiary = Color(0xFF8FD08A),
    onTertiary = Color(0xFF0B3811),
    tertiaryContainer = Color(0xFF1F4D25),
    onTertiaryContainer = Color(0xFFBFEDBA),
    error = Color(0xFFFFB4A9),
    onError = Color(0xFF5C0A0A),
    errorContainer = Color(0xFF7A1D1A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = ReversoFondo,
    onBackground = ReversoTinta,
    surface = ReversoFondo,
    onSurface = ReversoTinta,
    surfaceVariant = ReversoContenedorMaximo,
    onSurfaceVariant = ReversoTintaSuave,
    surfaceTint = ReversoFondo,
    inverseSurface = ReversoTinta,
    inverseOnSurface = AnversoTinta,
    outline = ReversoContorno,
    outlineVariant = ReversoDivisor,
    scrim = Color(0xFF000000),
    surfaceBright = ReversoContenedorMaximo,
    surfaceDim = ReversoFondo,
    surfaceContainerLowest = ReversoContenedorMinimo,
    surfaceContainerLow = ReversoContenedorBajo,
    surfaceContainer = ReversoContenedor,
    surfaceContainerHigh = ReversoContenedorAlto,
    surfaceContainerHighest = ReversoContenedorMaximo,
)

/** Esquema claro: Anverso. */
internal val AnversoScheme: ColorScheme = lightColorScheme(
    primary = TintaDeImprenta,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE594),
    onPrimaryContainer = Color(0xFF3A2B00),
    inversePrimary = Oro,
    secondary = Color(0xFF2450A6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9E4FF),
    onSecondaryContainer = Color(0xFF0A2A63),
    tertiary = Color(0xFF2E6B32),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFEBCB),
    onTertiaryContainer = Color(0xFF0C3A12),
    error = Color(0xFFB42318),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF5F0F0A),
    background = AnversoFondo,
    onBackground = AnversoTinta,
    surface = AnversoCartulina,
    onSurface = AnversoTinta,
    surfaceVariant = AnversoContenedorMaximo,
    onSurfaceVariant = AnversoTintaSuave,
    surfaceTint = AnversoCartulina,
    inverseSurface = AnversoTinta,
    inverseOnSurface = ReversoTinta,
    outline = AnversoContorno,
    outlineVariant = AnversoDivisor,
    scrim = Color(0xFF000000),
    surfaceBright = AnversoCartulina,
    surfaceDim = AnversoContenedorMaximo,
    surfaceContainerLowest = AnversoContenedorMinimo,
    surfaceContainerLow = AnversoContenedorBajo,
    surfaceContainer = AnversoContenedor,
    surfaceContainerHigh = AnversoContenedorAlto,
    surfaceContainerHighest = AnversoContenedorMaximo,
)

/**
 * Roles que Material 3 no tiene: el oro "de relleno" (botón principal, campo del ganador), la
 * tinta con significado "oro" sobre superficies, y el filete de imprenta del Anverso.
 * Copa, espada y basto son alias de `error`, `secondary` y `tertiary`.
 */
@Immutable
data class ChinchonColors(
    /** Relleno del botón principal y del campo del ganador. */
    val oro: Color,
    /** Texto e íconos sobre [oro]. */
    val onOro: Color,
    /** Texto e íconos con significado "oro" sobre superficies (el amarillo no se lee sobre claro). */
    val oroTinta: Color,
    /** Filete de 1 dp alrededor de todo relleno [oro] en el Anverso; transparente en el Reverso. */
    val keyline: Color,
    /** Tinta de los botones de texto: `primary` en el Anverso, `onSurface` en el Reverso (el oro no es para texto suelto). */
    val tintaDeAccion: Color,
    /** Opacidad del velo detrás de la hoja y del diálogo. */
    val scrimAlpha: Float,
)

internal val ReversoExt = ChinchonColors(
    oro = Oro,
    onOro = SobreOro,
    oroTinta = Oro,
    keyline = Color.Transparent,
    tintaDeAccion = ReversoTinta,
    scrimAlpha = 0.60f,
)

internal val AnversoExt = ChinchonColors(
    oro = OroClaro,
    onOro = SobreOro,
    oroTinta = OroTinta,
    keyline = TintaDeImprenta,
    tintaDeAccion = TintaDeImprenta,
    scrimAlpha = 0.45f,
)

val LocalChinchonColors = staticCompositionLocalOf { ReversoExt }
