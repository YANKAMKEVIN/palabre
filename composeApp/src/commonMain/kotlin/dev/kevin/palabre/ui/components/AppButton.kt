package dev.kevin.palabre.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.PanDePagneShape
import dev.kevin.palabre.ui.wax.pointilles

/** Les trois rangs de bouton. Un écran n'a qu'un bouton [PRIMARY] : l'action attendue. */
enum class ButtonStyle { PRIMARY, NORMAL, GHOST }

/**
 * Les boutons sont taillés dans le pagne : le principal est un pan de wax safran au bord gauche cranté,
 * son verbe très gras calé à gauche et une flèche à droite ; les autres une carte au bord pointillé
 * indigo ; le plus discret un simple lien souligné. Ils s'enfoncent sous le doigt (ressort), avec le son
 * d'interface et un effleurement.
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
    val surface =
        when (style) {
            ButtonStyle.PRIMARY -> Modifier.clip(PAN).background(PalabreColors.Safran)
            ButtonStyle.NORMAL -> Modifier.pointilles()
            ButtonStyle.GHOST -> Modifier
        }
    Row(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.alpha(if (enabled) 1f else DISABLED_ALPHA)
                .then(surface)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                }.defaultMinSize(
                    minWidth = if (primary) Dimens.primaryMinWidth else Dimens.touch,
                    minHeight = if (primary) Dimens.primaryHeight else Dimens.buttonHeight,
                ).padding(
                    start = padStart(style),
                    end = if (primary) Spacing.xl else padStart(style),
                    top = Spacing.s,
                    bottom = Spacing.s,
                ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (primary) Arrangement.SpaceBetween else Arrangement.Center,
    ) {
        when (style) {
            ButtonStyle.PRIMARY -> {
                Text(text, style = PalabreTheme.type.buttonPrimary, modifier = Modifier.weight(1f, fill = false))
                Icon(PalabreIcons.Arrow, contentDescription = null, tint = PalabreColors.Indigo, modifier = Modifier.size(ARROW))
            }
            ButtonStyle.NORMAL -> Text(text, style = PalabreTheme.type.button, textAlign = TextAlign.Center)
            ButtonStyle.GHOST ->
                Text(
                    text,
                    style = PalabreTheme.type.button.copy(textDecoration = TextDecoration.Underline),
                    textAlign = TextAlign.Center,
                )
        }
    }
}

/** Le pan safran laisse la place de ses encoches ; un lien reste presque collé au texte qu'il suit. */
private fun padStart(style: ButtonStyle) =
    when (style) {
        ButtonStyle.PRIMARY -> Spacing.xxl - Spacing.xs
        ButtonStyle.NORMAL -> Spacing.l
        ButtonStyle.GHOST -> Spacing.xs
    }

private val PAN = PanDePagneShape()
private const val PRESSED_SCALE = 0.96f
private const val DISABLED_ALPHA = 0.4f
private val ARROW = 28.dp
