package dev.kevin.palabre.app

import dev.kevin.kit.ui.Haptics
import dev.kevin.kit.ui.SoundPlayer
import dev.kevin.palabre.domain.model.GameSettings
import dev.kevin.palabre.presentation.Feedback
import kotlin.math.roundToInt

/** Noms des sons de la banque (fichiers WAV de composeResources/files/sons). */
object Sounds {
    const val DROP_VARIANTS = 8
    const val CAPTURE_TIERS = 4
    const val PICK = "prise"
    const val UI = "interface"
    const val CROWN = "etoile_2"
    const val VICTORY = "victoire"
    const val DEFEAT = "defaite"

    fun drop(variant: Int) = "graine_$variant"

    fun capture(
        tier: Int,
        big: Boolean,
    ) = "capture_${tier}_${if (big) "grande" else "petite"}"

    val ALL: List<String> =
        (0 until DROP_VARIANTS).map(::drop) +
            listOf(PICK, UI, CROWN, VICTORY, DEFEAT) +
            (0 until CAPTURE_TIERS).flatMap { listOf(capture(it, false), capture(it, true)) }
}

/** Sons et vibrations du téléphone, selon les réglages du joueur. */
class GameFeedback(
    private val sounds: SoundPlayer,
    private val haptics: Haptics,
    private val settings: () -> GameSettings,
) : Feedback {
    private val sfx: Float get() = settings().sfx.toFloat()
    private val hapticsOn: Boolean get() = settings().haptics

    override fun tap() {
        sounds.play(Sounds.UI, sfx)
        if (hapticsOn) haptics.tick()
    }

    override fun pick() {
        sounds.play(Sounds.PICK, sfx)
        if (hapticsOn) haptics.click()
    }

    /** « Toc » boisé de plus en plus aigu au fil du semis, effleurement haptique. */
    override fun drop(
        index: Int,
        total: Int,
    ) {
        val ratio = index.toFloat() / maxOf(1, total - 1)
        val variant = (ratio * (Sounds.DROP_VARIANTS - 1)).roundToInt().coerceIn(0, Sounds.DROP_VARIANTS - 1)
        sounds.play(Sounds.drop(variant), sfx)
        if (hapticsOn) haptics.tick()
    }

    /** Prise : arpège d'autant plus riche et choc d'autant plus fort que la prise est grosse. */
    override fun capture(count: Int) {
        val tier = (count / 2).coerceIn(0, Sounds.CAPTURE_TIERS - 1)
        sounds.play(Sounds.capture(tier, count >= BIG_CAPTURE), sfx)
        if (hapticsOn) haptics.thud((count / STRONGEST_CAPTURE).coerceIn(0f, 1f))
    }

    override fun crown() {
        sounds.play(Sounds.CROWN, sfx)
        if (hapticsOn) haptics.success()
    }

    override fun victory() {
        sounds.play(Sounds.VICTORY, sfx)
        if (hapticsOn) haptics.success()
    }

    override fun defeat() {
        sounds.play(Sounds.DEFEAT, sfx)
        if (hapticsOn) haptics.failure()
    }

    private companion object {
        const val BIG_CAPTURE = 3
        const val STRONGEST_CAPTURE = 8f
    }
}
