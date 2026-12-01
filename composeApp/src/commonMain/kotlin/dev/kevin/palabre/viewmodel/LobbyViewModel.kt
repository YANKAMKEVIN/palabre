package dev.kevin.palabre.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kevin.palabre.presentation.online.LobbyEvent
import dev.kevin.palabre.presentation.online.LobbyPresenter
import dev.kevin.palabre.presentation.online.LobbyUiState
import kotlinx.coroutines.flow.StateFlow

class LobbyViewModel(
    private val presenter: LobbyPresenter,
) : ViewModel() {
    val state: StateFlow<LobbyUiState> = presenter.state

    init {
        presenter.start(viewModelScope)
    }

    fun onEvent(event: LobbyEvent) = presenter.onEvent(event)
}
