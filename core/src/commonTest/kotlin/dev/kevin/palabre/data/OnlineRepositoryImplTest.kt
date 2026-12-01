package dev.kevin.palabre.data

import app.cash.turbine.test
import dev.kevin.palabre.data.online.toRoom
import dev.kevin.palabre.data.repository.OnlineRepositoryImpl
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.match.MatchController
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room
import dev.kevin.palabre.domain.online.RoomCodes
import dev.kevin.palabre.domain.usecase.CreateRoomUseCase
import dev.kevin.palabre.domain.usecase.IsOnlineAvailableUseCase
import dev.kevin.palabre.domain.usecase.JoinRoomUseCase
import dev.kevin.palabre.domain.usecase.ResignOnlineUseCase
import dev.kevin.palabre.domain.usecase.RoomUpdate
import dev.kevin.palabre.domain.usecase.SendOnlineMoveUseCase
import dev.kevin.palabre.domain.usecase.WatchRoomUseCase
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OnlineRepositoryImplTest {
    private val remote = FakeRoomRemote()
    private val repo = OnlineRepositoryImpl(remote, Random(7))

    private fun <T> OnlineResult<T>.ok(): T = assertIs<OnlineResult.Ok<T>>(this).value

    private fun OnlineResult<*>.error(): OnlineError = assertIs<OnlineResult.Failure>(this).error

    @Test
    fun `deux telephones - creer - rejoindre - jouer chacun son tour - abandonner`() =
        runTest {
            val created = CreateRoomUseCase(repo, Random(1))(GameId.DAMES, "Kevin").ok()
            assertEquals(RoomCodes.LENGTH, created.code.length)
            assertFalse(created.isFull)
            assertEquals("Kevin", created.name(0))
            assertNull(created.name(1))

            // L'invité tape le code avec des espaces et en minuscules.
            val typed =
                created.code
                    .lowercase()
                    .chunked(3)
                    .joinToString(" ")
            val joined = JoinRoomUseCase(repo)(typed, "Awa").ok()
            assertEquals("Awa", joined.guest)
            assertEquals(OnlineError.FULL, JoinRoomUseCase(repo)(created.code, "Trois").error())

            // Les deux côtés rejouent la même liste de coups.
            val host = assertNotNull(MatchController.replay(DamesGame, repo.fetch(created.code).ok().record()))
            repeat(6) { i ->
                val move = DamesGame.notation(host.legal.first())
                assertEquals(Unit, SendOnlineMoveUseCase(repo)(created.code, i, move).ok())
                assertTrue(host.playNotation(move))
            }
            // Un coup déjà publié ne peut pas être réécrit.
            assertEquals(OnlineError.REFUSED, repo.sendMove(created.code, 2, "triche").error())
            val seen = repo.fetch(created.code).ok()
            assertEquals(host.record.moves, seen.moves)
            assertEquals(MatchMode.ONLINE, seen.record().mode)
            val guest = assertNotNull(MatchController.replay(DamesGame, seen.record()))
            assertEquals(host.state, guest.state)

            assertNull(seen.resigned)
            ResignOnlineUseCase(repo)(created.code, 1).ok()
            assertEquals(1, repo.fetch(created.code).ok().resigned)
            assertEquals(OnlineError.REFUSED, repo.resign(created.code, 0).error())
        }

    @Test
    fun `code inconnu - code mal forme - reseau coupe`() =
        runTest {
            assertEquals(OnlineError.NOT_FOUND, repo.fetch("ABCDEF").error())
            assertEquals(OnlineError.NOT_FOUND, JoinRoomUseCase(repo)("abc", "Awa").error())
            assertEquals(OnlineError.NOT_FOUND, JoinRoomUseCase(repo)("ABCDEF", "Awa").error())
            assertEquals(0, remote.writes)
            remote.offline = true
            assertEquals(OnlineError.NETWORK, repo.create(GameId.AWALE, "Kevin", 0).error())
            assertEquals(OnlineError.NETWORK, repo.fetch("ABCDEF").error())
            assertEquals(OnlineError.NETWORK, repo.sendMove("ABCDEF", 0, "2").error())
            assertEquals(OnlineError.NETWORK, repo.join("ABCDEF", "Awa").error())
        }

    @Test
    fun `un code deja pris est retire - et l'on renonce apres quelques essais`() =
        runTest {
            val first = RoomCodes.generate(Random(7))
            remote.taken += first
            val room = repo.create(GameId.AWALE, "Kevin", 1).ok()
            assertTrue(room.code != first)
            assertEquals(1, room.starter)
            val stuck = FakeRoomRemote()
            val codes = Random(3).let { r -> List(4) { RoomCodes.generate(r) } }
            stuck.taken += codes
            assertEquals(OnlineError.REFUSED, OnlineRepositoryImpl(stuck, Random(3)).create(GameId.AWALE, "K", 0).error())
        }

    @Test
    fun `sans serveur - tout repond que le jeu en ligne n'est pas ouvert`() =
        runTest {
            val local = OnlineRepositoryImpl(null)
            assertFalse(IsOnlineAvailableUseCase(local)())
            assertTrue(IsOnlineAvailableUseCase(repo)())
            assertEquals(OnlineError.NOT_CONFIGURED, local.create(GameId.AWALE, "K", 0).error())
            assertEquals(OnlineError.NOT_CONFIGURED, local.join("ABCDEF", "K").error())
            assertEquals(OnlineError.NOT_CONFIGURED, local.fetch("ABCDEF").error())
            assertEquals(OnlineError.NOT_CONFIGURED, local.sendMove("ABCDEF", 0, "2").error())
            assertEquals(OnlineError.NOT_CONFIGURED, local.resign("ABCDEF", 0).error())
        }

    @Test
    fun `suivi d'un salon - nouvelles versions seulement - la panne garde le dernier salon connu`() =
        runTest {
            val room = repo.create(GameId.AWALE, "Kevin", 0).ok()
            WatchRoomUseCase(repo)(room.code, intervalMs = 10).test {
                assertEquals(RoomUpdate(room, true), awaitItem())
                repo.join(room.code, "Awa").ok()
                assertEquals("Awa", awaitItem().room?.guest)
                repo.sendMove(room.code, 0, "2").ok()
                assertEquals(listOf("2"), awaitItem().room?.moves)
                remote.offline = true
                val lost = awaitItem()
                assertFalse(lost.connected)
                assertEquals(listOf("2"), lost.room?.moves)
                remote.offline = false
                assertTrue(awaitItem().connected)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `lecture mefiante d'un salon recu du reseau`() {
        fun room(json: String): Room? = Json.parseToJsonElement(json).toRoom("ABCDEF")
        val ok = assertNotNull(room("""{"jeu":"awale","hote":"Kevin","premier":1,"coups":["2","8"],"invite":"Awa","abandon":0}"""))
        assertEquals(Room("ABCDEF", GameId.AWALE, "Kevin", "Awa", 1, listOf("2", "8"), 0), ok)
        // La base renvoie un objet à clés numériques quand la liste a un trou : on s'arrête au trou.
        assertEquals(listOf("2"), room("""{"jeu":"awale","hote":"K","premier":0,"coups":{"0":"2","2":"5"}}""")?.moves)
        assertEquals(listOf("2"), room("""{"jeu":"awale","hote":"K","premier":0,"coups":["2",null,"5"]}""")?.moves)
        assertEquals(emptyList(), room("""{"jeu":"dames","hote":"K","premier":0}""")?.moves)
        assertNull(room("""{"jeu":"echecs","hote":"K","premier":0}"""))
        assertNull(room("""{"jeu":"awale","premier":0}"""))
        assertNull(room("""{"jeu":"awale","hote":"K","premier":2}"""))
        assertNull(room("""{"jeu":"awale","hote":"K","premier":0,"coups":"2"}"""))
        assertNull(room("""{"jeu":"awale","hote":"K","premier":0,"coups":[${List(2001) { "\"0\"" }.joinToString(",")}]}"""))
        assertNull(room("[]"))
        assertNull(room("""{"jeu":"awale","hote":"K","premier":0,"abandon":7}""")?.resigned)
        assertEquals(16, room("""{"jeu":"awale","hote":"${"k".repeat(60)}","premier":0}""")?.host?.length)
    }

    @Test
    fun `codes de salon`() {
        val code = RoomCodes.generate(Random(5))
        assertEquals(code, RoomCodes.normalize(" ${code.lowercase().take(3)}-${code.lowercase().drop(3)} "))
        assertNull(RoomCodes.normalize("ABC"))
        assertNull(RoomCodes.normalize("ABCDE0"))
        assertNull(RoomCodes.normalize("ABCDEFG"))
        assertTrue(code.all { it in RoomCodes.ALPHABET })
    }
}
