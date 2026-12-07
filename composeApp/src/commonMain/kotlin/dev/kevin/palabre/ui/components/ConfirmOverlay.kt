package dev.kevin.palabre.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.CouponDePagne

/**
 * Demande de confirmation par-dessus l'écran, sur un coupon de pagne : une question, ce que l'on perd, et deux boutons.
 * Le choix sans risque est la carte pointillée, le risqué un simple lien ; sans [confirmLabel], c'est un simple message à refermer.
 */
@Composable
fun ConfirmOverlay(
    title: String,
    message: String,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "confirmation",
    confirmLabel: String? = null,
    onConfirm: () -> Unit = {},
) {
    Box(
        modifier
            .fillMaxSize()
            .background(PalabreColors.Voile)
            // Bloque les touchers vers l'écran du dessous sans fusionner la sémantique.
            .pointerInput(Unit) { detectTapGestures { } }
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        CouponDePagne(Modifier.safeDrawingPadding().padding(Spacing.xl).widthIn(max = Dimens.menuMaxWidth)) {
            Text(
                title,
                style = PalabreTheme.type.title.copy(fontSize = TITLE, lineHeight = TITLE_LINE),
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(message, style = PalabreTheme.type.bodySmall, textAlign = TextAlign.Center)
            AppButton(dismissLabel, onDismiss, Modifier.fillMaxWidth().testTag("$tag-non"), ButtonStyle.NORMAL)
            if (confirmLabel != null) {
                AppButton(confirmLabel, onConfirm, Modifier.fillMaxWidth().testTag("$tag-oui"), ButtonStyle.GHOST)
            }
        }
    }
}

private val TITLE = 26.sp
private val TITLE_LINE = 29.sp
