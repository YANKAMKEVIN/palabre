package dev.kevin.palabre.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kevin.palabre.presentation.board.AwaleBoardUi
import dev.kevin.palabre.presentation.board.PitUi
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.pit_description
import dev.kevin.palabre.resources.state_advised
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Le plateau d'awalé : deux rangées de six cases, celles du joueur de ce téléphone en bas. Le dernier
 * semis se rejoue graine par graine ; une prise fait briller les cases vidées. Le plateau est une bande
 * rouge du pagne qui porte douze creux de calebasse et leurs graines crème ; les cases jouables sont
 * cerclées de safran, la case conseillée d'un second cercle couleur de feuille.
 */
@Composable
fun AwaleBoardView(
    board: AwaleBoardUi,
    fast: Boolean,
    onCellTapped: (Int) -> Unit,
    onSeedDropped: (index: Int, total: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animated = !fast && board.path.isNotEmpty()
    val dropped = remember(board.serial) { mutableIntStateOf(if (animated) 0 else DONE) }
    val flash = remember(board.serial) { Animatable(0f) }
    val tap by rememberUpdatedState(onCellTapped)
    val step by rememberUpdatedState(onSeedDropped)
    LaunchedEffect(board.serial) {
        if (dropped.intValue != DONE) {
            for (i in board.path.indices) {
                delay(DROP_MS)
                dropped.intValue = i + 1
                // La première graine a déjà son « toc » : il part au toucher, sans attendre l'animation.
                if (i > 0) step(i, board.path.size)
            }
            dropped.intValue = DONE
            if (board.captured.isNotEmpty()) {
                flash.snapTo(1f)
                flash.animateTo(0f, tween(CAPTURE_MS))
            }
        }
    }
    val seeds = board.seedsDuring(dropped.intValue)
    val top = if (board.perspective == 0) (11 downTo 6).toList() else (5 downTo 0).toList()
    val bottom = if (board.perspective == 0) (0..5).toList() else (6..11).toList()
    Column(
        modifier =
            modifier
                .padding(horizontal = Spacing.m)
                .widthIn(max = Dimens.boardMaxWidth)
                .fillMaxWidth()
                .background(PalabreColors.Rouge)
                // Un toucher à côté d'une case jouable est signalé (secousse), jamais ignoré.
                .pointerInput(Unit) { detectTapGestures { tap(NO_CELL) } }
                .padding(horizontal = Spacing.m, vertical = Spacing.l)
                .testTag("plateau"),
        verticalArrangement = Arrangement.spacedBy(Spacing.l),
    ) {
        for (row in listOf(top, bottom)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PIT_GAP)) {
                row.forEach { i ->
                    Pit(
                        pit = board.pits[i],
                        seeds = seeds[i],
                        flash = if (i in board.captured) flash.value else 0f,
                        onTap = { tap(i) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun Pit(
    pit: PitUi,
    seeds: Int,
    flash: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = pluralStringResource(Res.plurals.pit_description, seeds, pit.index % PITS_PER_SIDE + 1, seeds)
    val advised = stringResource(Res.string.state_advised)
    Box(
        modifier =
            modifier
                .aspectRatio(PIT_RATIO)
                .clip(CircleShape)
                .drawWithCache {
                    val inside = calebasse(size)
                    val lip = Stroke(LIP.toPx())
                    val ring = Stroke(RING.toPx())
                    val hint = Stroke(HINT.toPx())
                    onDrawBehind { drawPit(pit, seeds, flash, inside, lip, ring, hint) }
                }.clickable(enabled = pit.playable, role = Role.Button, onClick = onTap)
                .semantics {
                    contentDescription = description
                    if (pit.hinted) stateDescription = advised
                }.testTag("case-${pit.index}"),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Text(
            seeds.toString(),
            style = PalabreTheme.type.heading.copy(color = PalabreColors.Creme, fontSize = COUNT, lineHeight = COUNT),
            modifier = Modifier.padding(bottom = Spacing.s).clearAndSetSemantics { },
        )
    }
}

/** Le fond d'une calebasse : éclairée en haut à gauche, sombre au fond (calculé une fois par taille). */
private fun calebasse(size: Size): Brush =
    Brush.radialGradient(
        0f to PalabreColors.CalebasseClaire,
        GRADIENT_END to PalabreColors.Calebasse,
        center = Offset(size.width * LIGHT_X, size.height * LIGHT_Y),
        radius = size.maxDimension * GRADIENT_RADIUS,
    )

/** Le creux de calebasse, ses graines en spirale, et les cercles qui disent « jouable », « conseillée » ou « prise ». */
private fun DrawScope.drawPit(
    pit: PitUi,
    seeds: Int,
    flash: Float,
    inside: Brush,
    lip: Stroke,
    ring: Stroke,
    hint: Stroke,
) {
    drawOval(inside)
    val half = lip.width / 2
    drawOval(PalabreColors.CalebasseLevre, Offset(half, half), Size(size.width - lip.width, size.height - lip.width), style = lip)
    val center = Offset(size.width / 2, size.height * SEEDS_Y)
    val spread = size.width * 0.27f
    val seed = size.width * 0.085f
    val shown = minOf(seeds, MAX_DRAWN)
    for (k in 0 until shown) {
        val a = k * GOLDEN_ANGLE + pit.index
        val d = spread * sqrt((k + 0.5f) / maxOf(shown, 4))
        val p = Offset(center.x + d * cos(a), center.y + d * sin(a))
        drawCircle(PalabreColors.Calebasse, seed, Offset(p.x, p.y + seed * 0.35f))
        drawCircle(PalabreColors.Graine, seed, p)
    }
    if (pit.playable) {
        val r = ring.width / 2
        drawOval(PalabreColors.Safran, Offset(r, r), Size(size.width - ring.width, size.height - ring.width), style = ring)
    }
    if (pit.hinted) {
        val gap = ring.width + hint.width
        drawOval(PalabreColors.Conseil, Offset(gap, gap), Size(size.width - 2 * gap, size.height - 2 * gap), style = hint)
    }
    if (flash > 0f) drawOval(PalabreColors.Creme, alpha = flash * FLASH_ALPHA)
}

private const val DONE = Int.MAX_VALUE
private const val NO_CELL = -1
private const val PITS_PER_SIDE = 6
private const val DROP_MS = 95L
private const val CAPTURE_MS = 340
private const val PIT_RATIO = 0.8f
private const val SEEDS_Y = 0.4f
private const val MAX_DRAWN = 18
private const val GOLDEN_ANGLE = 2.39996f
private val PIT_GAP = 6.dp
private val LIP = 2.dp
private val RING = 3.5.dp
private val HINT = 3.dp
private val COUNT = 16.sp
private const val GRADIENT_END = 0.7f
private const val GRADIENT_RADIUS = 0.75f
private const val LIGHT_X = 0.4f
private const val LIGHT_Y = 0.3f
private const val FLASH_ALPHA = 0.75f
