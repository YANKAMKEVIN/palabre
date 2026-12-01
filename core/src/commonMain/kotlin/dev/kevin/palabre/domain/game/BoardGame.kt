package dev.kevin.palabre.domain.game

/** Les jeux de Palabre. Le code sert aux sauvegardes et aux salons en ligne : ne jamais le changer. */
enum class GameId(
    val code: String,
) {
    AWALE("awale"),
    DAMES("dames"),
    ;

    companion object {
        fun fromCode(code: String?): GameId? = entries.firstOrNull { it.code == code }
    }
}

/** Fin de partie : siège gagnant (0 ou 1, null pour une nulle) et raison (code stable). */
data class GameEnd(
    val winner: Int?,
    val reason: String,
)

/**
 * Un jeu à deux, à information complète et sans hasard, vu par tout ce qui est commun aux jeux :
 * l'IA, l'enregistrement d'une partie, la reprise et le jeu en ligne.
 *
 * Les sièges sont 0 (celui qui s'assoit en bas de l'écran en local) et 1. Un coup s'écrit en une
 * notation courte et stable ([notation]) : c'est elle qui est sauvegardée et échangée en ligne.
 */
interface BoardGame<S, M> {
    val id: GameId

    fun initial(starter: Int): S

    fun turn(state: S): Int

    /** Coups légaux du joueur au trait, dans un ordre stable. */
    fun moves(state: S): List<M>

    fun play(
        state: S,
        move: M,
    ): S

    /** Fin de partie éventuelle ; [legal] évite de recalculer les coups quand on les a déjà. */
    fun end(
        state: S,
        legal: List<M> = moves(state),
    ): GameEnd?

    /** Score affiché d'un siège (graines capturées, pions restants…). */
    fun score(
        state: S,
        seat: Int,
    ): Int

    /** Évaluation statique pour l'IA, du point de vue de [seat] (positif = favorable). */
    fun evaluate(
        state: S,
        seat: Int,
    ): Double

    fun notation(move: M): String

    /** Retrouve un coup légal à partir de sa notation, ou null. */
    fun parse(
        state: S,
        text: String,
    ): M? = moves(state).firstOrNull { notation(it) == text }
}
