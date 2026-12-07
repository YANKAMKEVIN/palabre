package dev.kevin.palabre.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors

/**
 * Bouton à icône (retour, menu, annuler, conseil, réglages) : un carré crème cousu sur le pagne, ou, posé
 * sur la crème ([surCreme]), un carré simplement bordé d'indigo. Icône indigo au trait.
 */
@Composable
fun IconPlaque(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    surCreme: Boolean = false,
    tint: Color = PalabreColors.Indigo,
) {
    val feedback = LocalUiFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f)
    val surface =
        if (surCreme) {
            Modifier.border(BORDER, PalabreColors.Indigo, RectangleShape)
        } else {
            Modifier.background(PalabreColors.Creme, RectangleShape)
        }
    Box(
        modifier =
            modifier
                .size(Dimens.iconButton)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.then(surface)
                .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
                    feedback()
                    onClick()
                },
        contentAlignment = Alignment.Center,
    ) {
        // Désactivé : seule l'icône pâlit, le carré reste opaque sur le pagne.
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(Dimens.icon).alpha(if (enabled) 1f else DISABLED_ALPHA),
        )
    }
}

private const val PRESSED_SCALE = 0.9f
private const val DISABLED_ALPHA = 0.4f
private val BORDER = 2.dp
