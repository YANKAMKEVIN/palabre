package dev.kevin.palabre.data

import dev.kevin.palabre.data.online.RemoteReply
import dev.kevin.palabre.data.online.RoomRemote
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Serveur de salons en mémoire, avec les mêmes règles que la base réelle (docs/regles-palabre.json) :
 * un salon ne se crée qu'une fois, puis `invite`, `coups/<n>` et `abandon` ne s'écrivent qu'une fois.
 */
class FakeRoomRemote : RoomRemote {
    val rooms = LinkedHashMap<String, MutableMap<String, JsonElement>>()
    val moves = LinkedHashMap<String, MutableMap<Int, JsonElement>>()
    var offline = false
    var writes = 0

    /** Codes déjà pris à refuser tels quels (pour simuler une collision). */
    val taken = HashSet<String>()

    override suspend fun read(path: String): RemoteReply {
        if (offline) return RemoteReply.Unreachable
        val code = path.substringAfterLast('/')
        val room = rooms[code] ?: return RemoteReply.Found(null)
        val all = LinkedHashMap(room)
        moves[code]?.takeIf { it.isNotEmpty() }?.let { m -> all["coups"] = JsonObject(m.mapKeys { it.key.toString() }) }
        return RemoteReply.Found(JsonObject(all))
    }

    @Suppress("ReturnCount")
    override suspend fun write(
        path: String,
        json: JsonElement,
    ): RemoteReply {
        if (offline) return RemoteReply.Unreachable
        writes++
        val parts = path.removePrefix("palabre/salons/").split('/')
        val code = parts[0]
        if (parts.size == 1) {
            if (code in rooms || code in taken) return RemoteReply.Denied
            rooms[code] = LinkedHashMap((json as JsonObject))
            return RemoteReply.Found(json)
        }
        val room = rooms[code] ?: return RemoteReply.Denied
        if (parts[1] == "coups") {
            val index = parts[2].toInt()
            val list = moves.getOrPut(code) { LinkedHashMap() }
            if (index in list) return RemoteReply.Denied
            list[index] = json
        } else {
            if (parts[1] in room) return RemoteReply.Denied
            room[parts[1]] = json
        }
        return RemoteReply.Found(json)
    }
}
