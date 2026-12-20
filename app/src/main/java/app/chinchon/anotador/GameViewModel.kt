package app.chinchon.anotador

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import app.chinchon.anotador.core.GameEngine
import app.chinchon.anotador.core.GameState
import app.chinchon.anotador.core.GameStateJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Dueño del estado de la partida.
 *
 * Toda la lógica está en [GameEngine] (funciones puras); acá sólo se le pasa
 * la hora actual y se guarda el resultado después de CADA cambio, igual que
 * el `save()` del anotador web. Los temporizadores no viven acá: se calculan
 * a partir de las marcas de tiempo del estado, así siguen bien aunque el
 * sistema mate el proceso o la app quede en segundo plano.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<GameState> = _state.asStateFlow()

    /** Mensaje de error del setup (`setupError` del original). No se persiste. */
    private val _setupError = MutableStateFlow<String?>(null)
    val setupError: StateFlow<String?> = _setupError.asStateFlow()

    private fun now(): Long = AppClock.now()

    /** Lectura sincrónica; ante datos rotos arranca de cero. */
    private fun load(): GameState {
        val raw = try {
            prefs.getString(KEY, null)
        } catch (e: Exception) {
            null
        }
        if (raw.isNullOrEmpty()) return GameEngine.freshState()
        return GameStateJson.decode(raw) ?: GameEngine.freshState()
    }

    private fun commit(next: GameState) {
        if (next == _state.value) return
        _state.value = next
        try {
            prefs.edit().putString(KEY, GameStateJson.encode(next)).apply()
        } catch (e: Exception) {
            // Como en el original: si no se puede guardar, la partida sigue en memoria.
        }
    }

    // ---------- Setup ----------

    fun setSetupName(index: Int, name: String) =
        commit(GameEngine.setSetupName(_state.value, index, name))

    fun addSetupPlayer() {
        _setupError.value = null
        commit(GameEngine.addSetupPlayer(_state.value))
    }

    fun removeSetupPlayer(index: Int) {
        _setupError.value = null
        commit(GameEngine.removeSetupPlayer(_state.value, index))
    }

    fun startGame() {
        val next = GameEngine.startGame(_state.value)
        if (next == null) {
            _setupError.value = GameEngine.ERROR_MIN_PLAYERS
        } else {
            _setupError.value = null
            commit(next)
        }
    }

    // ---------- Partida ----------

    fun chooseFirstDealer(playerId: String) =
        commit(GameEngine.chooseFirstDealer(_state.value, playerId, now()))

    fun applyRound(scores: Map<String, Int>) =
        commit(GameEngine.applyRound(_state.value, scores, now()))

    fun confirmReentry(decisions: Map<String, Boolean>) =
        commit(GameEngine.confirmReentry(_state.value, decisions, now()))

    fun cancelPending() = commit(GameEngine.cancelPending(_state.value))

    fun undo() = commit(GameEngine.undo(_state.value, now()))

    fun rematch() = commit(GameEngine.rematch(_state.value))

    /** Vuelve al setup con los nombres cargados. La confirmación la maneja la pantalla. */
    fun newGame() {
        _setupError.value = null
        commit(GameEngine.newGame(_state.value))
    }

    internal companion object {
        /** Archivo de SharedPreferences. `internal` para que los tests puedan sembrar / leer la partida. */
        const val PREFS_NAME = "chinchon"

        /** Misma clave que usaba el anotador web en localStorage. */
        const val KEY = "chinchon-anotador-v2"
    }
}
