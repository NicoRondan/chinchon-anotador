package app.chinchon.anotador.core

/**
 * Reglas del anotador de Chinchón, portadas función por función del anotador
 * web original (`reference/chinchon-original.html`).
 *
 * Todas las funciones son puras: reciben un [GameState] inmutable y devuelven
 * uno nuevo. El reloj nunca se lee acá adentro: el "ahora" (epoch ms) entra
 * por parámetro (`now`), donde el JS usaba `Date.now()`.
 *
 * La paridad con el JS está verificada por `ParityOracleTest`, que reproduce
 * cientos de partidas grabadas ejecutando el script original en Node.
 *
 * ### Interpretaciones del JS (dónde hubo que decidir algo)
 * - **Veracidad ("truthiness")**: el JS usa `if (state.roundStartedAt)`,
 *   `state.dealerId || null`, etc. Se respeta: un timestamp `0` o un id `""`
 *   cuentan como "no hay" igual que `null` (ver [truthy]).
 * - **Guardas de fase**: en el original ciertas acciones eran inalcanzables
 *   desde la pantalla (por ejemplo sumar una ronda fuera de la partida o antes
 *   de elegir quién reparte, o editar los nombres fuera del setup). Como acá
 *   son funciones sueltas, esos casos devuelven el estado sin cambios en vez
 *   de reproducir lo que el JS hubiera hecho con un estado sin sentido. Cada
 *   función lo aclara.
 * - **Enteros**: el JS suma `Number` (doble precisión, sin desborde). Acá los
 *   puntajes son `Int`: [parseScoreInput] recorta al rango de `Int` y las sumas
 *   saturan en vez de dar la vuelta. Sólo se nota con números de miles de
 *   millones, imposibles en una partida real.
 */
object GameEngine {

    /** Máximo de jugadores en la mesa. */
    const val MAX_PLAYERS = 8

    /** Mínimo de casilleros de nombre en el setup (y de jugadores para empezar). */
    const val MIN_PLAYERS = 2

    /** Quien supera (estrictamente) este puntaje queda afuera. Llegar justo a 100 NO es pasarse. */
    const val LIMIT = 100

    /** Largo máximo del nombre (el `maxlength="20"` del input original). */
    const val MAX_NAME_LENGTH = 20

    /** Mensaje del original cuando [startGame] devuelve `null`. */
    const val ERROR_MIN_PLAYERS = "Cargá al menos dos jugadores para empezar."

    // ------------------------------------------------------------------
    // Setup
    // ------------------------------------------------------------------

    /** Estado inicial: pantalla de setup con dos casilleros vacíos (`freshSetupState`). */
    fun freshState(): GameState = GameState()

    /**
     * Cambia el texto del casillero [index] del setup.
     *
     * En el JS los nombres vivían en los `<input>` y recién se copiaban al
     * estado en `syncNames()`; acá cada edición actualiza el estado. El nombre
     * se guarda tal cual se escribió (sin recortar espacios: eso lo hace
     * [startGame]) pero limitado a [MAX_NAME_LENGTH] caracteres como el
     * `maxlength` del input. Fuera de SETUP o con índice inválido no cambia nada.
     */
    fun setSetupName(s: GameState, index: Int, name: String): GameState {
        if (s.phase != Phase.SETUP) return s
        if (index !in s.setupNames.indices) return s
        val limited = limitName(name)
        if (s.setupNames[index] == limited) return s
        return s.copy(setupNames = s.setupNames.toMutableList().also { it[index] = limited })
    }

    /** Agrega un casillero vacío si hay menos de [MAX_PLAYERS] (`addPlayer`). */
    fun addSetupPlayer(s: GameState): GameState {
        if (s.phase != Phase.SETUP) return s
        if (s.setupNames.size >= MAX_PLAYERS) return s
        return s.copy(setupNames = s.setupNames + "")
    }

