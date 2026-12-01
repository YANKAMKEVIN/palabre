package dev.kevin.palabre.presentation.online

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.RoomCodes
import dev.kevin.palabre.domain.usecase.CreateRoomUseCase
import dev.kevin.palabre.domain.usecase.IsOnlineAvailableUseCase
import dev.kevin.palabre.domain.usecase.JoinRoomUseCase
import dev.kevin.palabre.domain.usecase.ObserveProgressUseCase
import dev.kevin.palabre.domain.usecase.SetPlayerNameUseCase
import dev.kevin.palabre.presentation.navigation.AppNavigator
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.presentation.navigation.Route
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Le salon privé : un prénom, puis « Ouvrir un salon » (on reçoit un code à donner à son ami) ou
 * « Rejoindre » (on tape le code reçu). Pas de compte, pas de mot de passe.
 */
@Suppress("LongParameterList")
class LobbyPresenter(
    private val game: GameId,
    observeProgress: ObserveProgressUseCase,
    private val setPlayerName: SetPlayerNameUseCase,
    private val createRoom: CreateRoomUseCase,
    private val joinRoom: JoinRoomUseCase,
    isOnlineAvailable: IsOnlineAvailableUseCase,
    private val navigator: AppNavigator,
) {
    private val _state =
        MutableStateFlow(LobbyUiState(game, name = observeProgress().value.playerName, isAvailable = isOnlineAvailable()))
    val state: StateFlow<LobbyUiState> = _state.asStateFlow()
    private var scope: CoroutineScope? = null

    fun start(scope: CoroutineScope) {
        this.scope = scope
    }

    fun onEvent(event: LobbyEvent) {
        when (event) {
            is LobbyEvent.NameChanged -> _state.update { it.copy(name = event.name.take(Progress.MAX_NAME), error = null) }
            is LobbyEvent.CodeChanged ->
                _state.update {
                    val typed = event.code.uppercase().filter { c -> c in RoomCodes.ALPHABET }
                    it.copy(codeInput = typed.take(RoomCodes.LENGTH), error = null)
                }
            LobbyEvent.CreateClicked -> if (_state.value.canCreate) create()
            LobbyEvent.JoinClicked -> if (_state.value.canJoin) join()
            LobbyEvent.BackClicked -> navigator.back()
        }
    }

    private fun working(): String {
        val name = setPlayerName(_state.value.name)
        _state.update { it.copy(name = name, phase = LobbyPhase.WORKING, error = null) }
        return name
    }

    private fun create() {
        val name = working()
        scope?.launch {
            when (val r = createRoom(game, name)) {
                // L'hôte entre tout de suite dans la partie : le plateau affiche le code tant que l'ami n'est pas là.
                is OnlineResult.Ok -> {
                    _state.update { it.copy(phase = LobbyPhase.WAITING, code = r.value.code) }
                    navigator.replace(Route.Game(GameLaunch.Online(game, r.value.code, seat = 0)))
                }
                is OnlineResult.Failure -> _state.update { it.copy(phase = LobbyPhase.CHOOSING, error = r.error) }
            }
        }
    }

    private fun join() {
        val name = working()
        val typed = _state.value.codeInput
        scope?.launch {
            when (val r = joinRoom(typed, name)) {
                // Le jeu est celui du salon, pas forcément celui choisi à l'accueil.
                is OnlineResult.Ok -> navigator.replace(Route.Game(GameLaunch.Online(r.value.game, r.value.code, seat = 1)))
                is OnlineResult.Failure -> _state.update { it.copy(phase = LobbyPhase.CHOOSING, error = r.error) }
            }
        }
    }
}
