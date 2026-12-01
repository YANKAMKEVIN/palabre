package dev.kevin.palabre.presentation.settings

import dev.kevin.palabre.domain.model.GameSettings
import dev.kevin.palabre.domain.usecase.ObserveProgressUseCase
import dev.kevin.palabre.domain.usecase.ResetProgressUseCase
import dev.kevin.palabre.domain.usecase.UpdateSettingsUseCase
import dev.kevin.palabre.presentation.AppConfig
import dev.kevin.palabre.presentation.Feedback
import dev.kevin.palabre.presentation.navigation.AppNavigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

data class SettingsUiState(
    /** Volumes en pour cent (0 à 100). */
    val musicPercent: Int,
    val sfxPercent: Int,
    val isHapticsOn: Boolean,
    val isConfirmingReset: Boolean = false,
    val version: String = "",
)

sealed interface SettingsEvent {
    data class MusicChanged(
        val percent: Int,
    ) : SettingsEvent

    data class SfxChanged(
        val percent: Int,
    ) : SettingsEvent

    data class HapticsToggled(
        val isOn: Boolean,
    ) : SettingsEvent

    data object ResetClicked : SettingsEvent

    data object ResetConfirmed : SettingsEvent

    data object ResetDismissed : SettingsEvent

    data object BackClicked : SettingsEvent
}

class SettingsPresenter(
    private val observeProgress: ObserveProgressUseCase,
    private val updateSettings: UpdateSettingsUseCase,
    private val resetProgress: ResetProgressUseCase,
    private val navigator: AppNavigator,
    private val feedback: Feedback,
    private val config: AppConfig,
) {
    private val _state = MutableStateFlow(snapshot(observeProgress().value.settings, false))
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.MusicChanged -> change { it.copy(music = fraction(event.percent)) }
            is SettingsEvent.SfxChanged -> {
                change { it.copy(sfx = fraction(event.percent)) }
                feedback.tap()
            }
            is SettingsEvent.HapticsToggled -> {
                change { it.copy(haptics = event.isOn) }
                feedback.tap()
            }
            SettingsEvent.ResetClicked -> _state.update { it.copy(isConfirmingReset = true) }
            SettingsEvent.ResetDismissed -> _state.update { it.copy(isConfirmingReset = false) }
            SettingsEvent.ResetConfirmed -> {
                resetProgress()
                _state.value = snapshot(observeProgress().value.settings, false)
            }
            SettingsEvent.BackClicked -> navigator.back()
        }
    }

    private fun change(transform: (GameSettings) -> GameSettings) {
        updateSettings(transform)
        _state.value = snapshot(observeProgress().value.settings, _state.value.isConfirmingReset)
    }

    private fun snapshot(
        s: GameSettings,
        confirming: Boolean,
    ) = SettingsUiState((s.music * PERCENT).roundToInt(), (s.sfx * PERCENT).roundToInt(), s.haptics, confirming, config.version)

    private fun fraction(percent: Int): Double = percent.coerceIn(0, PERCENT) / PERCENT.toDouble()

    private companion object {
        const val PERCENT = 100
    }
}
