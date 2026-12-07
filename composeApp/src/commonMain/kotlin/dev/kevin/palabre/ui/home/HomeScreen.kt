package dev.kevin.palabre.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
import dev.kevin.palabre.ui.components.IconPlaque
import dev.kevin.palabre.ui.components.PalabreIcons
import dev.kevin.palabre.ui.components.Segmented
import dev.kevin.palabre.ui.text.levelName
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.Bord
import dev.kevin.palabre.ui.wax.Crans
import dev.kevin.palabre.ui.wax.Pagne
import dev.kevin.palabre.ui.wax.etiquette
import dev.kevin.palabre.ui.wax.panneauCreme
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
 * L'accueil est un grand panneau crème posé sur le pagne wax, coupé aux ciseaux cranteurs : le nom du
 * recueil calé à gauche, les deux jeux taillés dans le tissu, la force du téléphone, et un seul pan de
 * pagne safran, sous le pouce, qui invite à semer (ou à reprendre les semis). Le reste est en liens.
 * Couché, le pagne est à gauche et le panneau, cranté de ce côté, porte deux colonnes.
 */
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onSettings = { onEvent(HomeEvent.SettingsClicked) }
    Pagne(modifier.testTag("ecran-accueil")) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight * LANDSCAPE_RATIO) {
                HomeLandscape(state, onEvent, onSettings)
            } else {
                HomePortrait(state, onEvent, onSettings)
            }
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

/** Debout : la bande de pagne en haut, le panneau cranté dessous, et le pan safran sous le pouce. */
@Composable
private fun HomePortrait(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    onSettings: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TopRow(state.streakDays, onSettings)
        Column(
            Modifier.weight(1f).fillMaxWidth().panneauCreme(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val column = Modifier.widthIn(max = Dimens.contentMaxWidth).fillMaxWidth().padding(horizontal = Spacing.xl)
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .then(column)
                        .verticalScroll(rememberScrollState())
                        .padding(top = Crans.profondeur + Spacing.l),
                verticalArrangement = Arrangement.spacedBy(Spacing.l),
            ) {
                Header()
                Games(state, onEvent)
                Level(state, onEvent)
            }
            Actions(
                state,
                onEvent,
                column
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(bottom = Spacing.xl + Spacing.xs),
            )
        }
    }
}

/** Couché ou sur ordinateur : le pagne à gauche avec les réglages, le panneau cranté de ce côté, en deux colonnes. */
@Composable
private fun HomeLandscape(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    onSettings: () -> Unit,
) {
    Row(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                .padding(Spacing.m),
        ) {
            IconPlaque(
                PalabreIcons.Settings,
                stringResource(Res.string.home_settings),
                onSettings,
                Modifier.testTag("reglages"),
            )
        }
        Box(Modifier.weight(1f).fillMaxHeight().panneauCreme(Bord.GAUCHE), contentAlignment = Alignment.Center) {
            Row(
                Modifier
                    .widthIn(max = Dimens.homeMaxWidth)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
                    .padding(start = Crans.profondeur + Spacing.l, end = Spacing.l),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xl),
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = Spacing.m),
                    verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
                ) {
                    Header()
                    if (state.streakDays > 0) Serie(state.streakDays, onWax = false)
                    Games(state, onEvent)
                }
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = Spacing.m),
                    verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
                ) {
                    Level(state, onEvent)
                    Actions(state, onEvent)
                }
            }
        }
    }
}

/** Le nom du recueil, très gras et calé à gauche, sa devise, et l'arbre à palabre en emblème. */
@Composable
private fun Header() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
            Text(
                stringResource(Res.string.app_name),
                style = PalabreTheme.type.display,
                modifier = Modifier.weight(1f, fill = false).semantics { heading() },
            )
            Image(painterResource(Res.drawable.embleme), contentDescription = null, modifier = Modifier.size(Dimens.emblem))
        }
        Text(stringResource(Res.string.tagline), style = PalabreTheme.type.body.copy(color = PalabreColors.Brun))
    }
}

/** Les deux jeux, côte à côte : on en prend un. */
@Composable
private fun Games(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
        state.games.forEach { card ->
            GameCard(
                card,
                onClick = { onEvent(HomeEvent.GameSelected(card.game)) },
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("jeu-${card.game.code}"),
            )
        }
    }
}

/** La force du téléphone (sans partie à reprendre). */
@Composable
private fun Level(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    if (state.canResume) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Text(stringResource(Res.string.home_opponent).uppercase(), style = PalabreTheme.type.label)
        Segmented(
            options = (1..AiLevels.COUNT).map { levelName(it) to it },
            selected = state.level,
            onSelect = { onEvent(HomeEvent.LevelSelected(it)) },
            tagPrefix = "niveau",
        )
    }
}

/** La bande de pagne du haut : la série de jours en cours (si elle vit) et les réglages. */
@Composable
private fun TopRow(
    streakDays: Int,
    onSettings: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(start = Spacing.l, end = Spacing.l, top = Spacing.m, bottom = STRIP_BOTTOM)
            .heightIn(min = Dimens.iconButton),
        verticalAlignment = Alignment.Top,
    ) {
        if (streakDays > 0) Serie(streakDays, onWax = true)
        Spacer(Modifier.weight(1f))
        IconPlaque(PalabreIcons.Settings, stringResource(Res.string.home_settings), onSettings, Modifier.testTag("reglages"))
    }
}

/** La série de jours : une étiquette crème cousue sur le pagne, ou indigo posée sur la crème. */
@Composable
private fun Serie(
    streakDays: Int,
    onWax: Boolean,
) {
    Text(
        pluralStringResource(Res.plurals.home_streak, streakDays, streakDays),
        style = PalabreTheme.type.button.copy(color = if (onWax) PalabreColors.Indigo else PalabreColors.Creme),
        modifier =
            Modifier
                .etiquette(if (onWax) PalabreColors.Creme else PalabreColors.Indigo)
                .padding(horizontal = Spacing.m, vertical = Spacing.s + Spacing.xxs)
                .testTag("serie"),
    )
}

/** Le pan de pagne principal, puis les autres façons de jouer, en simples liens. */
@Composable
private fun Actions(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        if (state.canResume) {
            AppButton(
                stringResource(Res.string.home_new_game),
                { onEvent(HomeEvent.NewGameClicked) },
                Modifier.fillMaxWidth().testTag("nouvelle"),
            )
        }
        AppButton(
            stringResource(if (state.canResume) Res.string.home_resume else Res.string.home_play),
            { onEvent(HomeEvent.PlayClicked) },
            Modifier.fillMaxWidth().testTag("jouer"),
            ButtonStyle.PRIMARY,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AppButton(stringResource(Res.string.home_duo), { onEvent(HomeEvent.DuoClicked) }, Modifier.testTag("duo"), ButtonStyle.GHOST)
            AppButton(
                stringResource(Res.string.home_online),
                { onEvent(HomeEvent.OnlineClicked) },
                Modifier.testTag("en-ligne"),
                ButtonStyle.GHOST,
            )
            AppButton(
                stringResource(Res.string.home_rules),
                { onEvent(HomeEvent.RulesClicked) },
                Modifier.testTag("regles"),
                ButtonStyle.GHOST,
            )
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

private const val LANDSCAPE_RATIO = 1.25f
private val STRIP_BOTTOM = 56.dp