    /**
     * Quita el casillero [index] si hay más de [MIN_PLAYERS] (`removePlayer`).
     *
     * Interpretación: el JS hacía `splice(i, 1)` con el índice del botón, que
     * siempre era válido. Con un índice fuera de rango acá no se toca nada
     * (`splice` con negativos hubiera contado desde el final).
     */
    fun removeSetupPlayer(s: GameState, index: Int): GameState {
        if (s.phase != Phase.SETUP) return s
        if (s.setupNames.size <= MIN_PLAYERS) return s
        if (index !in s.setupNames.indices) return s
        return s.copy(setupNames = s.setupNames.toMutableList().also { it.removeAt(index) })
    }

    /**
     * Empieza la partida con los nombres del setup (`startGame`).
     *
     * Los nombres se recortan (espacios al principio y al final, con la misma
     * definición de espacio que `String.prototype.trim`), los vacíos se
     * descartan y RECIÉN DESPUÉS se asignan los ids "p0", "p1", ... en orden.
     * Nombres repetidos están permitidos.
     *
     * @return `null` si quedan menos de dos nombres (la pantalla muestra
     * [ERROR_MIN_PLAYERS] y el estado no cambia). Si no, un estado PLAYING sin
     * `dealerId`: primero hay que elegir quién reparte ([chooseFirstDealer]).
     * Como en el JS, el estado nuevo no arrastra los `setupNames`.
     */
    fun startGame(s: GameState): GameState? {
        val names = s.setupNames.map { jsTrim(it) }.filter { it.isNotEmpty() }
        if (names.size < MIN_PLAYERS) return null
        return GameState(
            phase = Phase.PLAYING,
            players = names.mapIndexed { i, n -> Player(id = "p$i", name = n) },
        )
    }

    /**
     * Elige quién reparte la primera ronda y arranca los relojes
     * (`chooseFirstDealer`). Si [playerId] no es un jugador, no cambia nada.
     * Igual que en el JS no hay otra guarda: la pantalla sólo lo ofrece
     * mientras `dealerId` es `null` (al empezar y después de una revancha).
     */
    fun chooseFirstDealer(s: GameState, playerId: String, now: Long): GameState {
        if (s.players.none { it.id == playerId }) return s
        return s.copy(dealerId = playerId, startedAt = now, roundStartedAt = now, finishedAt = null)
    }

    // ------------------------------------------------------------------
    // Rondas
    // ------------------------------------------------------------------

    /**
     * Suma una ronda (`applyRound`). [scores] es id -> puntos; sólo se aplica
     * a jugadores activos que figuren en el mapa (el resto suma 0).
     *
     * - Nadie supera [LIMIT]: la ronda se cierra.
     * - Alguien lo supera y quedan menos de dos jugadores en [LIMIT] o menos:
     *   no hay reenganche posible; todos los que se pasaron quedan afuera, con
     *   `outOrder` creciente en orden de silla, y la ronda se cierra.
     * - Alguien lo supera y quedan dos o más: la ronda queda en
     *   [GameState.pending] esperando [confirmReentry] (o [cancelPending]). El
     *   `target` es el puntaje más alto entre los que siguen en juego.
     *
     * Guardas agregadas (inalcanzable en el original): si no se está jugando o
     * todavía no se eligió quién reparte, devuelve [s] sin cambios. Si ya había
     * una ronda pendiente se recalcula desde `players`, como haría el JS.
     */
    fun applyRound(s: GameState, scores: Map<String, Int>, now: Long): GameState {
        if (s.phase != Phase.PLAYING || !truthy(s.dealerId)) return s

        val before = s.players
        val working = s.players.map { p ->
            val add = scores[p.id]
            if (p.status == PlayerStatus.ACTIVE && add != null) p.copy(total = saturatingAdd(p.total, add)) else p
        }

        val activeW = working.filter { it.status == PlayerStatus.ACTIVE }
        val bustees = activeW.filter { it.total > LIMIT }.map { it.id }
        val remaining = activeW.filter { it.total <= LIMIT }
        val eligible = remaining.size >= 2

        if (bustees.isEmpty()) {
            return finalize(s, before, working, scores, emptyMap(), emptyList(), s.outCounter, now)
        }
        if (!eligible) {
            // No alcanza para reenganche: todos los que se pasaron quedan afuera.
            var counter = s.outCounter
            val busted = bustees.toSet()
            val resolved = working.map { p ->
                if (p.id in busted) p.copy(status = PlayerStatus.OUT, outOrder = ++counter) else p
            }
            return finalize(s, before, resolved, scores, emptyMap(), bustees, counter, now)
        }
        // Hay que preguntar: reenganche o afuera, para cada uno.
        return s.copy(
            pending = PendingReentry(
                scores = scores,
                before = before,
                working = working,
                bustees = bustees,
                target = remaining.maxOf { it.total },
            ),
        )
    }

