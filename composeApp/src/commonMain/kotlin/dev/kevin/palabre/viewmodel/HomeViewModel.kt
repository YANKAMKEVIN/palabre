package dev.kevin.palabre.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.kevin.palabre.presentation.home.HomeEvent
import dev.kevin.palabre.presentation.home.HomePresenter
import dev.kevin.palabre.presentation.home.HomeUiState
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(
    private val presenter: HomePresenter,
) : ViewModel() {
    val state: StateFlow<HomeUiState> = presenter.state

    init {
        presenter.start(viewModelScope)
    }

    fun onEvent(event: HomeEvent) = presenter.onEvent(event)
}
