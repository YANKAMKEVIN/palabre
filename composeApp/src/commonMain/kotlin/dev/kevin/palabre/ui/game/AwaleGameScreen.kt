package dev.kevin.palabre.ui.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kit.ui.ImmersiveMode
import dev.kevin.kit.ui.KeepScreenOn
import dev.kevin.kit.ui.PlatformBackHandler
import dev.kevin.kit.ui.edgeSwipeBack
import dev.kevin.palabre.domain.awale.AwaleGame
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.presentation.board.AwaleBoardAdapter
import dev.kevin.palabre.presentation.board.AwaleBoardUi
import dev.kevin.palabre.presentation.board.BoardInput
import dev.kevin.palabre.presentation.match.MatchEvent
import dev.kevin.palabre.presentation.match.MatchStatus
import dev.kevin.palabre.presentation.match.MatchUiState
import dev.kevin.palabre.presentation.match.PlayerKind
import dev.kevin.palabre.presentation.match.PlayerUi
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.ui.board.AwaleBoardView
import dev.kevin.palabre.ui.navigation.LocalEdgeSwipeBack
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.viewmodel.AwaleMatchViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AwaleGameScreen(
    launch: GameLaunch,
    viewModel: AwaleMatchViewModel = koinViewModel { parametersOf(launch) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    KeepScreenOn()
    ImmersiveMode()
    PlatformBackHandler(enabled = true) { viewModel.onEvent(MatchEvent.MenuClicked) }
    AwaleGameScreenContent(
        state = state,
        fast = viewModel.fast,
        onEvent = viewModel::onEvent,
        onSeedDropped = viewModel::onStep,
        modifier = Modifier.edgeSwipeBack(LocalEdgeSwipeBack.current) { viewModel.onEvent(MatchEvent.MenuClicked) },
    )
}

@Composable
fun AwaleGameScreenContent(
    state: MatchUiState<AwaleBoardUi>,
    fast: Boolean,
    onEvent: (MatchEvent) -> Unit,
    onSeedDropped: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    MatchScreenContent(state, onEvent, modifier) {
        AwaleBoardView(
            board = state.board,
            fast = fast,
            onCellTapped = { onEvent(MatchEvent.CellTapped(it)) },
            onSeedDropped = onSeedDropped,
        )
    }
}

@Preview
@Composable
private fun AwaleGameScreenPreview() {
    val start = AwaleGame.initial(0)
    val board = AwaleBoardAdapter.project(BoardInput(start, null, null, AwaleGame.moves(start), emptyList(), 2, true, 0, 0))
    PalabreTheme {
        AwaleGameScreenContent(
            state =
                MatchUiState(
                    game = GameId.AWALE,
                    mode = MatchMode.AI,
                    level = 2,
                    board = board,
                    bottom = PlayerUi(0, PlayerKind.YOU, null, 0, isActive = true),
                    top = PlayerUi(1, PlayerKind.AI, null, 0, isActive = false),
                    status = MatchStatus.YOUR_TURN,
                    canHint = true,
                    tip = 0,
                ),
            fast = true,
            onEvent = {},
            onSeedDropped = { _, _ -> },
        )
    }
}
