package app.chinchon.anotador.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.chinchon.anotador.ui.theme.Espacio
import app.chinchon.anotador.ui.theme.Medida

/**
 * Anatomía de todas las pantallas: encabezado fijo · cuerpo con scroll · barra inferior fija.
 *
 * Un solo dueño por borde: el encabezado (o el cuerpo, si no hay encabezado) es dueño del inset
 * de la barra de estado; la barra inferior (o el cuerpo, si no hay barra) del de navegación y del
 * teclado; el cuerpo, de los laterales (recorte de pantalla).
 *
 * @param bajoLaBarraDeEstado el cuerpo dibuja debajo de la barra de estado y maneja él ese inset
 * (campo del ganador a sangre).
 */
@Composable
fun PantallaBase(
    modifier: Modifier = Modifier,
    encabezado: (@Composable () -> Unit)? = null,
    barraInferior: (@Composable () -> Unit)? = null,
    bajoLaBarraDeEstado: Boolean = false,
    scroll: ScrollState = rememberScrollState(),
    cuerpo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (encabezado != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    ),
            ) { encabezado() }
        }
        var lados = WindowInsetsSides.Horizontal
        if (encabezado == null && !bajoLaBarraDeEstado) lados += WindowInsetsSides.Top
        if (barraInferior == null) lados += WindowInsetsSides.Bottom
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(lados)),
            content = cuerpo,
        )
        if (barraInferior != null) barraInferior()
    }
}

/** Columna de contenido: centrada, de 600 dp como máximo, con el margen de pantalla. */
@Composable
fun ColumnaContenido(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = modifier
                .widthIn(max = Medida.anchoContenido)
                .fillMaxWidth()
                .padding(horizontal = LocalVentana.current.margen),
            content = content,
        )
    }
}

/**
 * Barra inferior fija (zona del pulgar): una acción principal de 56 dp y, a lo sumo, "Corregir".
 * Es dueña de los insets de navegación y del teclado del sistema.
 */
@Composable
fun BarraInferior(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .widthIn(max = Medida.anchoContenido)
                    .fillMaxWidth()
                    .padding(horizontal = LocalVentana.current.margen, vertical = Espacio.sm),
                horizontalArrangement = Arrangement.spacedBy(Espacio.xs),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
