package app.chinchon.anotador.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import app.chinchon.anotador.ui.theme.ChinchonTheme
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida

/*
 * Envoltorios finos sobre los botones de Material 3 (DESIGN.md → Botones). Forma `medium`, rótulo
 * `labelLarge` en una sola línea (si no entra, quien llama apila los botones). Estados de M3:
 * reposo, presionado (ripple), foco y deshabilitado por defecto.
 */

@Composable
private fun Rotulo(text: String) {
    Text(text = text, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun IconoDeBoton(@DrawableRes icon: Int) {
    Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize.conLetra()))
}

private val RellenoAncho = PaddingValues(horizontal = Espacio.lg)
private val RellenoAngosto = PaddingValues(horizontal = Espacio.md)

/** La acción principal: una por pantalla, 56 dp, relleno oro (con filete de imprenta en claro). */
@Composable
fun BotonPrincipal(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = ChinchonTheme.colors
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = Medida.botonPrincipal),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = colors.oro, contentColor = colors.onOro),
        border = if (enabled && colors.keyline != Color.Transparent) BorderStroke(Medida.filete, colors.keyline) else null,
        contentPadding = RellenoAncho,
    ) { Rotulo(text) }
}

/** Secundaria con peso: Corregir, Agregar jugador. */
@Composable
fun BotonTonal(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    alto: Dp = Medida.toque,
    descripcion: String? = null,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = alto)
            .then(if (descripcion != null) Modifier.semantics { contentDescription = descripcion } else Modifier),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = if (icon != null) RellenoAngosto else RellenoAncho,
    ) {
        if (icon != null) {
            IconoDeBoton(icon)
            Spacer(Modifier.width(Espacio.xs))
        }
        Rotulo(text)
    }
}

/** La misma secundaria reducida a su ícono (56×56 dp) cuando el rótulo no entra en la barra. */
@Composable
fun BotonTonalIcono(
    @DrawableRes icon: Int,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .size(Medida.botonPrincipal)
            .semantics { contentDescription = descripcion },
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = PaddingValues(),
    ) {
        Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Medida.glifo))
    }
}

/** Acción de bajo peso al pie del scroll: Nueva partida. */
@Composable
fun BotonContorno(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = Medida.toque),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        border = BorderStroke(Medida.filete, MaterialTheme.colorScheme.outline),
        contentPadding = RellenoAncho,
    ) { Rotulo(text) }
}

/** Botón de texto. [destructivo] sólo para "Nueva partida" dentro del diálogo. */
@Composable
fun BotonTexto(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructivo: Boolean = false,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = Medida.toque),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (destructivo) MaterialTheme.colorScheme.error else ChinchonTheme.colors.tintaDeAccion,
        ),
        contentPadding = RellenoAngosto,
    ) { Rotulo(text) }
}

/** Botón de ícono de 48×48 dp con descripción obligatoria. */
@Composable
fun BotonIcono(
    @DrawableRes icon: Int,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier.size(Medida.toque)) {
        Icon(
            painter = painterResource(icon),
            contentDescription = descripcion,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
