package dev.kevin.palabre.data.online

import kotlinx.serialization.json.JsonElement

/** Réponse d'un serveur de salons à une lecture ou une écriture. */
sealed interface RemoteReply {
    /** Lecture réussie ; [json] vaut null quand rien n'existe à cette adresse. */
    data class Found(
        val json: JsonElement?,
    ) : RemoteReply

    /** Le serveur a répondu non (règles d'accès, donnée déjà présente). */
    data object Denied : RemoteReply

    /** Le serveur n'a pas pu être joint. */
    data object Unreachable : RemoteReply
}

/** Le peu qu'il faut d'un serveur : lire et écrire un document JSON à un chemin. */
interface RoomRemote {
    suspend fun read(path: String): RemoteReply

    suspend fun write(
        path: String,
        json: JsonElement,
    ): RemoteReply
}
