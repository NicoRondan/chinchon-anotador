package app.chinchon.anotador.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.chinchon.anotador.ui.theme.Espacio

/**
 * Tamaño útil de la ventana y escala de letra del sistema: de acá salen TODAS las ramas de
 * adaptación (nada depende del modelo de dispositivo). La provee `ChinchonApp`.
 */
@Immutable
data class Ventana(val ancho: Dp, val alto: Dp, val escalaLetra: Float) {
    /** Teléfonos chicos: márgenes de 12 dp, controles lado a lado que pasan a apilarse. */
    val angosta: Boolean get() = ancho < 360.dp

    /** Poco alto, poco ancho o letra agrandada: filas de 56 dp y cifras un escalón más chicas. */
    val compacta: Boolean get() = alto < 700.dp || angosta || escalaLetra >= 1.15f

    /** Letra muy grande: las filas pasan a dos renglones y los controles se apilan. */
    val apilada: Boolean get() = escalaLetra >= 1.5f

    /** Letra agrandada: lo que no entra lado a lado se apila. */
    val letraGrande: Boolean get() = escalaLetra >= 1.3f

    val margen: Dp get() = if (angosta) Espacio.sm else Espacio.md

    /** Relleno lateral de la hoja. */
    val margenModal: Dp get() = if (angosta) Espacio.md else Espacio.lg
}

val LocalVentana = compositionLocalOf { Ventana(ancho = 412.dp, alto = 915.dp, escalaLetra = 1f) }
