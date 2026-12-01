package dev.kevin.palabre.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.palabre.domain.ai.AiLevels
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.presentation.home.GameCardUiState
import dev.kevin.palabre.presentation.home.HomeEvent
import dev.kevin.palabre.presentation.home.HomeUiState
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.app_name
import dev.kevin.palabre.resources.embleme
import dev.kevin.palabre.resources.home_duo
import dev.kevin.palabre.resources.home_new_game
import dev.kevin.palabre.resources.home_online
import dev.kevin.palabre.resources.home_opponent
import dev.kevin.palabre.resources.home_play
import dev.kevin.palabre.resources.home_resume
import dev.kevin.palabre.resources.home_rules
import dev.kevin.palabre.resources.home_settings
import dev.kevin.palabre.resources.home_streak
import dev.kevin.palabre.resources.replace_confirm
import dev.kevin.palabre.resources.replace_dismiss
import dev.kevin.palabre.resources.replace_message
import dev.kevin.palabre.resources.replace_title
import dev.kevin.palabre.resources.tagline
import dev.kevin.palabre.ui.components.AppButton
import dev.kevin.palabre.ui.components.ButtonStyle
import dev.kevin.palabre.ui.components.ConfirmOverlay
import dev.kevin.palabre.ui.components.PalabreIcons
import dev.kevin.palabre.ui.components.RoundIconButton
import dev.kevin.palabre.ui.components.ScreenBackground
import dev.kevin.palabre.ui.components.Segmented
import dev.kevin.palabre.ui.text.levelName
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.viewmodel.HomeViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreenContent(state = state, onEvent = viewModel::onEvent)
}

/**
 * L'accueil tient sur un écran : on choisit un jeu, et un seul gros bouton safran, sous le pouce,
 * lance la partie (ou reprend celle en cours). Tout le reste est secondaire et plus discret.
 */
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenBackground(modifier.testTag("ecran-accueil")) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.l, vertical = Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TopRow(state.streakDays, onSettings = { onEvent(HomeEvent.SettingsClicked) })
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .widthIn(max = Dimens.contentMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
            ) {
                Image(painterResource(Res.drawable.embleme), contentDescription = null, modifier = Modifier.size(Dimens.emblem))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(Res.string.app_name),
                        style = PalabreTheme.type.display,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(stringResource(Res.string.tagline), style = PalabreTheme.type.bodySmall, textAlign = TextAlign.Center)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    state.games.forEach { card ->
                        GameCard(
                            card,
                            onClick = { onEvent(HomeEvent.GameSelected(card.game)) },
                            modifier = Modifier.weight(1f).testTag("jeu-${card.game.code}"),
                        )
                    }
                }
                if (!state.canResume) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        Text(stringResource(Res.string.home_opponent), style = PalabreTheme.type.label)
                        Segmented(
                            options = (1..AiLevels.COUNT).map { levelName(it) to it },
                            selected = state.level,
                            onSelect = { onEvent(HomeEvent.LevelSelected(it)) },
                            tagPrefix = "niveau",
                        )
                    }
                }
            }
            Actions(state, onEvent)
        }
        if (state.isConfirmingReplace) {
            ConfirmOverlay(
                title = stringResource(Res.string.replace_title),
                message = stringResource(Res.string.replace_message),
                dismissLabel = stringResource(Res.string.replace_dismiss),
                onDismiss = { onEvent(HomeEvent.ReplaceDismissed) },
                tag = "remplacer",
                confirmLabel = stringResource(Res.string.replace_confirm),
                onConfirm = { onEvent(HomeEvent.ReplaceConfirmed) },
            )
        }
    }
}

/** La série de jours en cours (si elle vit) et les réglages. */
@Composable
private fun TopRow(
    streakDays: Int,
    onSettings: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = Dimens.iconButton), verticalAlignment = Alignment.CenterVertically) {
        if (streakDays > 0) {
            Box(
                Modifier
                    .background(PalabreColors.Panel, CircleShape)
                    .border(Dimens.border, PalabreColors.PanelLine, CircleShape)
                    .padding(horizontal = Spacing.m, vertical = Spacing.s)
                    .testTag("serie"),
            ) {
                Text(pluralStringResource(Res.plurals.home_streak, streakDays, streakDays), style = PalabreTheme.type.label)
            }
        }
        Spacer(Modifier.weight(1f))
        RoundIconButton(PalabreIcons.Settings, stringResource(Res.string.home_settings), onSettings, Modifier.testTag("reglages"))
    }
}

/** Le bouton principal, puis les autres façons de jouer. */
@Composable
private fun Actions(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = Dimens.menuMaxWidth).fillMaxWidth().padding(top = Spacing.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        AppButton(
            stringResource(if (state.canResume) Res.string.home_resume else Res.string.home_play),
            { onEvent(HomeEvent.PlayClicked) },
            Modifier.fillMaxWidth().testTag("jouer"),
            ButtonStyle.PRIMARY,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            AppButton(stringResource(Res.string.home_duo), { onEvent(HomeEvent.DuoClicked) }, Modifier.weight(1f).testTag("duo"))
            AppButton(stringResource(Res.string.home_online), { onEvent(HomeEvent.OnlineClicked) }, Modifier.weight(1f).testTag("en-ligne"))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            AppButton(
                stringResource(Res.string.home_rules),
                { onEvent(HomeEvent.RulesClicked) },
                Modifier.weight(1f).testTag("regles"),
                ButtonStyle.GHOST,
            )
            if (state.canResume) {
                AppButton(
                    stringResource(Res.string.home_new_game),
                    { onEvent(HomeEvent.NewGameClicked) },
                    Modifier.weight(1f).testTag("nouvelle"),
                    ButtonStyle.GHOST,
                )
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    PalabreTheme {
        HomeScreenContent(
            state =
                HomeUiState(
                    games =
                        listOf(
                            GameCardUiState(GameId.AWALE, isSelected = true, wins = 3, hasSavedMatch = false),
                            GameCardUiState(GameId.DAMES, isSelected = false, wins = 0, hasSavedMatch = true),
                        ),
                    selected = GameId.AWALE,
                    level = 2,
                    streakDays = 4,
                    isOnlineAvailable = true,
                ),
            onEvent = {},
        )
    }
}
