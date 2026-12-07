package dev.kevin.palabre.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.natte.bandeTeinte
import dev.kevin.palabre.ui.natte.bois
import dev.kevin.palabre.ui.natte.coutureStroke
import dev.kevin.palabre.ui.natte.drawCouture
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing

/** Les trois rangs de bouton. Un écran n'a qu'un bouton [PRIMARY] : l'action attendue. */
enum class ButtonStyle { PRIMARY, NORMAL, GHOST }

/**
 * Les boutons sont faits de ce qui est posé sur la natte : le principal est une bande de natte teinte à
 * l'orange (galons violets, franges), les autres des plaquettes de bois chevillées, le plus discret un
 * simple point de couture. Ils s'enfoncent sous le doigt (ressort), avec le son d'interface et un effleurement.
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
            ButtonStyle.PRIMARY -> Modifier.bandeTeinte()
            ButtonStyle.NORMAL -> Modifier.bois(RoundedCornerShape(PLAQUE_CORNER)).chevilles()
            ButtonStyle.GHOST -> Modifier.couture()
        }
    Box(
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
                ).padding(horizontal = Spacing.xl, vertical = Spacing.s)
                .padding(bottom = if (primary) BAND_DROP else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        val type =
            when (style) {
                ButtonStyle.PRIMARY -> PalabreTheme.type.buttonPrimary
                ButtonStyle.NORMAL -> PalabreTheme.type.button.copy(color = PalabreColors.PailleClaire)
                ButtonStyle.GHOST -> PalabreTheme.type.button
            }
        Text(text, style = type, textAlign = TextAlign.Center)
    }
}

/** Les deux chevilles qui tiennent une plaquette de bois, à ses deux bouts. */
private fun Modifier.chevilles(): Modifier =
    drawWithCache {
        val r = PEG.toPx()
        val inset = PEG_INSET.toPx() + r
        val left = Offset(inset, size.height / 2)
        val right = Offset(size.width - inset, size.height / 2)
        val glint = Offset(-r * GLINT, -r * GLINT)
        onDrawBehind {
            drawCircle(PalabreColors.BoisSombre, r, left)
            drawCircle(PalabreColors.BoisSombre, r, right)
            drawCircle(PalabreColors.BoisClair, r * GLINT, left + glint)
            drawCircle(PalabreColors.BoisClair, r * GLINT, right + glint)
        }
    }

/** Le bouton discret : une bande de paille simplement cousue d'un fil violet. */
private fun Modifier.couture(): Modifier =
    drawWithCache {
        val inset = THREAD.toPx()
        val rect = Rect(inset, inset, size.width - inset, size.height - inset)
        val stroke = coutureStroke(THREAD.toPx(), STITCH.toPx())
        val corner = PLAQUE_CORNER.toPx()
        onDrawBehind {
            drawRoundRect(PalabreColors.PailleClaire, cornerRadius = CornerRadius(corner, corner), alpha = GHOST_FILL)
            drawCouture(rect, corner, PalabreColors.Violet, stroke)
        }
    }

private const val PRESSED_SCALE = 0.95f
private const val DISABLED_ALPHA = 0.4f
private const val GLINT = 0.35f
private const val GHOST_FILL = 0.55f
private val PLAQUE_CORNER = 10.dp
private val PEG = 3.dp
private val PEG_INSET = 8.dp
private val THREAD = 1.6.dp
private val STITCH = 5.dp
private val BAND_DROP = 3.dp
