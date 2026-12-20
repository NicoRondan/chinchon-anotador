package app.chinchon.anotador.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import app.chinchon.anotador.R

/**
 * La marca: "el as de oros" (naipe de cartulina con su pinta y la moneda, inclinado −6°).
 * Es la misma geometría del ícono de la app y del splash. Decorativa: sin descripción.
 */
@Composable
fun Marca(size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_marca),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}