    /**
     * Cierra la ronda pendiente con la decisión de cada jugador que se pasó
     * (`confirmReentry`). `true` = se engancha (vuelve con `target`, suma un
     * reenganche); `false` = queda afuera (recibe el siguiente `outOrder`, en
     * orden de silla).
     *
     * Devuelve [s] sin cambios si no hay ronda pendiente o si falta la
     * decisión de alguno (en el JS: algún radio sin marcar).
     */
    fun confirmReentry(s: GameState, decisions: Map<String, Boolean>, now: Long): GameState {
        val pg = s.pending ?: return s
        if (pg.bustees.any { decisions[it] == null }) return s

        var counter = s.outCounter
        val reentries = LinkedHashMap<String, Int>()
        val outs = ArrayList<String>()
        val working = pg.working.toMutableList()

        // Se recorre en el orden de `bustees` (como el forEach del JS), no en el de `working`.
        for (id in pg.bustees) {
            val i = working.indexOfFirst { it.id == id }
            if (i < 0) continue
            val p = working[i]
            if (decisions[id] == true) {
                working[i] = p.copy(status = PlayerStatus.ACTIVE, total = pg.target, reenganches = p.reenganches + 1)
                reentries[id] = pg.target
            } else {
                working[i] = p.copy(status = PlayerStatus.OUT, outOrder = ++counter)
                outs += id
            }
        }
        return finalize(s, pg.before, working, pg.scores, reentries, outs, counter, now)
    }

    /**
     * `finalize` del JS: registra la ronda y decide cómo sigue.
     * - Queda un solo activo: gana y termina.
     * - No queda ninguno (se pasaron todos a la vez): gana el de menor total
     *   entre TODOS los jugadores, incluidos los que ya estaban afuera de antes
     *   (así lo hace el original: ordena `state.players` completo); en empate,
     *   el primero en orden de silla (sort estable).
     * - Si no, sigue: arranca el reloj de la ronda nueva y el reparto pasa a la
     *   siguiente silla activa, calculada con la ronda ya cerrada.
     */
    private fun finalize(
        s: GameState,
        before: List<Player>,
        working: List<Player>,
        scores: Map<String, Int>,
        reentries: Map<String, Int>,
        outs: List<String>,
        outCounter: Int,
        now: Long,
    ): GameState {
        val roundStart = s.roundStartedAt
        val durationMs = if (roundStart != null && truthy(roundStart)) now - roundStart else null
        val round = Round(
            n = s.rounds.size + 1,
            scores = scores,
            before = before,
            reentries = reentries,
            outs = outs,
            dealerId = s.dealerId.takeIf { truthy(it) },
            startedAt = roundStart.takeIf { truthy(it) },
            durationMs = durationMs,
        )
        val base = s.copy(players = working, rounds = s.rounds + round, outCounter = outCounter, pending = null)
        val active = working.filter { it.status == PlayerStatus.ACTIVE }
        return when (active.size) {
            1 -> base.copy(winnerId = active[0].id, phase = Phase.FINISHED, finishedAt = now)
            0 -> base.copy(
                winnerId = working.sortedBy { it.total }.firstOrNull()?.id,
                phase = Phase.FINISHED,
                finishedAt = now,
            )
            else -> base.copy(
                phase = Phase.PLAYING,
                roundStartedAt = now,
                dealerId = nextDealerId(base, base.dealerId),
            )
        }
    }

