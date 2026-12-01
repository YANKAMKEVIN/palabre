package dev.kevin.palabre.viewmodel

import androidx.lifecycle.ViewModel
import dev.kevin.palabre.presentation.settings.SettingsEvent
import dev.kevin.palabre.presentation.settings.SettingsPresenter
import dev.kevin.palabre.presentation.settings.SettingsUiState
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val presenter: SettingsPresenter,
) : ViewModel() {
    val state: StateFlow<SettingsUiState> = presenter.state

    fun onEvent(event: SettingsEvent) = presenter.onEvent(event)
}
