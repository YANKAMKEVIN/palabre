package dev.kevin.palabre

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.kevin.palabre.ui.theme.PalabreColors
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * L'habillage « Pagne wax et calebasses » tient ses promesses de lisibilité, couleur par couleur telle que
 * l'interface les emploie : textes sur le panneau crème, sur l'indigo et sur le pan safran, repères des
 * plateaux, et pièces des deux camps distinctes par leur seule clarté (donc aussi pour un joueur daltonien).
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
    fun `l'encre indigo et le brun sont tres lisibles sur la creme et le beige`() {
        for (background in listOf(PalabreColors.Creme, PalabreColors.Beige)) {
            assertTrue(contrast(PalabreColors.Indigo, background) >= 7f, "indigo sur $background")
            assertTrue(contrast(PalabreColors.Brun, background) >= 7f, "brun sur $background")
            assertTrue(contrast(PalabreColors.Alerte, background) >= 4.5f, "alerte sur $background")
        }
        assertTrue(contrast(PalabreColors.RougeTeint, PalabreColors.Creme) >= 4.5f, "titre de victoire")
    }

    @Test
    fun `la creme se lit sur l'indigo et sur le jeu choisi`() {
        assertTrue(contrast(PalabreColors.Creme, PalabreColors.Indigo) >= 7f, "étiquette indigo, segment choisi")
        assertTrue(contrast(PalabreColors.Creme, PalabreColors.RougeTeint) >= 4.5f, "jeu choisi à l'accueil")
    }

    @Test
    fun `le verbe du pan safran se lit`() {
        assertTrue(contrast(PalabreColors.Indigo, PalabreColors.Safran) >= 4.5f)
    }

    @Test
    fun `le compte des graines se lit dans la calebasse`() {
        assertTrue(contrast(PalabreColors.Creme, PalabreColors.Calebasse) >= 7f)
        assertTrue(contrast(PalabreColors.Creme, PalabreColors.CalebasseClaire) >= 4.5f)
        assertTrue(contrast(PalabreColors.Graine, PalabreColors.Calebasse) >= 7f)
        assertTrue(contrast(PalabreColors.Safran, PalabreColors.Calebasse) >= 3f, "case jouable")
        assertTrue(contrast(PalabreColors.Conseil, PalabreColors.Calebasse) >= 3f, "case conseillée")
        assertTrue(contrast(PalabreColors.CalebasseLevre, PalabreColors.Rouge) >= 3f, "calebasse sur la bande rouge")
    }

    @Test
    fun `les deux camps se distinguent par la clarte seule`() {
        val light = PalabreColors.PionClair.luminance()
        val dark = PalabreColors.PionSombre.luminance()
        assertTrue(abs(light - dark) >= 0.6f)
        // La pièce crème se détache de la case indigo ; la rouge en est séparée par son liseré crème.
        assertTrue(contrast(PalabreColors.PionClair, PalabreColors.CaseSombre) >= 3f)
        assertTrue(contrast(PalabreColors.Creme, PalabreColors.CaseSombre) >= 3f)
        assertTrue(contrast(PalabreColors.Creme, PalabreColors.PionSombre) >= 3f, "anneau de la pièce rouge")
        assertTrue(contrast(PalabreColors.Indigo, PalabreColors.PionClair) >= 3f, "étoile de la dame crème")
        assertTrue(contrast(PalabreColors.Safran, PalabreColors.CaseSombre) >= 3f, "pièce jouable")
        assertTrue(contrast(PalabreColors.Conseil, PalabreColors.CaseSombre) >= 3f, "pièce conseillée")
    }
}
