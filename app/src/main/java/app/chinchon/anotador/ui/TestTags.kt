package app.chinchon.anotador.ui

/**
 * Etiquetas estables (`Modifier.testTag`) para los tests de UI y el catálogo
 * de capturas. Son parte del contrato con `app/src/test`: un rediseño puede
 * cambiar textos, colores y estructura, pero tiene que conservar estas
 * etiquetas (o migrarlas a conciencia, actualizando los tests y
 * docs/CAPTURAS.md).
 */
object TestTags {
    // Setup
    const val SETUP_SCREEN = "setup-screen"
    const val SETUP_ADD = "setup-add"
    const val SETUP_START = "setup-start"
    const val SETUP_ERROR = "setup-error"
    fun setupName(index: Int) = "setup-name-$index"
    fun setupRemove(index: Int) = "setup-remove-$index"

    // Quién reparte primero
    const val DEALER_SCREEN = "dealer-screen"
    const val DEALER_EXIT = "dealer-exit"
    fun dealerOption(playerId: String) = "dealer-option-$playerId"

    // Partida
    const val GAME_SCREEN = "game-screen"
    const val GAME_ROUND_LABEL = "game-round-label"
    const val GAME_UNDO = "game-undo"
    const val GAME_NEW = "game-new"
    const val TIMER_GAME = "timer-game"
    const val TIMER_ROUND = "timer-round"
    const val DEALER_NAME = "dealer-name"
    const val ROUND_SUBMIT = "round-submit"
    const val ROUND_OPEN = "round-open"

    // Teclado de puntos (sólo existe en estado Carga)
    const val PAD = "pad"
    const val PAD_CLOSE = "pad-close"
    const val PAD_NEXT = "pad-next"
    const val PAD_SIGN = "pad-sign"
    const val PAD_BACK = "pad-back"
    const val PAD_ZERO = "pad-zero"
    const val PAD_CHINCHON = "pad-chinchon"
    fun padDigit(d: Int) = "pad-digit-$d"
    const val HISTORY_TOGGLE = "history-toggle"
    fun playerCard(playerId: String) = "player-card-$playerId"
    fun playerTotal(playerId: String) = "player-total-$playerId"
    fun scoreField(playerId: String) = "score-field-$playerId"
    fun playerPreview(playerId: String) = "player-preview-$playerId"
    fun historyRound(n: Int) = "history-round-$n"

    // Reenganche
    const val REENTRY_SHEET = "reentry-sheet"
    const val REENTRY_CANCEL = "reentry-cancel"
    const val REENTRY_CONFIRM = "reentry-confirm"
    fun reentryIn(playerId: String) = "reentry-in-$playerId"
    fun reentryOut(playerId: String) = "reentry-out-$playerId"

    // Confirmación de nueva partida
    const val CONFIRM_DIALOG = "confirm-dialog"
    const val CONFIRM_CANCEL = "confirm-cancel"
    const val CONFIRM_ACCEPT = "confirm-accept"

    // Final
    const val FINISHED_SCREEN = "finished-screen"
    const val WINNER_NAME = "winner-name"
    const val FINISHED_REMATCH = "finished-rematch"
    const val FINISHED_NEW = "finished-new"
    const val FINISHED_UNDO = "finished-undo"
    fun standing(position: Int) = "standing-$position"
}
