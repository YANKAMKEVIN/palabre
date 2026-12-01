package dev.kevin.palabre.domain.ai

import dev.kevin.kit.random.Mulberry32
import dev.kevin.palabre.domain.game.BoardGame

/** Résultat d'une recherche : le coup choisi, son évaluation, et le nombre de positions visitées. */
data class SearchResult<M>(
    val move: M,
    val score: Double,
    val depth: Int,
    val nodes: Int,
    /** Évaluation de chaque coup à la racine, du meilleur au moins bon. */
    val ranked: List<Pair<M, Double>>,
)

/** Réglage d'une recherche : profondeur, budget de positions, et défauts volontaires d'un niveau facile. */
data class SearchSettings(
    val depth: Int,
    val maxNodes: Int = 250_000,
    /** Probabilité (0..1) de jouer un coup au hasard parmi les moins bons. */
    val blunder: Double = 0.0,
    /** Écart d'évaluation en dessous duquel deux coups sont jugés équivalents (tirage entre eux). */
    val tolerance: Double = 0.0,
)

/**
 * Recherche alpha-bêta (negamax) commune à tous les jeux à deux, avec approfondissement itératif
 * et budget de positions. Entièrement déterministe pour une graine donnée : la même position, le
 * même réglage et la même graine donnent toujours le même coup, sur toutes les plateformes.
 */
class Search<S, M>(
    private val game: BoardGame<S, M>,
) {
    private var nodes = 0
    private var budget = 0

    /** Meilleur coup pour le joueur au trait, ou null si la partie est finie. */
    fun best(
        state: S,
        settings: SearchSettings,
        seed: Long,
    ): SearchResult<M>? {
        val legal = game.moves(state)
        if (legal.isEmpty() || game.end(state, legal) != null) return null
        val rng = Mulberry32(seed)
        val seat = game.turn(state)
        nodes = 0
        budget = settings.maxNodes
        var ranked = legal.map { it to 0.0 }
        var reached = 0
        for (depth in 1..settings.depth) {
            val pass = rankRoot(state, ranked.map { it.first }, depth, seat) ?: break
            ranked = pass
            reached = depth
        }
        val choice = choose(ranked, settings, rng)
        return SearchResult(choice.first, choice.second, reached, nodes, ranked)
    }

    /** Évalue chaque coup de la racine à [depth] ; null si le budget est épuisé en route. */
    private fun rankRoot(
        state: S,
        order: List<M>,
        depth: Int,
        seat: Int,
    ): List<Pair<M, Double>>? {
        val out = ArrayList<Pair<M, Double>>(order.size)
        for (m in order) {
            // Fenêtre complète à la racine : chaque coup reçoit sa vraie valeur (classement exact).
            val v = -negamax(game.play(state, m), depth - 1, -INF, INF, 1 - seat, 1)
            if (nodes > budget) return null
            out.add(m to v)
        }
        return out.sortedByDescending { it.second }
    }

    @Suppress("LongParameterList")
    private fun negamax(
        state: S,
        depth: Int,
        alphaIn: Double,
        beta: Double,
        seat: Int,
        ply: Int,
    ): Double {
        nodes++
        val legal = game.moves(state)
        val end = game.end(state, legal)
        if (end != null) {
            return when (end.winner) {
                null -> 0.0
                seat -> WIN - ply
                else -> -WIN + ply
            }
        }
        if (depth <= 0 || nodes > budget) return game.evaluate(state, seat)
        var alpha = alphaIn
        var best = -INF
        for (m in legal) {
            val v = -negamax(game.play(state, m), depth - 1, -beta, -alpha, 1 - seat, ply + 1)
            if (v > best) best = v
            if (v > alpha) alpha = v
            if (alpha >= beta) break
        }
        return best
    }

    private fun choose(
        ranked: List<Pair<M, Double>>,
        settings: SearchSettings,
        rng: Mulberry32,
    ): Pair<M, Double> {
        val top = ranked.first()
        // Un coup gagnant ne se rate pas, même au niveau le plus facile… sauf par bévue assumée.
        if (ranked.size > 1 && settings.blunder > 0 && rng.next() < settings.blunder) {
            return ranked[1 + rng.nextInt(ranked.size - 1)]
        }
        val close = ranked.filter { top.second - it.second <= settings.tolerance }
        return close[rng.nextInt(close.size)]
    }

    companion object {
        const val WIN = 100_000.0
        private const val INF = 1_000_000.0
    }
}
