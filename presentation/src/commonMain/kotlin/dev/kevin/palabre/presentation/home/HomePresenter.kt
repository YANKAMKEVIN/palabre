package dev.kevin.palabre.presentation.home

import dev.kevin.palabre.domain.ai.AiLevels
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.usecase.ClearCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.IsOnlineAvailableUseCase
import dev.kevin.palabre.domain.usecase.ObserveProgressUseCase
import dev.kevin.palabre.domain.usecase.RecordMatchResultUseCase
import dev.kevin.palabre.presentation.DayClock
import dev.kevin.palabre.presentation.navigation.AppNavigator
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.presentation.navigation.Route
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * L'accueil : on choisit un jeu, et un seul gros bouton lance la partie (ou reprend celle en cours).
 * Lancer une nouvelle partie par-dessus une partie en cours demande toujours confirmation.
 */
class HomePresenter(
    private val observeProgress: ObserveProgressUseCase,
    private val clearCurrent: ClearCurrentMatchUseCase,
    isOnlineAvailable: IsOnlineAvailableUseCase,
    private val navigator: AppNavigator,
    private val clock: DayClock,
) {
    private val online = isOnlineAvailable()
    private var selected: GameId = observeProgress().value.lastGame ?: GameId.AWALE
    private var chosenLevel: Int? = null
    private var pending: GameLaunch? = null

    private val _state = MutableStateFlow(snapshot(observeProgress().value))
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun start(scope: CoroutineScope) {
        scope.launch { observeProgress().collect { _state.value = snapshot(it) } }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.GameSelected -> {
                selected = event.game
                chosenLevel = null
            }
            is HomeEvent.LevelSelected -> if (event.level in 1..AiLevels.COUNT) chosenLevel = event.level
            HomeEvent.PlayClicked ->
                if (selected in observeProgress().value.current) {
                    navigator.open(Route.Game(GameLaunch.Resume(selected)))
                } else {
                    navigator.open(Route.Game(GameLaunch.Ai(selected, level(observeProgress().value))))
                }
            HomeEvent.NewGameClicked -> guarded(GameLaunch.Ai(selected, level(observeProgress().value)))
            HomeEvent.DuoClicked -> guarded(GameLaunch.Duo(selected))
            HomeEvent.OnlineClicked -> navigator.open(Route.Lobby(selected))
            HomeEvent.RulesClicked -> navigator.open(Route.Rules(selected))
            HomeEvent.SettingsClicked -> navigator.open(Route.Settings)
            HomeEvent.ReplaceConfirmed ->
                pending?.let {
                    pending = null
                    clearCurrent(it.game)
                    navigator.open(Route.Game(it))
                }
            HomeEvent.ReplaceDismissed -> pending = null
        }
        _state.value = snapshot(observeProgress().value)
    }

    private fun guarded(launch: GameLaunch) {
        if (launch.game in observeProgress().value.current) pending = launch else navigator.open(Route.Game(launch))
    }

    /** Niveau proposé : celui choisi à la main, sinon le premier niveau pas encore battu. */
    private fun level(p: Progress): Int = chosenLevel ?: suggestedLevel(p, selected)

    private fun snapshot(p: Progress): HomeUiState =
        HomeUiState(
            games = GameId.entries.map { GameCardUiState(it, it == selected, p.wins(it), it in p.current) },
            selected = selected,
            level = level(p),
            canResume = selected in p.current,
            streakDays = RecordMatchResultUseCase.alive(p.streak, clock.today()),
            isOnlineAvailable = online,
            isConfirmingReplace = pending != null,
        )

    companion object {
        fun suggestedLevel(
            p: Progress,
            game: GameId,
        ): Int = (1..AiLevels.COUNT).firstOrNull { p.tally(game, MatchMode.AI, it).wins == 0 } ?: AiLevels.COUNT
    }
}
