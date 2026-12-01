package dev.kevin.palabre.presentation.board

import dev.kevin.palabre.domain.dames.Dames
import dev.kevin.palabre.domain.dames.DamesMove
import dev.kevin.palabre.domain.dames.DamesState

data class DamesCellUi(
    val index: Int,
    /** Contenu de la case (constantes de [DamesState]). */
    val piece: Int,
    /** Pièce que le joueur peut prendre en main. */
    val selectable: Boolean,
    /** Case déjà touchée du coup en cours. */
    val selected: Boolean,
    /** Case où la pièce en main peut aller ensuite. */
    val target: Boolean,
    val hinted: Boolean,
)

/** Le damier prêt à dessiner, avec de quoi animer le dernier coup. */
data class DamesBoardUi(
    val cells: List<DamesCellUi>,
    /** Cases parcourues par le dernier coup (vide au début). */
    val path: List<Int>,
    /** Cases des pièces prises par le dernier coup, avec ce qu'elles contenaient. */
    val captured: List<Pair<Int, Int>>,
    /** La pièce qui a bougé, telle qu'elle était avant d'arriver (un pion avant d'être couronné). */
    val moved: Int,
    val crowned: Boolean,
    /** Vrai si une prise est obligatoire pour le joueur qui a la main. */
    val mustCapture: Boolean,
    val perspective: Int,
    val serial: Int,
)

object DamesBoardAdapter : BoardAdapter<DamesState, DamesMove, DamesBoardUi> {
    private const val STEP_MS = 240L
    private const val SETTLE_MS = 180L

    override fun project(input: BoardInput<DamesState, DamesMove>): DamesBoardUi {
        val candidates = candidates(input.legal, input.selection)
        val next = if (input.selection.isEmpty()) emptySet() else candidates.map { it.path[input.selection.size] }.toSet()
        val starts = input.legal.map { it.from }.toSet()
        val hintCells = input.hint?.let { setOf(it.from, it.to) }.orEmpty()
        val last = input.lastMove
        val previous = input.previous
        return DamesBoardUi(
            cells =
                input.state.cells.mapIndexed { i, piece ->
                    DamesCellUi(
                        index = i,
                        piece = piece,
                        selectable = input.interactive && i in starts,
                        selected = i in input.selection,
                        target = input.interactive && i in next,
                        hinted = input.interactive && i in hintCells,
                    )
                },
            path = last?.path.orEmpty(),
            captured = if (last != null && previous != null) last.captured.map { it to previous.cells[it] } else emptyList(),
            moved = if (last != null && previous != null) previous.cells[last.from] else DamesState.EMPTY,
            crowned = last != null && previous != null && Dames.crowns(previous, last),
            mustCapture = input.interactive && input.legal.firstOrNull()?.isCapture == true,
            perspective = input.perspective,
            serial = input.serial,
        )
    }

    /** Coups légaux qui commencent par les cases déjà touchées. */
    private fun candidates(
        legal: List<DamesMove>,
        selection: List<Int>,
    ): List<DamesMove> = legal.filter { it.path.size > selection.size && it.path.subList(0, selection.size) == selection }

    /**
     * On touche une pièce, puis chaque case où elle se pose. Pour une rafle, toucher directement la
     * case finale suffit quand il n'y a qu'un chemin pour y arriver.
     */
    @Suppress("ReturnCount")
    override fun tap(
        state: DamesState,
        legal: List<DamesMove>,
        selection: List<Int>,
        cell: Int,
    ): TapResult<DamesMove> {
        if (selection.isNotEmpty()) {
            val longer = selection + cell
            val matching = candidates(legal, selection).filter { it.path.size >= longer.size && it.path[selection.size] == cell }
            matching.firstOrNull { it.path == longer }?.let { return TapResult.Play(it) }
            if (matching.isNotEmpty()) return TapResult.Select(longer)
            candidates(legal, selection).singleOrNull { it.to == cell }?.let { return TapResult.Play(it) }
        }
        if (legal.any { it.from == cell }) return TapResult.Select(listOf(cell))
        return if (selection.isNotEmpty()) TapResult.Select(emptyList()) else TapResult.Ignore
    }

    override fun effect(
        before: DamesState,
        move: DamesMove,
    ): MoveEffect = MoveEffect(steps = move.path.size - 1, captured = move.captured.size, crowned = Dames.crowns(before, move))

    override fun animationMs(effect: MoveEffect): Long = effect.steps * STEP_MS + SETTLE_MS
}
