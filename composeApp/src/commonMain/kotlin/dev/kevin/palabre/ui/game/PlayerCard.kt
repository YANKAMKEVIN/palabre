package dev.kevin.palabre.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.presentation.match.PlayerUi
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.player_turn_mark
import dev.kevin.palabre.ui.text.playerName
import dev.kevin.palabre.ui.text.scoreText
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.etiquette
import org.jetbrains.compose.resources.stringResource

/**
 * La place d'un joueur : une étiquette de tissu à angles francs, crème pour l'adversaire (cousue sur le
 * pagne), indigo plein pour ce téléphone ([filled]). On y lit sa pièce (crème pour le siège 0, rouge
 * cerclée de crème pour le siège 1), son nom et son score. Celui qui a la main a son étiquette entamée
 * d'un pan safran sur le bord gauche, et la mention « joue ». [outlined] la borde de crème, quand
 * l'étiquette indigo est posée sur le pagne (téléphone couché).
 */
@Composable
fun PlayerCard(
    player: PlayerUi,
    game: GameId,
    level: Int,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    outlined: Boolean = false,
) {
    val name = playerName(player, level)
    val score = scoreText(game, player.score)
    val turn = stringResource(Res.string.player_turn_mark)
    val band by animateFloatAsState(if (player.isActive) 1f else 0f)
    val ink = if (filled) PalabreColors.Creme else PalabreColors.Indigo
    Row(
        modifier =
            modifier
                .heightIn(min = Dimens.iconButton)
                .etiquette(if (filled) PalabreColors.Indigo else PalabreColors.Creme)
                .then(if (outlined) Modifier.border(OUTLINE, PalabreColors.Creme, RectangleShape) else Modifier)
                .drawBehind {
                    if (band > 0f) drawRect(PalabreColors.Safran, size = Size(BAND.toPx() * band, size.height))
                }.padding(start = Spacing.m + BAND, end = Spacing.m, top = Spacing.s, bottom = Spacing.s)
                .semantics(
                    mergeDescendants = true,
                ) { contentDescription = if (player.isActive) "$name, $score, $turn" else "$name, $score" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Canvas(Modifier.size(Dimens.avatar)) {
            val r = size.minDimension / 2
            val c = Offset(size.width / 2, size.height / 2)
            if (player.seat == 0) {
                drawCircle(PalabreColors.PionClairOmbre, r, c)
                drawCircle(PalabreColors.PionClair, r * 0.86f, Offset(c.x, c.y - r * 0.08f))
                drawCircle(PalabreColors.PionClairOmbre, r * 0.5f, Offset(c.x, c.y - r * 0.08f), style = Stroke(r * 0.12f))
                if (!filled) drawCircle(PalabreColors.Indigo, r, c, style = Stroke(r * 0.1f))
            } else {
                drawCircle(PalabreColors.Creme, r, c)
                drawCircle(PalabreColors.PionSombre, r * 0.84f, c)
                drawCircle(PalabreColors.Creme, r * 0.5f, c, style = Stroke(r * 0.12f))
                drawCircle(PalabreColors.Creme, r * 0.14f, c)
            }
        }
        Column {
            Text(
                name,
                style = PalabreTheme.type.heading.copy(color = ink, fontSize = NAME, lineHeight = NAME_LINE),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (player.isActive) "$score · $turn" else score,
                style =
                    PalabreTheme.type.bodySmall.copy(
                        color = if (filled) PalabreColors.Creme else PalabreColors.Brun,
                        fontWeight = if (player.isActive) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val BAND = 7.dp
private val OUTLINE = 2.dp
private val NAME = 18.sp
private val NAME_LINE = 22.sp
