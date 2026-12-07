package dev.kevin.palabre.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing

/**
 * Choix exclusif (force du téléphone) : des segments rectangulaires côte à côte, comme des coupons de
 * tissu. Le choisi est indigo plein, texte crème en gras ; les autres beiges, texte indigo : la clarté
 * et la graisse changent, pas seulement la teinte.
 */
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
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs + Spacing.xxs),
    ) {
        options.forEachIndexed { i, (label, value) ->
            val on = value == selected
            val bg by animateColorAsState(if (on) PalabreColors.Indigo else PalabreColors.Beige)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = Dimens.touch)
                        .background(bg)
                        .selectable(selected = on, role = Role.RadioButton) {
                            if (!on) {
                                feedback()
                                onSelect(value)
                            }
                        }.padding(horizontal = Spacing.xxs)
                        .testTag("$tagPrefix-$i"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style =
                        PalabreTheme.type.button.copy(
                            color = if (on) PalabreColors.Creme else PalabreColors.Indigo,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
