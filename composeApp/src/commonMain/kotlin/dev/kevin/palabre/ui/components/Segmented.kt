package dev.kevin.palabre.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.natte.carreDeNatte
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing

/**
 * Choix exclusif (niveau de l'adversaire) : une bande de natte cousue, partagée en cases. La case choisie
 * est teinte à l'orange et soulignée d'un galon violet : une forme, pas seulement une couleur.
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
        modifier =
            modifier
                .fillMaxWidth()
                .carreDeNatte(corner = CORNER, fill = PalabreColors.PailleOmbre)
                .padding(Spacing.xs + Spacing.xxs)
                .selectableGroup(),
    ) {
        options.forEachIndexed { i, (label, value) ->
            val on = value == selected
            val bg by animateColorAsState(if (on) PalabreColors.Orange else Color.Transparent)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = Dimens.touch)
                        .clip(RoundedCornerShape(CELL_CORNER))
                        .background(bg)
                        .drawBehind {
                            if (on) drawRect(PalabreColors.Violet, Offset(0f, size.height - GALON.toPx()), Size(size.width, GALON.toPx()))
                        }.selectable(selected = on, role = Role.RadioButton) {
                            if (!on) {
                                feedback()
                                onSelect(value)
                            }
                        }.testTag("$tagPrefix-$i"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = PalabreTheme.type.label.copy(color = if (on) PalabreColors.BoisSombre else PalabreColors.Violet),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private val CORNER = 8.dp
private val CELL_CORNER = 5.dp
private val GALON = 4.dp
