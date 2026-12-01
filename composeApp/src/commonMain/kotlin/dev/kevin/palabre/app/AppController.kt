package dev.kevin.palabre.app

import dev.kevin.kit.ui.SoundPlayer
import dev.kevin.palabre.presentation.Feedback
import kotlinx.coroutines.CancellationException

/** Vie de l'appli hors écrans : charge la banque de sons, coupe le son quand l'appli passe en arrière-plan. */
class AppController(
    private val feedback: Feedback,
    private val sounds: SoundPlayer,
) {
    var isLoaded: Boolean = false
        private set

    /** Charge les sons (un fichier illisible est ignoré : l'appli reste utilisable en silence). */
    suspend fun loadSounds(read: suspend (path: String) -> ByteArray) {
        val bank = LinkedHashMap<String, ByteArray>()
        for (name in Sounds.ALL) {
            try {
                bank[name] = read(soundPath(name))
            } catch (e: CancellationException) {
                throw e
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                println("Son introuvable : $name (${e.message})")
            }
        }
        sounds.load(bank)
        isLoaded = true
    }

    fun onBackground(background: Boolean) = sounds.suspendAll(background)

    fun uiTap() = feedback.tap()

    companion object {
        fun soundPath(name: String) = "files/sons/$name.wav"
    }
}
