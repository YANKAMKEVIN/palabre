package dev.kevin.palabre

import dev.kevin.kit.ui.Haptics
import dev.kevin.kit.ui.SoundPlayer
import dev.kevin.palabre.app.AppController
import dev.kevin.palabre.app.GameFeedback
import dev.kevin.palabre.app.Sounds
import dev.kevin.palabre.domain.model.GameSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class RecordingSounds : SoundPlayer {
    val played = ArrayList<Pair<String, Float>>()
    var loaded: Set<String> = emptySet()
    var suspended = false

    override suspend fun load(sounds: Map<String, ByteArray>) {
        loaded = sounds.keys
    }

    override fun play(
        name: String,
        volume: Float,
    ) {
        played += name to volume
    }

    override fun loop(
        name: String,
        volume: Float,
    ) = Unit

    override fun stopLoop() = Unit

    override fun suspendAll(suspended: Boolean) {
        this.suspended = suspended
    }
}

private class RecordingHaptics : Haptics {
    val calls = ArrayList<String>()

    override fun tick() {
        calls += "tick"
    }

    override fun click() {
        calls += "click"
    }

    override fun thud(strength: Float) {
        calls += "thud $strength"
    }

    override fun success() {
        calls += "success"
    }

    override fun failure() {
        calls += "failure"
    }
}

class GameFeedbackTest {
    private val sounds = RecordingSounds()
    private val haptics = RecordingHaptics()
    private var settings = GameSettings(sfx = 0.5, haptics = true)
    private val feedback = GameFeedback(sounds, haptics) { settings }

    @Test
    fun `chaque geste a son son au volume regle et sa vibration`() {
        feedback.tap()
        feedback.pick()
        feedback.crown()
        feedback.victory()
        feedback.defeat()
        assertEquals(listOf(Sounds.UI, Sounds.PICK, Sounds.CROWN, Sounds.VICTORY, Sounds.DEFEAT), sounds.played.map { it.first })
        assertTrue(sounds.played.all { it.second == 0.5f })
        assertEquals(listOf("tick", "click", "success", "success", "failure"), haptics.calls)
    }

    @Test
    fun `le semis monte en hauteur de la premiere a la derniere graine`() {
        feedback.drop(0, 6)
        feedback.drop(5, 6)
        feedback.drop(0, 1)
        assertEquals(listOf(Sounds.drop(0), Sounds.drop(Sounds.DROP_VARIANTS - 1), Sounds.drop(0)), sounds.played.map { it.first })
    }

    @Test
    fun `une grosse prise sonne plus riche et frappe plus fort`() {
        feedback.capture(1)
        feedback.capture(20)
        assertEquals(listOf(Sounds.capture(0, false), Sounds.capture(Sounds.CAPTURE_TIERS - 1, true)), sounds.played.map { it.first })
        assertEquals(listOf("thud 0.125", "thud 1.0"), haptics.calls)
    }

    @Test
    fun `vibrations coupees dans les reglages - plus aucune vibration`() {
        settings = settings.copy(haptics = false)
        feedback.tap()
        feedback.pick()
        feedback.drop(1, 4)
        feedback.capture(3)
        feedback.crown()
        feedback.victory()
        feedback.defeat()
        assertTrue(haptics.calls.isEmpty())
        assertEquals(7, sounds.played.size)
    }

    @Test
    fun `tous les sons de la banque ont un nom unique`() {
        assertEquals(Sounds.ALL.size, Sounds.ALL.toSet().size)
    }

    @Test
    fun `la banque se charge meme si un fichier manque`() =
        runTest {
            val controller = AppController(feedback, sounds)
            assertFalse(controller.isLoaded)
            controller.loadSounds { path ->
                if (path.endsWith("${Sounds.PICK}.wav")) error("fichier absent") else ByteArray(4)
            }
            assertTrue(controller.isLoaded)
            assertEquals(Sounds.ALL.toSet() - Sounds.PICK, sounds.loaded)
            assertEquals("files/sons/prise.wav", AppController.soundPath(Sounds.PICK))
        }

    @Test
    fun `l appli coupe le son en arriere plan et le bouton d interface sonne`() {
        val controller = AppController(feedback, sounds)
        controller.onBackground(true)
        assertTrue(sounds.suspended)
        controller.onBackground(false)
        assertFalse(sounds.suspended)
        controller.uiTap()
        assertEquals(Sounds.UI, sounds.played.single().first)
    }
}
