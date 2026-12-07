package dev.kevin.palabre.style

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** L'habillage « Natte tressée et cauris » est vérifié, pas supposé : chaque texte se lit sur le fond qui le porte. */
class NattePaletteTest {
    private fun assertContrast(
        name: String,
        fg: Long,
        bg: Long,
        min: Double = TEXT,
    ) {
        val c = Contrast.ratio(fg, bg)
        assertTrue(c >= min, "$name : $c < $min")
    }

    @Test
    fun `l'encre violette se lit sur toute la natte, eclairee ou a l'ombre`() {
        for (bg in listOf(NattePalette.PAILLE, NattePalette.PAILLE_CLAIRE, NattePalette.PAILLE_OMBRE)) {
            assertContrast("violet sur ${bg.toString(16)}", NattePalette.VIOLET, bg, BODY)
            assertContrast("violet doux sur ${bg.toString(16)}", NattePalette.VIOLET_DOUX, bg)
            assertContrast("rouge sur ${bg.toString(16)}", NattePalette.ROUGE, bg)
            assertContrast("étiquette de bois sur ${bg.toString(16)}", NattePalette.BOIS, bg)
        }
    }

    @Test
    fun `la paille se lit sur le bois des plateaux et sur la bordure violette`() {
        assertContrast("paille sur bois", NattePalette.PAILLE, NattePalette.BOIS)
        assertContrast("paille passée sur bois", NattePalette.PAILLE_DOUCE, NattePalette.BOIS)
        assertContrast("paille sur bois sombre", NattePalette.PAILLE, NattePalette.BOIS_SOMBRE, BODY)
        assertContrast("paille sur violet", NattePalette.PAILLE, NattePalette.VIOLET, BODY)
        assertContrast("orange sur violet", NattePalette.ORANGE, NattePalette.VIOLET)
    }

    @Test
    fun `le bouton orange porte un texte de bois sombre lisible`() {
        assertContrast("bois sombre sur orange", NattePalette.BOIS_SOMBRE, NattePalette.ORANGE)
    }

    @Test
    fun `les reperes du plateau se voient dans le creux des cases`() {
        assertContrast("chiffre dans le creux", NattePalette.PAILLE, NattePalette.CREUX, BODY)
        assertContrast("case jouable", NattePalette.ORANGE, NattePalette.CREUX, GRAPHIC)
        assertContrast("case conseillée", NattePalette.FEUILLE, NattePalette.CREUX, GRAPHIC)
        assertContrast("cauri sur le bois", NattePalette.CAURI, NattePalette.BOIS, GRAPHIC)
        assertContrast("case jouable du damier", NattePalette.ORANGE, NattePalette.BOIS_SOMBRE, GRAPHIC)
    }

    @Test
    fun `les pions des deux camps se distinguent par la clarte seule`() {
        val light = Contrast.luminance(NattePalette.PAILLE_CLAIRE)
        val dark = Contrast.luminance(NattePalette.VIOLET)
        assertTrue(light - dark >= CAMPS, "écart de clarté ${light - dark}")
        assertContrast("pion clair sur case de bois", NattePalette.PAILLE_CLAIRE, NattePalette.BOIS, GRAPHIC)
        assertContrast("repère orange sur pion violet", NattePalette.ORANGE, NattePalette.VIOLET, GRAPHIC)
    }

    @Test
    fun `les quatre couleurs de la planche sont celles de la direction artistique`() {
        assertEquals(0xFF3A2F7AL, NattePalette.VIOLET)
        assertEquals(0xFFF28B1DL, NattePalette.ORANGE)
        assertEquals(0xFFF3E3C3L, NattePalette.PAILLE)
        assertEquals(0xFF7A4A21L, NattePalette.BOIS)
    }

    @Test
    fun `le calcul de contraste suit la norme WCAG`() {
        assertEquals(21.0, Contrast.ratio(0xFF000000L, 0xFFFFFFFFL), 0.01)
        assertEquals(1.0, Contrast.ratio(NattePalette.PAILLE, NattePalette.PAILLE), 0.0001)
    }

    private companion object {
        const val TEXT = 4.5
        const val BODY = 7.0
        const val GRAPHIC = 3.0
        const val CAMPS = 0.6
    }
}
