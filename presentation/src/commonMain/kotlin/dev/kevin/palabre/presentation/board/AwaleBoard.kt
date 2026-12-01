package dev.kevin.palabre.presentation.board

import dev.kevin.palabre.domain.awale.Awale
import dev.kevin.palabre.domain.awale.AwaleState

data class PitUi(
    val index: Int,
    val seeds: Int,
    /** Siège à qui appartient la case. */
    val owner: Int,
    val playable: Boolean,
    val hinted: Boolean,
)

/** Le plateau d'awalé prêt à dessiner, avec de quoi rejouer le dernier semis graine par graine. */
data class AwaleBoardUi(
    /** Les douze cases, par numéro. */
    val pits: List<PitUi>,
    /** Graines de chaque case avant le dernier coup (null au début). */
    val before: List<Int>?,
    val from: Int?,
    /** Cases touchées par le dernier semis, une entrée par graine. */
    val path: List<Int>,
    /** Cases vidées par la dernière prise. */
    val captured: List<Int>,
    val perspective: Int,
    val serial: Int,
) {
    /**
     * Graines affichées dans chaque case quand [dropped] graines du dernier semis sont tombées :
     * c'est ce que l'animation montre, image par image, jusqu'à la position réelle.
     */
    fun seedsDuring(dropped: Int): List<Int> {
        val start = before
        if (start == null || from == null || dropped >= path.size) return pits.map { it.seeds }
        val shown = start.toMutableList()
        shown[from] = 0
        for (i in 0 until dropped) shown[path[i]]++
        return shown
    }
}

object AwaleBoardAdapter : BoardAdapter<AwaleState, Int, AwaleBoardUi> {
    private const val DROP_MS = 95L
    private const val SETTLE_MS = 260L
    private const val CAPTURE_MS = 340L

    override fun project(input: BoardInput<AwaleState, Int>): AwaleBoardUi {
        val last = input.lastMove
        val sow = if (last != null && input.previous != null) Awale.sow(input.previous.pits, last) else null
        return AwaleBoardUi(
            pits =
                input.state.pits.mapIndexed { i, seeds ->
                    PitUi(i, seeds, Awale.owner(i).index, input.interactive && i in input.legal, input.interactive && input.hint == i)
                },
            before = if (sow != null) input.previous?.pits else null,
            from = if (sow != null) last else null,
            path = sow?.path.orEmpty(),
            captured = sow?.captured?.map { it.pit }.orEmpty(),
            perspective = input.perspective,
            serial = input.serial,
        )
    }

    override fun tap(
        state: AwaleState,
        legal: List<Int>,
        selection: List<Int>,
        cell: Int,
    ): TapResult<Int> = if (cell in legal) TapResult.Play(cell) else TapResult.Ignore

    override fun effect(
        before: AwaleState,
        move: Int,
    ): MoveEffect {
        val sow = Awale.sow(before.pits, move)
        return MoveEffect(steps = sow.path.size, captured = sow.gain)
    }

    override fun animationMs(effect: MoveEffect): Long =
        effect.steps * DROP_MS + SETTLE_MS + if (effect.captured > 0) CAPTURE_MS else 0
}
