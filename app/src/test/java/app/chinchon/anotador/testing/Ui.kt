package app.chinchon.anotador.testing

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction

/**
 * Nodo realmente colocado en pantalla: una etiqueta puede existir compuesta pero sin colocar
 * (contenido de un `SubcomposeLayout`, una pantalla que está terminando de salir).
 */
val isPlaced = SemanticsMatcher("está colocado en pantalla") { it.layoutInfo.isPlaced }

/** Contenedor con scroll vertical (la pantalla o el modal). */
val isVerticalScrollable = SemanticsMatcher("scroll vertical") { node ->
    node.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null &&
        node.config.getOrNull(SemanticsActions.ScrollBy) != null
}

/**
 * El único nodo colocado con esta etiqueta (falla si no hay ninguno o hay más de uno).
 * Busca en el árbol SIN fusionar: así una etiqueta se encuentra aunque el rediseño la
 * meta dentro de un contenedor con `mergeDescendants` (botón, fila clickeable, etc.).
 */
fun SemanticsNodeInteractionsProvider.tag(tag: String): SemanticsNodeInteraction =
    onAllNodesWithTag(tag, useUnmergedTree = true).filterToOne(isPlaced)

/** No hay ningún nodo colocado con esta etiqueta. */
fun SemanticsNodeInteractionsProvider.assertNoTag(tag: String) {
    onAllNodesWithTag(tag, useUnmergedTree = true).filter(isPlaced).assertCountEquals(0)
}

fun SemanticsNodeInteractionsProvider.hasPlacedTag(tag: String): Boolean =
    onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().any { it.layoutInfo.isPlaced }

/**
 * Toque real (coordenadas), como haría una persona: si el nodo vive dentro de un contenedor con
 * scroll, primero se lo trae a la vista. Los botones de las barras FIJAS (barra inferior, teclado
 * de puntos, pie de la hoja) no tienen ningún ancestro con scroll — `performScrollTo` lanzaría —
 * y siempre están a la vista: ahí se toca directo.
 */
fun SemanticsNodeInteractionsProvider.tap(tag: String) {
    val node = tag(tag)
    if (hasScrollableAncestor(node.fetchSemanticsNode())) node.performScrollTo()
    node.performClick()
}

private fun hasScrollableAncestor(node: SemanticsNode): Boolean {
    var parent = node.parent
    while (parent != null) {
        if (parent.config.getOrNull(SemanticsActions.ScrollBy) != null) return true
        parent = parent.parent
    }
    return false
}

/** Activa el nodo por semántica (`OnClick`) sin mover el scroll: para acomodar capturas. */
fun SemanticsNodeInteractionsProvider.activate(tag: String) {
    tag(tag).performSemanticsAction(SemanticsActions.OnClick)
}
