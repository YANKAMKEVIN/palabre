package dev.kevin.palabre.data.repository

import dev.kevin.kit.save.KeyValueStore
import dev.kevin.kit.save.SaveSource
import dev.kevin.kit.save.VersionedSave
import dev.kevin.palabre.data.save.ProgressFormat
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet

const val SAVE_KEY = "palabre.save"

class ProgressRepositoryImpl(
    store: KeyValueStore,
) : ProgressRepository {
    private val save = VersionedSave(store, ProgressFormat, SAVE_KEY)
    private val loaded = save.load()
    private val state = MutableStateFlow(loaded.data)

    /** D'où vient la progression chargée au démarrage (principale, secours ou neuve). */
    val source: SaveSource = loaded.source

    override val progress: StateFlow<Progress> = state.asStateFlow()

    override fun update(transform: (Progress) -> Progress): Boolean {
        val next = state.updateAndGet { transform(it).let { p -> p.copy(writes = p.writes + 1) } }
        return save.write(next)
    }

    override fun reset() {
        save.erase()
        state.value = Progress()
    }
}
