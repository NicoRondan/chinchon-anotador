package app.chinchon.anotador.ui.game

import androidx.compose.ui.unit.em
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.focused
import androidx.compose.ui.semantics.insertTextAtCursor
import androidx.compose.ui.semantics.isEditable
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.RoundPreview
import app.chinchon.anotador.ui.Puntos
import app.chinchon.anotador.ui.TestTags
import app.chinchon.anotador.ui.Textos
import app.chinchon.anotador.ui.components.Glifo
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.PalabraDeEstado
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.theme.ChinchonTheme
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.ajusteDeRotulo
import app.chinchon.anotador.ui.theme.tabular

/** Desde este total un jugador en juego está "al borde". */
const val AL_BORDE_DESDE = 85

/** Niveles de densidad de la tabla de jugadores (DESIGN.md → Layout). */
enum class Densidad { AMPLIA, COMPACTA, APILADA }

/** Lo que una fila necesita saber de su jugador. */
@Immutable
data class FilaUi(
    val id: String,
    val nombre: String,
    val silla: Int,
    val total: Int,
    val afuera: Boolean,
    val puntero: Boolean,
    val reparte: Boolean,
    val reenganches: Int,
    /** Lo que sumó en la última ronda cerrada; `null` si no jugó o no hubo rondas. */
    val ultima: Int?,
) {
    val alBorde: Boolean get() = !afuera && total >= AL_BORDE_DESDE
}

/** Estado de la fila mientras el teclado de puntos está abierto. */
@Immutable
data class CargaDeFila(
    val valor: String,
    val activa: Boolean,
    val preview: RoundPreview?,
    val onEscribir: (String) -> Unit,
    /** Agrega texto al final de lo cargado (inserción por accesibilidad / teclado físico). */
    val onInsertar: (String) -> Unit,
    val onElegir: () -> Unit,
)

/**
 * Componente firma del tablero: una fila por jugador, en orden de silla, dentro de UNA superficie
 * (las filas no son tarjetas). Insignia de silla (o espada si reparte) · nombre + línea de estado
 * (glifo + palabra) · última ronda o casillero · total grande. Al pie, "la raya" 0→100, que
 * también separa las filas.
 */
@Composable
fun FilaJugador(
    fila: FilaUi,
    densidad: Densidad,
    forma: Shape,
    carga: CargaDeFila?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val sePasa = carga?.preview?.busts == true
    val enRojo = !fila.afuera && (fila.alBorde || sePasa)

    val fondo by animateColorAsState(
        targetValue = when {
            fila.afuera -> scheme.surfaceContainerLowest
            enRojo -> scheme.errorContainer
            else -> scheme.surfaceContainerLow
        },
        animationSpec = Motion.quick(),
        label = "fondo de fila",
    )
    val tinta = when {
        fila.afuera -> scheme.onSurfaceVariant
        enRojo -> scheme.onErrorContainer
        else -> scheme.onSurface
    }
    // Regla del gris prohibido: sobre errorContainer el texto secundario es onErrorContainer.
    val tintaSuave = if (enRojo) scheme.onErrorContainer else scheme.onSurfaceVariant
    val tintaTotal = when {
        fila.afuera -> scheme.onSurfaceVariant
        enRojo -> scheme.onErrorContainer
        fila.puntero -> ChinchonTheme.colors.oroTinta
        else -> scheme.onSurface
    }

    val compacta = densidad != Densidad.AMPLIA
    val relleno = if (compacta) Espacio.sm else Espacio.md
    val estiloTotal = if (compacta) MaterialTheme.typography.displayMedium else MaterialTheme.typography.displayLarge

    val frase = Textos.filaHablada(
        nombre = fila.nombre,
        total = fila.total,
        afuera = fila.afuera,
        alBorde = fila.alBorde,
        puntero = fila.puntero,
        reparte = fila.reparte,
        reenganches = fila.reenganches,
        ultima = fila.ultima,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(fondo)
            .then(
                if (carga?.activa == true) Modifier.border(Medida.bordeActivo, scheme.primary, forma) else Modifier,
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClickLabel = Textos.CARGAR_PUNTOS, role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .semantics(mergeDescendants = true) { contentDescription = frase },
    ) {
        val estado: @Composable (Modifier) -> Unit = { m -> LineaDeEstado(fila, carga, tintaSuave, enRojo, m) }
        val nombre: @Composable (Modifier, Int) -> Unit = { m, lineas ->
            Text(
                text = fila.nombre,
                modifier = m,
                style = MaterialTheme.typography.titleMedium,
                color = tinta,
                maxLines = lineas,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val derecha: @Composable () -> Unit = {
            if (carga != null) {
                Casillero(fila = fila, carga = carga, compacto = compacta)
            } else if (fila.ultima != null && !fila.afuera) {
                Text(
                    text = Puntos.delta(fila.ultima),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = tintaSuave,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(if (compacta) Espacio.xs else Espacio.sm))
            Total(id = fila.id, total = fila.total, style = estiloTotal, color = tintaTotal)
        }

        if (densidad == Densidad.APILADA) {
            Column(modifier = Modifier.padding(start = relleno, end = relleno, top = Espacio.xs, bottom = Espacio.xxs)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Insignia(fila, compacta = true)
                    Spacer(Modifier.width(Espacio.xs))
                    nombre(Modifier.weight(1f), 2)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Medida.toque),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) { estado(Modifier) }
                    Spacer(Modifier.width(Espacio.xs))
                    derecha()
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (compacta) AltoCompacto - Medida.raya - PieCompacto else AltoAmplio - Medida.raya - PieAmplio)
                    .padding(horizontal = relleno),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Insignia(fila, compacta)
                Spacer(Modifier.width(Espacio.sm))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    nombre(Modifier, 1)
                    estado(Modifier)
                }
                Spacer(Modifier.width(Espacio.xs))
                derecha()
            }
        }
        Raya(total = fila.total, afuera = fila.afuera, sobreRojo = enRojo)
        Spacer(Modifier.height(if (compacta) PieCompacto else PieAmplio))
    }
}

