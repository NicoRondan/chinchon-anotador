package app.chinchon.anotador.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.chinchon.anotador.R
import app.chinchon.anotador.ui.Puntos
import app.chinchon.anotador.ui.TestTags
import app.chinchon.anotador.ui.Textos
import app.chinchon.anotador.ui.components.BotonTexto
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.theme.ChinchonTheme
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.LocalReduceMotion
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.Radio
import app.chinchon.anotador.ui.theme.ajusteDeRotulo

/** Lo que hacen las teclas; los háptico y el rechazo los decide quien llama. */
class AccionesDeTeclado(
    val onDigito: (Int) -> Unit,
    val onSigno: () -> Unit,
    val onBorrar: () -> Unit,
    val onCerro: () -> Unit,
    val onChinchon: () -> Unit,
    val onSiguiente: () -> Unit,
    val onSumar: () -> Unit,
    val onCerrar: () -> Unit,
)

/** La columna de teclas especiales es más ancha que las de dígitos: "Chinchón" tiene que entrar entero. */
private const val PESO_ESPECIAL = 1.35f

/**
 * Teclado de puntos propio, acoplado abajo (zona del pulgar). Sin teclado del sistema: no salta
 * el layout, el signo menos no depende del fabricante y "Cerró" / "Chinchón" son un toque.
 *
 * La tecla de acción dice "Siguiente" mientras falte alguien y pasa a "Sumar ronda N" (oro), en el
 * mismo lugar, recién cuando todos los jugadores en juego tienen valor.
 */
