package app.chinchon.anotador.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.chinchon.anotador.GameViewModel
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.PendingReentry
import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.core.Player
import app.chinchon.anotador.ui.components.CapaModal
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.TipoModal
import app.chinchon.anotador.ui.components.Ventana
import app.chinchon.anotador.ui.game.BorradorRonda
import app.chinchon.anotador.ui.game.GameScreen
import app.chinchon.anotador.ui.theme.LocalReduceMotion
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.animacionesApagadas

/** Las cuatro pantallas. Sale del estado, como `render()` en el anotador original. */
private enum class Pantalla { JUGADORES, REPARTO, PARTIDA, FINAL }

/** `!state.dealerId` en JS: null o vacío = todavía no se eligió quién reparte. */
private val GameState.hayReparto: Boolean get() = !dealerId.isNullOrEmpty()

private fun pantallaDe(s: GameState): Pantalla = when {
    s.phase == Phase.SETUP -> Pantalla.JUGADORES
    s.phase == Phase.FINISHED -> Pantalla.FINAL
    !s.hayReparto -> Pantalla.REPARTO
    else -> Pantalla.PARTIDA
}

/** Lo último que mostró cada modal: su contenido sigue dibujado mientras dura la salida. */
private class MemoriaDeModales {
    var hoja: DatosDeHoja? = null
    var terminada: Boolean = false
}

private class DatosDeHoja(val pending: PendingReentry, val players: List<Player>, val stateKey: Int)

/** Para detectar qué cambió entre un estado y el siguiente (háptica, región viva, momento del ganador). */
private class Rastro(var estado: GameState) {
    var celebrar: Boolean = false
}

/**
 * Raíz de la UI: elige la pantalla según el estado, superpone los modales (en la misma
 * composición), guarda el borrador de la ronda en curso y reparte háptica y anuncios según el
 * RESULTADO que devuelve el motor.
 */
