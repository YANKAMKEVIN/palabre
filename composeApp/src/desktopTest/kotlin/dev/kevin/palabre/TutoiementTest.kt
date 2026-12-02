package dev.kevin.palabre

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Palabre tutoie le joueur, comme les autres jeux de la collection.
 * On lit tous les textes français (strings.xml) et on refuse « vous », « votre », « vos »
 * et les impératifs en « -ez ».
 */
class TutoiementTest {
    private val pronoms = Regex("""(?U)\b(vous|votre|vos)\b""", RegexOption.IGNORE_CASE)
    private val imperatifs = Regex("""(?U)\b(?!(?:assez|chez|nez|rez|lez)\b)[a-zéèêàçîôû]{2,}ez\b""", RegexOption.IGNORE_CASE)

    private fun vouvoie(texte: String): Boolean = pronoms.containsMatchIn(texte) || imperatifs.containsMatchIn(texte)

    @Test
    fun tousLesTextesTutoientLeJoueur() {
        val textes =
            File("src/commonMain/composeResources")
                .walkTopDown()
                .filter { it.isFile && it.name == "strings.xml" }
                .toList()
        assertTrue(textes.isNotEmpty(), "aucun strings.xml trouvé depuis ${File(".").absolutePath}")
        val fautes = mutableListOf<String>()
        for (fichier in textes) {
            fichier.readLines().forEachIndexed { i, ligne ->
                val texte = ligne.trim()
                if (!texte.startsWith("<!--") && vouvoie(texte)) {
                    fautes += "${fichier.parentFile.name}/${fichier.name}:${i + 1} $texte"
                }
            }
        }
        assertEquals(emptyList(), fautes)
    }
}