@Composable
fun TecladoPuntos(
    nombreActivo: String,
    faltan: Int,
    ronda: Int,
    acciones: AccionesDeTeclado,
    modifier: Modifier = Modifier,
) {
    val ventana = LocalVentana.current
    val scheme = MaterialTheme.colorScheme
    val alto: Dp = if (ventana.alto < 700.dp) 52.dp else Medida.botonPrincipal
    val completo = faltan == 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.PAD),
        shape = RoundedCornerShape(topStart = Radio.lg, topEnd = Radio.lg),
        color = scheme.surfaceContainerHigh,
        border = BorderStroke(Medida.filete, scheme.outlineVariant),
    ) {
        Box(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            ),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = Medida.anchoTeclado)
                    .fillMaxWidth()
                    // Con letra muy grande las teclas crecen: el teclado ocupa hasta 60 % del alto y scrollea.
                    .then(
                        if (ventana.apilada) {
                            Modifier
                                .heightIn(max = ventana.alto * 0.6f)
                                .verticalScroll(rememberScrollState())
                        } else {
                            Modifier
                        },
                    )
                    .padding(start = Espacio.sm, end = Espacio.sm, bottom = Espacio.sm, top = Espacio.xxs),
                verticalArrangement = Arrangement.spacedBy(Espacio.xs),
            ) {
                // Franja: de quién son las teclas y cuánto falta.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Medida.toque)
                        .padding(start = Espacio.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Textos.puntosDe(nombreActivo),
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (completo) Textos.LISTO else Textos.faltan(faltan),
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    BotonTexto(
                        text = Textos.CERRAR,
                        onClick = acciones.onCerrar,
                        modifier = Modifier.testTag(TestTags.PAD_CLOSE),
                    )
                }

                val especiales: @Composable RowScope.(Modifier) -> Unit = { m ->
                    TeclaEspecial(Textos.TECLA_CERRO, Puntos.delta(0), Textos.TECLA_CERRO_DESC, TestTags.PAD_ZERO, alto, acciones.onCerro, m)
                    TeclaEspecial(
                        Textos.TECLA_CHINCHON, Puntos.delta(-10), Textos.TECLA_CHINCHON_DESC, TestTags.PAD_CHINCHON, alto, acciones.onChinchon, m,
                    )
                }
                val accion: @Composable (Modifier) -> Unit = { m ->
                    if (completo) {
                        Tecla(
                            onClick = acciones.onSumar,
                            tag = TestTags.ROUND_SUBMIT,
                            alto = alto,
                            modifier = m,
                            color = ChinchonTheme.colors.oro,
                            contentColor = ChinchonTheme.colors.onOro,
                            borde = ChinchonTheme.colors.keyline.takeIf { it != Color.Transparent }
                                ?.let { BorderStroke(Medida.filete, it) },
                        ) { RotuloDeTecla(Textos.sumarRonda(ronda)) }
                    } else {
                        Tecla(
                            onClick = acciones.onSiguiente,
                            tag = TestTags.PAD_NEXT,
                            alto = alto,
                            modifier = m,
                            color = scheme.secondaryContainer,
                            contentColor = scheme.onSecondaryContainer,
                        ) { RotuloDeTecla(Textos.SIGUIENTE) }
                    }
                }
                val borrar: @Composable (Modifier) -> Unit = { m ->
                    Tecla(onClick = acciones.onBorrar, tag = TestTags.PAD_BACK, alto = alto, modifier = m, descripcion = Textos.TECLA_BORRAR) {
                        Icon(painterResource(R.drawable.ic_borrar), contentDescription = null)
                    }
                }
                val signo: @Composable (Modifier) -> Unit = { m ->
                    Tecla(onClick = acciones.onSigno, tag = TestTags.PAD_SIGN, alto = alto, modifier = m, descripcion = Textos.TECLA_SIGNO_DESC) {
                        Text(Textos.TECLA_SIGNO, style = MaterialTheme.typography.titleMedium)
                    }
                }

                if (ventana.apilada) {
                    // Letra muy grande: las especiales van arriba, a media fila cada una, y la acción abajo entera.
                    FilaDeTeclas { especiales(Modifier.weight(1f)) }
                    FilaDeTeclas { (1..3).forEach { Digito(it, alto, acciones.onDigito, Modifier.weight(1f)) } }
                    FilaDeTeclas { (4..6).forEach { Digito(it, alto, acciones.onDigito, Modifier.weight(1f)) } }
                    FilaDeTeclas { (7..9).forEach { Digito(it, alto, acciones.onDigito, Modifier.weight(1f)) } }
                    FilaDeTeclas {
                        signo(Modifier.weight(1f))
                        Digito(0, alto, acciones.onDigito, Modifier.weight(1f))
                        borrar(Modifier.weight(1f))
                    }
                    FilaDeTeclas { accion(Modifier.weight(1f)) }
                } else {
                    FilaDeTeclas {
                        (1..3).forEach { Digito(it, alto, acciones.onDigito, Modifier.weight(1f)) }
                        borrar(Modifier.weight(PESO_ESPECIAL))
                    }
                    FilaDeTeclas {
                        (4..6).forEach { Digito(it, alto, acciones.onDigito, Modifier.weight(1f)) }
                        TeclaEspecial(
                            Textos.TECLA_CERRO, Puntos.delta(0), Textos.TECLA_CERRO_DESC, TestTags.PAD_ZERO, alto, acciones.onCerro,
                            Modifier.weight(PESO_ESPECIAL),
                        )
                    }
                    FilaDeTeclas {
                        (7..9).forEach { Digito(it, alto, acciones.onDigito, Modifier.weight(1f)) }
                        TeclaEspecial(
                            Textos.TECLA_CHINCHON, Puntos.delta(-10), Textos.TECLA_CHINCHON_DESC, TestTags.PAD_CHINCHON, alto, acciones.onChinchon,
                            Modifier.weight(PESO_ESPECIAL),
                        )
                    }
                    FilaDeTeclas {
                        signo(Modifier.weight(1f))
                        Digito(0, alto, acciones.onDigito, Modifier.weight(1f))
                        // Ocupa la columna del 3/6/9 y la de las especiales (más la separación entre ambas).
                        accion(Modifier.weight(1f + PESO_ESPECIAL))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaDeTeclas(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
        content = content,
    )
}

@Composable
private fun Digito(d: Int, alto: Dp, onDigito: (Int) -> Unit, modifier: Modifier) {
    Tecla(onClick = { onDigito(d) }, tag = TestTags.padDigit(d), alto = alto, modifier = modifier) {
        Text(text = d.toString(), style = MaterialTheme.typography.displaySmall)
    }
}

@Composable
private fun TeclaEspecial(
    rotulo: String,
    valor: String,
    descripcion: String,
    tag: String,
    alto: Dp,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Tecla(onClick = onClick, tag = tag, alto = alto, modifier = modifier, descripcion = descripcion) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            RotuloDeTecla(rotulo)
            Text(
                text = valor,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RotuloDeTecla(text: String) {
    val style = MaterialTheme.typography.labelLarge
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = Espacio.xxs),
        style = style,
        maxLines = 1,
        softWrap = false,
        autoSize = style.ajusteDeRotulo(),
    )
}

/** Tecla: superficie tonal de 56 dp (52 con poco alto), ripple + escala 0.97 al presionar. */
@Composable
private fun Tecla(
    onClick: () -> Unit,
    tag: String,
    alto: Dp,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    descripcion: String? = null,
    borde: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val presionada by interaction.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val escala by animateFloatAsState(
        targetValue = if (presionada && !reduce) 0.97f else 1f,
        animationSpec = tween(Motion.Instant),
        label = "tecla",
    )
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = alto)
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
            .testTag(tag)
            .semantics {
                role = Role.Button
                if (descripcion != null) contentDescription = descripcion
            },
        shape = MaterialTheme.shapes.medium,
        color = color,
        contentColor = contentColor,
        border = borde,
        interactionSource = interaction,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = alto)
                .padding(vertical = Espacio.xxs),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}
