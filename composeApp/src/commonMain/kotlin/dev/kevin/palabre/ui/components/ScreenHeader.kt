package dev.kevin.palabre.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.back
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** En-tête d'écran : bouton retour, titre et sous-titre. */
@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().widthIn(max = Dimens.contentMaxWidth),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        RoundIconButton(PalabreIcons.Back, stringResource(Res.string.back), onBack, Modifier.testTag("retour"))
        Column {
            Text(title, style = PalabreTheme.type.title, modifier = Modifier.semantics { heading() })
            if (subtitle != null) Text(subtitle, style = PalabreTheme.type.bodySmall)
        }
    }
}
