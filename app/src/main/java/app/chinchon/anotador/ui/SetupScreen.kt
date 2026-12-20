package app.chinchon.anotador.ui

import app.chinchon.anotador.ui.components.conLetra
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import app.chinchon.anotador.R
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.ui.components.BarraInferior
import app.chinchon.anotador.ui.components.BotonPrincipal
import app.chinchon.anotador.ui.components.BotonTonal
import app.chinchon.anotador.ui.components.ColumnaContenido
import app.chinchon.anotador.ui.components.Glifo
import app.chinchon.anotador.ui.components.Marca
import app.chinchon.anotador.ui.components.Palo
import app.chinchon.anotador.ui.components.PantallaBase
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida
import app.chinchon.anotador.ui.theme.tabular

/** Mismo recorte que el motor (20 unidades UTF-16, sin partir un emoji al medio). */
private fun limitName(name: String): String {
    val max = GameEngine.MAX_NAME_LENGTH
    if (name.length <= max) return name
    val cut = name.substring(0, max)
    return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
}

/**
 * Pantalla inicial: quiénes juegan, en el orden de las sillas.
 *
 * Los textos de los campos se guardan acá (estado de Compose, sincrónico, para que el teclado
 * nunca pierda una tecla) y cada cambio se replica en el estado persistido por los callbacks.
 * La acción principal vive en la barra inferior y sube con el teclado del sistema.
 */
@Composable
fun SetupScreen(
    initialNames: List<String>,
    error: String?,
    onNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onStart: () -> Unit,
) {
    val names = remember { mutableStateListOf<String>().also { it.addAll(initialNames) } }
    val focusRequesters = remember { List(GameEngine.MAX_PLAYERS) { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val haptico = rememberHaptico()
    // Fila recién agregada que tiene que tomar el foco (cuando ya esté compuesta).
    var focoPendiente by remember { mutableIntStateOf(-1) }

    val agregar: (Boolean) -> Unit = { conFoco ->
        if (names.size < GameEngine.MAX_PLAYERS) {
            names.add("")
            onAddPlayer()
            haptico(Haptico.TIC)
            if (conFoco) focoPendiente = names.lastIndex
        }
    }
    LaunchedEffect(focoPendiente, names.size) {
        if (focoPendiente in names.indices) {
            runCatching { focusRequesters[focoPendiente].requestFocus() }
            focoPendiente = -1
        }
    }
    LaunchedEffect(error) { if (!error.isNullOrEmpty()) haptico(Haptico.RECHAZO) }

    PantallaBase(
        modifier = Modifier.testTag(TestTags.SETUP_SCREEN),
        barraInferior = {
            BarraInferior {
                BotonPrincipal(
                    text = Textos.SETUP_EMPEZAR,
                    onClick = {
                        focusManager.clearFocus()
                        onStart()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(TestTags.SETUP_START),
                )
            }
        },
    ) {
        ColumnaContenido {
            Spacer(Modifier.height(Espacio.lg))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Marca(size = Medida.marcaChica)
                Spacer(Modifier.width(Espacio.sm))
                Text(
                    text = Textos.MARCA,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(Espacio.lg))
            Text(
                text = Textos.SETUP_TITULO,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Espacio.xxs))
            Text(
                text = Textos.SETUP_AYUDA,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Espacio.md))

            Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                names.forEachIndexed { index, name ->
                    val esUltimo = index == names.lastIndex
                    val puedeAgregar = esUltimo && name.isNotBlank() && names.size < GameEngine.MAX_PLAYERS
                    val alLimite = name.length >= GameEngine.MAX_NAME_LENGTH
                    OutlinedTextField(
                        value = name,
                        onValueChange = { typed ->
                            val limited = limitName(typed)
                            if (index < names.size) {
                                names[index] = limited
                                onNameChange(index, limited)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequesters[index])
                            .testTag(TestTags.setupName(index)),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        placeholder = { Text(Textos.SETUP_MARCADOR, maxLines = 1) },
                        leadingIcon = {
                            // Número de silla: decorativo, el lector lo recibe en la descripción del campo.
                            Text(
                                text = (index + 1).toString(),
                                modifier = Modifier.clearAndSetSemantics { },
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        trailingIcon = if (names.size > GameEngine.MIN_PLAYERS) {
                            {
                                IconButton(
                                    onClick = {
                                        if (names.size > GameEngine.MIN_PLAYERS && index < names.size) {
                                            names.removeAt(index)
                                            onRemovePlayer(index)
                                            haptico(Haptico.TIC)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(Medida.toque)
                                        .testTag(TestTags.setupRemove(index)),
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_quitar),
                                        contentDescription = Textos.quitarJugador(index, name),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        supportingText = if (alLimite) {
                            { Text(Textos.SETUP_LIMITE) }
                        } else {
                            null
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Text,
                            imeAction = if (!esUltimo || puedeAgregar) ImeAction.Next else ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                // En el último campo con texto, "Siguiente" agrega una silla y le da foco.
                                if (index + 1 < names.size) focusRequesters[index + 1].requestFocus() else agregar(true)
                            },
                            onDone = { focusManager.clearFocus() },
                        ),
                    )
                }
            }

            if (names.size < GameEngine.MAX_PLAYERS) {
                Spacer(Modifier.height(Espacio.sm))
                BotonTonal(
                    text = Textos.SETUP_AGREGAR,
                    onClick = { agregar(false) },
                    modifier = Modifier.testTag(TestTags.SETUP_ADD),
                    icon = R.drawable.ic_agregar,
                )
            }

            if (!error.isNullOrEmpty()) {
                Spacer(Modifier.height(Espacio.sm))
                Row(
                    modifier = Modifier
                        .testTag(TestTags.SETUP_ERROR)
                        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
                ) {
                    Glifo(Palo.COPA, tint = MaterialTheme.colorScheme.error, size = Medida.glifoChico.conLetra())
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Spacer(Modifier.height(Espacio.xl))
            Text(
                text = Textos.REGLAS_TITULO,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(Espacio.xxs))
            Text(
                text = Textos.REGLAS,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Espacio.lg))
        }
    }
}
