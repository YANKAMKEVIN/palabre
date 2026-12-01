package dev.kevin.palabre.data.online

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout

/** Client HTTP du système : OkHttp sur Android et le bureau, URLSession sur iPhone. */
expect fun platformHttpClient(): HttpClient

/** Délais courts : un salon qui ne répond pas doit se voir tout de suite, pas après une minute. */
internal fun HttpClientConfig<*>.shortTimeouts() {
    install(HttpTimeout) {
        requestTimeoutMillis = TIMEOUT_MS
        connectTimeoutMillis = TIMEOUT_MS
        socketTimeoutMillis = TIMEOUT_MS
    }
}

private const val TIMEOUT_MS = 8000L

/** Les salons en ligne à l'adresse [baseUrl] ; null si l'adresse est vide (jeu en ligne fermé). */
fun firebaseRooms(baseUrl: String): RoomRemote? = baseUrl.takeIf { it.isNotBlank() }?.let { FirebaseRoomRemote(platformHttpClient(), it) }
