package dev.kevin.palabre.ui.theme

import androidx.compose.ui.graphics.Color
import dev.kevin.palabre.style.WaxPalette

/**
 * Les couleurs de l'habillage « Pagne wax et calebasses », tirées de [WaxPalette] (contrastes vérifiés
 * par les tests du moteur) : l'indigo du pagne et de l'encre, le safran de ses ronds (l'action), le rouge
 * de ses cercles (les plateaux), la crème du grand panneau cranté et le brun des calebasses.
 */
object PalabreColors {
    /** Le fond du pagne et l'encre de tous les textes. */
    val Indigo = Color(WaxPalette.INDIGO)
    val IndigoNuit = Color(WaxPalette.INDIGO_NUIT)

    /** La couleur d'action : le pan de pagne du bouton principal, les cases jouables. */
    val Safran = Color(WaxPalette.SAFRAN)

    /** Les cercles du pagne et la bande des plateaux. */
    val Rouge = Color(WaxPalette.ROUGE)
    val RougeTeint = Color(WaxPalette.ROUGE_TEINT)

    /** Le panneau crème posé sur le pagne, et le beige des cases non choisies. */
    val Creme = Color(WaxPalette.CREME)
    val Beige = Color(WaxPalette.BEIGE)

    /** Texte secondaire sur la crème. */
    val Brun = Color(WaxPalette.BRUN)

    /** Les creux de calebasse de l'awalé. */
    val CalebasseClaire = Color(WaxPalette.CALEBASSE_CLAIRE)
    val Calebasse = Color(WaxPalette.CALEBASSE)
    val CalebasseLevre = Color(WaxPalette.CALEBASSE_LEVRE)

    /** Le conseil : un vert de feuille. */
    val Conseil = Color(WaxPalette.CONSEIL)
    val Alerte = Color(WaxPalette.ALERTE)
    val Voile = Color(WaxPalette.VOILE)

    /** Graines d'awalé (dans les calebasses). */
    val Graine = Color(WaxPalette.CREME)
    val GraineOmbre = Color(WaxPalette.GRAINE_OMBRE)

    /** Damier : cases beiges et indigo ; pièces crème (siège 0) et rouges cerclées de crème (siège 1). */
    val CaseClaire = Color(WaxPalette.BEIGE)
    val CaseSombre = Color(WaxPalette.INDIGO)
    val PionClair = Color(WaxPalette.CREME)
    val PionClairOmbre = Color(WaxPalette.GRAINE_OMBRE)
    val PionSombre = Color(WaxPalette.ROUGE)
    val PionSombreOmbre = Color(WaxPalette.CALEBASSE)
}
