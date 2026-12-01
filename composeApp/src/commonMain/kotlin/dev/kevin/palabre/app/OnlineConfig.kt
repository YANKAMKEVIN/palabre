package dev.kevin.palabre.app

/**
 * Serveur des salons en ligne : la base Firebase Realtime Database de Kevin, lue et écrite par son
 * interface REST. L'adresse n'est pas un secret : ce sont les règles de la base qui la protègent
 * (voir docs/EN-LIGNE.md). Une adresse vide ferme le jeu en ligne.
 */
object OnlineConfig {
    const val DATABASE_URL = "https://kevfamille-880cb-default-rtdb.europe-west1.firebasedatabase.app"
}