private val AltoAmplio: Dp = 72.dp
private val AltoCompacto: Dp = 56.dp

/** Aire debajo de la raya: la separa de la fila siguiente y de la esquina redondeada de la tabla. */
private val PieAmplio: Dp = 8.dp
private val PieCompacto: Dp = 4.dp

/** Número de silla; si el jugador reparte, la espada sobre azul. */
@Composable
private fun Insignia(fila: FilaUi, compacta: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val lado = if (compacta) 28.dp else 32.dp
    Box(
        modifier = Modifier
            .size(lado)
            .clip(MaterialTheme.shapes.small)
            .background(if (fila.reparte) scheme.secondaryContainer else scheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        if (fila.reparte) {
            Glifo(Palo.ESPADA, tint = scheme.onSecondaryContainer, size = if (compacta) 20.dp else Medida.glifo)
        } else {
            Text(
                text = (fila.silla + 1).toString(),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = if (fila.afuera) scheme.onSurfaceVariant else scheme.onSurface,
            )
        }
    }
}

/**
 * Línea de estado. Prioridad: Afuera > Al borde > Puntero; "Volvió ×n" se agrega sólo si entra.
 * Con el teclado abierto y un valor cargado, pasa a ser la previsualización de la ronda.
 */
@Composable
private fun LineaDeEstado(fila: FilaUi, carga: CargaDeFila?, tintaSuave: Color, enRojo: Boolean, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val preview = carga?.preview
    if (preview != null && !fila.afuera) {
        val m = modifier.testTag(TestTags.playerPreview(fila.id))
        when {
            preview.busts -> PalabraDeEstado(Palo.COPA, Textos.sePasa(preview.after), scheme.onErrorContainer, m)
            preview.after == GameEngine.LIMIT ->
                PalabraDeEstado(Palo.COPA, Textos.JUSTO_EN_100, if (enRojo) scheme.onErrorContainer else scheme.error, m)
            else -> Text(
                text = Textos.quedaEn(preview.after),
                modifier = m,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = tintaSuave,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        return
    }

    val volvio: (@Composable () -> Unit)? = if (fila.reenganches > 0 && !fila.afuera) {
        { PalabraDeEstado(Palo.BASTO, Textos.volvio(fila.reenganches), if (enRojo) scheme.onErrorContainer else scheme.tertiary) }
    } else {
        null
    }
    val principal: (@Composable () -> Unit)? = when {
        fila.afuera -> {
            { PalabraDeEstado(Palo.COPA_LLENA, Textos.AFUERA, scheme.error) }
        }
        fila.alBorde -> {
            // Con el casillero al lado, en 320 dp o con letra agrandada no entra la frase larga:
            // la copa y la fila en rojo ya dicen "al borde".
            val ventana = LocalVentana.current
            val corto = carga != null || ventana.angosta || ventana.escalaLetra >= 1.15f
            val texto = if (corto) Textos.alBordeCorto(fila.total) else Textos.alBorde(fila.total)
            ({ PalabraDeEstado(Palo.COPA, texto, scheme.onErrorContainer) })
        }
        fila.puntero -> {
            { PalabraDeEstado(Palo.ORO, Textos.PUNTERO, ChinchonTheme.colors.oroTinta) }
        }
        else -> null
    }
    if (principal == null && volvio == null) return
    LosQueEntren(modifier = modifier, separacion = Espacio.sm) {
        principal?.invoke()
        volvio?.invoke()
    }
}

/** Fila que coloca sus hijos en orden mientras entren ENTEROS; el primero siempre va (con elipsis). */
@Composable
private fun LosQueEntren(modifier: Modifier, separacion: Dp, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gap = separacion.roundToPx()
        val placeables = ArrayList<androidx.compose.ui.layout.Placeable>()
        var usado = 0
        for ((i, m) in measurables.withIndex()) {
            val resto = constraints.maxWidth - usado - (if (i > 0) gap else 0)
            if (i > 0 && m.maxIntrinsicWidth(constraints.maxHeight) > resto) break
            val p = m.measure(constraints.copy(minWidth = 0, maxWidth = resto.coerceAtLeast(0)))
            placeables += p
            usado += p.width + (if (i > 0) gap else 0)
        }
        val alto = placeables.maxOfOrNull { it.height } ?: 0
        layout(usado.coerceIn(constraints.minWidth, constraints.maxWidth), alto.coerceAtLeast(constraints.minHeight)) {
            var x = 0
            for (p in placeables) {
                p.placeRelative(x, (alto - p.height) / 2)
                x += p.width + gap
            }
        }
    }
}

/** Total confirmado. Rueda hasta el valor nuevo cuando se suma una ronda; en reposo el texto es exacto. */
@Composable
private fun Total(id: String, total: Int, style: TextStyle, color: Color) {
    val mostrado by animateIntAsState(targetValue = total, animationSpec = Motion.settle(), label = "total")
    // Ancho fijo de tres cifras tabulares (0.47 em cada una): los totales quedan en columna.
    val anchoMinimo = with(LocalDensity.current) { (style.fontSize * 1.45f).toDp() }
    Text(
        text = Puntos.total(mostrado),
        modifier = Modifier
            .widthIn(min = anchoMinimo)
            .testTag(TestTags.playerTotal(id)),
        style = style,
        color = color,
        textAlign = TextAlign.End,
        maxLines = 1,
        softWrap = false,
    )
}

/** "La raya": pista de 0 a 100 al pie de la fila. Verde basto mientras está en carrera, copa al borde, apagada si quedó afuera. */
@Composable
private fun Raya(total: Int, afuera: Boolean, sobreRojo: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val fraccion by animateFloatAsState(
        targetValue = (total.toFloat() / GameEngine.LIMIT).coerceIn(0f, 1f),
        animationSpec = Motion.settle(),
        label = "raya",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Espacio.md)
            .height(Medida.raya)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(if (sobreRojo) scheme.surfaceContainerLowest else scheme.surfaceContainerHighest),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraccion)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(
                    when {
                        afuera -> scheme.outline
                        sobreRojo -> scheme.error
                        else -> scheme.tertiary
                    },
                ),
        )
    }
}

