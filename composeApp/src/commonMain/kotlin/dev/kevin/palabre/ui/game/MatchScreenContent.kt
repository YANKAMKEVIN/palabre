package dev.kevin.palabre.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.presentation.match.MatchEvent
import dev.kevin.palabre.presentation.match.MatchStatus
import dev.kevin.palabre.presentation.match.MatchUiState
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.action_hint
import dev.kevin.palabre.resources.action_menu
import dev.kevin.palabre.resources.action_undo
import dev.kevin.palabre.resources.resign_confirm
import dev.kevin.palabre.resources.resign_dismiss
import dev.kevin.palabre.resources.resign_message
import dev.kevin.palabre.resources.resign_title
import dev.kevin.palabre.resources.room_broken_leave
import dev.kevin.palabre.resources.room_broken_message
import dev.kevin.palabre.resources.room_broken_title
import dev.kevin.palabre.ui.components.ConfirmOverlay
import dev.kevin.palabre.ui.components.IconPlaque
import dev.kevin.palabre.ui.components.PalabreIcons
import dev.kevin.palabre.ui.natte.Natte
import dev.kevin.palabre.ui.text.playerName
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * L'écran de partie, commun à tous les jeux : adversaire en haut, bandeau d'état, plateau au centre
 * (il ne bouge jamais), joueur et aides en bas, sous le pouce. [board] dessine le plateau du jeu.
 * Un toucher sans effet secoue le plateau au lieu de rester muet.
 */
@Composable
fun <B> MatchScreenContent(
    state: MatchUiState<B>,
    onEvent: (MatchEvent) -> Unit,
    modifier: Modifier = Modifier,
    notice: String? = null,
    board: @Composable () -> Unit,
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.refusals) {
        if (state.refusals > 0) {
            shake.snapTo(0f)
            for (x in SHAKE) shake.animateTo(x, tween(SHAKE_STEP_MS))
        }
    }
    Natte(modifier.testTag("ecran-partie")) {
        // Le plateau n'a pas de marge : chaque case du damier garde au moins 44 dp, debout comme couché.
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
            val boardArea =
                Modifier.graphicsLayer { translationX = shake.value * density }
            if (maxWidth > maxHeight * LANDSCAPE_RATIO) {
                // Couché : les deux places et le bandeau à gauche, le plateau à droite, aussi grand que possible.
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    Column(
                        Modifier
                            .fillMaxWidth(SIDE_FRACTION)
                            .widthIn(max = SIDE_MAX)
                            .fillMaxHeight()
                            .padding(Spacing.m),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterVertically),
                    ) {
                        TopSeat(state, onEvent)
                        StatusBanner(state, notice, Modifier.weight(1f, fill = false))
                        BottomSeat(state, onEvent)
                    }
                    Box(Modifier.weight(1f).fillMaxHeight().then(boardArea), contentAlignment = Alignment.Center) { board() }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(vertical = Spacing.m), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    TopSeat(state, onEvent, Modifier.padding(horizontal = Spacing.m))
                    StatusBanner(state, notice, Modifier.padding(horizontal = Spacing.l))
                    Box(Modifier.weight(1f).fillMaxWidth().then(boardArea), contentAlignment = Alignment.Center) { board() }
                    BottomSeat(state, onEvent, Modifier.padding(horizontal = Spacing.m))
                }
            }
        }
        Overlays(state, onEvent)
    }
}

/** La place du haut (l'adversaire) et le menu. */
@Composable
private fun <B> TopSeat(
    state: MatchUiState<B>,
    onEvent: (MatchEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        PlayerCard(state.top, state.game, state.level, Modifier.weight(1f).testTag("joueur-haut"))
        IconPlaque(
            PalabreIcons.Menu,
            stringResource(Res.string.action_menu),
            { onEvent(MatchEvent.MenuClicked) },
            Modifier.testTag("menu"),
        )
    }
}

/** La place du bas (ce téléphone) et les aides, sous le pouce. */
@Composable
private fun <B> BottomSeat(
    state: MatchUiState<B>,
    onEvent: (MatchEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        PlayerCard(state.bottom, state.game, state.level, Modifier.weight(1f).testTag("joueur-bas"))
        if (state.mode == MatchMode.AI) {
            IconPlaque(
                PalabreIcons.Undo,
                stringResource(Res.string.action_undo),
                { onEvent(MatchEvent.UndoClicked) },
                Modifier.testTag("annuler"),
                enabled = state.canUndo,
            )
        }
        if (state.mode != MatchMode.ONLINE) {
            IconPlaque(
                PalabreIcons.Hint,
                stringResource(Res.string.action_hint),
                { onEvent(MatchEvent.HintClicked) },
                Modifier.testTag("conseil"),
                enabled = state.canHint,
                tint = PalabreColors.Feuille,
            )
        }
    }
}

/** Ce qui vient par-dessus la partie : code du salon, pause, confirmations, fin. */
@Composable
private fun <B> Overlays(
    state: MatchUiState<B>,
    onEvent: (MatchEvent) -> Unit,
) {
    val online = state.online
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (online != null && state.status == MatchStatus.WAITING_GUEST && !state.isPaused) RoomCodeCard(online.code)
    }
    if (state.isPaused) {
        PauseOverlay(
            canRestart = state.mode != MatchMode.ONLINE,
            isSavedOnQuit = state.mode != MatchMode.ONLINE,
            onResume = { onEvent(MatchEvent.ResumeClicked) },
            onRestart = { onEvent(MatchEvent.RestartClicked) },
            onRules = { onEvent(MatchEvent.RulesClicked) },
            onQuit = { onEvent(MatchEvent.QuitClicked) },
        )
    }
    if (state.isConfirmingQuit) {
        ConfirmOverlay(
            title = stringResource(Res.string.resign_title),
            message = stringResource(Res.string.resign_message),
            dismissLabel = stringResource(Res.string.resign_dismiss),
            onDismiss = { onEvent(MatchEvent.QuitDismissed) },
            tag = "abandon",
            confirmLabel = stringResource(Res.string.resign_confirm),
            onConfirm = { onEvent(MatchEvent.QuitConfirmed) },
        )
    }
    if (online?.broken == true && state.result == null) {
        ConfirmOverlay(
            title = stringResource(Res.string.room_broken_title),
            message = stringResource(Res.string.room_broken_message),
            dismissLabel = stringResource(Res.string.room_broken_leave),
            onDismiss = { onEvent(MatchEvent.HomeClicked) },
            tag = "salon-casse",
        )
    }
    state.result?.let { result ->
        ResultOverlay(
            result = result,
            context =
                ResultContext(
                    game = state.game,
                    mode = state.mode,
                    bottomName = playerName(state.bottom, state.level),
                    topName = playerName(state.top, state.level),
                    bottomSeat = state.bottom.seat,
                ),
            onNext = { onEvent(MatchEvent.NextLevelClicked) },
            onAgain = { onEvent(MatchEvent.ReplayClicked) },
            onHome = { onEvent(MatchEvent.HomeClicked) },
        )
    }
}

private val SHAKE = listOf(10f, -8f, 5f, 0f)
private const val SHAKE_STEP_MS = 55
private const val LANDSCAPE_RATIO = 1.25f
private const val SIDE_FRACTION = 0.4f
private val SIDE_MAX = 360.dp