    /** Descarta la ronda pendiente sin sumar nada ("Cancelar carga"). */
    fun cancelPending(s: GameState): GameState = if (s.pending == null) s else s.copy(pending = null)

    /**
     * Deshace la última ronda (`undo`). Sin rondas no hace nada. Restaura los
     * jugadores de antes de esa ronda, recalcula `outCounter` (el mayor
     * `outOrder` que quede, o 0), vuelve a PLAYING aunque la partida hubiera
     * terminado, repone quién repartía esa ronda (si la ronda lo tenía) y
     * reinicia el reloj de la ronda en [now]. También descarta una ronda
     * pendiente. El reloj total (`startedAt`) no se toca.
     */
    fun undo(s: GameState, now: Long): GameState {
        if (s.rounds.isEmpty()) return s
        val last = s.rounds.last()
        val players = last.before
        return s.copy(
            rounds = s.rounds.dropLast(1),
            players = players,
            outCounter = players.mapNotNull { it.outOrder }.maxOrNull() ?: 0,
            winnerId = null,
            phase = Phase.PLAYING,
            finishedAt = null,
            dealerId = if (truthy(last.dealerId)) last.dealerId else s.dealerId,
            roundStartedAt = now,
            pending = null,
        )
    }

    /**
     * Revancha (`rematch`): mismos jugadores (ids, nombres y sillas), todo en
     * cero, y `dealerId = null` para que se vuelva a preguntar quién reparte.
     */
    fun rematch(s: GameState): GameState = s.copy(
        players = s.players.map { it.copy(total = 0, status = PlayerStatus.ACTIVE, outOrder = null, reenganches = 0) },
        rounds = emptyList(),
        outCounter = 0,
        winnerId = null,
        phase = Phase.PLAYING,
        pending = null,
        startedAt = null,
        roundStartedAt = null,
        finishedAt = null,
        dealerId = null,
    )

    /**
     * Nueva partida (`doIt()` dentro de `newGame`): vuelve al SETUP dejando los
     * nombres de los jugadores cargados en los casilleros. Si no había
     * jugadores (o había menos de dos) quedan dos casilleros vacíos.
     *
     * La confirmación "¿Arrancar de nuevo?" es cosa de la pantalla: ver
     * [needsNewGameConfirmation].
     */
    fun newGame(s: GameState): GameState {
        val names = s.players.map { it.name }
        return GameState(setupNames = if (names.size < MIN_PLAYERS) listOf("", "") else names)
    }

    /** El original pedía confirmación para "Nueva partida" sólo si ya había rondas jugadas. */
    fun needsNewGameConfirmation(s: GameState): Boolean = s.rounds.isNotEmpty()

    // ------------------------------------------------------------------
    // Reparto
    // ------------------------------------------------------------------

    /**
     * Siguiente silla activa después de [fromId], dando la vuelta a la mesa y
     * salteando a los que están afuera (`nextDealerId`). Si [fromId] es el
     * único activo, se devuelve a sí mismo. Si no hay ningún activo devuelve
     * [fromId].
     *
     * Rareza del JS que se conserva: si [fromId] no es un jugador se toma la
     * silla 0 como punto de partida, o sea que se empieza a buscar desde la
     * silla 1.
     */
    fun nextDealerId(s: GameState, fromId: String?): String? {
        val n = s.players.size
        var idx = s.players.indexOfFirst { it.id == fromId }
        if (idx < 0) idx = 0
        for (k in 1..n) {
            val p = s.players[(idx + k) % n]
            if (p.status == PlayerStatus.ACTIVE) return p.id
        }
        return fromId // no debería pasar: siempre queda al menos uno activo
    }

    // ------------------------------------------------------------------
    // Vistas derivadas
    // ------------------------------------------------------------------

