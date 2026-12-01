package dev.kevin.palabre.data.online

import dev.kevin.kit.save.Lenient
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.match.MatchController
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.online.Room
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private const val MAX_NOTATION = 64

/** Document d'un salon tel qu'il est créé (sans invité ni coup). */
fun newRoomJson(
    game: GameId,
    hostName: String,
    starter: Int,
): JsonObject =
    buildJsonObject {
        put("jeu", game.code)
        put("hote", hostName.take(Progress.MAX_NAME))
        put("premier", starter)
    }

/**
 * Lit un salon reçu du réseau, avec méfiance : tout ce qui n'a pas la forme attendue rend le salon
 * illisible (null). La base renvoie la liste des coups en tableau, ou en objet à clés numériques.
 */
@Suppress("ReturnCount")
fun JsonElement.toRoom(code: String): Room? {
    val o = this as? JsonObject ?: return null
    val game = GameId.fromCode(Lenient.string(o["jeu"])) ?: return null
    val host = Lenient.string(o["hote"])?.take(Progress.MAX_NAME) ?: return null
    val starter = Lenient.integer(o["premier"])?.toInt()?.takeIf { it in 0..1 } ?: return null
    val moves = moves(o["coups"]) ?: return null
    return Room(
        code = code,
        game = game,
        host = host,
        guest = Lenient.string(o["invite"])?.take(Progress.MAX_NAME),
        starter = starter,
        moves = moves,
        resigned = Lenient.integer(o["abandon"])?.toInt()?.takeIf { it in 0..1 },
    )
}

/** Coups dans l'ordre, jusqu'au premier trou (un coup manquant arrête la liste : il arrivera plus tard). */
@Suppress("ReturnCount")
private fun moves(e: JsonElement?): List<String>? {
    val raw: List<JsonElement?> =
        when (e) {
            null -> return emptyList()
            is JsonArray -> e
            is JsonObject -> List(e.size) { e[it.toString()] }
            else -> return null
        }
    if (raw.size > MatchController.MAX_MOVES) return null
    val out = ArrayList<String>(raw.size)
    for (m in raw) out.add(Lenient.string(m)?.takeIf { it.length <= MAX_NOTATION } ?: break)
    return out
}
