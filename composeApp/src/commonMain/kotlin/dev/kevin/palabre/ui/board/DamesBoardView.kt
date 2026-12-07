package dev.kevin.palabre.ui.board

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.domain.dames.DamesState
import dev.kevin.palabre.presentation.board.DamesBoardUi
import dev.kevin.palabre.presentation.board.DamesCellUi
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.board_dames
import dev.kevin.palabre.resources.dames_piece_at
import dev.kevin.palabre.resources.dames_target_at
import dev.kevin.palabre.resources.state_advised
import dev.kevin.palabre.ui.natte.bois
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Le damier 8 × 8, les pièces du joueur de ce téléphone en bas. Le dernier coup se rejoue : la pièce
 * glisse de case en case et les pièces prises s'effacent. Les pièces jouables sont cerclées d'orange,
 * les cases d'arrivée marquées d'un point : une forme, pas seulement une couleur.
 */
@Composable
fun DamesBoardView(
    board: DamesBoardUi,
    fast: Boolean,
    onCellTapped: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = (board.path.size - 1).coerceAtLeast(0)
    val progress = remember(board.serial) { Animatable(if (fast || steps == 0) 1f else 0f) }
    LaunchedEffect(board.serial) {
        if (progress.value < 1f) progress.animateTo(1f, tween((steps * STEP_MS).toInt(), easing = LinearEasing))
    }
    val tap by rememberUpdatedState(onCellTapped)
    val label = stringResource(Res.string.board_dames)
    val shape = RoundedCornerShape(Dimens.chipRadius)
    BoxWithConstraints(
        modifier
            .padding(horizontal = Spacing.xxs)
            .widthIn(max = Dimens.boardMaxWidth)
            // Sans largeur imposée : le damier prend le plus grand carré qui tient, debout comme couché.
            .aspectRatio(1f)
            .bois(shape, elevation = Spacing.l, seed = 5)
            .padding(FRAME)
            .testTag("plateau"),
    ) {
        val cell = maxWidth / SIDE
        Canvas(
            Modifier
                .fillMaxSize()
                // Un toucher ailleurs que sur une pièce jouable ou une case d'arrivée lâche la pièce en main, ou secoue le plateau.
                .pointerInput(Unit) { detectTapGestures { tap(NO_CELL) } }
                .semantics { contentDescription = label },
        ) { drawBoard(board, progress.value) }
        board.cells.forEach { c ->
            if (c.selectable || c.target || c.selected) {
                val (row, col) = place(c.index, board.perspective)
                CellTarget(c, onTap = { tap(c.index) }, modifier = Modifier.offset(x = cell * col, y = cell * row).size(cell))
            }
        }
    }
}

/** Zone tactile d'une case où un toucher a un sens (pièce jouable, case d'arrivée). */
@Composable
private fun CellTarget(
    cell: DamesCellUi,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = cellName(cell.index)
    val description = stringResource(if (cell.target) Res.string.dames_target_at else Res.string.dames_piece_at, name)
    val advised = stringResource(Res.string.state_advised)
    Box(
        modifier
            .clickable(role = Role.Button, onClick = onTap)
            .semantics {
                contentDescription = description
                if (cell.hinted) stateDescription = advised
            }.testTag(if (cell.target) "cible-${cell.index}" else "piece-${cell.index}"),
    )
}

/** Nom d'une case à la manière des échecs (a1 en bas à gauche du siège 0). */
private fun cellName(index: Int): String = "${'a' + index % SIDE}${SIDE - index / SIDE}"

/** Rangée et colonne à l'écran d'une case, selon le siège assis en bas. */
private fun place(
    index: Int,
    perspective: Int,
): Pair<Int, Int> {
    val row = index / SIDE
    val col = index % SIDE
    return if (perspective == 0) row to col else (SIDE - 1 - row) to (SIDE - 1 - col)
}

private fun DrawScope.center(
    index: Int,
    perspective: Int,
): Offset {
    val (row, col) = place(index, perspective)
    val cell = size.width / SIDE
    return Offset((col + 0.5f) * cell, (row + 0.5f) * cell)
}

