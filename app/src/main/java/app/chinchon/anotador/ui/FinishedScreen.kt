package app.chinchon.anotador.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import app.chinchon.anotador.R
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.PlayerStatus
import app.chinchon.anotador.ui.components.AireDeSeccion
import app.chinchon.anotador.ui.components.BarraInferior
import app.chinchon.anotador.ui.components.BotonContorno
import app.chinchon.anotador.ui.components.BotonPrincipal
import app.chinchon.anotador.ui.components.BotonTonal
import app.chinchon.anotador.ui.components.BotonTonalIcono
import app.chinchon.anotador.ui.components.ColumnaContenido
import app.chinchon.anotador.ui.components.Glifo
import app.chinchon.anotador.ui.components.Libreta
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.Marca
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.components.PantallaBase
import app.chinchon.anotador.ui.theme.ChinchonTheme
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.LocalReduceMotion
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.tabular
import kotlinx.coroutines.launch

/** A partir de este largo el nombre del ganador baja un escalón tipográfico. */
private const val NOMBRE_LARGO = 14

/**
 * Pantalla final. El único uso "comprometido" del color en toda la app: el campo del ganador, una
 * banda de oro a sangre con la marca. Debajo, posiciones y la libreta; abajo, Corregir + Revancha.
 *
 * @param celebrar la composición vio pasar la partida de jugando a terminada: se anima el momento
 * del ganador UNA vez (no al abrir una partida ya terminada, ni al rotar).
 */
