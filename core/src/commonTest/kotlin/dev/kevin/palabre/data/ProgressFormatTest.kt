package dev.kevin.palabre.data

import dev.kevin.kit.save.KeyValueStore
import dev.kevin.kit.save.MemoryStore
import dev.kevin.kit.save.SaveSource
import dev.kevin.kit.save.VersionedSave
import dev.kevin.palabre.data.repository.ProgressRepositoryImpl
import dev.kevin.palabre.data.repository.SAVE_KEY
import dev.kevin.palabre.data.save.ProgressFormat
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.GameSettings
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.model.Streak
import dev.kevin.palabre.domain.model.Tally
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressFormatTest {
    private val full =
        Progress(
            playerName = "Kevin",
            stats = mapOf("awale.ia.2" to Tally(3, 1, 0), "dames.duo" to Tally(draws = 2), "dames.ligne" to Tally(1, 0, 0)),
            current =
                mapOf(
                    GameId.AWALE to MatchRecord(GameId.AWALE, MatchMode.AI, 3, 1, listOf("8", "2"), seed = 77),
                    GameId.DAMES to MatchRecord(GameId.DAMES, MatchMode.DUO, 2, 0, listOf("40-33")),
                ),
            settings = GameSettings(music = 0.25, sfx = 1.0, haptics = false),
            learned = setOf(GameId.AWALE),
            streak = Streak(lastDay = 20_800, days = 4, best = 9),
            lastGame = GameId.DAMES,
            writes = 12,
        )

    private fun sanitize(json: String) = ProgressFormat.sanitize(Json.parseToJsonElement(json).jsonObject)

    @Test
    fun `aller-retour complet`() {
        assertEquals(full, sanitize(ProgressFormat.encode(full)))
        assertEquals(Progress(), sanitize(ProgressFormat.encode(Progress())))
        assertEquals(Progress(), ProgressFormat.default())
        assertEquals(1, ProgressFormat.version)
    }

    @Test
    fun `une sauvegarde abimee perd le champ fautif - jamais le reste`() {
        val p =
            sanitize(
                """{"version":1,"playerName":42,"stats":{"awale.ia.2":{"wins":"x","losses":2.4,"draws":-5},
                "awale.ia.9":{"wins":1},"echecs.duo":{"wins":1},"dames.duo":3,"awale.duo.1":{"wins":1}},
                "current":{"awale":{"mode":"ia","level":99,"starter":1,"moves":["8","2"],"seed":1.5},
                "dames":{"mode":"duo","moves":["40-10"]},"echecs":{"mode":"duo","moves":[]}},
                "settings":{"music":7,"sfx":"fort","haptics":"oui"},"learned":["awale","x",3],
                "streak":{"lastDay":10,"days":5,"best":2},"lastGame":"x","writes":-3}""",
            )
        assertEquals("", p.playerName)
        assertEquals(mapOf("awale.ia.2" to Tally(0, 2, 0)), p.stats)
        // Niveau borné, graine non entière ignorée ; la partie de dames au coup illégal est écartée.
        assertEquals(MatchRecord(GameId.AWALE, MatchMode.AI, 4, 1, listOf("8", "2"), 0), p.current[GameId.AWALE])
        assertNull(p.current[GameId.DAMES])
        assertEquals(GameSettings(music = 1.0), p.settings)
        assertEquals(setOf(GameId.AWALE), p.learned)
        assertEquals(Streak(10, 5, 5), p.streak)
        assertNull(p.lastGame)
        assertEquals(0, p.writes)
    }

    @Test
    fun `parties en cours refusees - en ligne - trop longues - mal formees - deja finies`() {
        fun current(body: String) = sanitize("""{"version":1,"current":{"awale":$body}}""").current[GameId.AWALE]
        assertNull(current("""{"mode":"ligne","moves":[]}"""))
        assertNull(current("""{"mode":"ia"}"""))
        assertNull(current("""{"mode":"ia","moves":[2]}"""))
        assertNull(current("""{"mode":"ia","moves":["${"9".repeat(80)}"]}"""))
        assertNull(current("""{"mode":"ia","moves":[${List(2001) { "\"0\"" }.joinToString(",")}]}"""))
        assertNull(current("\"texte\""))
        assertEquals(MatchRecord(GameId.AWALE, MatchMode.DUO, 2, 0), current("""{"mode":"duo","moves":[]}"""))
        assertEquals(Progress(), sanitize("""{"stats":[],"current":[],"learned":{},"streak":4}"""))
    }

    @Test
    fun `depot - ecrit - relit - compte les ecritures - repart de la copie de secours`() {
        val store = MemoryStore()
        val repo = ProgressRepositoryImpl(store)
        assertEquals(SaveSource.FRESH, repo.source)
        assertTrue(repo.update { full.copy(writes = 0) })
        assertTrue(repo.update { it.copy(playerName = "Awa") })
        assertEquals(2, repo.progress.value.writes)
        val again = ProgressRepositoryImpl(store)
        assertEquals(SaveSource.MAIN, again.source)
        assertEquals("Awa", again.progress.value.playerName)
        // Fichier principal abîmé : on repart de la version précédente.
        store.write(SAVE_KEY, "{corrompu")
        val rescued = ProgressRepositoryImpl(store)
        assertEquals(SaveSource.BACKUP, rescued.source)
        assertEquals("Kevin", rescued.progress.value.playerName)
        rescued.reset()
        assertEquals(Progress(), rescued.progress.value)
        assertEquals(SaveSource.FRESH, ProgressRepositoryImpl(store).source)
    }

    @Test
    fun `une sauvegarde d'une version future est ignoree - une ecriture refusee est signalee`() {
        val store = MemoryStore()
        store.write(SAVE_KEY, VersionedSave.envelope("""{"version":99,"playerName":"Futur"}"""))
        assertEquals(SaveSource.FRESH, ProgressRepositoryImpl(store).source)
        val readOnly =
            object : KeyValueStore {
                override fun read(key: String): String? = null

                override fun write(
                    key: String,
                    value: String,
                ) = false

                override fun remove(key: String) = Unit
            }
        assertFalse(ProgressRepositoryImpl(readOnly).update { it.copy(playerName = "x") })
    }
}
