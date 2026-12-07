package dev.kevin.palabre.ui.wax

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/** Le bord coupé aux ciseaux cranteurs d'un panneau : celui du haut (debout) ou celui de gauche (couché). */
enum class Bord { HAUT, GAUCHE }

/**
 * Un tissu coupé aux ciseaux cranteurs le long d'un [bord] : des dents régulières, de largeur proche de
 * [dent] (ajustée pour tomber juste aux deux bouts) et de [profondeur] donnée. Les autres bords sont droits.
 */
class CranteShape(
    private val bord: Bord = Bord.HAUT,
    private val dent: Dp = 26.dp,
    private val profondeur: Dp = Crans.profondeur,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val depth = with(density) { profondeur.toPx() }
        val tooth = with(density) { dent.toPx() }
        val length = if (bord == Bord.HAUT) size.width else size.height
        val teeth = max(1, (length / tooth).roundToInt())
        val step = length / teeth / 2
        val path = Path()
        if (bord == Bord.HAUT) {
            path.moveTo(0f, depth)
            for (k in 1..teeth * 2) path.lineTo(k * step, if (k % 2 == 1) 0f else depth)
            path.lineTo(size.width, size.height)
            path.lineTo(0f, size.height)
        } else {
            path.moveTo(depth, 0f)
            path.lineTo(size.width, 0f)
            path.lineTo(size.width, size.height)
            path.lineTo(depth, size.height)
            for (k in teeth * 2 - 1 downTo 0) path.lineTo(if (k % 2 == 1) 0f else depth, k * step)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Le pan de pagne du bouton principal : un rectangle franc dont le bord gauche porte deux encoches de
 * ciseaux cranteurs, comme un coupon de tissu détaché du rouleau.
 */
class PanDePagneShape(
    private val encoche: Dp = 10.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val depth = with(density) { encoche.toPx() }
        val h = size.height
        val path = Path()
        path.moveTo(0f, 0f)
        path.lineTo(size.width, 0f)
        path.lineTo(size.width, h)
        path.lineTo(0f, h)
        // Deux encoches en V sur le bord gauche (de bas en haut), aux mêmes hauteurs que sur la planche.
        for ((from, tip, to) in NOTCHES) {
            path.lineTo(0f, h * from)
            path.lineTo(depth, h * tip)
            path.lineTo(0f, h * to)
        }
        path.close()
        return Outline.Generic(path)
    }

    private companion object {
        val NOTCHES = listOf(Triple(0.82f, 0.72f, 0.62f), Triple(0.38f, 0.28f, 0.18f))
    }
}

/** Mesures communes des bords cranteurs. */
object Crans {
    /** Profondeur des dents du grand panneau : le contenu commence en dessous. */
    val profondeur = 12.dp
}