private fun DrawScope.drawBoard(
    board: DamesBoardUi,
    progress: Float,
) {
    val cell = size.width / SIDE
    for (row in 0 until SIDE) {
        for (col in 0 until SIDE) {
            val dark = (row + col) % 2 == 1
            drawRect(if (dark) PalabreColors.CaseSombre else PalabreColors.CaseClaire, Offset(col * cell, row * cell), Size(cell, cell))
        }
    }
    val moving = progress < 1f && board.path.size > 1
    // Trace du dernier coup : départ et arrivée légèrement éclairés.
    if (board.path.size > 1) {
        for (i in listOf(board.path.first(), board.path.last())) {
            val c = center(i, board.perspective)
            drawRect(PalabreColors.Orange, Offset(c.x - cell / 2, c.y - cell / 2), Size(cell, cell), alpha = TRACE_ALPHA)
        }
    }
    board.cells.forEach { c -> drawMarks(c, board.perspective, cell) }
    val radius = cell * PIECE_RADIUS
    if (moving) {
        board.captured.forEach { (index, piece) -> drawPiece(center(index, board.perspective), radius, piece, 1f - progress) }
    }
    val last = board.path.lastOrNull()
    board.cells.forEach { c ->
        if (c.piece != DamesState.EMPTY && !(moving && c.index == last)) {
            val lift = if (c.selected) radius * LIFT else 0f
            val at = center(c.index, board.perspective)
            drawPiece(Offset(at.x, at.y - lift), radius, c.piece, 1f)
        }
    }
    if (moving) {
        val t = progress * (board.path.size - 1)
        val seg = t.toInt().coerceAtMost(board.path.size - 2)
        val from = center(board.path[seg], board.perspective)
        val to = center(board.path[seg + 1], board.perspective)
        val f = t - seg
        drawPiece(Offset(from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f), radius * MOVING_SCALE, board.moved, 1f)
    }
}

/** Repères d'une case : pièce jouable (cadre), case d'arrivée (point cerclé), conseil (cadre de jade). */
private fun DrawScope.drawMarks(
    c: DamesCellUi,
    perspective: Int,
    cell: Float,
) {
    if (!c.selectable && !c.selected && !c.target && !c.hinted) return
    val at = center(c.index, perspective)
    val inset = cell * 0.06f
    val topLeft = Offset(at.x - cell / 2 + inset, at.y - cell / 2 + inset)
    val box = Size(cell - 2 * inset, cell - 2 * inset)
    val corner = CornerRadius(cell * 0.16f, cell * 0.16f)
    if (c.hinted) drawRoundRect(PalabreColors.Feuille, topLeft, box, corner, style = Stroke(cell * 0.09f))
    if (c.selectable || c.selected) {
        drawRoundRect(PalabreColors.Orange, topLeft, box, corner, style = Stroke(cell * if (c.selected) 0.1f else 0.055f))
    }
    if (c.target) {
        drawCircle(PalabreColors.Orange, cell * 0.17f, at)
        drawCircle(PalabreColors.VioletNuit, cell * 0.17f, at, style = Stroke(cell * 0.035f))
    }
}

/**
 * Une pièce : claire et unie pour le siège 0, sombre avec un anneau safran et un point pour le siège 1
 * (on les distingue sans la couleur). Une dame est plus haute et porte une étoile.
 */
private fun DrawScope.drawPiece(
    center: Offset,
    radius: Float,
    piece: Int,
    alpha: Float,
) {
    if (piece == DamesState.EMPTY || alpha <= 0f) return
    val light = piece > 0
    val king = piece == DamesState.KING_0 || piece == DamesState.KING_1
    val body = if (light) PalabreColors.PionClair else PalabreColors.PionSombre
    val shade = if (light) PalabreColors.PionClairOmbre else PalabreColors.PionSombreOmbre
    val mark = if (light) PalabreColors.OrangeBrule else PalabreColors.Orange
    val thickness = radius * if (king) 0.3f else 0.16f
    drawCircle(PalabreColors.VioletNuit, radius, Offset(center.x, center.y + thickness * 1.5f), alpha = alpha * 0.35f)
    drawCircle(shade, radius, Offset(center.x, center.y + thickness * 0.5f), alpha = alpha)
    val top = Offset(center.x, center.y - thickness * 0.5f)
    drawCircle(body, radius, top, alpha = alpha)
    // Un liseré de paille détache le pion violet de la case de bois sur laquelle il est posé.
    if (!light) drawCircle(PalabreColors.PailleDouce, radius, top, alpha = alpha, style = Stroke(radius * RIM))
    drawCircle(if (light) shade else mark, radius * 0.7f, top, alpha = alpha, style = Stroke(radius * 0.09f))
    if (king) {
        drawPath(star(top, radius * 0.48f), mark, alpha = alpha)
    } else if (!light) {
        drawCircle(mark, radius * 0.16f, top, alpha = alpha)
    }
}

private fun star(
    center: Offset,
    radius: Float,
): Path {
    val path = Path()
    for (i in 0 until STAR_POINTS * 2) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val a = (PI * i / STAR_POINTS - PI / 2).toFloat()
        val x = center.x + r * cos(a)
        val y = center.y + r * sin(a)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private const val SIDE = 8
private const val NO_CELL = -1
private const val STEP_MS = 240L
private const val PIECE_RADIUS = 0.38f
private const val LIFT = 0.18f
private const val MOVING_SCALE = 1.08f
private const val TRACE_ALPHA = 0.28f
private const val STAR_POINTS = 5
private const val RIM = 0.07f
private val FRAME = 6.dp
