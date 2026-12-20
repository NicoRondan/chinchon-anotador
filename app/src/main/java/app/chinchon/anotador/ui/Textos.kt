package app.chinchon.anotador.ui

import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.Phase
import app.chinchon.anotador.core.PlayerStatus

/**
 * TODOS los textos visibles de la app, en un solo lugar (DESIGN.md → Voz y textos finales).
 * Español rioplatense con voseo, frases cortas, sin signos de admiración: los controles dicen lo
 * que hacen. Vocabulario fijo: puntero, al borde, afuera, se engancha / volvió, cerró, chinchón,
 * reparte, ronda, revancha.
 */
object Textos {
    const val MARCA = "Chinchón"

    // ---------- Jugadores (setup)
    const val SETUP_TITULO = "¿Quiénes juegan?"
    const val SETUP_AYUDA = "De 2 a 8, en el orden en que están sentados. Así rota el reparto."
    const val SETUP_MARCADOR = "Nombre o apodo"
    const val SETUP_LIMITE = "Hasta 20 letras. Con el apodo alcanza."
    const val SETUP_AGREGAR = "Agregar jugador"
    const val SETUP_EMPEZAR = "Empezar partida"
    const val REGLAS_TITULO = "Cómo se juega"
    const val REGLAS =
        "El que pasa de 100 queda afuera. Puede volver enganchándose con el puntaje más alto que " +
            "siga en juego, siempre que queden al menos dos jugando. Gana el último en pie."

    fun quitarJugador(index: Int, nombre: String): String =
        if (nombre.isBlank()) "Quitar jugador ${index + 1}" else "Quitar a ${nombre.trim()}"

    fun silla(index: Int): String = "Silla ${index + 1}"

    // ---------- Quién reparte
    const val REPARTO_VOLVER = "Volver a los jugadores"
    const val REPARTO_TITULO = "¿Quién reparte primero?"
    const val REPARTO_AYUDA = "Después reparte el de al lado, en este orden."
    fun reparte(nombre: String): String = "Reparte $nombre"

    // ---------- Partida: mesa
    const val REPARTE = "Reparte"
    const val PARTIDA = "Partida"
    const val RELOJ_RONDA = "Tiempo de esta ronda"
    const val RELOJ_PARTIDA = "Tiempo de partida"
    const val PUNTERO = "Puntero"
    const val AFUERA = "Afuera"
    const val CORREGIR = "Corregir"
    const val NUEVA_PARTIDA = "Nueva partida"
    const val LIBRETA_MARGEN = "Ronda"
    const val ABIERTO = "Abierto"
    const val CERRADO = "Cerrado"
    const val CARGAR_PUNTOS = "Cargar puntos"

    fun ronda(n: Int): String = "Ronda $n"
    fun cargarRonda(n: Int): String = "Cargar ronda $n"
    fun corregirRonda(n: Int): String = "Corregir la ronda $n"
    fun rondasJugadas(n: Int): String = "Rondas jugadas ($n)"
    fun volvio(veces: Int): String = "Volvió ×$veces"

    fun alBorde(total: Int): String {
        val quedan = GameEngine.LIMIT - total
        return if (quedan <= 0) "Al borde · justo en 100" else "Al borde · le quedan $quedan"
    }

    /** Versión corta para filas angostas. */
    fun alBordeCorto(total: Int): String {
        val quedan = GameEngine.LIMIT - total
        return if (quedan <= 0) "Justo en 100" else "Le quedan $quedan"
    }

    // ---------- Partida: carga
    const val CERRAR = "Cerrar"
    const val TECLA_CERRO = "Cerró"
    const val TECLA_CHINCHON = "Chinchón"
    const val TECLA_SIGNO = "+/−"
    const val TECLA_SIGNO_DESC = "Cambiar el signo"
    const val TECLA_BORRAR = "Borrar"
    const val SIGUIENTE = "Siguiente"
    const val LISTO = "Listo para sumar"
    const val JUSTO_EN_100 = "justo en 100"
    const val SIN_CARGAR = "sin cargar"
    const val TECLA_CERRO_DESC = "Cerró, 0 puntos"
    const val TECLA_CHINCHON_DESC = "Chinchón, menos 10"

    fun puntosDe(nombre: String): String = "Puntos de $nombre"
    fun faltan(n: Int): String = if (n == 1) "Falta 1" else "Faltan $n"
    fun sumarRonda(n: Int): String = "Sumar ronda $n"
    fun quedaEn(n: Int): String = "queda en ${Puntos.total(n)}"
    fun sePasa(n: Int): String = "se pasa: ${Puntos.total(n)}"
    fun casilleroDescripcion(nombre: String, ascii: String): String =
        if (ascii.none { it in '0'..'9' }) "$nombre, $SIN_CARGAR"
        else "$nombre, ${Puntos.hablado(GameEngine.parseScoreInput(ascii))}"

    // ---------- Reenganche
    const val SE_ENGANCHA = "Se engancha"
    const val QUEDA_AFUERA = "Queda afuera"
    const val CONFIRMAR_RONDA = "Confirmar ronda"
    const val CORREGIR_PUNTOS = "Corregir puntos"

    fun sePaso(nombre: String): String = "$nombre se pasó de 100"
    fun sePasaron(n: Int): String = "Se pasaron $n"
    fun reengancheAyuda(objetivo: Int): String =
        "El que se engancha vuelve con ${Puntos.total(objetivo)}, el puntaje más alto que sigue en juego."
    fun llegoA(total: Int): String = "llegó a ${Puntos.total(total)}"
    fun faltaElegir(nombres: List<String>): String =
        if (nombres.size == 1) "Falta elegir para ${nombres[0]}" else "Falta elegir para ${nombres.size}"

