package dev.kevin.palabre

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * La palette tient ses promesses de lisibilité : contrastes WCAG des textes sur leurs fonds, et pièces
 * des deux camps distinctes par leur seule clarté (donc aussi pour un joueur daltonien).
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
    fun `le texte courant est tres lisible sur tous les fonds`() {
        for (background in listOf(PalabreColors.Night, PalabreColors.Indigo, PalabreColors.Panel, PalabreColors.IndigoLight)) {
            assertTrue(contrast(PalabreColors.Cream, background) >= 7f, "crème sur $background")
            assertTrue(contrast(PalabreColors.CreamDim, background) >= 4.5f, "crème estompé sur $background")
        }
    }

    @Test
    fun `les accents restent lisibles sur les panneaux`() {
        for (accent in listOf(PalabreColors.Saffron, PalabreColors.Jade, PalabreColors.Rose)) {
            assertTrue(contrast(accent, PalabreColors.Panel) >= 4.5f, "$accent sur panneau")
            assertTrue(contrast(accent, PalabreColors.Indigo) >= 4.5f, "$accent sur indigo")
        }
    }

    @Test
    fun `le code du salon et les choix actifs sont lisibles sur fond clair`() {
        assertTrue(contrast(PalabreColors.Ink, PalabreColors.Cream) >= 7f)
    }

    @Test
    fun `le compte des graines se lit dans le creux des cases`() {
        assertTrue(contrast(PalabreColors.Cream, PalabreColors.Pit) >= 7f)
        assertTrue(contrast(PalabreColors.Seed, PalabreColors.Pit) >= 7f)
    }

    @Test
    fun `les deux camps se distinguent par la clarte seule`() {
        val light = PalabreColors.PieceLight.luminance()
        val dark = PalabreColors.PieceDark.luminance()
        assertTrue(abs(light - dark) >= 0.6f)
        // Chaque pièce se détache de la case sombre sur laquelle elle est posée.
        assertTrue(contrast(PalabreColors.PieceLight, PalabreColors.SquareDark) >= 3f)
        assertTrue(contrast(PalabreColors.Saffron, PalabreColors.PieceDark) >= 4.5f)
        assertTrue(contrast(PalabreColors.Saffron, PalabreColors.SquareDark) >= 3f)
    }
}
