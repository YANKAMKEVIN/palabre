package dev.kevin.palabre.ui.components

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.ui.theme.PalabreColors

/** Icônes vectorielles au trait, sans dépendance. */
object PalabreIcons {
    val Menu: ImageVector by lazy { stroke("menu", "M4 7h16M4 12h16M4 17h16") }
    val Undo: ImageVector by lazy { stroke("undo", "M9 14L4 9l5-5", "M4 9h10a6 6 0 010 12h-3") }
    val Hint: ImageVector by lazy {
        stroke("hint", "M9 18h6M10 21h4", "M12 3a6 6 0 00-3.5 10.9c.6.5 1 1.2 1 2.1h5c0-.9.4-1.6 1-2.1A6 6 0 0012 3z")
    }
    val Back: ImageVector by lazy { stroke("back", "M15 18l-6-6 6-6") }
    val Arrow: ImageVector by lazy { stroke("arrow", "M5 12h14M13 6l6 6-6 6", width = 2.5f) }
    val Settings: ImageVector by lazy {
        stroke("settings", "M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M1 14h6M9 8h6M17 16h6")
    }
    val Rules: ImageVector by lazy {
        stroke("rules", "M4 19.5A2.5 2.5 0 016.5 17H20", "M6.5 2H20v20H6.5A2.5 2.5 0 014 19.5v-15A2.5 2.5 0 016.5 2z")
    }

    private fun stroke(
        name: String,
        vararg paths: String,
        width: Float = 2f,
    ): ImageVector {
        val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        paths.forEach {
            b.addPath(
                pathData = addPathNodes(it),
                stroke = SolidColor(PalabreColors.Indigo),
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return b.build()
    }
}
