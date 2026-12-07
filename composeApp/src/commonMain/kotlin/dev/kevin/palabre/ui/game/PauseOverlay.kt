package dev.kevin.palabre.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.pause_quit
import dev.kevin.palabre.resources.pause_quit_saved
import dev.kevin.palabre.resources.pause_restart
import dev.kevin.palabre.resources.pause_resume
import dev.kevin.palabre.resources.pause_rules
import dev.kevin.palabre.resources.pause_title
import dev.kevin.palabre.ui.components.AppButton
import dev.kevin.palabre.ui.components.ButtonStyle
import dev.kevin.palabre.ui.natte.PlateauDeBois
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * La pause, sur un plateau de bois : continuer (bouton principal), recommencer, relire les règles, quitter.
 * Toucher à côté reprend la partie.
 */
@Composable
fun PauseOverlay(
    canRestart: Boolean,
    isSavedOnQuit: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onRules: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(PalabreColors.Voile)
            .pointerInput(Unit) { detectTapGestures { onResume() } }
            .testTag("pause"),
        contentAlignment = Alignment.Center,
    ) {
        // Téléphone couché : recommencer et les règles côte à côte, pour que le plateau tienne en hauteur.
        val compact = maxHeight < COMPACT_HEIGHT
        PlateauDeBois(
            Modifier
                .safeDrawingPadding()
                .padding(if (compact) Spacing.s else Spacing.xl)
                .widthIn(max = if (compact) COMPACT_WIDTH else Dimens.menuMaxWidth)
                // Un toucher sur le plateau lui-même ne ferme pas la pause.
                .pointerInput(Unit) { detectTapGestures { } }
                .verticalScroll(rememberScrollState()),
        ) {
            Text(stringResource(Res.string.pause_title), style = PalabreTheme.type.title, modifier = Modifier.semantics { heading() })
            val w = Modifier.fillMaxWidth()
            AppButton(stringResource(Res.string.pause_resume), onResume, w.testTag("continuer"), ButtonStyle.PRIMARY)
            if (compact) {
                Row(w, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    val half = Modifier.weight(1f)
                    if (canRestart) AppButton(stringResource(Res.string.pause_restart), onRestart, half.testTag("recommencer"))
                    AppButton(stringResource(Res.string.pause_rules), onRules, half.testTag("regles-partie"))
                }
            } else {
                if (canRestart) AppButton(stringResource(Res.string.pause_restart), onRestart, w.testTag("recommencer"))
                AppButton(stringResource(Res.string.pause_rules), onRules, w.testTag("regles-partie"))
            }
            AppButton(stringResource(Res.string.pause_quit), onQuit, w.testTag("quitter"), ButtonStyle.GHOST)
            if (isSavedOnQuit) {
                Text(stringResource(Res.string.pause_quit_saved), style = PalabreTheme.type.caption, textAlign = TextAlign.Center)
            }
        }
    }
}

private val COMPACT_HEIGHT = 520.dp
private val COMPACT_WIDTH = 480.dp
