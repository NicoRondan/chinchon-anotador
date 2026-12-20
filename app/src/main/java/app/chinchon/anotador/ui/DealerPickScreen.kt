package app.chinchon.anotador.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.chinchon.anotador.R
import app.chinchon.anotador.core.Player
import app.chinchon.anotador.ui.components.BotonIcono
import app.chinchon.anotador.ui.components.ColumnaContenido
import app.chinchon.anotador.ui.components.Glifo
import app.chinchon.anotador.ui.components.LocalVentana
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.components.PantallaBase
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.tabular

/**
 * Quién reparte la primera ronda (al empezar y después de una revancha). Un toque elige y empieza:
 * sin "elegir y confirmar", para no agregarle un toque a cada partida.
 */
@Composable
fun DealerPickScreen(
    players: List<Player>,
    onPick: (String) -> Unit,
    onExit: () -> Unit,
) {
    val ventana = LocalVentana.current
    PantallaBase(
        modifier = Modifier.testTag(TestTags.DEALER_SCREEN),
        encabezado = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Row(
                    modifier = Modifier
                        .widthIn(max = Medida.anchoContenido)
                        .fillMaxWidth()
                        .heightIn(min = Medida.botonPrincipal)
                        .padding(horizontal = Espacio.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BotonIcono(
                        icon = R.drawable.ic_volver,
                        descripcion = Textos.REPARTO_VOLVER,
                        onClick = onExit,
                        modifier = Modifier.testTag(TestTags.DEALER_EXIT),
                    )
                }
            }
        },
    ) {
        ColumnaContenido {
            Spacer(Modifier.height(Espacio.xs))
            Text(
                text = Textos.REPARTO_TITULO,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Espacio.xxs))
            Text(
                text = Textos.REPARTO_AYUDA,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Espacio.md))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column {
                    players.forEachIndexed { index, player ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button, onClick = { onPick(player.id) })
                                .heightIn(min = if (ventana.compacta) Medida.botonPrincipal else 64.dp)
                                .testTag(TestTags.dealerOption(player.id))
                                .semantics { contentDescription = Textos.reparte(player.name) }
                                .padding(horizontal = Espacio.md, vertical = Espacio.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    modifier = Modifier.clearAndSetSemantics { },
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Spacer(Modifier.width(Espacio.sm))
                            Text(
                                text = player.name,
                                modifier = Modifier
                                    .weight(1f)
                                    .clearAndSetSemantics { },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(Espacio.sm))
                            Glifo(Palo.ESPADA, tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(Espacio.lg))
        }
    }
}
