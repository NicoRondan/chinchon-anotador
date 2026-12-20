package app.chinchon.anotador.ui.game

import app.chinchon.anotador.ui.components.conLetra
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.chinchon.anotador.AppClock
import app.chinchon.anotador.R
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.ui.TestTags
import app.chinchon.anotador.ui.Textos
import app.chinchon.anotador.ui.components.Glifo
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.tabular
import kotlinx.coroutines.delay

/**
 * Hora actual que se refresca una vez por segundo mientras la pantalla está visible. Los relojes
 * se calculan con las marcas de tiempo del estado, así que no se desfasan si la app estuvo en
 * segundo plano. El tic se alinea con [anchor] para que el reloj de la ronda cambie justo al
 * cumplirse cada segundo.
 */
@Composable
private fun rememberTicker(anchor: Long?): State<Long> {
    val lifecycleOwner = LocalLifecycleOwner.current
    val now = remember { mutableLongStateOf(AppClock.now()) }
    LaunchedEffect(anchor, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val t = AppClock.now()
                now.longValue = t
                val phase = if (anchor != null) (((t - anchor) % 1000L) + 1000L) % 1000L else 0L
                delay(1000L - phase + 20L)
            }
        }
    }
    return now
}

/**
 * Encabezado fijo de la partida: sólo lectura. "Ronda N" y quién reparte a la izquierda; reloj de
 * ronda y de partida a la derecha. Sin cajas, sin marca, sin botones (arriba no se toca nada).
 */
@Composable
fun EncabezadoPartida(state: GameState, modifier: Modifier = Modifier) {
    val ventana = LocalVentana.current
    val now = rememberTicker(state.roundStartedAt)
    val reparte = state.players.firstOrNull { it.id == state.dealerId }?.name.orEmpty()

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = Medida.anchoContenido)
                .fillMaxWidth()
                .padding(horizontal = ventana.margen + Espacio.xxs, vertical = Espacio.sm),
            verticalArrangement = Arrangement.spacedBy(Espacio.xxs),
        ) {
            val titulo: @Composable (Modifier) -> Unit = { m ->
                Text(
                    text = Textos.ronda(state.rounds.size + 1),
                    modifier = m
                        .testTag(TestTags.GAME_ROUND_LABEL)
                        .semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
            val relojRonda: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = Textos.RELOJ_RONDA },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Espacio.xxs),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_reloj),
                        contentDescription = null,
                        modifier = Modifier.size(Medida.glifoChico.conLetra()),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Reloj(TestTags.TIMER_ROUND, MaterialTheme.typography.titleSmall, MaterialTheme.colorScheme.onSurface) {
                        GameEngine.roundElapsedMs(state, now.value)
                    }
                }
            }
            val repartidor: @Composable (Modifier) -> Unit = { m ->
                Row(
                    modifier = m.semantics(mergeDescendants = true) { },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Glifo(Palo.ESPADA, tint = MaterialTheme.colorScheme.secondary, size = Medida.glifoChico.conLetra())
                    Spacer(Modifier.width(Espacio.xxs))
                    Text(
                        text = Textos.REPARTE,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(Espacio.xxs))
                    Text(
                        text = reparte,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag(TestTags.DEALER_NAME),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val relojPartida: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = Textos.RELOJ_PARTIDA },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Espacio.xxs),
                ) {
                    Text(
                        text = Textos.PARTIDA,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Reloj(TestTags.TIMER_GAME, MaterialTheme.typography.bodySmall, MaterialTheme.colorScheme.onSurfaceVariant) {
                        GameEngine.totalElapsedMs(state, now.value)
                    }
                }
            }

            if (ventana.apilada) {
                // Letra muy grande: los relojes bajan a un tercer renglón.
                titulo(Modifier)
                repartidor(Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.md), verticalAlignment = Alignment.CenterVertically) {
                    relojRonda()
                    relojPartida()
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    titulo(Modifier.weight(1f))
                    relojRonda()
                }
                Row(verticalAlignment = Alignment.Top) {
                    repartidor(Modifier.weight(1f))
                    Spacer(Modifier.width(Espacio.sm))
                    relojPartida()
                }
            }
        }
    }
}

/**
 * Valor de reloj: texto exacto, tabular, sin animar. La hora se lee SÓLO acá adentro, así el tic
 * de cada segundo recompone este texto y nada más.
 */
@Composable
private fun Reloj(tag: String, style: TextStyle, color: androidx.compose.ui.graphics.Color, ms: () -> Long) {
    Text(
        text = GameEngine.formatDuration(ms()),
        modifier = Modifier.testTag(tag),
        style = style.tabular(),
        color = color,
        maxLines = 1,
        softWrap = false,
    )
}