@Composable
fun ChinchonApp(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val setupError by viewModel.setupError.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val haptico = rememberHaptico()

    // "Quitar animaciones" del sistema; se vuelve a leer cada vez que la app vuelve al frente.
    var reduceMotion by remember { mutableStateOf(animacionesApagadas(context)) }
    LifecycleResumeEffect(context) {
        reduceMotion = animacionesApagadas(context)
        onPauseOrDispose { }
    }

    // `confirmAsk` del original: sólo existe la confirmación de "nueva partida".
    var confirmNewGame by rememberSaveable { mutableStateOf(false) }

    // Borrador de la ronda en curso. Vale sólo para la ronda `rounds.size + 1`: al sumarse o
    // deshacerse una ronda deja de coincidir y se descarta solo. "Corregir" lo siembra con los
    // puntos de la ronda que deshace.
    val rondaActual = state.rounds.size + 1
    val borradorState = rememberSaveable(stateSaver = BorradorRonda.Saver) {
        mutableStateOf(BorradorRonda(ronda = rondaActual))
    }
    var borradorGuardado by borradorState
    val borrador = borradorGuardado.takeIf { it.ronda == rondaActual } ?: BorradorRonda(ronda = rondaActual)
    // Las ediciones parten SIEMPRE del valor vigente del estado (no del capturado en la última
    // composición): dos teclas dentro del mismo cuadro no se pisan. Devuelve si hubo cambio.
    val editarBorrador: ((BorradorRonda) -> BorradorRonda) -> Boolean = remember(rondaActual) {
        { cambio ->
            val actual = borradorState.value.takeIf { it.ronda == rondaActual } ?: BorradorRonda(ronda = rondaActual)
            val next = cambio(actual)
            if (next !== actual) borradorState.value = next
            next !== actual
        }
    }

    val pantalla = pantallaDe(state)
    val pending = state.pending
    val showReentry = pantalla == Pantalla.PARTIDA && pending != null
    val showConfirm = confirmNewGame && state.phase != Phase.SETUP
    val modalOpen = showReentry || showConfirm
    val tecladoAbierto = pantalla == Pantalla.PARTIDA && borrador.abierto

    val descartarBorrador = { borradorGuardado = BorradorRonda(ronda = 0) }
    val nuevaPartida = {
        descartarBorrador()
        viewModel.newGame()
    }
    val requestNewGame: () -> Unit = {
        if (GameEngine.needsNewGameConfirmation(state)) {
            focusManager.clearFocus()
            confirmNewGame = true
        } else {
            nuevaPartida()
        }
    }
    // Corregir = deshacer la última ronda y reabrir la carga con esos puntos ya puestos.
    val corregir: () -> Unit = {
        state.rounds.lastOrNull()?.let { ultima ->
            borradorGuardado = BorradorRonda.desdeRonda(ultima)
            viewModel.undo()
        }
    }

    // Qué cambió: háptico elegido DESPUÉS del resultado del motor, anuncio para el lector de
    // pantalla y bandera del momento del ganador.
    val rastro = remember { Rastro(state) }
    var ultimoHecho by remember { mutableStateOf("") }
    if (rastro.estado.phase != state.phase) {
        rastro.celebrar = rastro.estado.phase == Phase.PLAYING && state.phase == Phase.FINISHED
    }
    LaunchedEffect(state) {
        val antes = rastro.estado
        if (antes === state) return@LaunchedEffect
        rastro.estado = state
        when {
            antes.phase == Phase.PLAYING && state.phase == Phase.FINISHED -> haptico(Haptico.GANADOR)
            state.pending != null && antes.pending == null -> haptico(Haptico.RECHAZO)
            state.rounds.size > antes.rounds.size -> haptico(Haptico.CONFIRMAR)
            state.rounds.size < antes.rounds.size -> haptico(Haptico.TIC)
            antes.phase == Phase.SETUP && state.phase == Phase.PLAYING -> haptico(Haptico.CONFIRMAR)
            state.phase == Phase.PLAYING && !antes.hayReparto && state.hayReparto -> haptico(Haptico.CONFIRMAR)
        }
        Textos.anuncio(antes, state)?.let { ultimoHecho = it }
    }

    // Mientras se juega, la pantalla no se apaga (el celular queda apoyado en la mesa).
    KeepScreenOn(enabled = pantalla == Pantalla.PARTIDA)

    val memoria = remember { MemoriaDeModales() }
    if (showReentry && pending != null) memoria.hoja = DatosDeHoja(pending, state.players, state.rounds.size)
    if (showConfirm) memoria.terminada = state.phase == Phase.FINISHED

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val ventana = Ventana(ancho = maxWidth, alto = maxHeight, escalaLetra = LocalDensity.current.fontScale)
            CompositionLocalProvider(LocalVentana provides ventana) {
                AnimatedContent(
                    targetState = state,
                    modifier = Modifier
                        .fillMaxSize()
                        // Con un modal abierto, el fondo sale del árbol de accesibilidad.
                        .then(if (modalOpen) Modifier.clearAndSetSemantics { } else Modifier),
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            // Fade-through de Material: sale 90 ms, entra 210 ms con 90 ms de retardo.
                            fadeIn(tween(Motion.FadeIn, delayMillis = Motion.FadeOut)) togetherWith
                                fadeOut(tween(Motion.FadeOut))
                        }
                    },
                    contentKey = { pantallaDe(it) },
                    label = "pantalla",
                ) { s ->
                    // La pantalla que sale sigue dibujando SU estado, sin semántica.
                    val saliendo = pantallaDe(s) != pantalla
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (saliendo) Modifier.clearAndSetSemantics { } else Modifier),
                    ) {
                        when (pantallaDe(s)) {
                            Pantalla.JUGADORES -> SetupScreen(
                                initialNames = s.setupNames,
                                error = setupError,
                                onNameChange = viewModel::setSetupName,
                                onAddPlayer = viewModel::addSetupPlayer,
                                onRemovePlayer = viewModel::removeSetupPlayer,
                                onStart = viewModel::startGame,
                            )

                            Pantalla.FINAL -> FinishedScreen(
                                state = s,
                                celebrar = rastro.celebrar,
                                onRematch = {
                                    descartarBorrador()
                                    viewModel.rematch()
                                },
                                onNewGame = requestNewGame,
                                onCorregir = corregir,
                            )

                            Pantalla.REPARTO -> DealerPickScreen(
                                players = s.players,
                                onPick = viewModel::chooseFirstDealer,
                                onExit = requestNewGame,
                            )

                            Pantalla.PARTIDA -> GameScreen(
                                state = s,
                                borrador = borrador,
                                editar = editarBorrador,
                                onSumar = viewModel::applyRound,
                                onCorregir = corregir,
                                onNuevaPartida = requestNewGame,
                            )
                        }
                    }
                }

                CapaModal(visible = showReentry, tipo = TipoModal.HOJA) {
                    memoria.hoja?.let { hoja ->
                        ReentrySheet(
                            pending = hoja.pending,
                            players = hoja.players,
                            stateKey = hoja.stateKey,
                            onCancel = viewModel::cancelPending,
                            onConfirm = viewModel::confirmReentry,
                        )
                    }
                }

                CapaModal(
                    visible = showConfirm,
                    tipo = TipoModal.DIALOGO,
                    onTocarVelo = { confirmNewGame = false },
                ) {
                    ConfirmDialog(
                        terminada = memoria.terminada,
                        onCancel = { confirmNewGame = false },
                        onConfirm = {
                            confirmNewGame = false
                            nuevaPartida()
                        },
                    )
                }

                // Región viva (invisible): el último hecho de la partida para el lector de pantalla.
                if (ultimoHecho.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(1.dp)
                            .semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = ultimoHecho
                            },
                    )
                }
            }
        }
    }

    // Botón Atrás del sistema. El último BackHandler habilitado es el que gana.
    BackHandler(enabled = pantalla == Pantalla.REPARTO && !modalOpen) { requestNewGame() }
    BackHandler(enabled = tecladoAbierto && !modalOpen) { editarBorrador { it.cerrar() } }
    BackHandler(enabled = showReentry) { viewModel.cancelPending() }
    BackHandler(enabled = showConfirm) { confirmNewGame = false }
}

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}
