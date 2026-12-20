package app.chinchon.anotador.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import app.chinchon.anotador.R
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.PlayerStatus
import app.chinchon.anotador.ui.Haptico
import app.chinchon.anotador.ui.TestTags
import app.chinchon.anotador.ui.Textos
import app.chinchon.anotador.ui.components.AireDeSeccion
import app.chinchon.anotador.ui.components.BarraInferior
import app.chinchon.anotador.ui.components.BotonContorno
import app.chinchon.anotador.ui.components.BotonPrincipal
import app.chinchon.anotador.ui.components.BotonTonal
import app.chinchon.anotador.ui.components.BotonTonalIcono
import app.chinchon.anotador.ui.components.ColumnaContenido
import app.chinchon.anotador.ui.components.Libreta
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.PantallaBase
import app.chinchon.anotador.ui.rememberHaptico
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.LocalReduceMotion
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.Radio

/**
 * La pantalla que importa: una sola superficie en orden de silla con dos estados.
 *
 *  - **Mesa** (leer): tablero, libreta plegable, y abajo `[Corregir] [Cargar ronda N]`.
 *  - **Carga** (anotar): cada fila en juego muestra su casillero y la previsualización
 *    ("queda en 99" / "se pasa: 107") y la barra inferior se reemplaza por el teclado de puntos.
 *
 * El borrador ([BorradorRonda]) vive arriba, en `ChinchonApp`, para sobrevivir a la hoja de
 * reenganche, a rotar y a "Corregir". El resultado de cada ronda lo decide siempre el motor.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GameScreen(
    state: GameState,
    borrador: BorradorRonda,
    editar: ((BorradorRonda) -> BorradorRonda) -> Boolean,
    onSumar: (Map<String, Int>) -> Unit,
    onCorregir: () -> Unit,
    onNuevaPartida: () -> Unit,
) {
    val ventana = LocalVentana.current
    val reduce = LocalReduceMotion.current
    val haptico = rememberHaptico()
    var libretaAbierta by rememberSaveable { mutableStateOf(false) }

    val activos = remember(state.players) { state.players.filter { it.status == PlayerStatus.ACTIVE }.map { it.id } }
    val punteros = remember(state.players, state.rounds.size) { GameEngine.leaderIds(state) }
    val ultima = state.rounds.lastOrNull()
    val previews = remember(state, borrador.valores) {
        GameEngine.previewRound(state, borrador.puntajes(activos)).associateBy { it.playerId }
    }
    val ronda = state.rounds.size + 1
    val abierto = borrador.abierto
    val faltan = borrador.faltan(activos)

    val densidad = when {
        ventana.apilada -> Densidad.APILADA
        ventana.compacta || state.players.size > 5 || (abierto && state.players.size > 4) -> Densidad.COMPACTA
        else -> Densidad.AMPLIA
    }

    val acciones = remember(activos, editar, onSumar) {
        // El reductor devuelve el mismo borrador cuando rechaza la tecla (4.ª cifra, nada que borrar).
        fun tecla(cambio: (BorradorRonda) -> BorradorRonda) {
            haptico(if (editar(cambio)) Haptico.TECLA else Haptico.RECHAZO)
        }
        AccionesDeTeclado(
            onDigito = { d -> tecla { it.digito(d) } },
            onSigno = { tecla { it.signo() } },
            onBorrar = { tecla { it.borrar() } },
            onCerro = { tecla { it.cerro(activos) } },
            onChinchon = { tecla { it.chinchon(activos) } },
            onSiguiente = {
                haptico(Haptico.TECLA)
                editar { it.siguiente(activos) }
            },
            onSumar = {
                // Se lee el borrador vigente (sin modificarlo) para sumar exactamente lo que está cargado.
                editar { actual ->
                    if (actual.completo(activos)) onSumar(actual.puntajes(activos))
                    actual
                }
            },
            onCerrar = { editar { it.cerrar() } },
        )
    }

    PantallaBase(
        modifier = Modifier.testTag(TestTags.GAME_SCREEN),
        encabezado = { EncabezadoPartida(state) },
        barraInferior = {
            AnimatedContent(
                targetState = abierto,
                transitionSpec = {
                    val cambio = when {
                        reduce -> EnterTransition.None togetherWith ExitTransition.None
                        // El teclado entra deslizando desde abajo; la barra se va con un fundido corto.
                        targetState -> slideInVertically(tween(Motion.Standard, easing = Motion.Enter)) { it } togetherWith
                            fadeOut(tween(Motion.FadeOut))
                        else -> fadeIn(tween(Motion.Quick, delayMillis = Motion.FadeOut)) togetherWith
                            slideOutVertically(tween(Motion.Quick, easing = Motion.Exit)) { it }
                    }
                    cambio using SizeTransform(clip = false) { _, _ -> if (reduce) snap() else tween(Motion.Quick) }
                },
                label = "barra o teclado",
            ) { cargando ->
                // Lo que está saliendo no se toca ni se lee.
                val saliendo = cargando != abierto
                val m = if (saliendo) Modifier.clearAndSetSemantics { } else Modifier
                if (cargando) {
                    TecladoPuntos(
                        nombreActivo = state.players.firstOrNull { it.id == borrador.activo }?.name.orEmpty(),
                        faltan = faltan,
                        ronda = ronda,
                        acciones = acciones,
                        modifier = m,
                    )
                } else {
                    BarraInferior(modifier = m) {
                        if (state.rounds.isNotEmpty()) {
                            val descripcion = Textos.corregirRonda(state.rounds.size)
                            if (ventana.compacta) {
                                BotonTonalIcono(
                                    icon = R.drawable.ic_deshacer,
                                    descripcion = descripcion,
                                    onClick = onCorregir,
                                    modifier = Modifier.testTag(TestTags.GAME_UNDO),
                                )
                            } else {
                                BotonTonal(
                                    text = Textos.CORREGIR,
                                    onClick = onCorregir,
                                    modifier = Modifier.testTag(TestTags.GAME_UNDO),
                                    icon = R.drawable.ic_deshacer,
                                    alto = Medida.botonPrincipal,
                                    descripcion = descripcion,
                                )
                            }
                        }
                        BotonPrincipal(
                            text = Textos.cargarRonda(ronda),
                            onClick = { editar { it.abrir(activos) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag(TestTags.ROUND_OPEN),
                        )
                    }
                }
            }
        },
    ) {
        Spacer(Modifier.height(Espacio.xxs))
        ColumnaContenido {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column {
                    state.players.forEachIndexed { index, p ->
                        val afuera = p.status == PlayerStatus.OUT
                        val fila = FilaUi(
                            id = p.id,
                            nombre = p.name,
                            silla = index,
                            total = p.total,
                            afuera = afuera,
                            puntero = p.id in punteros,
                            reparte = p.id == state.dealerId,
                            reenganches = p.reenganches,
                            ultima = ultima?.scores?.get(p.id)
                                ?.takeIf { ultima.before.any { b -> b.id == p.id && b.status == PlayerStatus.ACTIVE } },
                        )
                        val activa = abierto && borrador.activo == p.id
                        val requester = remember { BringIntoViewRequester() }
                        // La tabla sigue al jugador que se está cargando.
                        LaunchedEffect(activa) { if (activa) requester.bringIntoView() }
                        FilaJugador(
                            fila = fila,
                            densidad = densidad,
                            forma = formaDeFila(index, state.players.size),
                            carga = if (abierto && !afuera) {
                                CargaDeFila(
                                    valor = borrador.valor(p.id),
                                    activa = activa,
                                    preview = previews[p.id],
                                    onEscribir = { texto -> editar { it.escribir(p.id, texto) } },
                                    onInsertar = { texto -> editar { it.escribir(p.id, it.valor(p.id) + texto) } },
                                    onElegir = { editar { it.elegir(p.id, activos) } },
                                )
                            } else {
                                null
                            },
                            onClick = if (afuera) null else ({ editar { it.elegir(p.id, activos) } }),
                            modifier = Modifier
                                .bringIntoViewRequester(requester)
                                .testTag(TestTags.playerCard(p.id)),
                        )
                    }
                }
            }

            if (!abierto) {
                AireDeSeccion()
                if (state.rounds.isNotEmpty()) {
                    Libreta(state = state, abierta = libretaAbierta, onToggle = { libretaAbierta = !libretaAbierta })
                    AireDeSeccion()
                }
                BotonContorno(
                    text = Textos.NUEVA_PARTIDA,
                    onClick = onNuevaPartida,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.GAME_NEW),
                )
            }
            Spacer(Modifier.height(Espacio.md))
        }
    }
}

/** La primera y la última fila siguen las esquinas de la tabla; el borde "activa" las respeta. */
private fun formaDeFila(index: Int, total: Int): Shape {
    val arriba = if (index == 0) Radio.lg else Radio.xs
    val abajo = if (index == total - 1) Radio.lg else Radio.xs
    return RoundedCornerShape(topStart = arriba, topEnd = arriba, bottomStart = abajo, bottomEnd = abajo)
}
