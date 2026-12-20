package app.chinchon.anotador.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import app.chinchon.anotador.ui.components.BotonTexto
import app.chinchon.anotador.ui.components.Dialogo

/**
 * Confirmación de "Nueva partida" (sólo cuando hay rondas jugadas: lo decide el motor). Dice qué
 * se pierde y qué queda; el botón que borra nombra la acción y va en la tinta de copa.
 */
@Composable
fun ConfirmDialog(
    terminada: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialogo(
        titulo = Textos.CONFIRMAR_TITULO,
        cuerpo = if (terminada) Textos.CONFIRMAR_CUERPO_TERMINADA else Textos.CONFIRMAR_CUERPO_JUGANDO,
        tag = TestTags.CONFIRM_DIALOG,
    ) {
        BotonTexto(
            text = if (terminada) Textos.CANCELAR else Textos.SEGUIR_JUGANDO,
            onClick = onCancel,
            modifier = Modifier.testTag(TestTags.CONFIRM_CANCEL),
        )
        BotonTexto(
            text = Textos.NUEVA_PARTIDA,
            onClick = onConfirm,
            modifier = Modifier.testTag(TestTags.CONFIRM_ACCEPT),
            destructivo = true,
        )
    }
}
