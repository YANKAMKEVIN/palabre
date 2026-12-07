package dev.kevin.palabre.ui.lobby

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.presentation.online.LobbyEvent
import dev.kevin.palabre.presentation.online.LobbyPhase
import dev.kevin.palabre.presentation.online.LobbyUiState
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.lobby_code
import dev.kevin.palabre.resources.lobby_create
import dev.kevin.palabre.resources.lobby_create_help
import dev.kevin.palabre.resources.lobby_fair
import dev.kevin.palabre.resources.lobby_join
import dev.kevin.palabre.resources.lobby_name
import dev.kevin.palabre.resources.lobby_or
import dev.kevin.palabre.resources.lobby_subtitle
import dev.kevin.palabre.resources.lobby_title
import dev.kevin.palabre.resources.lobby_working
import dev.kevin.palabre.ui.components.AppButton
import dev.kevin.palabre.ui.components.AppTextField
import dev.kevin.palabre.ui.components.ButtonStyle
import dev.kevin.palabre.ui.components.MenuScaffold
import dev.kevin.palabre.ui.components.Panel
import dev.kevin.palabre.ui.text.gameName
import dev.kevin.palabre.ui.text.onlineErrorText
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.viewmodel.LobbyViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LobbyScreen(
    game: GameId,
    viewModel: LobbyViewModel = koinViewModel { parametersOf(game) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LobbyScreenContent(state = state, onEvent = viewModel::onEvent)
}

/**
 * Le salon privé : un prénom, puis on ouvre un salon (le code s'affiche sur le plateau) ou on tape
 * le code reçu. Ni compte, ni mot de passe, ni publicité.
 */
@Composable
fun LobbyScreenContent(
    state: LobbyUiState,
    onEvent: (LobbyEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val choosing = state.phase == LobbyPhase.CHOOSING
    MenuScaffold(
        title = stringResource(Res.string.lobby_title),
        onBack = { onEvent(LobbyEvent.BackClicked) },
        tag = "ecran-salon",
        modifier = modifier,
        subtitle = stringResource(Res.string.lobby_subtitle, gameName(state.game)),
    ) {
        val unavailable = if (state.isAvailable) null else OnlineError.NOT_CONFIGURED
        (state.error ?: unavailable)?.let {
            Text(
                onlineErrorText(it),
                style = PalabreTheme.type.body.copy(color = PalabreColors.Rouge),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("erreur"),
            )
        }
        Panel(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppTextField(
                value = state.name,
                onValueChange = { onEvent(LobbyEvent.NameChanged(it)) },
                label = stringResource(Res.string.lobby_name),
                modifier = Modifier.testTag("prenom"),
                enabled = choosing,
            )
        }
        AppButton(
            stringResource(Res.string.lobby_create),
            { onEvent(LobbyEvent.CreateClicked) },
            Modifier.testTag("ouvrir"),
            ButtonStyle.PRIMARY,
            enabled = state.canCreate,
        )
        Text(stringResource(Res.string.lobby_create_help), style = PalabreTheme.type.bodySmall, textAlign = TextAlign.Center)
        Text(stringResource(Res.string.lobby_or), style = PalabreTheme.type.label)
        Panel(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AppTextField(
                value = state.codeInput,
                onValueChange = { onEvent(LobbyEvent.CodeChanged(it)) },
                label = stringResource(Res.string.lobby_code),
                modifier = Modifier.testTag("code"),
                enabled = choosing,
                capitalization = KeyboardCapitalization.Characters,
                textStyle = PalabreTheme.type.heading,
            )
            AppButton(
                stringResource(Res.string.lobby_join),
                { onEvent(LobbyEvent.JoinClicked) },
                Modifier.fillMaxWidth().testTag("rejoindre"),
                enabled = state.canJoin,
            )
        }
        if (!choosing) {
            Text(stringResource(Res.string.lobby_working), style = PalabreTheme.type.body, modifier = Modifier.testTag("connexion"))
        }
        Text(stringResource(Res.string.lobby_fair), style = PalabreTheme.type.caption, textAlign = TextAlign.Center)
    }
}

@Preview
@Composable
private fun LobbyScreenPreview() {
    PalabreTheme {
        LobbyScreenContent(state = LobbyUiState(GameId.AWALE, name = "Kevin", codeInput = "K7M"), onEvent = {})
    }
}

@Preview
@Composable
private fun LobbyScreenErrorPreview() {
    PalabreTheme {
        LobbyScreenContent(
            state = LobbyUiState(GameId.DAMES, name = "Awa", codeInput = "ABCDEF", error = OnlineError.NOT_FOUND),
            onEvent = {},
        )
    }
}
