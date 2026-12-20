package app.chinchon.anotador.ui.theme

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import app.chinchon.anotador.R

/*
 * Una sola familia: Archivo (Omnibus-Type, Buenos Aires; SIL OFL), como instancias estáticas
 * (minSdk 24 ignora `fontVariationSettings` antes de API 26), más "Archivo Cifra": la instancia
 * condensada (wdth 70, wght 800) para los puntajes. Ver DESIGN.md → Typography.
 */

private val Archivo = FontFamily(
    Font(R.font.archivo_regular, FontWeight.Normal),
    Font(R.font.archivo_medium, FontWeight.Medium),
    Font(R.font.archivo_semibold, FontWeight.SemiBold),
    Font(R.font.archivo_extrabold, FontWeight.ExtraBold),
)

private val ArchivoCifra = FontFamily(Font(R.font.archivo_cifra_extrabold, FontWeight.ExtraBold))

/** Cifras tabulares: todos los dígitos ocupan el mismo ancho. */
private const val TABULAR = "tnum"

private val Centrado = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun texto(weight: FontWeight, size: Int, line: Int, tabular: Boolean = false) = TextStyle(
    fontFamily = Archivo,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = if (tabular) TABULAR else null,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = Centrado,
)

private fun cifra(size: Int, line: Int) = TextStyle(
    fontFamily = ArchivoCifra,
    fontWeight = FontWeight.ExtraBold,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp,
    fontFeatureSettings = TABULAR,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = Centrado,
)

/** Escala Material 3 de la app. Piso de 12 sp; sin mayúsculas espaciadas. */
internal val ChinchonTypography = Typography(
    displayLarge = cifra(44, 44),
    displayMedium = cifra(36, 36),
    displaySmall = cifra(28, 30),
    headlineLarge = texto(FontWeight.ExtraBold, 32, 36),
    headlineMedium = texto(FontWeight.ExtraBold, 26, 32),
    headlineSmall = texto(FontWeight.ExtraBold, 22, 28),
    titleLarge = texto(FontWeight.SemiBold, 20, 26),
    titleMedium = texto(FontWeight.SemiBold, 17, 22),
    titleSmall = texto(FontWeight.SemiBold, 15, 20),
    bodyLarge = texto(FontWeight.Normal, 16, 24),
    bodyMedium = texto(FontWeight.Normal, 14, 20),
    bodySmall = texto(FontWeight.Normal, 12, 16),
    labelLarge = texto(FontWeight.SemiBold, 15, 20),
    labelMedium = texto(FontWeight.SemiBold, 13, 16),
    labelSmall = texto(FontWeight.SemiBold, 12, 16),
)

/** El mismo estilo con cifras tabulares (relojes, deltas, totales corridos). */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = TABULAR)

/** Piso tipográfico de la app: nada se dibuja más chico. */
val PisoDeLetra: TextUnit = 12.sp

/**
 * Red de seguridad para rótulos de una línea en controles de ancho fijo (teclas): si el rótulo no
 * entra a su tamaño, baja de a 1 sp hasta el piso en vez de cortarse.
 */
fun TextStyle.ajusteDeRotulo(): TextAutoSize =
    TextAutoSize.StepBased(minFontSize = PisoDeLetra, maxFontSize = fontSize, stepSize = 1.sp)
