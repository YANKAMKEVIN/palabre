package dev.kevin.palabre.presentation

/** Sons et vibrations demandés par les écrans ; l'appli les branche sur le téléphone, les tests les notent. */
interface Feedback {
    /** Bouton d'interface. */
    fun tap()

    /** Une pièce choisie ou soulevée. */
    fun pick()

    /** Une graine tombe ([index] sur [total]) ou une pièce se pose. */
    fun drop(
        index: Int,
        total: Int,
    )

    /** Prise de [count] graines ou pièces. */
    fun capture(count: Int)

    /** Un pion devient dame. */
    fun crown()

    fun victory()

    fun defeat()
}
