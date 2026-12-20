package app.chinchon.anotador.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.chinchon.anotador.R
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.PlayerStatus
import app.chinchon.anotador.core.Round
import app.chinchon.anotador.ui.Puntos
import app.chinchon.anotador.ui.TestTags
import app.chinchon.anotador.ui.Textos
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.tabular

/** Ancho del margen fijo de la libreta (número de ronda y duración). */
/** Columna fija "Ronda": 16 dp de sangría + el texto, que crece con la letra del sistema. */
@Composable
private fun anchoDeMargen(): Dp = Espacio.md + 44.dp * LocalVentana.current.escalaLetra.coerceIn(1f, 1.6f)

/** Ancho mínimo de una columna de jugador a letra 1.0. */
private val ColumnaMinima: Dp = 40.dp
private val AltoFila: Dp = 48.dp

/**
 * "Rondas jugadas": encabezado plegable + tabla real. Una columna por jugador en orden de silla,
 * una fila por ronda (la más nueva arriba). Cada celda muestra lo que sumó y, debajo, el total
 * corrido. Estados de celda: afuera (copa llena), volvió (basto + puntaje de vuelta), repartió
 * (espada en la esquina) y "no jugaba" (punto).
 */
@Composable
fun Libreta(
    state: GameState,
    abierta: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val giro by animateFloatAsState(if (abierta) 180f else 0f, Motion.quick(), label = "desplegar")
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable(role = Role.Button, onClick = onToggle)
                .heightIn(min = Medida.botonPrincipal)
                .testTag(TestTags.HISTORY_TOGGLE)
                .semantics {
                    heading()
                    stateDescription = if (abierta) Textos.ABIERTO else Textos.CERRADO
                }
                .padding(horizontal = Espacio.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = Textos.rondasJugadas(state.rounds.size),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                painter = painterResource(R.drawable.ic_desplegar),
                contentDescription = null,
                modifier = Modifier.rotate(giro),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (abierta) {
            TablaDeRondas(state)
        }
    }
}

@Composable
private fun TablaDeRondas(state: GameState) {
    val totales = remember(state.rounds, state.players) { GameEngine.totalsAfterEachRound(state) }
    val escala = LocalVentana.current.escalaLetra
    val horizontal = rememberScrollState()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        BoxWithConstraints {
            val jugadores = state.players.size.coerceAtLeast(1)
            val disponible = maxWidth - anchoDeMargen()
            val minima = ColumnaMinima * escala
            val scrollea = disponible / jugadores < minima
            val columna = if (scrollea) minima else disponible / jugadores
            Column {
                // Encabezado: nombres en orden de silla.
                FilaDeTabla(
                    scrollea = scrollea,
                    horizontal = horizontal,
                    margen = {
                        Text(
                            text = Textos.LIBRETA_MARGEN,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    },
                ) {
                    state.players.forEach { p ->
                        Box(
                            modifier = Modifier
                                .width(columna)
                                .heightIn(min = AltoFila)
                                .padding(horizontal = Espacio.xxs)
                                .semantics { contentDescription = p.name },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = p.name,
                                modifier = Modifier.clearAndSetSemantics { },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                state.rounds.indices.reversed().forEach { i ->
                    val ronda = state.rounds[i]
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilaDeTabla(
                        scrollea = scrollea,
                        horizontal = horizontal,
                        modifier = Modifier
                            .testTag(TestTags.historyRound(ronda.n))
                            .semantics(mergeDescendants = true) {
                                contentDescription = Textos.rondaHablada(state, i, totales[i])
                            },
                        margen = {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = ronda.n.toString(),
                                    style = MaterialTheme.typography.labelLarge.tabular(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = GameEngine.formatDuration(ronda.durationMs),
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        },
                    ) {
                        state.players.forEach { p ->
                            Celda(ronda = ronda, playerId = p.id, total = totales[i][p.id], ancho = columna)
                        }
                    }
                }
            }
        }
    }
}

/** Una fila: margen fijo + columnas (con un scroll horizontal COMPARTIDO si no entran). */
@Composable
private fun FilaDeTabla(
    scrollea: Boolean,
    horizontal: ScrollState,
    modifier: Modifier = Modifier,
    margen: @Composable () -> Unit,
    columnas: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(anchoDeMargen())
                .heightIn(min = AltoFila)
                .padding(start = Espacio.md),
            contentAlignment = Alignment.CenterStart,
        ) { margen() }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .then(if (scrollea) Modifier.horizontalScroll(horizontal) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) { columnas() }
    }
}

@Composable
private fun Celda(ronda: Round, playerId: String, total: Int?, ancho: Dp) {
    val scheme = MaterialTheme.colorScheme
    val antes = ronda.before.firstOrNull { it.id == playerId }
    val jugaba = antes?.status == PlayerStatus.ACTIVE
    val volvio = ronda.reentries.containsKey(playerId)
    val afuera = playerId in ronda.outs
    val repartio = ronda.dealerId == playerId

    val fondo: Color
    val tinta: Color
    val tintaSuave: Color
    when {
        afuera -> {
            fondo = scheme.errorContainer; tinta = scheme.onErrorContainer; tintaSuave = scheme.onErrorContainer
        }
        volvio -> {
            fondo = scheme.tertiaryContainer; tinta = scheme.onTertiaryContainer; tintaSuave = scheme.onTertiaryContainer
        }
        else -> {
            fondo = Color.Transparent; tinta = scheme.onSurface; tintaSuave = scheme.onSurfaceVariant
        }
    }

    Box(
        modifier = Modifier
            .width(ancho)
            .fillMaxHeight()
            .heightIn(min = AltoFila)
            .padding(horizontal = 1.dp, vertical = 2.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(fondo),
        contentAlignment = Alignment.Center,
    ) {
        if (!jugaba) {
            // Ya no jugaba esta ronda.
            Box(
                Modifier
                    .size(Espacio.xxs)
                    .clip(CircleShape)
                    .background(scheme.outline),
            )
            return@Box
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Quien repartió lleva la espada pegada a su número (y un hueco igual del otro lado,
            // para que la cifra siga alineada con el resto de la columna).
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (repartio) {
                    Glifo(
                        palo = Palo.ESPADA,
                        tint = if (afuera || volvio) tinta else scheme.secondary,
                        size = Medida.glifoMinimo.conLetra(),
                    )
                }
                Text(
                    text = Puntos.delta(ronda.scores[playerId] ?: 0),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = tinta,
                    maxLines = 1,
                )
                if (repartio) Spacer(Modifier.width(Medida.glifoMinimo.conLetra()))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (afuera) Glifo(Palo.COPA_LLENA, tint = tintaSuave, size = Medida.glifoMinimo.conLetra())
                if (volvio) Glifo(Palo.BASTO, tint = tintaSuave, size = Medida.glifoMinimo.conLetra())
                if (total != null) {
                    Text(
                        text = Puntos.total(total),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = tintaSuave,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Separación estándar entre bloques del pie del scroll. */
@Composable
fun AireDeSeccion() {
    Spacer(Modifier.height(Espacio.lg))
}
