package dev.kevin.palabre.data.repository

import dev.kevin.palabre.data.online.RemoteReply
import dev.kevin.palabre.data.online.RoomRemote
import dev.kevin.palabre.data.online.newRoomJson
import dev.kevin.palabre.data.online.toRoom
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room
import dev.kevin.palabre.domain.online.RoomCodes
import dev.kevin.palabre.domain.repository.OnlineRepository
import kotlinx.serialization.json.JsonPrimitive
import kotlin.random.Random

/**
 * Salons en ligne au-dessus d'un [RoomRemote]. Sans serveur ([remote] nul), tout répond
 * [OnlineError.NOT_CONFIGURED] et l'appli reste entièrement locale.
 *
 * Un salon est un petit document : `jeu`, `hote`, `premier`, puis `invite`, `coups/<n>` et `abandon`,
 * chacun écrit une seule fois (les règles du serveur refusent toute réécriture).
 */
class OnlineRepositoryImpl(
    private val remote: RoomRemote?,
    private val random: Random = Random.Default,
) : OnlineRepository {
    override val isConfigured: Boolean get() = remote != null

    override suspend fun create(
        game: GameId,
        hostName: String,
        starter: Int,
    ): OnlineResult<Room> {
        val r = remote ?: return OnlineResult.Failure(OnlineError.NOT_CONFIGURED)
        repeat(CODE_ATTEMPTS) {
            val code = RoomCodes.generate(random)
            when (r.write(path(code), newRoomJson(game, hostName, starter))) {
                is RemoteReply.Found -> {
                    val host = hostName.take(Progress.MAX_NAME)
                    return OnlineResult.Ok(Room(code, game, host, null, starter, emptyList(), null))
                }
                RemoteReply.Unreachable -> return OnlineResult.Failure(OnlineError.NETWORK)
                // Code déjà pris (ou écriture refusée) : on en tire un autre.
                RemoteReply.Denied -> Unit
            }
        }
        return OnlineResult.Failure(OnlineError.REFUSED)
    }

    override suspend fun join(
        code: String,
        guestName: String,
    ): OnlineResult<Room> {
        val r = remote ?: return OnlineResult.Failure(OnlineError.NOT_CONFIGURED)
        val room =
            when (val found = fetch(code)) {
                is OnlineResult.Ok -> found.value
                is OnlineResult.Failure -> return found
            }
        if (room.isFull) return OnlineResult.Failure(OnlineError.FULL)
        val name = guestName.take(Progress.MAX_NAME)
        return when (r.write("${path(code)}/invite", JsonPrimitive(name))) {
            is RemoteReply.Found -> OnlineResult.Ok(room.copy(guest = name))
            // Quelqu'un s'est assis entre la lecture et l'écriture.
            RemoteReply.Denied -> OnlineResult.Failure(OnlineError.FULL)
            RemoteReply.Unreachable -> OnlineResult.Failure(OnlineError.NETWORK)
        }
    }

    override suspend fun fetch(code: String): OnlineResult<Room> {
        val r = remote ?: return OnlineResult.Failure(OnlineError.NOT_CONFIGURED)
        return when (val reply = r.read(path(code))) {
            is RemoteReply.Found ->
                reply.json?.toRoom(code)?.let { OnlineResult.Ok(it) } ?: OnlineResult.Failure(OnlineError.NOT_FOUND)
            RemoteReply.Denied -> OnlineResult.Failure(OnlineError.REFUSED)
            RemoteReply.Unreachable -> OnlineResult.Failure(OnlineError.NETWORK)
        }
    }

    override suspend fun sendMove(
        code: String,
        index: Int,
        move: String,
    ): OnlineResult<Unit> = writeOnce("${path(code)}/coups/$index", JsonPrimitive(move))

    override suspend fun resign(
        code: String,
        seat: Int,
    ): OnlineResult<Unit> = writeOnce("${path(code)}/abandon", JsonPrimitive(seat))

    private suspend fun writeOnce(
        path: String,
        value: JsonPrimitive,
    ): OnlineResult<Unit> {
        val r = remote ?: return OnlineResult.Failure(OnlineError.NOT_CONFIGURED)
        return when (r.write(path, value)) {
            is RemoteReply.Found -> OnlineResult.Ok(Unit)
            RemoteReply.Denied -> OnlineResult.Failure(OnlineError.REFUSED)
            RemoteReply.Unreachable -> OnlineResult.Failure(OnlineError.NETWORK)
        }
    }

    companion object {
        /** Dossier de Palabre dans la base (le projet Firebase est partagé avec d'autres applis). */
        const val COLLECTION = "palabre/salons"
        private const val CODE_ATTEMPTS = 4

        fun path(code: String) = "$COLLECTION/$code"
    }
}
