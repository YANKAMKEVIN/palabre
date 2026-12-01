package dev.kevin.palabre.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.room_code_help
import dev.kevin.palabre.resources.room_code_spoken
import dev.kevin.palabre.resources.room_code_title
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/** Le code du salon, en grosses lettres à dicter, affiché tant que l'ami n'a pas rejoint. */
@Composable
fun RoomCodeCard(
    code: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(Dimens.dialogRadius)
    // Lu lettre par lettre par le lecteur d'écran.
    val spoken = stringResource(Res.string.room_code_spoken, code.toList().joinToString(" "))
    Column(
        modifier =
            modifier
                .padding(Spacing.l)
                .widthIn(max = Dimens.menuMaxWidth)
                .background(PalabreColors.Indigo, shape)
                .border(Dimens.ring, PalabreColors.Saffron, shape)
                .padding(Spacing.l)
                .testTag("code-salon"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Text(stringResource(Res.string.room_code_title), style = PalabreTheme.type.label)
        Row(
            Modifier.clearAndSetSemantics { contentDescription = spoken },
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            code.forEach { letter ->
                Box(
                    Modifier.size(Dimens.codeLetter).background(PalabreColors.Cream, RoundedCornerShape(Dimens.chipRadius)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(letter.toString(), style = PalabreTheme.type.code)
                }
            }
        }
        Text(stringResource(Res.string.room_code_help), style = PalabreTheme.type.bodySmall, textAlign = TextAlign.Center)
    }
}
