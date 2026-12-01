package dev.kevin.palabre.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.palabre.presentation.settings.SettingsEvent
import dev.kevin.palabre.presentation.settings.SettingsUiState
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.settings_fair
import dev.kevin.palabre.resources.settings_haptics
import dev.kevin.palabre.resources.settings_reset
import dev.kevin.palabre.resources.settings_reset_confirm
import dev.kevin.palabre.resources.settings_reset_dismiss
import dev.kevin.palabre.resources.settings_reset_message
import dev.kevin.palabre.resources.settings_reset_title
import dev.kevin.palabre.resources.settings_sfx
import dev.kevin.palabre.resources.settings_title
import dev.kevin.palabre.resources.settings_version
import dev.kevin.palabre.ui.components.AppButton
import dev.kevin.palabre.ui.components.ButtonStyle
import dev.kevin.palabre.ui.components.ConfirmOverlay
import dev.kevin.palabre.ui.components.MenuScaffold
import dev.kevin.palabre.ui.components.Panel
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.viewmodel.SettingsViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreenContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun SettingsScreenContent(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    MenuScaffold(
        title = stringResource(Res.string.settings_title),
        onBack = { onEvent(SettingsEvent.BackClicked) },
        tag = "ecran-reglages",
        modifier = modifier,
    ) {
        val sfx = stringResource(Res.string.settings_sfx)
        Panel(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(sfx, style = PalabreTheme.type.button)
                Text("${state.sfxPercent} %", style = PalabreTheme.type.bodySmall)
            }
            Slider(
                value = state.sfxPercent.toFloat(),
                onValueChange = { onEvent(SettingsEvent.SfxChanged(it.roundToInt())) },
                valueRange = 0f..PERCENT,
                steps = SLIDER_STEPS,
                modifier = Modifier.semantics { contentDescription = sfx }.testTag("volume-sons"),
            )
        }
        Panel(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.touch)
                    .toggleable(state.isHapticsOn, role = Role.Switch) { onEvent(SettingsEvent.HapticsToggled(it)) }
                    .testTag("vibrations"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(Res.string.settings_haptics), style = PalabreTheme.type.button)
                Switch(checked = state.isHapticsOn, onCheckedChange = null)
            }
        }
        AppButton(
            stringResource(Res.string.settings_reset),
            { onEvent(SettingsEvent.ResetClicked) },
            Modifier.padding(top = Spacing.l).testTag("effacer"),
            ButtonStyle.GHOST,
        )
        Text(stringResource(Res.string.settings_fair), style = PalabreTheme.type.bodySmall, textAlign = TextAlign.Center)
        Text(
            stringResource(Res.string.settings_version, state.version),
            style = PalabreTheme.type.caption,
            modifier = Modifier.testTag("version"),
        )
    }
    if (state.isConfirmingReset) {
        ConfirmOverlay(
            title = stringResource(Res.string.settings_reset_title),
            message = stringResource(Res.string.settings_reset_message),
            dismissLabel = stringResource(Res.string.settings_reset_dismiss),
            onDismiss = { onEvent(SettingsEvent.ResetDismissed) },
            tag = "effacement",
            confirmLabel = stringResource(Res.string.settings_reset_confirm),
            onConfirm = { onEvent(SettingsEvent.ResetConfirmed) },
        )
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    PalabreTheme {
        SettingsScreenContent(
            state = SettingsUiState(musicPercent = 0, sfxPercent = 80, isHapticsOn = true, version = "0.1.0"),
            onEvent = {},
        )
    }
}

private const val PERCENT = 100f
private const val SLIDER_STEPS = 9