    /** Jugadores en juego, en orden de silla. */
    fun activePlayers(s: GameState): List<Player> = s.players.filter { it.status == PlayerStatus.ACTIVE }

    /**
     * Orden del tablero: primero los activos de menor a mayor puntaje, después
     * los que están afuera de menor a mayor. Orden estable: en empate se
     * respeta el orden de silla.
     */
    fun boardOrder(s: GameState): List<Player> =
        activePlayers(s).sortedBy { it.total } +
            s.players.filter { it.status == PlayerStatus.OUT }.sortedBy { it.total }

    /**
     * Ids de los "punteros": activos con el menor puntaje. Vacío hasta que se
     * juegue la primera ronda (`showLead = state.rounds.length > 0`).
     */
    fun leaderIds(s: GameState): Set<String> {
        if (s.rounds.isEmpty()) return emptySet()
        val active = activePlayers(s)
        val min = active.minOfOrNull { it.total } ?: return emptySet()
        return active.filter { it.total == min }.mapTo(LinkedHashSet()) { it.id }
    }

    /**
     * Posiciones de la pantalla final: el ganador y después el resto, primero
     * los que más aguantaron (`outOrder` descendente; sin `outOrder` cuenta
     * como 0) y, en empate, menor puntaje primero.
     *
     * Como en el JS, si `winnerId` no corresponde a nadie se toma al primer
     * jugador. Sin jugadores devuelve lista vacía (el JS hubiera fallado).
     */
    fun standings(s: GameState): List<Player> {
        val winner = winnerOf(s) ?: return emptyList()
        val others = s.players.filter { it.id != winner.id }
            .sortedWith(compareByDescending<Player> { it.outOrder ?: 0 }.thenBy { it.total })
        return listOf(winner) + others
    }

    /** El ganador que muestra la pantalla final (`find(players, winnerId) || players[0]`). */
    fun winnerOf(s: GameState): Player? = s.players.firstOrNull { it.id == s.winnerId } ?: s.players.firstOrNull()

    // ------------------------------------------------------------------
    // Vistas para la carga de ronda y la libreta (agregadas en el rediseño; no cambian ninguna regla)
    // ------------------------------------------------------------------

    /**
     * Qué pasaría con cada jugador ACTIVO que tenga puntos en [scores], en orden
     * de silla, si se sumara la ronda ahora. Usa la misma suma saturada que
     * [applyRound] y el mismo criterio de "pasarse" (estrictamente más de
     * [LIMIT]). No decide reenganches ni afueras: eso es de [applyRound].
     *
     * Con las mismas guardas que [applyRound]: fuera de PLAYING o sin
     * repartidor devuelve lista vacía. Ids desconocidos y jugadores afuera se
     * ignoran.
     */
    fun previewRound(s: GameState, scores: Map<String, Int>): List<RoundPreview> {
        if (s.phase != Phase.PLAYING || !truthy(s.dealerId)) return emptyList()
        return s.players.mapNotNull { p ->
            val add = scores[p.id]
            if (p.status != PlayerStatus.ACTIVE || add == null) {
                null
            } else {
                val after = saturatingAdd(p.total, add)
                RoundPreview(playerId = p.id, before = p.total, delta = add, after = after, busts = after > LIMIT)
            }
        }
    }

    /**
     * Total de cada jugador al terminar cada ronda cerrada (con reenganches y
     * afueras ya resueltos). El elemento `i` corresponde a `rounds[i]`; el
     * tamaño es `rounds.size`. Sale de las fotos `before` de la ronda
     * siguiente y, para la última, de `players`.
     */
    fun totalsAfterEachRound(s: GameState): List<Map<String, Int>> =
        s.rounds.indices.map { i ->
            val snapshot = if (i + 1 < s.rounds.size) s.rounds[i + 1].before else s.players
            snapshot.associateTo(LinkedHashMap()) { it.id to it.total }
        }

