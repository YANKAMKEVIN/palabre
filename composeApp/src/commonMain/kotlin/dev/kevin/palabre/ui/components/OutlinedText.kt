package dev.kevin.palabre.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Texte cerné d'un contour sombre : reste lisible sur un fond saturé ou animé. */
@Composable
fun OutlinedText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    outline: Color = Color(0xFF6B2606),
    outlineWidth: Dp = 4.dp,
    textAlign: TextAlign = TextAlign.Center,
) {
    val widthPx = with(LocalDensity.current) { outlineWidth.toPx() }
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(
            text,
            style = style.copy(color = outline, drawStyle = Stroke(width = widthPx, join = StrokeJoin.Round)),
            textAlign = textAlign,
            // Le contour n'est qu'un dessin : seul le texte du dessus est lu et testé.
            modifier = Modifier.clearAndSetSemantics { },
        )
        Text(text, style = style, textAlign = textAlign)
    }
}
