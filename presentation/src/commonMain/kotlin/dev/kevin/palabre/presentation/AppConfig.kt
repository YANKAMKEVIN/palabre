package dev.kevin.palabre.presentation

/** Réglages de lancement. Les parcours automatisés lancent l'appli en mode rapide, IA plafonnée. */
data class AppConfig(
    /** Animations instantanées et aucune attente artificielle. */
    val fast: Boolean = false,
    /** Si > 0, profondeur maximale de l'IA adverse (et bévues fréquentes). */
    val aiCap: Int = 0,
    val version: String = "",
    /** Intervalle d'interrogation d'un salon en ligne. */
    val pollMs: Long = 1500L,
)

/** Le jour courant, en jours écoulés depuis le 1er janvier 1970 (pour la série quotidienne). */
fun interface DayClock {
    fun today(): Long
}
