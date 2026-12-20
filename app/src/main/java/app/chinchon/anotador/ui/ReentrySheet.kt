package app.chinchon.anotador.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import app.chinchon.anotador.core.PendingReentry
import app.chinchon.anotador.core.Player
import app.chinchon.anotador.ui.components.BotonPrincipal
import app.chinchon.anotador.ui.components.BotonTexto
import app.chinchon.anotador.ui.components.Hoja
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.PalabraDeEstado
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.tabular

private val DecisionsSaver: Saver<Map<String, Boolean>, HashMap<String, Boolean>> = Saver(
    save = { HashMap(it) },
    restore = { it.toMap() },
)

/**
 * Hoja de reenganche: alguien se pasó de 100 y quedan al menos dos en juego. Para cada pasado hay
 * que elegir "Se engancha" (vuelve con el puntaje más alto en juego) o "Queda afuera". Nada viene
 * preelegido; "Confirmar ronda" se habilita cuando todos tienen elección, y mientras tanto una
 * línea dice para quién falta.
 *
 * Las elecciones sobreviven a recrear la Activity (estado de instancia) pero no se persisten:
 * tras matar el proceso se vuelve a preguntar.
 */
@Composable
fun ReentrySheet(
    pending: PendingReentry,
    players: List<Player>,
    stateKey: Int,
    onCancel: () -> Unit,
    onConfirm: (Map<String, Boolean>) -> Unit,
) {
    val haptico = rememberHaptico()
    val pendingKey = "$stateKey|${pending.target}|${pending.bustees.joinToString(",")}"
    var decisions by rememberSaveable(pendingKey, stateSaver = DecisionsSaver) {
        mutableStateOf(emptyMap<String, Boolean>())
    }
    val pasados = pending.bustees.mapNotNull { id -> pending.working.firstOrNull { it.id == id } }
    val nombre: (String) -> String = { id -> players.firstOrNull { it.id == id }?.name.orEmpty() }
    val sinElegir = pending.bustees.filter { !decisions.containsKey(it) }
    val todos = sinElegir.isEmpty()
    val titulo = if (pasados.size == 1) Textos.sePaso(pasados[0].name) else Textos.sePasaron(pasados.size)

    Hoja(
        titulo = titulo,
        tag = TestTags.REENTRY_SHEET,
        pie = {
            BotonPrincipal(
                text = Textos.CONFIRMAR_RONDA,
                onClick = { if (todos) onConfirm(decisions) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestTags.REENTRY_CONFIRM),
                enabled = todos,
            )
            if (!todos) {
                // Por qué está deshabilitado, con palabras.
                Spacer(Modifier.height(Espacio.xxs))
                Text(
                    text = Textos.faltaElegir(sinElegir.map(nombre)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(Espacio.xxs))
            BotonTexto(
                text = Textos.CORREGIR_PUNTOS,
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestTags.REENTRY_CANCEL),
            )
        },
    ) {
        Spacer(Modifier.height(Espacio.xs))
        Text(
            text = Textos.reengancheAyuda(pending.target),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Espacio.xs))
        pasados.forEachIndexed { index, p ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(modifier = Modifier.padding(vertical = Espacio.md)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = p.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(Espacio.sm))
                    PalabraDeEstado(
                        palo = Palo.COPA,
                        texto = Textos.llegoA(p.total),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium.tabular(),
                    )
                }
                Spacer(Modifier.height(Espacio.sm))
                Eleccion(
                    playerId = p.id,
                    nombre = p.name,
                    eleccion = decisions[p.id],
                    onElegir = { seEngancha ->
                        haptico(Haptico.TIC)
                        decisions = decisions + (p.id to seEngancha)
                    },
                )
            }
        }
    }
}

/**
 * "Se engancha" | "Queda afuera". Lado a lado como control segmentado de Material 3; si no entran
 * (pantalla angosta o letra agrandada) pasan a dos filas de radio de 48 dp.
 */
@Composable
private fun Eleccion(playerId: String, nombre: String, eleccion: Boolean?, onElegir: (Boolean) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val ventana = LocalVentana.current
    val opciones = listOf(
        Opcion(true, Textos.SE_ENGANCHA, TestTags.reentryIn(playerId), scheme.tertiaryContainer, scheme.onTertiaryContainer),
        Opcion(false, Textos.QUEDA_AFUERA, TestTags.reentryOut(playerId), scheme.errorContainer, scheme.onErrorContainer),
    )
    if (ventana.angosta || ventana.letraGrande) {
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Espacio.xxs)) {
            opciones.forEach { o ->
                val elegida = eleccion == o.valor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(if (elegida) o.fondo else Color.Transparent)
                        .selectable(selected = elegida, role = Role.RadioButton, onClick = { onElegir(o.valor) })
                        .heightIn(min = Medida.toque)
                        .testTag(o.tag)
                        .semantics { contentDescription = "${o.texto}, $nombre" }
                        .padding(horizontal = Espacio.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = elegida,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = o.tinta,
                            unselectedColor = scheme.outline,
                        ),
                    )
                    Spacer(Modifier.width(Espacio.sm))
                    Text(
                        text = o.texto,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (elegida) o.tinta else scheme.onSurface,
                    )
                }
            }
        }
    } else {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            opciones.forEachIndexed { i, o ->
                SegmentedButton(
                    selected = eleccion == o.valor,
                    onClick = { onElegir(o.valor) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = i,
                        count = opciones.size,
                        baseShape = MaterialTheme.shapes.medium,
                    ),
                    modifier = Modifier
                        .heightIn(min = Medida.toque)
                        .testTag(o.tag)
                        .semantics { contentDescription = "${o.texto}, $nombre" },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = o.fondo,
                        activeContentColor = o.tinta,
                        activeBorderColor = scheme.outline,
                        inactiveContainerColor = Color.Transparent,
                        inactiveContentColor = scheme.onSurface,
                        inactiveBorderColor = scheme.outline,
                    ),
                    icon = { SegmentedButtonDefaults.Icon(active = eleccion == o.valor) },
                    label = {
                        Text(
                            text = o.texto,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                )
            }
        }
    }
}

private class Opcion(val valor: Boolean, val texto: String, val tag: String, val fondo: Color, val tinta: Color)