@Composable
fun FinishedScreen(
    state: GameState,
    celebrar: Boolean,
    onRematch: () -> Unit,
    onNewGame: () -> Unit,
    onCorregir: () -> Unit,
) {
    val ventana = LocalVentana.current
    val winner = GameEngine.winnerOf(state) ?: return
    val standings = remember(state.players, state.winnerId) { GameEngine.standings(state) }
    val afueraEn = remember(state.players, state.rounds) { GameEngine.eliminationRounds(state) }
    var libretaAbierta by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()

    PantallaBase(
        modifier = Modifier.testTag(TestTags.FINISHED_SCREEN),
        bajoLaBarraDeEstado = true,
        scroll = scroll,
        barraInferior = {
            BarraInferior {
                if (ventana.compacta) {
                    BotonTonalIcono(
                        icon = R.drawable.ic_deshacer,
                        descripcion = Textos.CORREGIR_FINAL_DESC,
                        onClick = onCorregir,
                        modifier = Modifier.testTag(TestTags.FINISHED_UNDO),
                    )
                } else {
                    BotonTonal(
                        text = Textos.CORREGIR,
                        onClick = onCorregir,
                        modifier = Modifier.testTag(TestTags.FINISHED_UNDO),
                        icon = R.drawable.ic_deshacer,
                        alto = Medida.botonPrincipal,
                        descripcion = Textos.CORREGIR_FINAL_DESC,
                    )
                }
                BotonPrincipal(
                    text = Textos.REVANCHA,
                    onClick = onRematch,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(TestTags.FINISHED_REMATCH),
                )
            }
        },
    ) {
        CampoDelGanador(
            nombre = winner.name,
            datos = Textos.datosDelGanador(
                puntos = winner.total,
                rondas = state.rounds.size,
                duracion = GameEngine.formatDuration(GameEngine.totalElapsedMs(state, state.finishedAt ?: 0L)),
            ),
            celebrar = celebrar,
            sobreOro = { scroll.value < it },
        )

        ColumnaContenido {
            AireDeSeccion()
            Text(
                text = Textos.POSICIONES,
                modifier = Modifier
                    .padding(start = Espacio.xxs)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Espacio.xs))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column {
                    standings.forEachIndexed { index, p ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        val gano = index == 0
                        val afuera = p.status == PlayerStatus.OUT && !gano
                        val notas = buildList {
                            if (afuera) afueraEn[p.id]?.let { add(Textos.afueraEnLaRonda(it)) }
                            if (p.reenganches > 0) add(Textos.volvioNota(p.reenganches))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = Medida.botonPrincipal)
                                .testTag(TestTags.standing(index + 1))
                                .semantics(mergeDescendants = true) { }
                                .padding(horizontal = Espacio.md, vertical = Espacio.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                modifier = Modifier.widthIn(min = Espacio.md),
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(Espacio.xs))
                            when {
                                gano -> Glifo(Palo.ORO, tint = ChinchonTheme.colors.oroTinta, size = 20.dp)
                                afuera -> Glifo(Palo.COPA_LLENA, tint = MaterialTheme.colorScheme.error, size = 20.dp)
                                else -> Spacer(Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(Espacio.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = if (ventana.apilada) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (notas.isNotEmpty()) {
                                    Text(
                                        text = notas.joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Spacer(Modifier.width(Espacio.sm))
                            Text(
                                text = Puntos.total(p.total),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (gano) ChinchonTheme.colors.oroTinta else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (state.rounds.isNotEmpty()) {
                AireDeSeccion()
                Libreta(state = state, abierta = libretaAbierta, onToggle = { libretaAbierta = !libretaAbierta })
            }
            AireDeSeccion()
            BotonContorno(
                text = Textos.NUEVA_PARTIDA,
                onClick = onNewGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestTags.FINISHED_NEW),
            )
            Spacer(Modifier.height(Espacio.md))
        }
    }
}

/**
 * Banda a sangre (de borde a borde, bajo la barra de estado) rellena de oro: la marca, "Ganó", el
 * nombre y la línea de datos, todo en `onOro`. En el Anverso lleva el filete de imprenta al pie.
 */
@Composable
private fun CampoDelGanador(nombre: String, datos: String, celebrar: Boolean, sobreOro: (Int) -> Boolean) {
    val colors = ChinchonTheme.colors
    val reduce = LocalReduceMotion.current

    // El momento autoral, una sola vez: la marca escala 0.85 → 1 y aparece; el nombre sube 16 dp 80 ms después.
    var yaCelebro by rememberSaveable { mutableStateOf(false) }
    val animar = celebrar && !yaCelebro && !reduce
    val marca = remember { Animatable(if (animar) 0f else 1f) }
    val texto = remember { Animatable(if (animar) 0f else 1f) }
    LaunchedEffect(Unit) {
        yaCelebro = true
        if (marca.value < 1f) {
            launch { marca.animateTo(1f, tween(Motion.Focal, easing = Motion.Enter)) }
            launch { texto.animateTo(1f, tween(Motion.Focal, delayMillis = 80, easing = Motion.Enter)) }
        }
    }

    // Íconos oscuros en la barra de estado mientras el campo de oro está debajo de ella.
    var altoPx by remember { mutableIntStateOf(0) }
    val bajoLaBarra by remember { derivedStateOf { sobreOro((altoPx / 2).coerceAtLeast(1)) } }
    IconosDeBarraOscuros(activo = bajoLaBarra)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.oro)
            .onSizeChanged { altoPx = it.height },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = Espacio.lg, vertical = Espacio.lg)
                .semantics(mergeDescendants = true) { },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Marca(
                size = Medida.marcaGrande,
                modifier = Modifier.graphicsLayer {
                    val s = 0.85f + 0.15f * marca.value
                    scaleX = s
                    scaleY = s
                    alpha = marca.value
                },
            )
            Spacer(Modifier.height(Espacio.sm))
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = texto.value
                    translationY = (1f - texto.value) * Espacio.md.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = Textos.GANO, style = MaterialTheme.typography.titleMedium, color = colors.onOro)
                Text(
                    text = nombre,
                    modifier = Modifier.testTag(TestTags.WINNER_NAME),
                    style = if (nombre.length > NOMBRE_LARGO) {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.headlineLarge
                    },
                    color = colors.onOro,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Espacio.xxs))
                Text(
                    text = datos,
                    style = MaterialTheme.typography.bodyLarge.tabular(),
                    color = colors.onOro,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (colors.keyline != Color.Transparent) {
            HorizontalDivider(thickness = Medida.filete, color = colors.keyline)
        }
    }
}

/**
 * El campo de oro queda debajo de la barra de estado: mientras esté ahí, los íconos del sistema
 * van oscuros (también en el esquema oscuro). Al irse, vuelven al estilo automático del tema.
 */
@Composable
private fun IconosDeBarraOscuros(activo: Boolean) {
    val view = LocalView.current
    val oscuro = isSystemInDarkTheme()
    DisposableEffect(view, activo, oscuro) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = activo || !oscuro
        onDispose { controller?.isAppearanceLightStatusBars = !oscuro }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
