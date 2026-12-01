package dev.kevin.palabre.presentation.board

/** Ce qu'un toucher sur le plateau déclenche. */
sealed interface TapResult<out M> {
    data class Play<M>(
        val move: M,
    ) : TapResult<M>

    /** Nouvelle sélection (cases touchées jusqu'ici) ; vide pour tout désélectionner. */
    data class Select(
        val path: List<Int>,
    ) : TapResult<Nothing>

    /** Le toucher n'a aucun sens ici : le plateau le signale (secousse) au lieu de rester muet. */
    data object Ignore : TapResult<Nothing>
}

/** Tout ce qu'il faut pour dessiner un plateau à un instant donné. */
data class BoardInput<S, M>(
    val state: S,
    /** Position d'avant le dernier coup, pour l'animer. */
    val previous: S?,
    val lastMove: M?,
    val legal: List<M>,
    val selection: List<Int>,
    val hint: M?,
    /** Vrai si le joueur de ce téléphone peut toucher le plateau maintenant. */
    val interactive: Boolean,
    /** Siège assis en bas de l'écran. */
    val perspective: Int,
    /** Numéro du dernier coup affiché : change à chaque coup, ce qui relance l'animation. */
    val serial: Int,
)

/** Ce qu'un coup a produit, pour les sons et les vibrations. */
data class MoveEffect(
    /** Graines semées ou cases parcourues. */
    val steps: Int,
    /** Graines ou pièces prises. */
    val captured: Int,
    val crowned: Boolean = false,
)

/**
 * Traduit un jeu en plateau affichable et en gestes : c'est la seule chose propre à chaque jeu
 * dans l'écran de partie, tout le reste (tours, adversaire, pause, fin, en ligne) est commun.
 */
interface BoardAdapter<S, M, B> {
    fun project(input: BoardInput<S, M>): B

    fun tap(
        state: S,
        legal: List<M>,
        selection: List<Int>,
        cell: Int,
    ): TapResult<M>

    fun effect(
        before: S,
        move: M,
    ): MoveEffect

    /** Durée de l'animation d'un coup, pendant laquelle le plateau n'accepte aucun geste. */
    fun animationMs(effect: MoveEffect): Long
}
