package dev.kevin.palabre.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing

/** Les trois rangs de bouton. Un écran n'a qu'un bouton [PRIMARY] : l'action attendue. */
enum class ButtonStyle { PRIMARY, NORMAL, GHOST }

/**
 * Bouton en pilule. Le bouton principal est safran, large et haut, texte cerné ; il s'enfonce sous
 * le doigt dès le toucher (ressort), avec le son d'interface et un effleurement haptique.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.NORMAL,
    enabled: Boolean = true,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    val primary = style == ButtonStyle.PRIMARY
    val fill =
        when (style) {
            ButtonStyle.PRIMARY -> Brush.verticalGradient(listOf(PalabreColors.Saffron, PalabreColors.Orange))
            ButtonStyle.NORMAL -> Brush.verticalGradient(listOf(PalabreColors.IndigoLight, PalabreColors.Panel))
            ButtonStyle.GHOST -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        }
    val line =
        when (style) {
            ButtonStyle.PRIMARY -> PalabreColors.OrangeDeep
            ButtonStyle.NORMAL -> PalabreColors.PanelLine
            ButtonStyle.GHOST -> PalabreColors.PanelLine
        }
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.alpha(if (enabled) 1f else DISABLED_ALPHA)
                .shadow(if (primary) Spacing.m else 0.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(fill)
                .border(if (primary) Dimens.ring else Dimens.border, line, CircleShape)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                }.defaultMinSize(
                    minWidth = if (primary) Dimens.primaryMinWidth else Dimens.touch,
                    minHeight = if (primary) Dimens.primaryHeight else Dimens.buttonHeight,
                ).padding(horizontal = Spacing.xl, vertical = Spacing.s),
        contentAlignment = Alignment.Center,
    ) {
        if (primary) {
            OutlinedText(text, PalabreTheme.type.buttonPrimary)
        } else {
            val color = if (style == ButtonStyle.GHOST) PalabreColors.CreamDim else PalabreColors.Cream
            Text(text, style = PalabreTheme.type.button.copy(color = color), textAlign = TextAlign.Center)
        }
    }
}

private const val PRESSED_SCALE = 0.95f
private const val DISABLED_ALPHA = 0.4f
