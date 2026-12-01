package dev.kevin.palabre.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.presentation.match.MatchVerdict
import dev.kevin.palabre.presentation.match.ResultUi
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.result_again
import dev.kevin.palabre.resources.result_draw_titles
import dev.kevin.palabre.resources.result_duo_win
import dev.kevin.palabre.resources.result_home
import dev.kevin.palabre.resources.result_level_wins
import dev.kevin.palabre.resources.result_loss_titles
import dev.kevin.palabre.resources.result_moves
import dev.kevin.palabre.resources.result_new_room
import dev.kevin.palabre.resources.result_next_level
import dev.kevin.palabre.resources.result_revenge
import dev.kevin.palabre.resources.result_streak
import dev.kevin.palabre.resources.result_win_titles
import dev.kevin.palabre.ui.components.AppButton
import dev.kevin.palabre.ui.components.ButtonStyle
import dev.kevin.palabre.ui.text.levelName
import dev.kevin.palabre.ui.text.reasonText
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** Ce que l'écran de fin doit savoir de la partie, en plus du bilan. */
data class ResultContext(
    val game: GameId,
    val mode: MatchMode,
    /** Noms du joueur du bas et de celui du haut. */
    val bottomName: String,
    val topName: String,
    /** Siège assis en bas de l'écran. */
    val bottomSeat: Int,
)

/**
 * Fin de partie : un titre qui change d'une partie à l'autre, les deux scores qui défilent, une
 * phrase sur la performance, la série de jours, et un bouton principal qui donne envie d'enchaîner
 * (le niveau suivant après une victoire, la revanche sinon).
 */
@Composable
fun ResultOverlay(
    result: ResultUi,
    context: ResultContext,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appear = remember { Animatable(0f) }
    LaunchedEffect(
        Unit,
    ) { appear.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
    Box(
        modifier
            .fillMaxSize()
            .background(PalabreColors.Scrim)
            // Bloque les touchers vers le plateau sans fusionner la sémantique (lecteur d'écran, tests).
            .pointerInput(Unit) { detectTapGestures { } }
            .testTag("resultat"),
        contentAlignment = Alignment.Center,
    ) {
        if (result.verdict == MatchVerdict.WIN) Confetti(Modifier.fillMaxSize())
        val shape = RoundedCornerShape(Dimens.dialogRadius)
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .padding(Spacing.l)
                    .widthIn(max = Dimens.menuMaxWidth)
                    .graphicsLayer {
                        alpha = appear.value.coerceIn(0f, 1f)
                        scaleX = 0.9f + 0.1f * appear.value
                        scaleY = 0.9f + 0.1f * appear.value
                    }.background(Brush.verticalGradient(listOf(PalabreColors.IndigoLight, PalabreColors.Indigo)), shape)
                    .border(Dimens.border, PalabreColors.PanelLine, shape)
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Text(
                title(result, context),
                style =
                    PalabreTheme.type.title.copy(
                        color =
                            if (result.verdict ==
                                MatchVerdict.WIN
                            ) {
                                PalabreColors.Saffron
                            } else {
                                PalabreColors.Cream
                            },
                    ),
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }.testTag("verdict"),
            )
            Scores(result, context)
            Facts(result, context)
            Actions(result, context.mode, onNext, onAgain, onHome)
        }
    }
}

@Composable
private fun title(
    result: ResultUi,
    context: ResultContext,
): String {
    val winner = result.winnerSeat
    if (context.mode == MatchMode.DUO && winner != null) {
        return stringResource(Res.string.result_duo_win, if (winner == context.bottomSeat) context.bottomName else context.topName)
    }
    val titles =
        stringArrayResource(
            when (result.verdict) {
                MatchVerdict.WIN -> Res.array.result_win_titles
                MatchVerdict.LOSS -> Res.array.result_loss_titles
                MatchVerdict.DRAW -> Res.array.result_draw_titles
            },
        )
    return titles.getOrNull(result.title.mod(maxOf(1, titles.size))).orEmpty()
}

/** Les deux scores défilent de 0 à leur valeur. */
@Composable
private fun Scores(
    result: ResultUi,
    context: ResultContext,
) {
    var target by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { target = true }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xl), verticalAlignment = Alignment.CenterVertically) {
        listOf(context.bottomName to result.bottomScore, context.topName to result.topScore).forEachIndexed { i, (name, score) ->
            if (i > 0) Text("·", style = PalabreTheme.type.number.copy(color = PalabreColors.CreamFaint))
            val shown by animateIntAsState(if (target) score else 0, tween(COUNT_MS))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(shown.toString(), style = PalabreTheme.type.number, modifier = Modifier.testTag("score-$i"))
                Text(name, style = PalabreTheme.type.bodySmall)
            }
        }
    }
}

/** Pourquoi la partie s'est arrêtée, la performance, et ce qui a avancé (série, victoires à ce niveau). */
@Composable
private fun Facts(
    result: ResultUi,
    context: ResultContext,
) {
    val moves = (result.plies + 1) / 2
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        reasonText(context.game, result.reason)?.let { Text(it, style = PalabreTheme.type.bodySmall, textAlign = TextAlign.Center) }
        Text(
            pluralStringResource(Res.plurals.result_moves, moves, moves),
            style = PalabreTheme.type.body,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("performance"),
        )
        if (context.mode == MatchMode.AI && result.verdict == MatchVerdict.WIN) {
            Text(pluralStringResource(Res.plurals.result_level_wins, result.wins, result.wins), style = PalabreTheme.type.bodySmall)
        }
        if (result.streakAdvanced && result.streakDays > 0) {
            Text(
                pluralStringResource(Res.plurals.result_streak, result.streakDays, result.streakDays),
                style = PalabreTheme.type.label,
                modifier = Modifier.testTag("serie-avancee"),
            )
        }
    }
}

@Composable
private fun Actions(
    result: ResultUi,
    mode: MatchMode,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val w = Modifier.fillMaxWidth()
    val next = result.nextLevel
    if (next != null) {
        AppButton(stringResource(Res.string.result_next_level, levelName(next)), onNext, w.testTag("suivant"), ButtonStyle.PRIMARY)
    }
    val again =
        when {
            mode == MatchMode.ONLINE -> Res.string.result_new_room
            result.verdict == MatchVerdict.LOSS -> Res.string.result_revenge
            else -> Res.string.result_again
        }
    AppButton(stringResource(again), onAgain, w.testTag("rejouer"), if (next != null) ButtonStyle.NORMAL else ButtonStyle.PRIMARY)
    AppButton(stringResource(Res.string.result_home), onHome, w.testTag("menu-principal"), ButtonStyle.GHOST)
}

private const val COUNT_MS = 900
