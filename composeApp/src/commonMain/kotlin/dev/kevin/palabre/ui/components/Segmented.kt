package dev.kevin.palabre.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing

/** Choix exclusif en pilule (niveau de l'adversaire). Le choix actif est plein et clair, pas seulement coloré. */
@Composable
fun <T> Segmented(
    options: List<Pair<String, T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "choix",
) {
    val feedback = LocalUiFeedback.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(PalabreColors.Night.copy(alpha = TRACK_ALPHA))
                .border(Dimens.border, PalabreColors.PanelLine, CircleShape)
                .padding(Spacing.xs)
                .selectableGroup(),
    ) {
        options.forEachIndexed { i, (label, value) ->
            val on = value == selected
            val bg by animateColorAsState(if (on) PalabreColors.Cream else Color.Transparent)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = Dimens.touch)
                        .clip(CircleShape)
                        .background(bg)
                        .selectable(selected = on, role = Role.RadioButton) {
                            if (!on) {
                                feedback()
                                onSelect(value)
                            }
                        }.testTag("$tagPrefix-$i"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = PalabreTheme.type.label.copy(color = if (on) PalabreColors.Ink else PalabreColors.CreamDim),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private const val TRACK_ALPHA = 0.6f
