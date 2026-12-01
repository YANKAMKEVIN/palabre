package dev.kevin.palabre.data.save

import dev.kevin.kit.save.Lenient
import dev.kevin.kit.save.SaveFormat
import dev.kevin.palabre.domain.ai.AiLevels
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.game.Games
import dev.kevin.palabre.domain.match.MatchController
import dev.kevin.palabre.domain.model.GameSettings
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.model.Streak
import dev.kevin.palabre.domain.model.Tally
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

private const val BIG = 1_000_000_000L
private const val MAX_SAFE_INTEGER = 9_007_199_254_740_991L
private const val MAX_NOTATION = 64
private const val MAX_STATS = 64

/**
 * Format de sauvegarde de Palabre (version 1). Chaque champ est relu avec méfiance : une sauvegarde
 * abîmée perd au pire le champ fautif, jamais le reste, et ne fait jamais planter l'appli.
 * Une partie en cours n'est gardée que si elle se rejoue coup par coup selon les règles.
 */
object ProgressFormat : SaveFormat<Progress> {
    override val version = 1

    override val migrations: Map<Int, (JsonObject) -> JsonObject> = emptyMap()

    override fun default() = Progress()

    override fun sanitize(raw: JsonObject): Progress {
        val stats = LinkedHashMap<String, Tally>()
        (raw["stats"] as? JsonObject)?.forEach { (key, e) ->
            if (stats.size < MAX_STATS && isStatKey(key)) (e as? JsonObject)?.let { stats[key] = tally(it) }
        }
        val current = LinkedHashMap<GameId, MatchRecord>()
        (raw["current"] as? JsonObject)?.forEach { (code, e) ->
            val game = GameId.fromCode(code) ?: return@forEach
            record(game, e)?.let { current[game] = it }
        }
        val learned =
            (raw["learned"] as? JsonArray)
                ?.mapNotNull { GameId.fromCode(Lenient.string(it)) }
                ?.toSet()
                .orEmpty()
        return Progress(
            playerName = Lenient.string(raw["playerName"]).orEmpty().take(Progress.MAX_NAME),
            stats = stats,
            current = current,
            settings = settings(raw["settings"]),
            learned = learned,
            streak = streak(raw["streak"]),
            lastGame = GameId.fromCode(Lenient.string(raw["lastGame"])),
            writes = Lenient.int(raw["writes"], 0, MAX_SAFE_INTEGER, 0),
        )
    }

    private fun isStatKey(key: String): Boolean {
        val parts = key.split('.')
        val game = GameId.fromCode(parts.getOrNull(0)) ?: return false
        val mode = MatchMode.fromCode(parts.getOrNull(1)) ?: return false
        val level = if (mode == MatchMode.AI) parts.getOrNull(2)?.toIntOrNull() ?: return false else 0
        return key == Progress.statKey(game, mode, level) && (mode != MatchMode.AI || level in 1..AiLevels.COUNT)
    }

    private fun tally(t: JsonObject): Tally =
        Tally(
            wins = Lenient.int(t["wins"], 0, BIG, 0).toInt(),
            losses = Lenient.int(t["losses"], 0, BIG, 0).toInt(),
            draws = Lenient.int(t["draws"], 0, BIG, 0).toInt(),
        )

    private fun settings(e: JsonElement?): GameSettings {
        val s = e as? JsonObject
        val d = GameSettings()
        return GameSettings(
            music = Lenient.num(s?.get("music"), 0.0, 1.0, d.music),
            sfx = Lenient.num(s?.get("sfx"), 0.0, 1.0, d.sfx),
            haptics = Lenient.bool(s?.get("haptics"), d.haptics),
        )
    }

    private fun streak(e: JsonElement?): Streak {
        val s = e as? JsonObject ?: return Streak()
        val days = Lenient.int(s["days"], 0, BIG, 0).toInt()
        return Streak(
            lastDay = Lenient.int(s["lastDay"], 0, BIG, 0),
            days = days,
            best = maxOf(days, Lenient.int(s["best"], 0, BIG, 0).toInt()),
        )
    }

    @Suppress("ReturnCount")
    private fun record(
        game: GameId,
        e: JsonElement?,
    ): MatchRecord? {
        val g = e as? JsonObject ?: return null
        val mode = MatchMode.fromCode(Lenient.string(g["mode"]))?.takeIf { it != MatchMode.ONLINE } ?: return null
        val raw = g["moves"] as? JsonArray ?: return null
        if (raw.size > MatchController.MAX_MOVES) return null
        val moves = raw.map { m -> Lenient.string(m)?.takeIf { it.length <= MAX_NOTATION } ?: return null }
        val record =
            MatchRecord(
                game = game,
                mode = mode,
                level = Lenient.int(g["level"], 1, AiLevels.COUNT.toLong(), AiLevels.DEFAULT.toLong()).toInt(),
                starter = if (Lenient.number(g["starter"]) == 1.0) 1 else 0,
                moves = moves,
                seed = Lenient.integer(g["seed"]) ?: 0,
            )
        val replayed = MatchController.replay(Games.of(game), record) ?: return null
        return record.takeIf { replayed.end == null }
    }

    override fun encode(data: Progress): String =
        buildJsonObject {
            put("version", version)
            put("playerName", data.playerName)
            putJsonObject("stats") {
                data.stats.forEach { (key, t) ->
                    putJsonObject(key) {
                        put("wins", t.wins)
                        put("losses", t.losses)
                        put("draws", t.draws)
                    }
                }
            }
            putJsonObject("current") { data.current.forEach { (game, r) -> put(game.code, recordJson(r)) } }
            putJsonObject("settings") {
                put("music", data.settings.music)
                put("sfx", data.settings.sfx)
                put("haptics", data.settings.haptics)
            }
            put("learned", buildJsonArray { data.learned.forEach { add(it.code) } })
            putJsonObject("streak") {
                put("lastDay", data.streak.lastDay)
                put("days", data.streak.days)
                put("best", data.streak.best)
            }
            put("lastGame", data.lastGame?.code?.let(::JsonPrimitive) ?: JsonNull)
            put("writes", data.writes)
        }.toString()

    private fun recordJson(r: MatchRecord): JsonObject =
        buildJsonObject {
            put("mode", r.mode.code)
            put("level", r.level)
            put("starter", r.starter)
            put("moves", buildJsonArray { r.moves.forEach { add(it) } })
            put("seed", r.seed)
        }
}
