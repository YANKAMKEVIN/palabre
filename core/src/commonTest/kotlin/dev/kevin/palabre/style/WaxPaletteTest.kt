package dev.kevin.palabre.style

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** L'habillage « Pagne wax et calebasses » est vérifié, pas supposé : chaque texte se lit sur le fond qui le porte. */
class WaxPaletteTest {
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
    fun `l'encre indigo et le brun se lisent sur la creme et le beige`() {
        for (bg in listOf(WaxPalette.CREME, WaxPalette.BEIGE)) {
            assertContrast("indigo sur ${bg.toString(16)}", WaxPalette.INDIGO, bg, BODY)
            assertContrast("brun sur ${bg.toString(16)}", WaxPalette.BRUN, bg, BODY)
            assertContrast("alerte sur ${bg.toString(16)}", WaxPalette.ALERTE, bg)
        }
        // Le titre d'une victoire, écrit en rouge teint sur le panneau crème.
        assertContrast("rouge teint sur crème", WaxPalette.ROUGE_TEINT, WaxPalette.CREME)
    }

    @Test
    fun `la creme se lit sur l'indigo et sur le rouge teint du jeu choisi`() {
        assertContrast("crème sur indigo", WaxPalette.CREME, WaxPalette.INDIGO, BODY)
        assertContrast("beige sur indigo", WaxPalette.BEIGE, WaxPalette.INDIGO, BODY)
        assertContrast("safran sur indigo", WaxPalette.SAFRAN, WaxPalette.INDIGO)
        assertContrast("crème sur rouge teint", WaxPalette.CREME, WaxPalette.ROUGE_TEINT)
    }

    @Test
    fun `le pan de pagne safran porte un verbe indigo lisible`() {
        assertContrast("indigo sur safran", WaxPalette.INDIGO, WaxPalette.SAFRAN)
    }

    @Test
    fun `les reperes du plateau se voient dans la calebasse`() {
        assertContrast("chiffre dans la calebasse", WaxPalette.CREME, WaxPalette.CALEBASSE, BODY)
        assertContrast("chiffre sur le bord éclairé", WaxPalette.CREME, WaxPalette.CALEBASSE_CLAIRE)
        assertContrast("case jouable", WaxPalette.SAFRAN, WaxPalette.CALEBASSE, GRAPHIC)
        assertContrast("case conseillée", WaxPalette.CONSEIL, WaxPalette.CALEBASSE, GRAPHIC)
        assertContrast("lèvre de la calebasse sur la bande rouge", WaxPalette.CALEBASSE_LEVRE, WaxPalette.ROUGE, GRAPHIC)
    }

    @Test
    fun `les reperes du damier se voient sur ses cases indigo`() {
        assertContrast("case jouable du damier", WaxPalette.SAFRAN, WaxPalette.INDIGO, GRAPHIC)
        assertContrast("pièce conseillée", WaxPalette.CONSEIL, WaxPalette.INDIGO, GRAPHIC)
        assertContrast("case claire et case sombre", WaxPalette.BEIGE, WaxPalette.INDIGO, GRAPHIC)
    }

    @Test
    fun `les pieces des deux camps se distinguent par la clarte seule`() {
        val light = Contrast.luminance(WaxPalette.CREME)
        val dark = Contrast.luminance(WaxPalette.ROUGE)
        assertTrue(light - dark >= CAMPS, "écart de clarté ${light - dark}")
        assertContrast("pièce crème sur case indigo", WaxPalette.CREME, WaxPalette.INDIGO, GRAPHIC)
        assertContrast("liseré crème de la pièce rouge sur case indigo", WaxPalette.CREME, WaxPalette.INDIGO, GRAPHIC)
        assertContrast("repère crème sur pièce rouge", WaxPalette.CREME, WaxPalette.ROUGE, GRAPHIC)
        assertContrast("étoile indigo sur pièce crème", WaxPalette.INDIGO, WaxPalette.CREME, GRAPHIC)
    }

    @Test
    fun `les quatre couleurs du pagne sont celles de la direction artistique`() {
        assertEquals(0xFF1D2F7AL, WaxPalette.INDIGO)
        assertEquals(0xFFF2A516L, WaxPalette.SAFRAN)
        assertEquals(0xFFD6402BL, WaxPalette.ROUGE)
        assertEquals(0xFFFBF3E0L, WaxPalette.CREME)
    }

    @Test
    fun `le calcul de contraste suit la norme WCAG`() {
        assertEquals(21.0, Contrast.ratio(0xFF000000L, 0xFFFFFFFFL), 0.01)
        assertEquals(1.0, Contrast.ratio(WaxPalette.CREME, WaxPalette.CREME), 0.0001)
    }

    private companion object {
        const val TEXT = 4.5
        const val BODY = 7.0
        const val GRAPHIC = 3.0
        const val CAMPS = 0.6
    }
}
