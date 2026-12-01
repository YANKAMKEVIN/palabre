package dev.kevin.palabre.domain.dames

/**
 * Une position de dames sur 8 × 8. Les cases sont numérotées de 0 à 63, rangée par rangée depuis
 * le haut ; seules les cases sombres ((rangée + colonne) impair) servent.
 * Le siège 0 part du bas et monte, le siège 1 part du haut et descend.
 */
data class DamesState(
    /** Contenu des 64 cases : [EMPTY], pion ou dame de chaque siège. */
    val cells: List<Int>,
    val turn: Int,
    /** Demi-coups joués depuis la dernière prise ou le dernier coup de pion. */
    val quiet: Int,
    val ply: Int,
) {
    companion object {
        const val EMPTY = 0
        const val MAN_0 = 1
        const val KING_0 = 2
        const val MAN_1 = -1
        const val KING_1 = -2
    }
}

/** Un coup : les cases visitées (départ compris) et les pièces prises, dans l'ordre. */
data class DamesMove(
    val path: List<Int>,
    val captured: List<Int>,
) {
    val from: Int get() = path.first()
    val to: Int get() = path.last()
    val isCapture: Boolean get() = captured.isNotEmpty()
}