    /**
     * Para cada jugador que HOY está afuera: número de la ronda en la que quedó
     * afuera definitivamente (la última ronda que lo lista en `outs`).
     */
    fun eliminationRounds(s: GameState): Map<String, Int> {
        val result = LinkedHashMap<String, Int>()
        for (p in s.players) {
            if (p.status != PlayerStatus.OUT) continue
            val round = s.rounds.lastOrNull { p.id in it.outs } ?: continue
            result[p.id] = round.n
        }
        return result
    }

    // ------------------------------------------------------------------
    // Relojes
    // ------------------------------------------------------------------

    /** Tiempo total de partida (`totalMs`): 0 si no arrancó; se congela al terminar. */
    fun totalElapsedMs(s: GameState, now: Long): Long {
        val started = s.startedAt
        if (started == null || !truthy(started)) return 0
        val end = s.finishedAt?.takeIf { truthy(it) } ?: now
        return end - started
    }

    /** Tiempo de la ronda en curso (`roundMs`): 0 si no se está jugando. */
    fun roundElapsedMs(s: GameState, now: Long): Long {
        val started = s.roundStartedAt
        if (started == null || !truthy(started) || s.phase != Phase.PLAYING) return 0
        return now - started
    }

    /**
     * Igual a `fmtDur`: "mm:ss", o "h:mm:ss" a partir de una hora (las horas
     * sin cero a la izquierda). `null`, 0 o negativos dan "00:00".
     */
    fun formatDuration(ms: Long?): String {
        val safe = if (ms == null || ms < 0) 0L else ms
        val total = safe / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val sec = total % 60
        return if (h > 0) "$h:${two(m)}:${two(sec)}" else "${two(m)}:${two(sec)}"
    }

    private fun two(n: Long): String = if (n < 10) "0$n" else n.toString()

    // ------------------------------------------------------------------
    // Entrada de puntajes
    // ------------------------------------------------------------------

    /**
     * Convierte lo tipeado en un casillero de puntaje, igual que `sumRound`:
     * `v.trim() === "" ? 0 : Number(v)`, lo no finito (NaN, ±Infinity) vale 0,
     * y se redondea con `Math.round`.
     *
     * Detalles de JS que se respetan:
     * - `Math.round` redondea los .5 hacia +infinito: 2.5 -> 3, pero −2.5 -> −2.
     * - `Number()` acepta signo, decimales (".5", "5."), exponente ("1e2") y
     *   enteros "0x..", "0o..", "0b.." sin signo; cualquier otra cosa
     *   ("12px", "1,5", "1_000", "5f") es NaN -> 0.
     *
     * Diferencia inevitable: el resultado se recorta al rango de `Int`.
     */
    fun parseScoreInput(text: String): Int {
        val v = jsTrim(text)
        if (v.isEmpty()) return 0
        val n = jsNumber(v)
        if (n.isNaN() || n.isInfinite()) return 0
        // Math.round de Java (>= 7) redondea los empates hacia +infinito, igual que el de JS.
        return Math.round(n).coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
    }

    // OJO: `[0-9]` explícito y no `\d`. En Android (motor ICU) `\d` acepta cualquier dígito
    // Unicode ("٣", "１２"), cosa que la JVM de escritorio no hace; para `Number()` de JS eso es NaN.
    private val JS_DECIMAL = Regex("""[+-]?(?:[0-9]+\.?[0-9]*(?:[eE][+-]?[0-9]+)?|\.[0-9]+(?:[eE][+-]?[0-9]+)?)""")
    private val JS_HEX = Regex("""0[xX][0-9a-fA-F]+""")
    private val JS_OCT = Regex("""0[oO][0-7]+""")
    private val JS_BIN = Regex("""0[bB][01]+""")

