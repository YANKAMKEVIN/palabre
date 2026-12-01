package dev.kevin.palabre.domain.usecase

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.GameSettings
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.model.Streak
import dev.kevin.palabre.domain.model.Tally
import dev.kevin.palabre.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveProgressUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke(): StateFlow<Progress> = repository.progress
}

/** Garde la partie en cours d'un jeu (écrite après chaque coup) pour la reprendre plus tard. */
class SaveCurrentMatchUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke(record: MatchRecord): Boolean =
        repository.update { it.copy(current = it.current + (record.game to record), lastGame = record.game) }
}

class ClearCurrentMatchUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke(game: GameId): Boolean = repository.update { it.copy(current = it.current - game) }
}

/** Résultat d'une partie terminée, du point de vue du joueur de ce téléphone. */
enum class MatchResult { WIN, LOSS, DRAW }

/** Ce qu'une partie terminée a changé : le nouveau bilan et la série de jours. */
data class RecordedResult(
    val tally: Tally,
    val streak: Streak,
    /** Vrai si cette partie est la première du jour (la série vient d'avancer). */
    val streakAdvanced: Boolean,
)

/**
 * Enregistre la fin d'une partie : bilan du jeu et du mode, série quotidienne, partie en cours effacée.
 * [today] est le jour courant (jours depuis 1970) fourni par l'appelant.
 */
class RecordMatchResultUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke(
        record: MatchRecord,
        result: MatchResult,
        today: Long,
    ): RecordedResult {
        var advanced = false
        repository.update { p ->
            val key = Progress.statKey(record.game, record.mode, record.level)
            val t = p.stats[key] ?: Tally()
            val next =
                when (result) {
                    MatchResult.WIN -> t.copy(wins = t.wins + 1)
                    MatchResult.LOSS -> t.copy(losses = t.losses + 1)
                    MatchResult.DRAW -> t.copy(draws = t.draws + 1)
                }
            val streak = advance(p.streak, today)
            advanced = streak != p.streak
            p.copy(
                stats = p.stats + (key to next),
                current = p.current - record.game,
                learned = p.learned + record.game,
                streak = streak,
                lastGame = record.game,
            )
        }
        val p = repository.progress.value
        return RecordedResult(p.tally(record.game, record.mode, record.level), p.streak, advanced)
    }

    companion object {
        /** Le lendemain prolonge la série, le même jour ne change rien, un trou la remet à un. */
        fun advance(
            streak: Streak,
            today: Long,
        ): Streak =
            when {
                streak.days > 0 && today == streak.lastDay -> streak
                streak.days > 0 && today == streak.lastDay + 1 ->
                    streak.copy(lastDay = today, days = streak.days + 1, best = maxOf(streak.best, streak.days + 1))
                else -> streak.copy(lastDay = today, days = 1, best = maxOf(streak.best, 1))
            }

        /** Série encore vivante aujourd'hui (jouée aujourd'hui ou hier), sinon zéro. */
        fun alive(
            streak: Streak,
            today: Long,
        ): Int = if (today - streak.lastDay <= 1) streak.days else 0
    }
}

class UpdateSettingsUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke(transform: (GameSettings) -> GameSettings): Boolean =
        repository.update { it.copy(settings = transform(it.settings)) }
}

/** Nom affiché à l'adversaire en ligne : espaces superflus retirés, longueur bornée. */
class SetPlayerNameUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke(name: String): String {
        val clean = clean(name)
        repository.update { it.copy(playerName = clean) }
        return clean
    }

    companion object {
        fun clean(name: String): String =
            name
                .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '\'' }
                .trim()
                .replace(Regex(" +"), " ")
                .take(Progress.MAX_NAME)
                .trim()
    }
}

class ResetProgressUseCase(
    private val repository: ProgressRepository,
) {
    operator fun invoke() = repository.reset()
}

/** Résultat d'une partie finie pour le siège [seat] (null : nulle). */
fun resultFor(
    winner: Int?,
    seat: Int,
): MatchResult =
    when (winner) {
        null -> MatchResult.DRAW
        seat -> MatchResult.WIN
        else -> MatchResult.LOSS
    }

/** En duo sur un téléphone, il n'y a ni gagnant ni perdant « du téléphone » : on compte la partie. */
fun duoResult(): MatchResult = MatchResult.DRAW

/** Vrai si le mode a un adversaire distinct du joueur de ce téléphone. */
fun MatchMode.hasOpponent(): Boolean = this != MatchMode.DUO
