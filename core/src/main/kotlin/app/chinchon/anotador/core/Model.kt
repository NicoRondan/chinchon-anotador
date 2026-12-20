package app.chinchon.anotador.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Pantalla / etapa de la partida. Los nombres serializados coinciden con los
 * del anotador web original (`state.phase`).
 */
@Serializable
enum class Phase {
    @SerialName("setup") SETUP,
    @SerialName("playing") PLAYING,
    @SerialName("finished") FINISHED,
}

/** Estado de un jugador: sigue en juego o quedó afuera. */
@Serializable
enum class PlayerStatus {
    @SerialName("active") ACTIVE,
    @SerialName("out") OUT,
}

/**
 * Un jugador de la mesa.
 *
 * @property id identificador estable ("p0", "p1", ...) asignado al empezar la partida, en el orden de las sillas.
 * @property total puntaje acumulado (puede ser negativo por los chinchones de −10).
 * @property outOrder orden en que quedó afuera (1 = el primero en irse); `null` si sigue en juego.
 * @property reenganches cantidad de veces que se reenganchó.
 */
@Serializable
data class Player(
    val id: String,
    val name: String,
    val total: Int = 0,
    val status: PlayerStatus = PlayerStatus.ACTIVE,
    val outOrder: Int? = null,
    val reenganches: Int = 0,
)

/**
 * Una ronda ya cerrada.
 *
 * @property n número de ronda (empieza en 1).
 * @property scores lo que sumó cada jugador activo en la ronda (id -> puntos).
 * @property before foto de los jugadores ANTES de la ronda (es lo que restaura "Deshacer").
 * @property reentries jugadores que se reengancharon en esta ronda (id -> puntaje con el que volvieron).
 * @property outs ids de los que quedaron afuera en esta ronda.
 * @property dealerId quién repartió esta ronda.
 * @property startedAt epoch ms en que arrancó el reloj de la ronda.
 * @property durationMs cuánto duró la ronda.
 */
@Serializable
data class Round(
    val n: Int,
    val scores: Map<String, Int>,
    val before: List<Player>,
    val reentries: Map<String, Int> = emptyMap(),
    val outs: List<String> = emptyList(),
    val dealerId: String? = null,
    val startedAt: Long? = null,
    val durationMs: Long? = null,
)

/**
 * Ronda cargada pero todavía sin cerrar porque alguien se pasó de 100 y hay
 * que preguntar, jugador por jugador, si se reengancha o queda afuera.
 *
 * @property scores puntos cargados en la ronda.
 * @property before jugadores antes de la ronda.
 * @property working jugadores con la ronda ya sumada (los que se pasaron siguen "active" hasta confirmar).
 * @property bustees ids de los que se pasaron de [GameEngine.LIMIT], en orden de silla.
 * @property target puntaje con el que vuelve quien se reengancha (el más alto que sigue en juego).
 */
@Serializable
data class PendingReentry(
    val scores: Map<String, Int>,
    val before: List<Player>,
    val working: List<Player>,
    val bustees: List<String>,
    val target: Int,
)

/**
 * Estado completo e inmutable del anotador. Es lo único que hay que persistir.
 *
 * La forma del JSON es la misma que usaba el anotador web original en
 * `localStorage["chinchon-anotador-v2"]`.
 */
@Serializable
data class GameState(
    val phase: Phase = Phase.SETUP,
    val players: List<Player> = emptyList(),
    val rounds: List<Round> = emptyList(),
    val outCounter: Int = 0,
    val winnerId: String? = null,
    val pending: PendingReentry? = null,
    val setupNames: List<String> = listOf("", ""),
    val dealerId: String? = null,
    val startedAt: Long? = null,
    val roundStartedAt: Long? = null,
    val finishedAt: Long? = null,
)

/**
 * Previsualización de una ronda todavía no sumada para un jugador (ver
 * [GameEngine.previewRound]). No se persiste.
 *
 * @property before total actual.
 * @property delta puntos cargados.
 * @property after total si se sumara la ronda.
 * @property busts `true` si [after] supera [GameEngine.LIMIT].
 */
data class RoundPreview(
    val playerId: String,
    val before: Int,
    val delta: Int,
    val after: Int,
    val busts: Boolean,
)
