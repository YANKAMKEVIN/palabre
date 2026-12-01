package dev.kevin.palabre

import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class FakeProgressRepository(
    initial: Progress = Progress(),
) : ProgressRepository {
    private val state = MutableStateFlow(initial)
    var resets = 0

    override val progress: StateFlow<Progress> = state

    override fun update(transform: (Progress) -> Progress): Boolean {
        state.update(transform)
        return true
    }

    override fun reset() {
        resets++
        state.value = Progress()
    }
}
