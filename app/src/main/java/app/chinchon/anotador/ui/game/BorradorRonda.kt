package app.chinchon.anotador.ui.game

import android.os.Bundle
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.saveable.Saver
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.PlayerStatus
import app.chinchon.anotador.core.Round

/**
 * Borrador de la ronda en curso: lo que el que anota lleva tipeado y todavía no sumó.
 * Sólo UI — el motor no lo conoce. Es un reductor PURO (cada evento devuelve un borrador nuevo),
 * testeable en la JVM sin Android (`BorradorRondaTest`).
 *
 * @property ronda número de ronda para la que vale (`rounds.size + 1`); si no coincide, se descarta.
 * @property valores id -> texto ASCII ya pasado por [GameEngine.sanitizeScoreInput] ("12", "-10", "0").
 * @property activo jugador que recibe las teclas.
 * @property abierto teclado de puntos visible.
 */
@Immutable
data class BorradorRonda(
    val ronda: Int,
    val valores: Map<String, String> = emptyMap(),
    val activo: String? = null,
    val abierto: Boolean = false,
) {
    fun valor(id: String): String = valores[id].orEmpty()

    /** "Tiene valor" = hay al menos un dígito (un "-" solo no cuenta). */
    fun tieneValor(id: String): Boolean = valor(id).any { it in '0'..'9' }

    /** Todos los jugadores en juego tienen valor: recién ahí se puede sumar. */
    fun completo(activos: List<String>): Boolean = activos.isNotEmpty() && activos.all(::tieneValor)

    fun faltan(activos: List<String>): Int = activos.count { !tieneValor(it) }

    /** Abre el teclado en [idInicial] o en el primer jugador sin valor (o el primero si todos tienen). */
    fun abrir(activos: List<String>, idInicial: String? = null): BorradorRonda {
        val destino = idInicial?.takeIf { it in activos }
            ?: activos.firstOrNull { !tieneValor(it) }
            ?: activos.firstOrNull()
        return copy(abierto = true, activo = destino)
    }

    /** Cierra el teclado; lo cargado queda. */
    fun cerrar(): BorradorRonda = copy(abierto = false)

    /** Elige a quién le van las teclas (y abre el teclado si estaba cerrado). Un jugador afuera no se elige. */
    fun elegir(id: String, activos: List<String>): BorradorRonda =
        if (id in activos) copy(activo = id, abierto = true) else this

    /**
     * Tecla de dígito sobre el jugador activo. Nunca avanza sola. Devuelve ESTE MISMO borrador si
     * la tecla se rechaza (ya hay [MAX_CIFRAS] cifras, o no hay jugador activo).
     */
    fun digito(d: Int): BorradorRonda {
        val id = activo ?: return this
        require(d in 0..9)
        val v = valor(id)
        val next = when {
            v == "" || v == "0" -> d.toString()
            v == "-" || v == "-0" -> "-$d"
            v.count { it in '0'..'9' } >= MAX_CIFRAS -> return this
            else -> GameEngine.sanitizeScoreInput(v + d)
        }
        return if (next == v) this else conValor(id, next)
    }

    /** Tecla +/−. El cero no tiene signo. */
    fun signo(): BorradorRonda {
        val id = activo ?: return this
        val v = valor(id)
        val next = when {
            v == "" -> "-"
            v == "-" -> ""
            v == "0" || v == "-0" -> "0"
            v.startsWith("-") -> v.substring(1)
            else -> "-$v"
        }
        return conValor(id, next)
    }

    /** Borra el último carácter. Devuelve este mismo borrador si no había nada que borrar. */
    fun borrar(): BorradorRonda {
        val id = activo ?: return this
        val v = valor(id)
        if (v.isEmpty()) return this
        return conValor(id, v.dropLast(1))
    }

    /** "Cerró": 0 puntos, y pasa al siguiente sin cargar. */
    fun cerro(activos: List<String>): BorradorRonda = fijar("0", activos)

    /** "Chinchón": −10, y pasa al siguiente sin cargar. */
    fun chinchon(activos: List<String>): BorradorRonda = fijar("-10", activos)

    private fun fijar(texto: String, activos: List<String>): BorradorRonda {
        val id = activo ?: return this
        return conValor(id, texto).siguiente(activos)
    }

    /** Próximo jugador SIN valor después del activo, dando la vuelta. Si no queda ninguno, no se mueve. */
    fun siguiente(activos: List<String>): BorradorRonda {
        if (activos.isEmpty()) return this
        val desde = activos.indexOf(activo)
        for (k in 1..activos.size) {
            val candidato = activos[(desde + k).mod(activos.size)]
            if (candidato != activo && !tieneValor(candidato)) return copy(activo = candidato)
        }
        return this
    }

    /**
     * Camino de accesibilidad / teclado físico / dictado / tests: reemplaza el texto de [id]
     * usando el saneado del motor tal cual (hasta 4 cifras, decimal que después redondea).
     */
    fun escribir(id: String, texto: String): BorradorRonda = conValor(id, GameEngine.sanitizeScoreInput(texto))

    /** Puntajes listos para el motor (sólo de los jugadores con valor). */
    fun puntajes(activos: List<String>): Map<String, Int> {
        val out = LinkedHashMap<String, Int>()
        for (id in activos) if (tieneValor(id)) out[id] = GameEngine.parseScoreInput(valor(id))
        return out
    }

    private fun conValor(id: String, texto: String): BorradorRonda {
        if (valor(id) == texto) return this
        val next = LinkedHashMap(valores)
        if (texto.isEmpty()) next.remove(id) else next[id] = texto
        return copy(valores = next)
    }

    companion object {
        /** Tope de cifras por las teclas (el camino [escribir] conserva el tope del motor). */
        const val MAX_CIFRAS = 3

        /**
         * Semilla de "Corregir": la ronda que se está por deshacer, con sus puntos ya puestos y el
         * teclado abierto. Como queda completa, un Corregir accidental se repara con un toque.
         */
        fun desdeRonda(round: Round): BorradorRonda {
            val activos = round.before.filter { it.status == PlayerStatus.ACTIVE }.map { it.id }
            val valores = LinkedHashMap<String, String>()
            for (id in activos) valores[id] = (round.scores[id] ?: 0).toString()
            return BorradorRonda(ronda = round.n, valores = valores, activo = activos.firstOrNull(), abierto = true)
        }

        /** Sobrevive a rotar y a la muerte del proceso iniciada por el sistema (estado de instancia). */
        val Saver: Saver<BorradorRonda, Bundle> = Saver(
            save = { b ->
                Bundle().apply {
                    putInt("ronda", b.ronda)
                    putStringArrayList("ids", ArrayList(b.valores.keys))
                    putStringArrayList("valores", ArrayList(b.valores.values))
                    putString("activo", b.activo)
                    putBoolean("abierto", b.abierto)
                }
            },
            restore = { bundle ->
                val ids = bundle.getStringArrayList("ids").orEmpty()
                val valores = bundle.getStringArrayList("valores").orEmpty()
                BorradorRonda(
                    ronda = bundle.getInt("ronda"),
                    valores = ids.zip(valores).toMap(LinkedHashMap()),
                    activo = bundle.getString("activo"),
                    abierto = bundle.getBoolean("abierto"),
                )
            },
        )
    }
}
