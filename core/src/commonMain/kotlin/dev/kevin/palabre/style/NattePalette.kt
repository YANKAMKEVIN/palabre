package dev.kevin.palabre.style

import kotlin.math.pow

/**
 * La palette de l'habillage « Natte tressée et cauris », en ARGB : la paille de la natte commune à tous
 * les jeux, le violet profond de sa bordure cousue (et de l'encre), l'orange des brins teints (l'action),
 * le bois des plateaux et le blanc des cauris qui comptent les points. L'interface en fait ses couleurs
 * Compose ; les contrastes sont vérifiés par [NattePaletteTest] avec [Contrast].
 */
object NattePalette {
    /** Les quatre couleurs de la planche de direction artistique. */
    const val VIOLET = 0xFF3A2F7AL
    const val ORANGE = 0xFFF28B1DL
    const val PAILLE = 0xFFF3E3C3L
    const val BOIS = 0xFF7A4A21L

    /** Brins de la natte : éclairés, à l'ombre, et le fil de trame entre deux brins. */
    const val PAILLE_CLAIRE = 0xFFFAF0DAL
    const val PAILLE_OMBRE = 0xFFE6CF9FL
    const val TRAME = 0xFFC9A86AL

    /** Encre adoucie (textes secondaires) et violet de nuit (voile sous les fenêtres, ombre des feuilles). */
    const val VIOLET_DOUX = 0xFF5A4E8CL
    const val VIOLET_NUIT = 0xFF1F1846L

    /** Orange brûlé : tranche et fil des bandes teintes. */
    const val ORANGE_BRULE = 0xFFB85E0CL

    /** Bois clair (veinage), bois sombre (texte sur l'orange, cadres), creux d'une case d'awalé. */
    const val BOIS_CLAIR = 0xFFA26A35L
    const val BOIS_SOMBRE = 0xFF4E2D12L
    const val CREUX = 0xFF2E1708L

    /** Paille passée : texte secondaire posé sur le bois. */
    const val PAILLE_DOUCE = 0xFFE9D6B0L

    /** Le cauri : sa nacre, son ombre, et sa fente. */
    const val CAURI = 0xFFFBF5E8L
    const val CAURI_OMBRE = 0xFFD8C29AL
    const val CAURI_FENTE = 0xFF6B4524L

    /** La feuille de l'arbre à palabre : le conseil. */
    const val FEUILLE = 0xFF7FD39BL

    /** Alerte (connexion perdue, erreur de salon). */
    const val ROUGE = 0xFFA3261CL

    /** Voile sous les fenêtres : le violet de nuit, aux trois quarts opaque. */
    const val VOILE = 0xC71F1846L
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