    /** `Number(str)` de JS para un string ya recortado y no vacío. */
    private fun jsNumber(v: String): Double = when {
        JS_DECIMAL.matches(v) -> v.toDoubleOrNull() ?: Double.NaN
        v == "Infinity" || v == "+Infinity" -> Double.POSITIVE_INFINITY
        v == "-Infinity" -> Double.NEGATIVE_INFINITY
        JS_HEX.matches(v) -> radixToDouble(v.substring(2), 16)
        JS_OCT.matches(v) -> radixToDouble(v.substring(2), 8)
        JS_BIN.matches(v) -> radixToDouble(v.substring(2), 2)
        else -> Double.NaN
    }

    private fun radixToDouble(digits: String, radix: Int): Double = java.math.BigInteger(digits, radix).toDouble()

    /** Tope de cifras enteras que deja tipear un casillero de puntaje. */
    const val MAX_SCORE_INTEGER_DIGITS = 4

    /** Tope de cifras decimales que deja tipear un casillero de puntaje. */
    const val MAX_SCORE_DECIMAL_DIGITS = 2

    /**
     * Limpia lo que se va tipeando (o pegando) en un casillero de puntaje. Deja:
     * un signo menos inicial opcional (el "−" tipográfico pasa a "-"), hasta
     * [MAX_SCORE_INTEGER_DIGITS] cifras ASCII y, opcionalmente, un separador
     * decimal ("," pasa a ".") con hasta [MAX_SCORE_DECIMAL_DIGITS] cifras.
     *
     * El decimal se conserva para que [parseScoreInput] lo redondee igual que
     * el original ("7.5" -> 8): tirar el separador y pegar las cifras daría 75.
     * El resultado siempre es algo que [parseScoreInput] entiende o cuenta como 0.
     */
    fun sanitizeScoreInput(raw: String): String {
        val sb = StringBuilder()
        var integerDigits = 0
        var decimalDigits = 0
        var hasSeparator = false
        for (c in raw) {
            when {
                c == '-' || c == '\u2212' -> if (sb.isEmpty()) sb.append('-')
                c == '.' || c == ',' -> if (!hasSeparator) {
                    hasSeparator = true
                    sb.append('.')
                }
                c in '0'..'9' -> if (!hasSeparator) {
                    if (integerDigits < MAX_SCORE_INTEGER_DIGITS) {
                        sb.append(c)
                        integerDigits++
                    }
                } else if (decimalDigits < MAX_SCORE_DECIMAL_DIGITS) {
                    sb.append(c)
                    decimalDigits++
                }
            }
        }
        return sb.toString()
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    /** Veracidad de JS para un timestamp opcional: `null` y `0` son falsos. */
    private fun truthy(v: Long?): Boolean = v != null && v != 0L

    /** Veracidad de JS para un string opcional: `null` y `""` son falsos. */
    private fun truthy(v: String?): Boolean = !v.isNullOrEmpty()

    private fun saturatingAdd(a: Int, b: Int): Int =
        (a.toLong() + b.toLong()).coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()

    /** Recorta a [MAX_NAME_LENGTH] unidades UTF-16 sin partir un par sustituto (emoji) al medio. */
    private fun limitName(name: String): String {
        if (name.length <= MAX_NAME_LENGTH) return name
        val cut = name.substring(0, MAX_NAME_LENGTH)
        return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
    }

    /** WhiteSpace + LineTerminator de ECMAScript: lo que saca `String.prototype.trim`. */
    private fun isJsWhitespace(c: Char): Boolean = when (c) {
        '\u0009', '\u000A', '\u000B', '\u000C', '\u000D', '\u0020', '\u00A0', '\u1680',
        '\u2028', '\u2029', '\u202F', '\u205F', '\u3000', '\uFEFF' -> true
        else -> c in '\u2000'..'\u200A'
    }

    /** `String.prototype.trim` de JS (no es idéntico al `trim()` de Kotlin: p. ej. U+FEFF). */
    internal fun jsTrim(text: String): String {
        var start = 0
        var end = text.length
        while (start < end && isJsWhitespace(text[start])) start++
        while (end > start && isJsWhitespace(text[end - 1])) end--
        return text.substring(start, end)
    }
}
