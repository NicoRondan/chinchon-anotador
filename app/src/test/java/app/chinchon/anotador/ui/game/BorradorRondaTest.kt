package app.chinchon.anotador.ui.game

import app.chinchon.anotador.core.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** El reductor del borrador de ronda es puro: se prueba en la JVM, sin Android. */
class BorradorRondaTest {

    private val activos = listOf("a", "b", "c")
    private fun abierto(id: String? = null) = BorradorRonda(ronda = 1).abrir(activos, id)

    @Test
    fun abrir_vaAlPrimeroSinValor_oAlPedido_oAlPrimeroSiEstanTodos() {
        assertEquals("a", abierto().activo)
        assertTrue(abierto().abierto)
        assertEquals("c", abierto("c").activo)
        assertEquals("a", abierto("no-existe").activo)
        val conA = abierto().digito(5).cerrar()
        assertFalse(conA.abierto)
        assertEquals("b", conA.abrir(activos).activo)
        val todos = conA.escribir("b", "1").escribir("c", "2")
        assertEquals("a", todos.abrir(activos).activo)
        assertNull(BorradorRonda(1).abrir(emptyList()).activo)
    }

    @Test
    fun digitos_arman_el_numero_sinAvanzar_y_elCeroInicialSeReemplaza() {
        var b = abierto().digito(1).digito(2)
        assertEquals("12", b.valor("a"))
        assertEquals("a", b.activo)
        b = abierto().digito(0).digito(7)
        assertEquals("7", b.valor("a"))
        b = abierto().digito(0).digito(0)
        assertEquals("0", b.valor("a"))
    }

    @Test
    fun elCuartoDigito_seRechaza_devolviendoLaMismaInstancia() {
        val b = abierto().digito(1).digito(2).digito(3)
        assertSame(b, b.digito(4))
        val negativo = b.signo()
        assertEquals("-123", negativo.valor("a"))
        assertSame(negativo, negativo.digito(4))
    }

    @Test
    fun sinJugadorActivo_lasTeclasNoHacenNada() {
        val b = BorradorRonda(1)
        assertSame(b, b.digito(3))
        assertSame(b, b.signo())
        assertSame(b, b.borrar())
        assertSame(b, b.cerro(activos))
        assertSame(b, b.chinchon(activos))
    }

    @Test
    fun signo_vaYVuelve_elMenosSoloNoEsValor_y_elCeroNoTieneSigno() {
        var b = abierto().signo()
        assertEquals("-", b.valor("a"))
        assertFalse(b.tieneValor("a"))
        b = b.digito(4)
        assertEquals("-4", b.valor("a"))
        assertTrue(b.tieneValor("a"))
        assertEquals("4", b.signo().valor("a"))
        assertEquals("", abierto().signo().signo().valor("a"))
        assertEquals("0", abierto().digito(0).signo().valor("a"))
        assertEquals("-10", abierto().digito(1).digito(0).signo().valor("a"))
    }

    @Test
    fun borrar_sacaDeAUno_y_sinNadaDevuelveLaMismaInstancia() {
        var b = abierto().digito(1).digito(2).signo()
        b = b.borrar()
        assertEquals("-1", b.valor("a"))
        b = b.borrar()
        assertEquals("-", b.valor("a"))
        b = b.borrar()
        assertEquals("", b.valor("a"))
        assertFalse("a" in b.valores)
        assertSame(b, b.borrar())
    }

    @Test
    fun cerro_y_chinchon_fijanElValor_reemplazan_y_pasanAlSiguienteSinCargar() {
        var b = abierto().digito(4).digito(5).cerro(activos)
        assertEquals("0", b.valor("a"))
        assertEquals("b", b.activo)
        b = b.chinchon(activos)
        assertEquals("-10", b.valor("b"))
        assertEquals("c", b.activo)
        b = b.cerro(activos)
        // Ya no falta nadie: se queda donde está.
        assertEquals("c", b.activo)
        assertTrue(b.completo(activos))
    }

    @Test
    fun siguiente_salteaLosCargados_daLaVuelta_y_noSeMueveSiNoFaltaNadie() {
        val b = abierto("c").digito(9).escribir("a", "3")
        assertEquals("b", b.siguiente(activos).activo)
        val soloFaltaA = abierto("c").digito(9).escribir("b", "3")
        assertEquals("a", soloFaltaA.siguiente(activos).activo)
        val completo = soloFaltaA.escribir("a", "1")
        assertSame(completo, completo.siguiente(activos))
        assertSame(completo, completo.siguiente(emptyList()))
    }

    @Test
    fun elegir_cambiaElActivo_abre_y_noEligeAUnoQueNoJuega() {
        val b = BorradorRonda(1).elegir("b", activos)
        assertEquals("b", b.activo)
        assertTrue(b.abierto)
        assertSame(b, b.elegir("afuera", activos))
    }

    @Test
    fun completo_faltan_y_puntajes() {
        var b = abierto()
        assertFalse(b.completo(activos))
        assertEquals(3, b.faltan(activos))
        b = b.digito(7).escribir("b", "-").escribir("c", "-10")
        assertEquals(1, b.faltan(activos))
        assertFalse(b.completo(activos))
        assertEquals(mapOf("a" to 7, "c" to -10), b.puntajes(activos))
        b = b.escribir("b", "0")
        assertTrue(b.completo(activos))
        assertEquals(mapOf("a" to 7, "b" to 0, "c" to -10), b.puntajes(activos))
        assertFalse(BorradorRonda(1).completo(emptyList()))
    }

    @Test
    fun escribir_usaElSaneadoDelMotor() {
        val b = abierto().escribir("a", "1a2b").escribir("b", "7,5").escribir("c", "123456")
        assertEquals(GameEngine.sanitizeScoreInput("1a2b"), b.valor("a"))
        assertEquals("12", b.valor("a"))
        assertEquals("7.5", b.valor("b"))
        assertEquals("1234", b.valor("c"))
        assertEquals(8, b.puntajes(activos)["b"])
        assertEquals("", b.escribir("a", "").valor("a"))
    }
}
