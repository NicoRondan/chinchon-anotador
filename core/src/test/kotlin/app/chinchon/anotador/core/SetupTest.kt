package app.chinchon.anotador.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class SetupTest {

    @Test
    fun `estado inicial - setup con dos casilleros vacios`() {
        val s = GameEngine.freshState()
        assertEquals(Phase.SETUP, s.phase)
        assertEquals(listOf("", ""), s.setupNames)
        assertEquals(emptyList<Player>(), s.players)
        assertEquals(emptyList<Round>(), s.rounds)
        assertEquals(0, s.outCounter)
        assertNull(s.winnerId); assertNull(s.pending); assertNull(s.dealerId)
        assertNull(s.startedAt); assertNull(s.roundStartedAt); assertNull(s.finishedAt)
    }

    @Test
    fun `constantes del original`() {
        assertEquals(8, GameEngine.MAX_PLAYERS)
        assertEquals(100, GameEngine.LIMIT)
        assertEquals(20, GameEngine.MAX_NAME_LENGTH)
        assertEquals("Cargá al menos dos jugadores para empezar.", GameEngine.ERROR_MIN_PLAYERS)
    }

    @Test
    fun `setSetupName guarda el texto tal cual, sin recortar espacios`() {
        val s = GameEngine.setSetupName(GameEngine.freshState(), 1, "  Ana ")
        assertEquals(listOf("", "  Ana "), s.setupNames)
    }

    @Test
    fun `setSetupName con indice invalido no cambia nada`() {
        val s = GameEngine.freshState()
        assertSame(s, GameEngine.setSetupName(s, 2, "Ana"))
        assertSame(s, GameEngine.setSetupName(s, -1, "Ana"))
    }

    @Test
    fun `setSetupName limita a 20 caracteres como el maxlength del input`() {
        val s = GameEngine.setSetupName(GameEngine.freshState(), 0, "123456789012345678901234")
        assertEquals("12345678901234567890", s.setupNames[0])
    }

    @Test
    fun `setSetupName no parte un emoji al medio al limitar`() {
        val name = "1234567890123456789" + "😀" // el emoji ocupa las posiciones 20 y 21
        val s = GameEngine.setSetupName(GameEngine.freshState(), 0, name)
        assertEquals("1234567890123456789", s.setupNames[0])
    }

    @Test
    fun `setSetupName fuera del setup no cambia nada`() {
        val s = T.started("Ana", "Beto")
        assertSame(s, GameEngine.setSetupName(s, 0, "Otro"))
    }

    @Test
    fun `addSetupPlayer agrega casilleros hasta 8 y despues no hace nada`() {
        var s = GameEngine.freshState()
        repeat(6) { s = GameEngine.addSetupPlayer(s) }
        assertEquals(8, s.setupNames.size)
        assertSame(s, GameEngine.addSetupPlayer(s))
    }

    @Test
    fun `addSetupPlayer conserva lo tipeado`() {
        val s = GameEngine.addSetupPlayer(T.setup("Ana", "Beto"))
        assertEquals(listOf("Ana", "Beto", ""), s.setupNames)
    }

    @Test
    fun `removeSetupPlayer quita el casillero indicado`() {
        val s = GameEngine.removeSetupPlayer(T.setup("Ana", "Beto", "Caro"), 1)
        assertEquals(listOf("Ana", "Caro"), s.setupNames)
    }

    @Test
    fun `removeSetupPlayer nunca baja de dos casilleros`() {
        val s = T.setup("Ana", "Beto")
        assertSame(s, GameEngine.removeSetupPlayer(s, 0))
    }

    @Test
    fun `removeSetupPlayer con indice invalido no cambia nada`() {
        val s = T.setup("Ana", "Beto", "Caro")
        assertSame(s, GameEngine.removeSetupPlayer(s, 3))
        assertSame(s, GameEngine.removeSetupPlayer(s, -1))
    }

    @Test
    fun `add y remove fuera del setup no cambian nada`() {
        val s = T.started("Ana", "Beto")
        assertSame(s, GameEngine.addSetupPlayer(s))
        assertSame(s, GameEngine.removeSetupPlayer(s, 0))
    }

    @Test
    fun `startGame con menos de dos nombres devuelve null`() {
        assertNull(GameEngine.startGame(GameEngine.freshState()))
        assertNull(GameEngine.startGame(T.setup("Ana", "")))
        assertNull(GameEngine.startGame(T.setup("Ana", "   ", "\t")))
    }

    @Test
    fun `startGame recorta nombres, descarta vacios y numera los ids despues de filtrar`() {
        val s = GameEngine.startGame(T.setup("", "  Ana ", "   ", "Beto", ""))!!
        assertEquals(Phase.PLAYING, s.phase)
        assertEquals(
            listOf(Player("p0", "Ana", 0, PlayerStatus.ACTIVE, null, 0), Player("p1", "Beto", 0, PlayerStatus.ACTIVE, null, 0)),
            s.players,
        )
    }

    @Test
    fun `startGame deja la partida sin reparto ni relojes`() {
        val s = T.started("Ana", "Beto", "Caro")
        assertNull(s.dealerId); assertNull(s.startedAt); assertNull(s.roundStartedAt); assertNull(s.finishedAt)
        assertEquals(0, s.outCounter); assertNull(s.winnerId); assertNull(s.pending)
        assertEquals(emptyList<Round>(), s.rounds)
        assertEquals(listOf("", ""), s.setupNames) // como en el JS, el estado nuevo no arrastra setupNames
    }

    @Test
    fun `startGame permite nombres repetidos`() {
        val s = T.started("Ana", "Ana")
        assertEquals(listOf("p0", "p1"), s.players.map { it.id })
        assertEquals(listOf("Ana", "Ana"), s.players.map { it.name })
    }

    @Test
    fun `startGame con ocho jugadores`() {
        val s = T.started("A", "B", "C", "D", "E", "F", "G", "H")
        assertEquals((0..7).map { "p$it" }, s.players.map { it.id })
    }

    @Test
    fun `startGame recorta como String trim de JS - incluye NBSP y BOM`() {
        val s = GameEngine.startGame(T.setup("\u00A0Ana\u00A0", "\uFEFFBeto\u2003", "\uFEFF"))!!
        assertEquals(listOf("Ana", "Beto"), s.players.map { it.name })
    }

    @Test
    fun `startGame no recorta caracteres de control que JS no considera espacio`() {
        // U+001F es "espacio" para Kotlin.trim() pero no para JS.
        val s = GameEngine.startGame(T.setup("\u001FAna", "Beto"))!!
        assertEquals("\u001FAna", s.players[0].name)
    }

    @Test
    fun `chooseFirstDealer arranca los dos relojes`() {
        val s = GameEngine.chooseFirstDealer(T.started("Ana", "Beto", "Caro"), "p1", 5_000)
        assertEquals("p1", s.dealerId)
        assertEquals(5_000L, s.startedAt)
        assertEquals(5_000L, s.roundStartedAt)
        assertNull(s.finishedAt)
        assertEquals(Phase.PLAYING, s.phase)
    }

    @Test
    fun `chooseFirstDealer con id desconocido no cambia nada`() {
        val s = T.started("Ana", "Beto")
        assertSame(s, GameEngine.chooseFirstDealer(s, "p9", 5_000))
    }

    @Test
    fun `newGame vuelve al setup con los nombres de los jugadores`() {
        val s = GameEngine.newGame(T.playing("Ana", "Beto", "Caro"))
        assertEquals(GameEngine.freshState().copy(setupNames = listOf("Ana", "Beto", "Caro")), s)
    }

    @Test
    fun `newGame desde el setup deja dos casilleros vacios`() {
        assertEquals(GameEngine.freshState(), GameEngine.newGame(T.setup("Ana", "Beto", "Caro")))
    }

    @Test
    fun `newGame despues de terminar conserva nombres y borra todo lo demas`() {
        var s = T.playing("Ana", "Beto")
        s = with(T) { s.round(120, 5) }
        assertEquals(Phase.FINISHED, s.phase)
        val n = GameEngine.newGame(s)
        assertEquals(Phase.SETUP, n.phase)
        assertEquals(listOf("Ana", "Beto"), n.setupNames)
        assertEquals(emptyList<Player>(), n.players)
        assertEquals(emptyList<Round>(), n.rounds)
        assertNull(n.winnerId); assertNull(n.startedAt); assertNull(n.finishedAt)
    }

    @Test
    fun `needsNewGameConfirmation solo cuando ya hay rondas`() {
        val s = T.playing("Ana", "Beto")
        assertEquals(false, GameEngine.needsNewGameConfirmation(s))
        assertEquals(true, GameEngine.needsNewGameConfirmation(with(T) { s.round(1, 2) }))
    }

    @Test
    fun `desde newGame se puede volver a empezar con los mismos nombres`() {
        val again = GameEngine.startGame(GameEngine.newGame(T.playing("Ana", "Beto", "Caro")))!!
        assertEquals(listOf("Ana", "Beto", "Caro"), again.players.map { it.name })
    }
}