    // ---------- Confirmación de partida nueva
    const val CONFIRMAR_TITULO = "¿Empezar una partida nueva?"
    const val CONFIRMAR_CUERPO_JUGANDO = "Se borran los puntos de esta partida. Los nombres quedan."
    const val CONFIRMAR_CUERPO_TERMINADA = "Se borra el resultado de esta partida. Los nombres quedan."
    const val SEGUIR_JUGANDO = "Seguir jugando"
    const val CANCELAR = "Cancelar"

    // ---------- Final
    const val GANO = "Ganó"
    const val POSICIONES = "Posiciones"
    const val REVANCHA = "Revancha"
    const val CORREGIR_FINAL_DESC = "Deshacer la última ronda y corregirla"

    fun datosDelGanador(puntos: Int, rondas: Int, duracion: String): String {
        val p = if (puntos == 1 || puntos == -1) "punto" else "puntos"
        val r = if (rondas == 1) "ronda" else "rondas"
        return "con ${Puntos.total(puntos)} $p · $rondas $r · $duracion"
    }

    fun afueraEnLaRonda(n: Int): String = "afuera en la ronda $n"
    fun volvioNota(veces: Int): String = "volvió ×$veces"

    // ---------- Frases para el lector de pantalla
    fun minutos(ms: Long?): String {
        val total = ((ms ?: 0L).coerceAtLeast(0L)) / 1000
        val m = total / 60
        val s = total % 60
        return when {
            m == 0L -> "$s segundos"
            s == 0L -> if (m == 1L) "1 minuto" else "$m minutos"
            else -> "$m minutos $s"
        }
    }

    /**
     * Último hecho de la partida para la región viva (sólo lector de pantalla): qué cambió entre
     * [antes] y [ahora]. `null` si no hay nada que anunciar (los relojes y el tipeo quedan afuera).
     */
    fun anuncio(antes: GameState, ahora: GameState): String? {
        if (ahora.rounds.size < antes.rounds.size && ahora.phase == Phase.PLAYING) {
            return "Se deshizo la ronda ${antes.rounds.size}."
        }
        if (ahora.rounds.size == antes.rounds.size + 1) {
            val ronda = ahora.rounds.last()
            val partes = ArrayList<String>()
            partes += "Ronda ${ronda.n} sumada."
            ronda.reentries.forEach { (id, con) ->
                partes += "${nombre(ahora, id)} volvió con ${Puntos.total(con)}."
            }
            ronda.outs.forEach { id -> partes += "${nombre(ahora, id)} quedó afuera." }
            if (ahora.phase == Phase.FINISHED) {
                GameEngine.winnerOf(ahora)?.let { partes += "Ganó ${it.name}." }
            } else {
                ahora.players.firstOrNull { it.id == ahora.dealerId }?.let { partes += "Reparte ${it.name}." }
            }
            return partes.joinToString(" ")
        }
        val pendiente = ahora.pending
        if (pendiente != null && antes.pending == null) {
            return pendiente.bustees.joinToString(" ") { "${nombre(ahora, it)} se pasó de 100." }
        }
        return null
    }

    private fun nombre(s: GameState, id: String): String = s.players.firstOrNull { it.id == id }?.name ?: ""

    /** Frase completa de una fila del tablero. */
    fun filaHablada(
        nombre: String,
        total: Int,
        afuera: Boolean,
        alBorde: Boolean,
        puntero: Boolean,
        reparte: Boolean,
        reenganches: Int,
        ultima: Int?,
    ): String {
        val partes = ArrayList<String>()
        partes += nombre
        partes += when {
            total == 1 -> "1 punto"
            total < 0 -> "${Puntos.hablado(total)} puntos"
            else -> "$total puntos"
        }
        if (afuera) partes += "afuera"
        if (alBorde) {
            val quedan = GameEngine.LIMIT - total
            partes += if (quedan <= 0) "al borde, justo en 100" else "al borde, le quedan $quedan"
        }
        if (puntero) partes += "puntero"
        if (reparte) partes += "reparte"
        if (reenganches > 0) partes += if (reenganches == 1) "volvió una vez" else "volvió $reenganches veces"
        if (ultima != null && !afuera) partes += "última ronda ${Puntos.hablado(ultima)}"
        return partes.joinToString(", ")
    }

    /** Frase de una fila de la libreta. */
    fun rondaHablada(s: GameState, indice: Int, totales: Map<String, Int>): String {
        val ronda = s.rounds[indice]
        val partes = ArrayList<String>()
        val cabeza = StringBuilder("Ronda ${ronda.n}")
        s.players.firstOrNull { it.id == ronda.dealerId }?.let { cabeza.append(", repartió ${it.name}") }
        ronda.durationMs?.let { cabeza.append(", ${minutos(it)}") }
        for (p in s.players) {
            val antes = ronda.before.firstOrNull { it.id == p.id } ?: continue
            if (antes.status != PlayerStatus.ACTIVE) continue
            val puntos = ronda.scores[p.id] ?: 0
            val sb = StringBuilder("${p.name} ${Puntos.hablado(puntos)}")
            when {
                ronda.reentries.containsKey(p.id) ->
                    sb.append(", se pasó y volvió con ${Puntos.total(ronda.reentries.getValue(p.id))}")
                p.id in ronda.outs -> sb.append(", quedó afuera")
                else -> totales[p.id]?.let { sb.append(", ${Puntos.total(it)}") }
            }
            partes += sb.toString()
        }
        return "$cabeza: ${partes.joinToString("; ")}"
    }
}
