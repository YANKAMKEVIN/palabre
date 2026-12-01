package dev.kevin.palabre.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.pause_quit
import dev.kevin.palabre.resources.pause_quit_saved
import dev.kevin.palabre.resources.pause_restart
import dev.kevin.palabre.resources.pause_resume
import dev.kevin.palabre.resources.pause_rules
import dev.kevin.palabre.resources.pause_title
import dev.kevin.palabre.ui.components.AppButton
import dev.kevin.palabre.ui.components.ButtonStyle
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** La pause : continuer (bouton principal), recommencer, relire les règles, quitter. Toucher à côté reprend la partie. */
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
    Box(
        modifier
            .fillMaxSize()
            .background(PalabreColors.Scrim)
            .pointerInput(Unit) { detectTapGestures { onResume() } }
            .testTag("pause"),
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(Dimens.dialogRadius)
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .padding(Spacing.xl)
                    .widthIn(max = Dimens.menuMaxWidth)
                    .background(PalabreColors.Indigo, shape)
                    .border(Dimens.border, PalabreColors.PanelLine, shape)
                    // Un toucher sur le panneau lui-même ne ferme pas la pause.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            Text(stringResource(Res.string.pause_title), style = PalabreTheme.type.title, modifier = Modifier.semantics { heading() })
            val w = Modifier.fillMaxWidth()
            AppButton(stringResource(Res.string.pause_resume), onResume, w.testTag("continuer"), ButtonStyle.PRIMARY)
            if (canRestart) AppButton(stringResource(Res.string.pause_restart), onRestart, w.testTag("recommencer"))
            AppButton(stringResource(Res.string.pause_rules), onRules, w.testTag("regles-partie"))
            AppButton(stringResource(Res.string.pause_quit), onQuit, w.testTag("quitter"), ButtonStyle.GHOST)
            if (isSavedOnQuit) {
                Text(stringResource(Res.string.pause_quit_saved), style = PalabreTheme.type.caption, textAlign = TextAlign.Center)
            }
        }
    }
}
