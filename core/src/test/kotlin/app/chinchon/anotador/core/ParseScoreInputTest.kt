package app.chinchon.anotador.core

import org.junit.Assert.assertEquals
import org.junit.Test

/** `parseScoreInput` tiene que dar lo mismo que `Math.round(Number(v))` (o 0) del original. */
class ParseScoreInputTest {

    private fun check(expected: Int, vararg inputs: String) {
        for (input in inputs) assertEquals("parseScoreInput(\"$input\")", expected, GameEngine.parseScoreInput(input))
    }

    @Test
    fun `vacio o solo espacios es cero`() = check(0, "", " ", "   ", "\t", "\n", "\u00A0")

    @Test
    fun `enteros comunes`() {
        check(0, "0", "-0", "+0", "000")
        check(7, "7", "+7", "007", " 7 ", "\t7\n", "7.0", "7.")
        check(-10, "-10", " -10 ", "-10.0")
        check(100, "100", "1e2", "1E2", "1.0e+2", "10e1")
        check(12345, "12345")
    }

    @Test
    fun `decimales - Math round redondea los punto cinco hacia arriba`() {
        check(3, "2.5", "2.5000", "2.6", "3.4", "3.49999")
        check(1, "0.5", ".5", "1.49", "0.50001")
        check(0, "0.49", "0.4999999", ".4")
    }

    @Test
    fun `decimales negativos - menos 2 coma 5 da menos 2 como en JS`() {
        check(-2, "-2.5", "-2.4", "-1.5000001")
        check(-3, "-2.51", "-3.5", "-3.4")
        check(0, "-0.5", "-0.4", "-.5")
        check(-1, "-0.51", "-1.5", "-1.4")
        check(-10, "-10.5")
        check(-11, "-10.51")
    }

    @Test
    fun `el caso borde clasico de floor(x + 0,5) no falla`() = check(0, "0.49999999999999994")

    @Test
    fun `lo que Number de JS no entiende vale cero`() =
        check(0, "abc", "12px", "1,5", "1_0", "1 2", "--5", "5-", "+-5", "e5", ".", "-", "+", "1e", "1e+", "٣", "५")

    @Test
    fun `formatos que Java acepta pero JS no valen cero`() = check(0, "5f", "5d", "5L", "0x1p3", "NaN", "1e2f")

    @Test
    fun `infinito y desbordes de double valen cero`() = check(0, "Infinity", "+Infinity", "-Infinity", "1e400", "-1e400")

    @Test
    fun `hexa, octal y binario sin signo como Number de JS`() {
        check(16, "0x10", "0X10")
        check(255, "0xff", "0xFF")
        check(15, "0o17", "0O17")
        check(5, "0b101", "0B101")
        check(0, "-0x10", "+0x10", "0x", "0b2", "0o8", "0x1.8")
    }

    @Test
    fun `numeros enormes se recortan al rango de Int`() {
        check(Int.MAX_VALUE, "2147483647", "2147483648", "99999999999", "1e18", "1e300")
        check(Int.MIN_VALUE, "-2147483648", "-2147483649", "-1e18")
    }

    @Test
    fun `notacion exponencial chica`() {
        check(0, "1e-7", "4e-1")
        check(1, "5e-1")
        check(15, "1.5e1")
    }

    /**
     * `Number()` de JS sólo entiende cifras ASCII. La expresión regular del motor usa `[0-9]`
     * explícito a propósito: en Android `\d` acepta cualquier dígito Unicode (acá, en la JVM, no),
     * así que este test documenta el contrato aunque no pueda reproducir el motor de Android.
     */
    @Test
    fun `cifras que no son ASCII valen cero y nunca tiran excepcion`() =
        check(0, "\u0663", "\u0663\u0664", "\uFF11\uFF12", "1\u0663", "\u0663.5", "1e\u0663", "-\u0967", "\u0667.\u0665e\u0662")

    private fun clean(expected: String, vararg inputs: String) {
        for (input in inputs) assertEquals("sanitizeScoreInput(\"$input\")", expected, GameEngine.sanitizeScoreInput(input))
    }

    @Test
    fun `sanitizar - enteros y signo menos inicial`() {
        clean("", "", "abc", " ", "+", "e")
        clean("7", "7", " 7 ", "+7", "7a", "a7")
        clean("-10", "-10", "\u221210", "-1-0", "--10", "-10-")
        clean("10", "1-0", "10-")
        clean("-", "-", "\u2212", "--")
        clean("1234", "1234", "12345", "123456789", "1 2 3 4 5")
        clean("-1234", "-12345")
    }

    @Test
    fun `sanitizar - el decimal se conserva en vez de pegar las cifras`() {
        clean("7.5", "7.5", "7,5", "7.5.", "7..5", "7,.5")
        clean("2.5", "2.5")
        clean("7.", "7.", "7,")
        clean(".5", ".5", ",5")
        clean("-.5", "-.5")
        clean("1.25", "1.25", "1.259", "1.2.5")
        clean("1234.67", "12345.678")
        // Lo importante: "7.5" vale 8 como en el original, no 75.
        assertEquals(8, GameEngine.parseScoreInput(GameEngine.sanitizeScoreInput("7.5")))
        assertEquals(8, GameEngine.parseScoreInput(GameEngine.sanitizeScoreInput("7,5")))
        assertEquals(3, GameEngine.parseScoreInput(GameEngine.sanitizeScoreInput("2.5")))
    }

    @Test
    fun `sanitizar - descarta cifras no ASCII, exponentes y letras`() {
        clean("", "\u0663", "\uFF11\uFF12")
        clean("12", "1e2", "1\u06632", "0x12".drop(2))
        clean("012", "0x12")
    }

    @Test
    fun `sanitizar - es idempotente y el resultado siempre se puede interpretar`() {
        val samples = listOf("", "-", ".", "-.", "7.5", "-10", "12345.678", "1,5", "abc", "\u22123,999", "0.5", "--..12")
        for (raw in samples) {
            val once = GameEngine.sanitizeScoreInput(raw)
            assertEquals("idempotente: \"$raw\"", once, GameEngine.sanitizeScoreInput(once))
            GameEngine.parseScoreInput(once) // no tira
            assert(Regex("-?[0-9]{0,4}(\\.[0-9]{0,2})?").matches(once)) { "forma inesperada: \"$once\"" }
        }
    }
}
