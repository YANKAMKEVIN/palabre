package dev.kevin.palabre.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.awale.AwaleState
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.dames.DamesMove
import dev.kevin.palabre.domain.dames.DamesState
import dev.kevin.palabre.domain.game.BoardGame
import dev.kevin.palabre.presentation.board.AwaleBoardAdapter
import dev.kevin.palabre.presentation.board.AwaleBoardUi
import dev.kevin.palabre.presentation.board.BoardAdapter
import dev.kevin.palabre.presentation.board.DamesBoardAdapter
import dev.kevin.palabre.presentation.board.DamesBoardUi
import dev.kevin.palabre.presentation.match.MatchDeps
import dev.kevin.palabre.presentation.match.MatchEvent
import dev.kevin.palabre.presentation.match.MatchPresenter
import dev.kevin.palabre.presentation.match.MatchUiState
import dev.kevin.palabre.presentation.navigation.GameLaunch
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel d'une partie : il ne fait que donner un cycle de vie d'écran au [MatchPresenter], qui
 * porte toute la logique (et tous les tests).
 */
abstract class MatchViewModel<S, M, B>(
    game: BoardGame<S, M>,
    adapter: BoardAdapter<S, M, B>,
    launch: GameLaunch,
    private val deps: MatchDeps,
) : ViewModel() {
    private val presenter = MatchPresenter(game, adapter, launch, deps)

    val state: StateFlow<MatchUiState<B>> = presenter.state

    /** Mode rapide des parcours automatisés : aucune animation de plateau. */
    val fast: Boolean = deps.config.fast

    init {
        presenter.start(viewModelScope)
    }

    /**
     * Le présentateur n'est touché que depuis le fil principal : ses coroutines y tournent déjà, et un
     * geste arrivé d'un autre fil (parcours automatisés) y est reporté au lieu de le modifier en parallèle.
     * Sur le fil principal, l'envoi est immédiat.
     */
    fun onEvent(event: MatchEvent) {
        viewModelScope.launch { presenter.onEvent(event) }
    }

    /** Une graine du semis vient de tomber à l'écran (son et vibration au rythme de l'animation). */
    fun onStep(
        index: Int,
        total: Int,
    ) = deps.feedback.drop(index, total)
}

class AwaleMatchViewModel(
    launch: GameLaunch,
    deps: MatchDeps,
) : MatchViewModel<AwaleState, Int, AwaleBoardUi>(AwaleGame, AwaleBoardAdapter, launch, deps)

class DamesMatchViewModel(
    launch: GameLaunch,
    deps: MatchDeps,
) : MatchViewModel<DamesState, DamesMove, DamesBoardUi>(DamesGame, DamesBoardAdapter, launch, deps)
