package dev.kevin.palabre.ui.natte

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Les brins d'une natte tressée en chevrons, prêts à dessiner : les brins éclairés, ceux qui passent
 * dessous (à l'ombre) et les fils de trame entre deux rangs. Calculés une seule fois par taille (dans un
 * `drawWithCache`), puis seulement redessinés.
 */
class Tissage(
    val eclaires: Path,
    val ombres: Path,
    val trame: Path,
)

/**
 * Tresse la zone [area] : des rangs de hauteur [row], chacun fait de brins inclinés de largeur [strand]
 * qui passent l'un dessus, l'autre dessous. L'inclinaison s'inverse tous les [band] rangs, ce qui dessine
 * les chevrons de la natte.
 */
fun tisser(
    area: Rect,
    strand: Float,
    row: Float,
    band: Int = 2,
): Tissage {
    val light = Path()
    val shade = Path()
    val weft = Path()
    val slant = strand * SLANT
    var r = 0
    var y = area.top
    while (y < area.bottom) {
        val dir = if ((r / band) % 2 == 0) 1f else -1f
        val h = minOf(row, area.bottom - y)
        var col = 0
        var x = area.left - strand * 2 + (r % 2) * strand / 2
        while (x < area.right + strand) {
            val target = if ((col + r / band) % 2 == 0) light else shade
            target.moveTo(x, y)
            target.lineTo(x + strand, y)
            target.lineTo(x + strand + dir * slant, y + h)
            target.lineTo(x + dir * slant, y + h)
            target.close()
            x += strand
            col++
        }
        weft.moveTo(area.left, y)
        weft.lineTo(area.right, y)
        y += row
        r++
    }
    return Tissage(light, shade, weft)
}

/** Dessine une natte déjà tressée, dans les couleurs données (le fond est peint par l'appelant). */
fun DrawScope.drawTissage(
    tissage: Tissage,
    light: Color,
    shade: Color,
    weft: Color,
    weftStroke: Stroke,
) {
    drawPath(tissage.eclaires, light)
    drawPath(tissage.ombres, shade)
    drawPath(tissage.trame, weft, style = weftStroke)
}

/**
 * Le trait du point de couture : un fil en pointillés, comme la bordure cousue d'une natte. [stitch] est
 * la longueur d'un point. À créer dans un `drawWithCache` (jamais à chaque image).
 */
fun coutureStroke(
    width: Float,
    stitch: Float,
): Stroke = Stroke(width = width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(stitch, stitch * GAP)))

/** Coud un rectangle arrondi avec le trait [stroke] (voir [coutureStroke]). */
fun DrawScope.drawCouture(
    rect: Rect,
    corner: Float,
    color: Color,
    stroke: Stroke,
) {
    drawRoundRect(color = color, topLeft = rect.topLeft, size = rect.size, cornerRadius = CornerRadius(corner, corner), style = stroke)
}

private const val SLANT = 0.45f
private const val GAP = 0.8f
