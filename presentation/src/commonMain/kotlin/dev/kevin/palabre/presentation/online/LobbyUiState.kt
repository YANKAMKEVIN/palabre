package dev.kevin.palabre.presentation.online

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.online.OnlineError

enum class LobbyPhase {
    /** On choisit : ouvrir un salon ou en rejoindre un. */
    CHOOSING,

    /** Une demande est en route vers le serveur. */
    WORKING,

    /** Salon ouvert : on attend que l'ami tape le code. */
    WAITING,
}

data class LobbyUiState(
    val game: GameId,
    val name: String = "",
    val codeInput: String = "",
    val phase: LobbyPhase = LobbyPhase.CHOOSING,
    /** Code du salon ouvert, à dicter ou à partager. */
    val code: String? = null,
    val error: OnlineError? = null,
    val isAvailable: Boolean = true,
) {
    val canCreate: Boolean get() = phase == LobbyPhase.CHOOSING && name.isNotBlank() && isAvailable
    val canJoin: Boolean get() = canCreate && codeInput.length >= CODE_LENGTH

    companion object {
        const val CODE_LENGTH = 6
    }
}

sealed interface LobbyEvent {
    data class NameChanged(
        val name: String,
    ) : LobbyEvent

    data class CodeChanged(
        val code: String,
    ) : LobbyEvent

    data object CreateClicked : LobbyEvent

    data object JoinClicked : LobbyEvent

    data object BackClicked : LobbyEvent
}
