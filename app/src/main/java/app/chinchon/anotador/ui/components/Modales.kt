package app.chinchon.anotador.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import app.chinchon.anotador.ui.theme.ChinchonTheme
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.LocalReduceMotion
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.Motion
import app.chinchon.anotador.ui.theme.Radio

/*
 * Hoja y diálogo con anatomía y tokens de Material 3, pero compuestos DENTRO del mismo árbol (no
 * `Dialog` / `ModalBottomSheet`): así el fondo sale de la semántica mientras hay un modal y las
 * capturas y los buscadores de los tests ven una sola ventana. Velo plano, sin desenfoque; las
 * dos únicas sombras de la app son la de la hoja y la del diálogo.
 */

/** Dónde se apoya el modal. */
enum class TipoModal { HOJA, DIALOGO }

/**
 * Velo a pantalla completa + contenido animado. Con [visible] en `false` el contenido termina su
 * salida sin semántica ni toques.
 *
 * @param onTocarVelo qué hace un toque fuera del contenido; `null` = nada (hay que decidir adentro).
 */
@Composable
fun CapaModal(
    visible: Boolean,
    tipo: TipoModal,
    onTocarVelo: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val reduce = LocalReduceMotion.current
    val velo = MaterialTheme.colorScheme.scrim.copy(alpha = ChinchonTheme.colors.scrimAlpha)

    AnimatedVisibility(
        visible = visible,
        enter = if (reduce) EnterTransition.None else fadeIn(tween(Motion.Quick, easing = LinearEasing)),
        exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.Quick, easing = LinearEasing)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(velo)
                .pointerInput(onTocarVelo) { detectTapGestures { onTocarVelo?.invoke() } },
        )
    }

    val enter = when {
        reduce -> EnterTransition.None
        tipo == TipoModal.HOJA -> slideInVertically(tween(Motion.Standard, easing = Motion.Enter)) { it }
        else -> fadeIn(tween(Motion.Quick)) + scaleIn(tween(Motion.Standard, easing = Motion.Enter), initialScale = 0.92f)
    }
    val exit = when {
        reduce -> ExitTransition.None
        tipo == TipoModal.HOJA -> slideOutVertically(tween(Motion.Quick, easing = Motion.Exit)) { it }
        else -> fadeOut(tween(Motion.Quick))
    }
    AnimatedVisibility(visible = visible, enter = enter, exit = exit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (visible) Modifier else Modifier.clearAndSetSemantics { }),
            contentAlignment = if (tipo == TipoModal.HOJA) Alignment.BottomCenter else Alignment.Center,
        ) { content() }
    }
}

/**
 * Hoja inferior: título, contenido con scroll propio y pie FIJO con las acciones apiladas.
 * Alto máximo: 90 % de la ventana.
 */
@Composable
fun Hoja(
    titulo: String,
    tag: String,
    pie: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ventana = LocalVentana.current
    Surface(
        modifier = Modifier
            .widthIn(max = Medida.anchoContenido)
            .fillMaxWidth()
            .heightIn(max = ventana.alto * 0.9f)
            .testTag(tag)
            .semantics { paneTitle = titulo },
        shape = RoundedCornerShape(topStart = Radio.xl, topEnd = Radio.xl),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = Medida.sombraModal,
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            ),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(start = ventana.margenModal, end = ventana.margenModal, top = Espacio.lg),
            ) {
                Text(
                    text = titulo,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                content()
            }
            Column(
                modifier = Modifier.padding(
                    start = ventana.margenModal,
                    end = ventana.margenModal,
                    top = Espacio.sm,
                    bottom = Espacio.sm,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = pie,
            )
        }
    }
}

/** Diálogo de decisión con la anatomía de `AlertDialog`: título, cuerpo y dos botones de texto. */
@Composable
fun Dialogo(
    titulo: String,
    cuerpo: String,
    tag: String,
    botones: @Composable () -> Unit,
) {
    val ventana = LocalVentana.current
    Surface(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(Espacio.lg)
            .widthIn(min = Medida.dialogoMin, max = Medida.dialogoMax)
            .testTag(tag)
            .semantics { paneTitle = titulo },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = Medida.sombraModal,
    ) {
        Column(modifier = Modifier.padding(top = Espacio.lg, bottom = Espacio.md)) {
            Column(modifier = Modifier.padding(horizontal = Espacio.lg)) {
                Text(
                    text = titulo,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(Espacio.md))
                Text(
                    text = cuerpo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(Espacio.md))
            // Los rótulos no se parten: si no entran lado a lado, los botones se apilan.
            if (ventana.angosta || ventana.letraGrande) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Espacio.xs),
                    horizontalAlignment = Alignment.End,
                ) { botones() }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Espacio.xs),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.xs, Alignment.End),
                ) { botones() }
            }
        }
    }
}
