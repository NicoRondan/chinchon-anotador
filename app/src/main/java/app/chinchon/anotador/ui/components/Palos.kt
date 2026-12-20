package app.chinchon.anotador.ui.components

import androidx.compose.ui.platform.LocalDensity
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import app.chinchon.anotador.R
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida

/**
 * "Los palos mandan": cada estado del juego es un palo — su tinta, su glifo y su palabra, siempre
 * los tres juntos. Oro = puntero / ganó; Copa = al borde (contorno) y afuera (llena);
 * Espada = reparte; Basto = volvió.
 */
enum class Palo(@DrawableRes val icono: Int) {
    ORO(R.drawable.ic_palo_oro),
    COPA(R.drawable.ic_palo_copa),
    COPA_LLENA(R.drawable.ic_palo_copa_llena),
    ESPADA(R.drawable.ic_palo_espada),
    BASTO(R.drawable.ic_palo_basto),
}

/**
 * Un glifo pegado a un texto crece con la letra del sistema (hasta 1,6×): a 200 % un ícono de
 * 16 dp al lado de una palabra de 28 sp deja de leerse como pareja.
 */
@Composable
fun Dp.conLetra(): Dp = this * LocalDensity.current.fontScale.coerceIn(1f, 1.6f)

/** Glifo decorativo: no tiene descripción porque la palabra de al lado es la que se lee. */
@Composable
fun Glifo(palo: Palo, tint: Color, modifier: Modifier = Modifier, size: Dp = Medida.glifo) {
    Icon(
        painter = painterResource(palo.icono),
        contentDescription = null,
        modifier = modifier.size(size),
        tint = tint,
    )
}

/** Glifo de 16 dp + palabra, en la misma tinta. Una línea con elipsis. */
@Composable
fun PalabraDeEstado(
    palo: Palo,
    texto: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelMedium,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Espacio.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glifo(palo = palo, tint = color, size = Medida.glifoChico.conLetra())
        Text(text = texto, color = color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
