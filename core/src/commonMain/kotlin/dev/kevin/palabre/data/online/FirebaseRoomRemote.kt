package dev.kevin.palabre.data.online

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull

/**
 * Firebase Realtime Database par son interface REST, sans SDK : `GET` et `PUT` sur `<base>/<chemin>.json`.
 * L'adresse n'est pas un secret ; ce sont les règles de la base (docs/EN-LIGNE.md) qui la protègent.
 */
class FirebaseRoomRemote(
    private val client: HttpClient,
    baseUrl: String,
) : RoomRemote {
    private val base = baseUrl.trimEnd('/')

    override suspend fun read(path: String): RemoteReply = call { client.get(url(path)) }

    override suspend fun write(
        path: String,
        json: JsonElement,
    ): RemoteReply =
        call {
            client.put(url(path)) {
                contentType(ContentType.Application.Json)
                setBody(json.toString())
            }
        }

    private fun url(path: String) = "$base/$path.json"

    private suspend fun call(request: suspend () -> HttpResponse): RemoteReply =
        try {
            val response = request()
            if (response.status.isSuccess()) {
                val parsed = Json.parseToJsonElement(response.bodyAsText())
                RemoteReply.Found(parsed.takeIf { it !is JsonNull })
            } else if (response.status.value in CLIENT_ERRORS) {
                RemoteReply.Denied
            } else {
                RemoteReply.Unreachable
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SerializationException) {
            RemoteReply.Unreachable
        } catch (
            @Suppress("TooGenericExceptionCaught") _: Exception,
        ) {
            // Pas de réseau, délai dépassé, TLS : pour le joueur, c'est « hors ligne ».
            RemoteReply.Unreachable
        }

    private companion object {
        val CLIENT_ERRORS = 400..499
    }
}
