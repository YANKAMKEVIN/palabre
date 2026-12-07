package dev.kevin.palabre.style

import kotlin.math.pow

/**
 * La palette de l'habillage « Pagne wax et calebasses », en ARGB : l'indigo du pagne wax (et de l'encre),
 * le safran de ses motifs ronds (l'action), le rouge de ses cercles (les plateaux), la crème de ses petits
 * points (le grand panneau découpé aux ciseaux cranteurs) et le brun des calebasses où dorment les graines.
 * L'interface en fait ses couleurs Compose ; les contrastes sont vérifiés par [WaxPaletteTest] avec [Contrast].
 */
object WaxPalette {
    /** Les quatre couleurs du pagne, celles de la planche de direction artistique. */
    const val INDIGO = 0xFF1D2F7AL
    const val SAFRAN = 0xFFF2A516L
    const val ROUGE = 0xFFD6402BL
    const val CREME = 0xFFFBF3E0L

    /** Beige des cases non choisies (sélecteur de force) et des cases claires du damier. */
    const val BEIGE = 0xFFEFE2C4L

    /** Brun d'encre : texte secondaire posé sur la crème ou le beige. */
    const val BRUN = 0xFF4A3F33L

    /** Indigo de nuit : le voile sous les fenêtres et l'ombre des pièces. */
    const val INDIGO_NUIT = 0xFF0E1640L

    /** Rouge teint plus profond : fond du jeu choisi à l'accueil, titre d'une victoire (texte crème lisible). */
    const val ROUGE_TEINT = 0xFFC0392BL

    /** Rouge d'alerte, assez sombre pour un texte sur la crème (connexion perdue, erreur de salon). */
    const val ALERTE = 0xFFA8301FL

    /** La calebasse : son bord éclairé, son fond, et la lèvre sombre qui la détache de la bande rouge. */
    const val CALEBASSE_CLAIRE = 0xFF8A5A2BL
    const val CALEBASSE = 0xFF4B2C12L
    const val CALEBASSE_LEVRE = 0xFF2E1A09L

    /** Ombre des graines crème et des pièces claires. */
    const val GRAINE_OMBRE = 0xFFD9C79FL

    /** Le conseil : un vert de feuille, qui cercle la case ou la pièce conseillée. */
    const val CONSEIL = 0xFF5CC795L

    /** Voile sous les fenêtres : l'indigo de nuit, aux trois quarts opaque. */
    const val VOILE = 0xC70E1640L
}

/** Contraste WCAG 2 entre deux couleurs ARGB opaques. */
object Contrast {
    fun ratio(
        foreground: Long,
        background: Long,
    ): Double {
        val a = luminance(foreground)
        val b = luminance(background)
        return (maxOf(a, b) + OFFSET) / (minOf(a, b) + OFFSET)
    }

    fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val v = ((argb shr shift) and MASK).toDouble() / MASK
            return if (v <= LINEAR_LIMIT) v / LINEAR_DIVISOR else ((v + GAMMA_OFFSET) / GAMMA_DIVISOR).pow(GAMMA)
        }
        return RED * channel(RED_SHIFT) + GREEN * channel(GREEN_SHIFT) + BLUE * channel(0)
    }

    private const val MASK = 0xFFL
    private const val OFFSET = 0.05
    private const val LINEAR_LIMIT = 0.03928
    private const val LINEAR_DIVISOR = 12.92
    private const val GAMMA_OFFSET = 0.055
    private const val GAMMA_DIVISOR = 1.055
    private const val GAMMA = 2.4
    private const val RED = 0.2126
    private const val GREEN = 0.7152
    private const val BLUE = 0.0722
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8
}
