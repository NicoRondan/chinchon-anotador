package app.chinchon.anotador.core

import kotlinx.serialization.json.Json

/**
 * Serialización del [GameState] a JSON (para guardar la partida).
 *
 * El formato es compatible con el del anotador web original: mismas claves,
 * fases `"setup" | "playing" | "finished"` y estados `"active" | "out"`.
 */
object GameStateJson {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = true
    }

    /** Estado -> JSON compacto. Siempre escribe todas las claves (también las que valen `null`). */
    fun encode(s: GameState): String = json.encodeToString(GameState.serializer(), s)

    /**
     * JSON -> estado, o `null` ante cualquier problema (texto vacío, JSON roto,
     * tipos equivocados, o un estado que no se sostiene: ver [isConsistent]).
     * Quien llama debe arrancar con [GameEngine.freshState] si recibe `null`,
     * igual que hacía `load() || freshSetupState()` en el original.
     *
     * Interpretación del JS: el original aceptaba cualquier objeto con `phase`
     * verdadero y recién después normalizaba `setupNames` (si faltaba o tenía
     * menos de 2 elementos usaba `["", ""]`). Acá esa normalización se hace en
     * el mismo `decode`, y además se descartan estados corruptos que harían
     * fallar a la pantalla (por ejemplo "playing" sin jugadores).
     */
    fun decode(json: String): GameState? {
        val decoded = try {
            this.json.decodeFromString(GameState.serializer(), json)
        } catch (e: Exception) {
            return null
        }
        val normalized = when {
            decoded.setupNames.size < 2 -> decoded.copy(setupNames = listOf("", ""))
            decoded.setupNames.size > GameEngine.MAX_PLAYERS ->
                decoded.copy(setupNames = decoded.setupNames.take(GameEngine.MAX_PLAYERS))
            else -> decoded
        }
        return if (isConsistent(normalized)) normalized else null
    }

    /**
     * Chequeos mínimos de integridad para no restaurar un estado imposible:
     * - fuera de SETUP tiene que haber jugadores, con ids únicos;
     * - el reparto y el ganador (si están) tienen que ser jugadores de la mesa;
     * - una ronda pendiente sólo existe jugando, y sus "bustees" tienen que estar en `working`;
     * - FINISHED tiene que tener al menos una ronda (si no, "Deshacer" no podría volver).
     */
    internal fun isConsistent(s: GameState): Boolean {
        val ids = s.players.map { it.id }
        if (ids.toSet().size != ids.size) return false
        if (s.phase != Phase.SETUP && s.players.isEmpty()) return false
        if (s.dealerId != null && s.phase != Phase.SETUP && s.dealerId !in ids) return false
        if (s.winnerId != null && s.winnerId !in ids) return false
        if (s.phase == Phase.FINISHED && s.rounds.isEmpty()) return false
        val pg = s.pending
        if (pg != null) {
            if (s.phase != Phase.PLAYING) return false
            if (pg.bustees.isEmpty()) return false
            val workingIds = pg.working.map { it.id }.toSet()
            if (!pg.bustees.all { it in workingIds }) return false
        }
        return true
    }
}
