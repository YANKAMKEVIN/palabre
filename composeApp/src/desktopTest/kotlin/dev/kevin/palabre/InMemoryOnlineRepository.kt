package dev.kevin.palabre

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room
import dev.kevin.palabre.domain.repository.OnlineRepository
import java.util.concurrent.ConcurrentHashMap

/** Les salons en mémoire : le « serveur » des parcours d'interface, que le test manipule comme un second téléphone. */
class InMemoryOnlineRepository : OnlineRepository {
    private val rooms = ConcurrentHashMap<String, Room>()

    override val isConfigured: Boolean = true

    fun room(code: String): Room? = rooms[code]

    fun only(): Room? = rooms.values.singleOrNull()

    override suspend fun create(
        game: GameId,
        hostName: String,
        starter: Int,
    ): OnlineResult<Room> {
        val room = Room(CODE, game, hostName, null, starter, emptyList(), null)
        rooms[room.code] = room
        return OnlineResult.Ok(room)
    }

    override suspend fun join(
        code: String,
        guestName: String,
    ): OnlineResult<Room> {
        val room = rooms[code] ?: return OnlineResult.Failure(OnlineError.NOT_FOUND)
        if (room.isFull) return OnlineResult.Failure(OnlineError.FULL)
        val joined = room.copy(guest = guestName)
        rooms[code] = joined
        return OnlineResult.Ok(joined)
    }

    override suspend fun fetch(code: String): OnlineResult<Room> =
        rooms[code]?.let { OnlineResult.Ok(it) } ?: OnlineResult.Failure(OnlineError.NOT_FOUND)

    override suspend fun sendMove(
        code: String,
        index: Int,
        move: String,
    ): OnlineResult<Unit> {
        val room = rooms[code]
        if (room == null || index != room.moves.size) return OnlineResult.Failure(OnlineError.REFUSED)
        rooms[code] = room.copy(moves = room.moves + move)
        return OnlineResult.Ok(Unit)
    }

    override suspend fun resign(
        code: String,
        seat: Int,
    ): OnlineResult<Unit> {
        val room = rooms[code]
        if (room == null || room.resigned != null) return OnlineResult.Failure(OnlineError.REFUSED)
        rooms[code] = room.copy(resigned = seat)
        return OnlineResult.Ok(Unit)
    }

    companion object {
        const val CODE = "K7MPQ2"
    }
}