/**
 * Casillero de puntos de la ronda en carga. Lo que se VE es el delta con signo ("+12", "0", "−10");
 * lo que expone a la accesibilidad es un texto editable ASCII con `setText`, así se puede cargar
 * con TalkBack, teclado físico o dictado sin pasar por las teclas.
 */
@Composable
private fun Casillero(fila: FilaUi, carga: CargaDeFila, compacto: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val conValor = carga.valor.isNotEmpty()
    val descripcion = Textos.casilleroDescripcion(fila.nombre, carga.valor)
    Box(
        modifier = Modifier
            .size(width = if (compacto) 60.dp else 72.dp, height = Medida.toque)
            .testTag(TestTags.scoreField(fila.id))
            .semantics(mergeDescendants = true) {
                contentDescription = descripcion
                editableText = AnnotatedString(carga.valor)
                isEditable = true
                focused = carga.activa
                setText { carga.onEscribir(it.text); true }
                insertTextAtCursor { carga.onInsertar(it.text); true }
                onClick { carga.onElegir(); true }
                requestFocus { carga.onElegir(); true }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compacto) 44.dp else Medida.toque)
                .clip(MaterialTheme.shapes.small)
                .background(if (conValor) scheme.surfaceContainerHighest else scheme.surfaceContainer)
                .border(
                    width = if (carga.activa) Medida.bordeActivo else Medida.filete,
                    color = if (carga.activa) scheme.primary else scheme.outline,
                    shape = MaterialTheme.shapes.small,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Interlínea relativa: cuando el ajuste automático achica la cifra, la caja de línea se achica con ella y el número queda centrado.
            val style = MaterialTheme.typography.displaySmall.copy(lineHeight = 1.1.em)
            Text(
                text = Puntos.casillero(carga.valor),
                modifier = Modifier
                    .padding(horizontal = Espacio.xxs)
                    .clearAndSetSemantics { },
                style = style,
                color = scheme.onSurface,
                maxLines = 1,
                softWrap = false,
                autoSize = style.ajusteDeRotulo(),
            )
        }
    }
}
