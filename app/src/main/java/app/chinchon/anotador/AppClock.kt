package app.chinchon.anotador

/**
 * Única fuente de "la hora actual" de la app (marcas de tiempo de la partida
 * y relojes en pantalla).
 *
 * En producción es siempre `System.currentTimeMillis()`. Existe para que los
 * tests JVM (capturas de pantalla y flujos de UI) puedan fijar la hora y que
 * los relojes muestren valores reproducibles. Ningún código de producción
 * debe llamar a [setForTest].
 */
object AppClock {

    private val system: () -> Long = { System.currentTimeMillis() }

    @Volatile
    private var source: () -> Long = system

    /** Epoch ms actual. */
    fun now(): Long = source()

    /** SÓLO TESTS: reemplaza la fuente de hora; `null` vuelve al reloj del sistema. */
    fun setForTest(nowProvider: (() -> Long)?) {
        source = nowProvider ?: system
    }
}
