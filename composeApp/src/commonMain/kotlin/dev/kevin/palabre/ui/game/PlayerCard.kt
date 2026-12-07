package dev.kevin.palabre.ui.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.presentation.match.PlayerUi
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.player_turn_mark
import dev.kevin.palabre.ui.natte.CauriIcone
import dev.kevin.palabre.ui.natte.carreDeNatte
import dev.kevin.palabre.ui.text.playerName
import dev.kevin.palabre.ui.text.scoreText
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * La place d'un joueur sur la natte : sa pièce (nacre pour le siège 0, violette et pointée pour le
 * siège 1), son nom et son score compté en cauris. Celui qui a la main a sa place bordée d'une bande
 * teinte à l'orange, cousue d'orange, et la mention « joue ».
 */
@Composable
fun PlayerCard(
    player: PlayerUi,
    game: GameId,
    level: Int,
    modifier: Modifier = Modifier,
) {
    val name = playerName(player, level)
    val score = scoreText(game, player.score)
    val turn = stringResource(Res.string.player_turn_mark)
    val thread by animateColorAsState(if (player.isActive) PalabreColors.OrangeBrule else PalabreColors.Violet)
    val band by animateFloatAsState(if (player.isActive) 1f else 0f)
    Row(
        modifier =
            modifier
                .heightIn(min = Dimens.iconButton)
                .carreDeNatte(thread = thread)
                .drawBehind {
                    if (band > 0f) drawRect(PalabreColors.Orange, size = Size(BAND.toPx() * band, size.height))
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
                drawCircle(PalabreColors.PionClair, r * 0.9f, Offset(c.x, c.y - r * 0.06f))
                drawCircle(PalabreColors.PionClairOmbre, r * 0.55f, c, style = Stroke(r * 0.1f))
                drawCircle(PalabreColors.VioletDoux, r * 0.96f, c, style = Stroke(r * 0.08f))
            } else {
                drawCircle(PalabreColors.PionSombreOmbre, r, c)
                drawCircle(PalabreColors.PionSombre, r * 0.9f, Offset(c.x, c.y - r * 0.06f))
                drawCircle(PalabreColors.Orange, r * 0.55f, c, style = Stroke(r * 0.1f))
                drawCircle(PalabreColors.Orange, r * 0.16f, c)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(name, style = PalabreTheme.type.button, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                CauriIcone(size = Dimens.cauriHud)
                Text(
                    if (player.isActive) "$score · $turn" else score,
                    style =
                        PalabreTheme.type.bodySmall.copy(
                            color = if (player.isActive) PalabreColors.Violet else PalabreColors.VioletDoux,
                            fontWeight = if (player.isActive) FontWeight.Bold else FontWeight.Normal,
                        ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private val BAND = 6.dp
