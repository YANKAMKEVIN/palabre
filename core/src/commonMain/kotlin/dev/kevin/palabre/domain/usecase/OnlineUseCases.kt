package dev.kevin.palabre.domain.usecase

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room
import dev.kevin.palabre.domain.online.RoomCodes
import dev.kevin.palabre.domain.repository.OnlineRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class IsOnlineAvailableUseCase(
    private val repository: OnlineRepository,
) {
    operator fun invoke(): Boolean = repository.isConfigured
}

/** Ouvre un salon : l'hôte s'assoit au siège 0 et le premier joueur est tiré au sort. */
class CreateRoomUseCase(
    private val repository: OnlineRepository,
    private val random: Random = Random.Default,
) {
    suspend operator fun invoke(
        game: GameId,
        hostName: String,
    ): OnlineResult<Room> = repository.create(game, hostName, random.nextInt(2))
}

class JoinRoomUseCase(
    private val repository: OnlineRepository,
) {
    suspend operator fun invoke(
        input: String,
        guestName: String,
    ): OnlineResult<Room> {
        val code = RoomCodes.normalize(input) ?: return OnlineResult.Failure(OnlineError.NOT_FOUND)
        return repository.join(code, guestName)
    }
}

/** État d'un salon suivi en direct : la dernière version connue, et si la liaison tient. */
data class RoomUpdate(
    val room: Room?,
    val connected: Boolean,
)

/**
 * Suit un salon en l'interrogeant à intervalle régulier (un jeu au tour par tour n'a pas besoin de
 * mieux, et cela marche sur tous les réseaux). Une panne de réseau garde le dernier salon connu.
 */
class WatchRoomUseCase(
    private val repository: OnlineRepository,
) {
    operator fun invoke(
        code: String,
        intervalMs: Long = INTERVAL_MS,
    ): Flow<RoomUpdate> =
        flow {
            var last: Room? = null
            while (true) {
                when (val r = repository.fetch(code)) {
                    is OnlineResult.Ok -> {
                        last = r.value
                        emit(RoomUpdate(last, connected = true))
                    }
                    is OnlineResult.Failure -> emit(RoomUpdate(last, connected = false))
                }
                delay(intervalMs)
            }
        }.distinctUntilChanged()

    companion object {
        const val INTERVAL_MS = 1500L
    }
}

class SendOnlineMoveUseCase(
    private val repository: OnlineRepository,
) {
    suspend operator fun invoke(
        code: String,
        index: Int,
        move: String,
    ): OnlineResult<Unit> = repository.sendMove(code, index, move)
}

class ResignOnlineUseCase(
    private val repository: OnlineRepository,
) {
    suspend operator fun invoke(
        code: String,
        seat: Int,
    ): OnlineResult<Unit> = repository.resign(code, seat)
}
