package dev.kevin.palabre

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * L'habillage « Natte tressée et cauris » tient ses promesses de lisibilité, couleur par couleur telle que
 * l'interface les emploie : textes sur la natte, sur le bois et sur la bande orange, repères du plateau,
 * et pièces des deux camps distinctes par leur seule clarté (donc aussi pour un joueur daltonien).
 */
class ThemeContrastTest {
    private fun contrast(
        foreground: Color,
        background: Color,
    ): Float {
        val a = foreground.compositeOver(background).luminance()
        val b = background.luminance()
        return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
    }

    @Test
    fun `l'encre violette est tres lisible sur toute la natte`() {
        for (background in listOf(PalabreColors.Paille, PalabreColors.PailleClaire, PalabreColors.PailleOmbre)) {
            assertTrue(contrast(PalabreColors.Violet, background) >= 7f, "violet sur $background")
            assertTrue(contrast(PalabreColors.VioletDoux, background) >= 4.5f, "violet doux sur $background")
            assertTrue(contrast(PalabreColors.Bois, background) >= 4.5f, "étiquette de bois sur $background")
            assertTrue(contrast(PalabreColors.Rouge, background) >= 4.5f, "alerte sur $background")
        }
    }

    @Test
    fun `la paille se lit sur le bois des plaquettes et des plateaux`() {
        for (background in listOf(PalabreColors.Bois, PalabreColors.BoisSombre)) {
            assertTrue(contrast(PalabreColors.PailleClaire, background) >= 4.5f, "paille sur $background")
            assertTrue(contrast(PalabreColors.PailleDouce, background) >= 4.5f, "paille passée sur $background")
        }
    }

    @Test
    fun `le verbe de la bande orange se lit`() {
        assertTrue(contrast(PalabreColors.BoisSombre, PalabreColors.Orange) >= 4.5f)
    }

    @Test
    fun `le compte des graines se lit dans le creux des cases`() {
        assertTrue(contrast(PalabreColors.PailleClaire, PalabreColors.Creux) >= 7f)
        assertTrue(contrast(PalabreColors.Graine, PalabreColors.Creux) >= 7f)
        assertTrue(contrast(PalabreColors.Orange, PalabreColors.Creux) >= 3f, "case jouable")
        assertTrue(contrast(PalabreColors.Feuille, PalabreColors.Creux) >= 3f, "case conseillée")
    }

    @Test
    fun `les deux camps se distinguent par la clarte seule`() {
        val light = PalabreColors.PionClair.luminance()
        val dark = PalabreColors.PionSombre.luminance()
        assertTrue(abs(light - dark) >= 0.6f)
        // Le pion clair se détache de la case de bois ; le sombre en est séparé par son liseré de paille.
        assertTrue(contrast(PalabreColors.PionClair, PalabreColors.CaseSombre) >= 3f)
        assertTrue(contrast(PalabreColors.PailleDouce, PalabreColors.CaseSombre) >= 3f)
        assertTrue(contrast(PalabreColors.Orange, PalabreColors.PionSombre) >= 3f)
        assertTrue(contrast(PalabreColors.Orange, PalabreColors.CaseSombre) >= 3f)
    }
}
