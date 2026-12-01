package dev.kevin.palabre.data

import dev.kevin.palabre.data.online.FirebaseRoomRemote
import dev.kevin.palabre.data.online.RemoteReply
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class FirebaseRoomRemoteTest {
    private class Seen(
        val method: HttpMethod,
        val url: String,
        val body: String,
    )

    private val seen = ArrayList<Seen>()

    private fun remote(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = "null",
        fail: Boolean = false,
    ): FirebaseRoomRemote {
        val engine =
            MockEngine { request ->
                seen += Seen(request.method, request.url.toString(), request.body.toByteArray().decodeToString())
                check(!fail) { "réseau coupé" }
                respond(body, status)
            }
        return FirebaseRoomRemote(HttpClient(engine), "https://exemple.firebasedatabase.app/")
    }

    @Test
    fun `lecture - GET sur le chemin en json - rien a cette adresse vaut null`() =
        runTest {
            val found = remote(body = """{"jeu":"awale"}""").read("palabre/salons/ABCDEF")
            assertEquals("""{"jeu":"awale"}""", assertIs<RemoteReply.Found>(found).json.toString())
            assertEquals(HttpMethod.Get, seen.last().method)
            assertEquals("https://exemple.firebasedatabase.app/palabre/salons/ABCDEF.json", seen.last().url)
            assertNull(assertIs<RemoteReply.Found>(remote().read("x")).json)
        }

    @Test
    fun `ecriture - PUT du document JSON`() =
        runTest {
            val reply = remote(body = "\"2\"").write("palabre/salons/ABCDEF/coups/0", JsonPrimitive("2"))
            assertIs<RemoteReply.Found>(reply)
            assertEquals(HttpMethod.Put, seen.last().method)
            assertEquals("\"2\"", seen.last().body)
            assertEquals("https://exemple.firebasedatabase.app/palabre/salons/ABCDEF/coups/0.json", seen.last().url)
        }

    @Test
    fun `refus des regles - panne du serveur - reseau coupe - reponse illisible`() =
        runTest {
            assertEquals(RemoteReply.Denied, remote(HttpStatusCode.Unauthorized, """{"error":"Permission denied"}""").read("x"))
            assertEquals(RemoteReply.Denied, remote(HttpStatusCode.Forbidden).write("x", JsonPrimitive(1)))
            assertEquals(RemoteReply.Unreachable, remote(HttpStatusCode.ServiceUnavailable).read("x"))
            assertEquals(RemoteReply.Unreachable, remote(fail = true).read("x"))
            assertEquals(RemoteReply.Unreachable, remote(body = "<html>portail captif</html>").read("x"))
        }
}
