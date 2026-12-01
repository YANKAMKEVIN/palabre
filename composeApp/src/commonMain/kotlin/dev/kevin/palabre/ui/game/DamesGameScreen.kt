package dev.kevin.palabre.ui.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.kevin.kit.ui.ImmersiveMode
import dev.kevin.kit.ui.KeepScreenOn
import dev.kevin.kit.ui.PlatformBackHandler
import dev.kevin.kit.ui.edgeSwipeBack
import dev.kevin.palabre.domain.dames.DamesGame
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.presentation.board.BoardInput
import dev.kevin.palabre.presentation.board.DamesBoardAdapter
import dev.kevin.palabre.presentation.board.DamesBoardUi
import dev.kevin.palabre.presentation.match.MatchEvent
import dev.kevin.palabre.presentation.match.MatchStatus
import dev.kevin.palabre.presentation.match.MatchUiState
import dev.kevin.palabre.presentation.match.PlayerKind
import dev.kevin.palabre.presentation.match.PlayerUi
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.status_must_capture
import dev.kevin.palabre.ui.board.DamesBoardView
import dev.kevin.palabre.ui.navigation.LocalEdgeSwipeBack
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.viewmodel.DamesMatchViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DamesGameScreen(
    launch: GameLaunch,
    viewModel: DamesMatchViewModel = koinViewModel { parametersOf(launch) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    KeepScreenOn()
    ImmersiveMode()
    PlatformBackHandler(enabled = true) { viewModel.onEvent(MatchEvent.MenuClicked) }
    DamesGameScreenContent(
        state = state,
        fast = viewModel.fast,
        onEvent = viewModel::onEvent,
        modifier = Modifier.edgeSwipeBack(LocalEdgeSwipeBack.current) { viewModel.onEvent(MatchEvent.MenuClicked) },
    )
}

@Composable
fun DamesGameScreenContent(
    state: MatchUiState<DamesBoardUi>,
    fast: Boolean,
    onEvent: (MatchEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val notice = if (state.board.mustCapture) stringResource(Res.string.status_must_capture) else null
    MatchScreenContent(state, onEvent, modifier, notice) {
        DamesBoardView(board = state.board, fast = fast, onCellTapped = { onEvent(MatchEvent.CellTapped(it)) })
    }
}

@Preview
@Composable
private fun DamesGameScreenPreview() {
    val start = DamesGame.initial(0)
    val board = DamesBoardAdapter.project(BoardInput(start, null, null, DamesGame.moves(start), emptyList(), null, true, 0, 0))
    PalabreTheme {
        DamesGameScreenContent(
            state =
                MatchUiState(
                    game = GameId.DAMES,
                    mode = MatchMode.DUO,
                    level = 0,
                    board = board,
                    bottom = PlayerUi(0, PlayerKind.FIRST, null, 0, isActive = true),
                    top = PlayerUi(1, PlayerKind.SECOND, null, 0, isActive = false),
                    status = MatchStatus.YOUR_TURN,
                ),
            fast = true,
            onEvent = {},
        )
    }
}
