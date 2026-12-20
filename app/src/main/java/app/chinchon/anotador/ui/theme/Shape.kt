package app.chinchon.anotador.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Cinco radios, no diez (DESIGN.md → Shapes). */
internal val ChinchonShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Radios sueltos para formas que sólo redondean algunas esquinas (filas de tabla, hoja). */
object Radio {
    val xs: Dp = 4.dp
    val lg: Dp = 20.dp
    val xl: Dp = 28.dp
}

/** Escala de espacio: 4 · 8 · 12 · 16 · 24 · 32 · 48. */
object Espacio {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val md: Dp = 16.dp
    val lg: Dp = 24.dp
    val xl: Dp = 32.dp
    val xxl: Dp = 48.dp
}

/** Medidas de componentes que se repiten entre pantallas. */
object Medida {
    /** Lado mínimo de todo lo que se toca. */
    val toque: Dp = 48.dp

    /** Alto de la acción principal y de los botones de la barra inferior. */
    val botonPrincipal: Dp = 56.dp

    /** Ancho máximo de la columna de contenido (tablet: columna centrada). */
    val anchoContenido: Dp = 600.dp

    /** Ancho máximo del teclado de puntos. */
    val anchoTeclado: Dp = 480.dp

    /** Ancho mínimo y máximo del diálogo. */
    val dialogoMin: Dp = 280.dp
    val dialogoMax: Dp = 560.dp

    val filete: Dp = 1.dp
    val bordeActivo: Dp = 2.dp

    /** Sombra de la hoja y del diálogo (nivel 3 de Material): las únicas dos de la app. */
    val sombraModal: Dp = 6.dp

    val glifo: Dp = 24.dp
    val glifoChico: Dp = 16.dp
    val glifoMinimo: Dp = 12.dp

    /** La marca junto al nombre de la app y en el campo del ganador. */
    val marcaChica: Dp = 40.dp
    val marcaGrande: Dp = 72.dp

    /** Grosor de "la raya" 0→100 al pie de cada fila. */
    val raya: Dp = 4.dp
}
