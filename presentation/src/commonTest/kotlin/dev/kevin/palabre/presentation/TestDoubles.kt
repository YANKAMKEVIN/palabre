package dev.kevin.palabre.presentation

import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.model.Progress
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room
import dev.kevin.palabre.domain.repository.OnlineRepository
import dev.kevin.palabre.domain.repository.ProgressRepository
import dev.kevin.palabre.domain.usecase.ChooseAiMoveUseCase
import dev.kevin.palabre.domain.usecase.ClearCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.GetHintUseCase
import dev.kevin.palabre.domain.usecase.ObserveProgressUseCase
import dev.kevin.palabre.domain.usecase.RecordMatchResultUseCase
import dev.kevin.palabre.domain.usecase.ResignOnlineUseCase
import dev.kevin.palabre.domain.usecase.SaveCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.SendOnlineMoveUseCase
import dev.kevin.palabre.domain.usecase.WatchRoomUseCase
import dev.kevin.palabre.presentation.match.MatchDeps
import dev.kevin.palabre.presentation.navigation.AppNavigator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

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

class RecordingFeedback : Feedback {
    val calls = ArrayList<String>()

    override fun tap() {
        calls += "tap"
    }

    override fun pick() {
        calls += "pick"
    }

    override fun drop(
        index: Int,
        total: Int,
    ) {
        calls += "drop"
    }

    override fun capture(count: Int) {
        calls += "capture"
    }

    override fun crown() {
        calls += "crown"
    }

    override fun victory() {
        calls += "victory"
    }

    override fun defeat() {
        calls += "defeat"
    }
}

/** Salons en mémoire partagés par plusieurs « téléphones » d'un même test. */
class FakeOnlineRepository : OnlineRepository {
    val rooms = LinkedHashMap<String, Room>()
    var offline = false
    var configured = true
    var nextCode = "ABCDEF"

    override val isConfigured: Boolean get() = configured

    private fun <T> guard(block: () -> OnlineResult<T>): OnlineResult<T> =
        when {
            !configured -> OnlineResult.Failure(OnlineError.NOT_CONFIGURED)
            offline -> OnlineResult.Failure(OnlineError.NETWORK)
            else -> block()
        }

    override suspend fun create(
        game: GameId,
        hostName: String,
        starter: Int,
    ): OnlineResult<Room> =
        guard {
            val room = Room(nextCode, game, hostName, null, starter, emptyList(), null)
            rooms[room.code] = room
            OnlineResult.Ok(room)
        }

    override suspend fun join(
        code: String,
        guestName: String,
    ): OnlineResult<Room> =
        guard {
            val room = rooms[code]
            when {
                room == null -> OnlineResult.Failure(OnlineError.NOT_FOUND)
                room.isFull -> OnlineResult.Failure(OnlineError.FULL)
                else -> OnlineResult.Ok(room.copy(guest = guestName).also { rooms[code] = it })
            }
        }

    override suspend fun fetch(code: String): OnlineResult<Room> =
        guard { rooms[code]?.let { OnlineResult.Ok(it) } ?: OnlineResult.Failure(OnlineError.NOT_FOUND) }

    override suspend fun sendMove(
        code: String,
        index: Int,
        move: String,
    ): OnlineResult<Unit> =
        guard {
            val room = rooms[code]
            if (room == null || index != room.moves.size) {
                OnlineResult.Failure(OnlineError.REFUSED)
            } else {
                rooms[code] = room.copy(moves = room.moves + move)
                OnlineResult.Ok(Unit)
            }
        }

    override suspend fun resign(
        code: String,
        seat: Int,
    ): OnlineResult<Unit> =
        guard {
            val room = rooms[code]
            if (room == null || room.resigned != null) {
                OnlineResult.Failure(OnlineError.REFUSED)
            } else {
                rooms[code] = room.copy(resigned = seat)
                OnlineResult.Ok(Unit)
            }
        }
}

/** Le monde d'un test : dépôt, salons, navigation, sons notés, horloge fixe, mode rapide. */
class World(
    initial: Progress = Progress(),
    val online: FakeOnlineRepository = FakeOnlineRepository(),
    seed: Int = 1,
) {
    val repo = FakeProgressRepository(initial)
    val navigator = AppNavigator()
    val feedback = RecordingFeedback()
    val config = AppConfig(fast = true, aiCap = 1, version = "test", pollMs = 2)
    var today = 100L
    val clock = DayClock { today }
    val observe = ObserveProgressUseCase(repo)
    val deps =
        MatchDeps(
            observeProgress = observe,
            saveCurrent = SaveCurrentMatchUseCase(repo),
            clearCurrent = ClearCurrentMatchUseCase(repo),
            recordResult = RecordMatchResultUseCase(repo),
            chooseAiMove = ChooseAiMoveUseCase(),
            getHint = GetHintUseCase(),
            watchRoom = WatchRoomUseCase(online),
            sendMove = SendOnlineMoveUseCase(online),
            resign = ResignOnlineUseCase(online),
            navigator = navigator,
            feedback = feedback,
            config = config,
            clock = clock,
            random = Random(seed),
        )
}

/**
 * Exécute un test de présentation sur un seul fil (comme le fil principal de l'appli), en temps réel :
 * l'adversaire calcule sur un autre fil et l'on attend vraiment ses coups.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun presenterTest(block: suspend (CoroutineScope) -> Unit) =
    runTest(timeout = 120.seconds) {
        val main = Dispatchers.Default.limitedParallelism(1)
        val scope = CoroutineScope(main + SupervisorJob())
        try {
            withContext(main) { block(scope) }
        } finally {
            scope.cancel()
        }
    }

suspend fun <T> StateFlow<T>.await(predicate: (T) -> Boolean): T = withTimeout(30.seconds) { first(predicate) }
