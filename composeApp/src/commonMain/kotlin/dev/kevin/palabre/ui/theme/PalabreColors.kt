package dev.kevin.palabre.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.palabre.style.NattePalette

/**
 * Les couleurs de l'habillage « Natte tressée et cauris », tirées de [NattePalette] (contrastes vérifiés
 * par les tests du moteur) : la paille de la natte commune, le violet de sa bordure cousue et de l'encre,
 * l'orange des brins teints (l'action), le bois des plateaux et la nacre des cauris qui comptent.
 */
object PalabreColors {
    val Violet = Color(NattePalette.VIOLET)
    val VioletDoux = Color(NattePalette.VIOLET_DOUX)
    val VioletNuit = Color(NattePalette.VIOLET_NUIT)

    /** La couleur d'action : brins teints des boutons principaux, cases jouables. */
    val Orange = Color(NattePalette.ORANGE)
    val OrangeBrule = Color(NattePalette.ORANGE_BRULE)

    val Paille = Color(NattePalette.PAILLE)
    val PailleClaire = Color(NattePalette.PAILLE_CLAIRE)
    val PailleOmbre = Color(NattePalette.PAILLE_OMBRE)
    val PailleDouce = Color(NattePalette.PAILLE_DOUCE)
    val Trame = Color(NattePalette.TRAME)

    val Bois = Color(NattePalette.BOIS)
    val BoisClair = Color(NattePalette.BOIS_CLAIR)
    val BoisSombre = Color(NattePalette.BOIS_SOMBRE)
    val Creux = Color(NattePalette.CREUX)

    val Cauri = Color(NattePalette.CAURI)
    val CauriOmbre = Color(NattePalette.CAURI_OMBRE)
    val CauriFente = Color(NattePalette.CAURI_FENTE)

    /** Le conseil : la feuille de l'arbre à palabre. */
    val Feuille = Color(NattePalette.FEUILLE)
    val Rouge = Color(NattePalette.ROUGE)
    val Voile = Color(NattePalette.VOILE)

    /** Graines d'awalé (dans le creux des cases). */
    val Graine = Color(NattePalette.CAURI)
    val GraineOmbre = Color(NattePalette.CAURI_OMBRE)

    /** Damier : cases de paille et de bois sombre ; pions de nacre (siège 0) et de violet (siège 1). */
    val CaseClaire = Color(NattePalette.PAILLE)
    val CaseSombre = Color(NattePalette.BOIS_SOMBRE)
    val PionClair = Color(NattePalette.PAILLE_CLAIRE)
    val PionClairOmbre = Color(NattePalette.CAURI_OMBRE)
    val PionSombre = Color(NattePalette.VIOLET)
    val PionSombreOmbre = Color(NattePalette.VIOLET_NUIT)
}
