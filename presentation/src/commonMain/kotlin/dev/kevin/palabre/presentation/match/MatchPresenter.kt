package dev.kevin.palabre.presentation.match

import dev.kevin.palabre.domain.ai.AiLevels
import dev.kevin.palabre.domain.game.BoardGame
import dev.kevin.palabre.domain.game.GameEnd
import dev.kevin.palabre.domain.match.MatchController
import dev.kevin.palabre.domain.model.MatchMode
import dev.kevin.palabre.domain.model.MatchRecord
import dev.kevin.palabre.domain.online.OnlineError
import dev.kevin.palabre.domain.online.OnlineResult
import dev.kevin.palabre.domain.online.Room
import dev.kevin.palabre.domain.usecase.MatchResult
import dev.kevin.palabre.domain.usecase.duoResult
import dev.kevin.palabre.domain.usecase.resultFor
import dev.kevin.palabre.presentation.board.BoardAdapter
import dev.kevin.palabre.presentation.board.BoardInput
import dev.kevin.palabre.presentation.board.TapResult
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.presentation.navigation.Route
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Une partie à l'écran, quel que soit le jeu : à qui le tour, adversaire du téléphone, partie à deux,
 * salon en ligne, annulation, conseil, pause, fin et bilan. Le jeu lui-même n'intervient que par
 * [game] (les règles) et [adapter] (le plateau et ses gestes).
 */
@Suppress("TooManyFunctions")
class MatchPresenter<S, M, B>(
    private val game: BoardGame<S, M>,
    private val adapter: BoardAdapter<S, M, B>,
    private val launch: GameLaunch,
    private val deps: MatchDeps,
) {
    private val mySeat = (launch as? GameLaunch.Online)?.seat ?: 0
    private var controller: MatchController<S, M> = initialController()
    private val mode: MatchMode get() = controller.record.mode
    private val isFirstGame = mode == MatchMode.AI && launch.game !in deps.observeProgress().value.learned

    private var scope: CoroutineScope? = null
    private var turnJob: Job? = null
    private var previous: S? = null
    private var lastMove: M? = null
    private var serial = 0
    private var selection: List<Int> = emptyList()
    private var hint: M? = null
    private var busy = false
    private var thinking = false
    private var paused = false
    private var confirmingQuit = false
    private var refusals = 0
    private var room: Room? = null
    private var connected = true
    private var broken = false
    private var result: ResultUi? = null

    private val _state = MutableStateFlow(snapshot())
    val state: StateFlow<MatchUiState<B>> = _state.asStateFlow()

    private fun initialController(): MatchController<S, M> {
        val progress = deps.observeProgress().value
        val fresh: (MatchMode, Int, Int) -> MatchController<S, M> = { m, level, starter ->
            MatchController(game, MatchRecord(game.id, m, level, starter, seed = deps.random.nextLong()))
        }
        return when (launch) {
            is GameLaunch.Ai -> {
                // La toute première partie d'un jeu commence toujours par le joueur.
                val starter = if (launch.game in progress.learned) deps.random.nextInt(2) else 0
                fresh(MatchMode.AI, launch.level.coerceIn(1, AiLevels.COUNT), starter)
            }
            is GameLaunch.Duo -> fresh(MatchMode.DUO, 0, 0)
            is GameLaunch.Resume ->
                progress.current[launch.game]?.let { MatchController.replay(game, it) }
                    ?: fresh(MatchMode.AI, AiLevels.DEFAULT, 0)
            is GameLaunch.Online -> MatchController(game, MatchRecord(game.id, MatchMode.ONLINE, 0, 0))
        }
    }

    /** Démarre la partie : fait jouer l'adversaire s'il commence, écoute le salon en ligne. */
    fun start(scope: CoroutineScope) {
        this.scope = scope
        val online = launch as? GameLaunch.Online
        if (online != null) {
            scope.launch { deps.watchRoom(online.code, deps.config.pollMs).collect { onRoom(it.room, it.connected) } }
        } else {
            if (controller.plies > 0 && controller.end == null) deps.saveCurrent(controller.record)
            advance()
        }
        publish()
    }

    fun onEvent(event: MatchEvent) {
        when (event) {
            is MatchEvent.CellTapped -> onTap(event.cell)
            MatchEvent.UndoClicked -> undo()
            MatchEvent.HintClicked -> askHint()
            MatchEvent.MenuClicked -> if (result == null) setPaused(!paused)
            MatchEvent.ResumeClicked -> setPaused(false)
            MatchEvent.RestartClicked -> restart()
            MatchEvent.RulesClicked -> deps.navigator.open(Route.Rules(game.id))
            MatchEvent.QuitClicked -> quit()
            MatchEvent.QuitConfirmed -> resignAndLeave()
            MatchEvent.QuitDismissed -> {
                confirmingQuit = false
                publish()
            }
            MatchEvent.ReplayClicked -> replay(controller.record.level)
            MatchEvent.NextLevelClicked -> replay(result?.nextLevel ?: controller.record.level)
            MatchEvent.HomeClicked -> deps.navigator.home()
        }
    }

    // ---- Tours ----

    private fun actorIsHuman(seat: Int): Boolean =
        when (mode) {
            MatchMode.AI -> seat == mySeat
            MatchMode.DUO -> true
            MatchMode.ONLINE -> seat == mySeat && room?.isFull == true
        }

    private val canTouch: Boolean
        get() = !busy && !paused && result == null && !broken && controller.end == null && actorIsHuman(controller.turn)

    private fun onTap(cell: Int) {
        if (!canTouch) return
        when (val r = adapter.tap(controller.state, controller.legal, selection, cell)) {
            is TapResult.Play -> play(r.move, local = true)
            is TapResult.Select -> {
                if (r.path.isNotEmpty()) deps.feedback.pick()
                selection = r.path
                publish()
            }
            TapResult.Ignore -> {
                refusals++
                publish()
            }
        }
    }

    private fun play(
        move: M,
        local: Boolean,
    ) {
        val before = controller.state
        if (!controller.play(move)) return
        val effect = adapter.effect(before, move)
        previous = before
        lastMove = move
        serial++
        selection = emptyList()
        hint = null
        thinking = false
        busy = true
        deps.feedback.drop(0, effect.steps)
        if (effect.captured > 0) deps.feedback.capture(effect.captured)
        if (effect.crowned) deps.feedback.crown()
        val ended = controller.end != null
        if (mode != MatchMode.ONLINE) {
            if (ended) deps.clearCurrent(game.id) else deps.saveCurrent(controller.record)
        } else if (local) {
            publishOnline(controller.plies - 1, game.notation(move))
        }
        publish()
        val wait = if (deps.config.fast) 0L else adapter.animationMs(effect)
        turnJob?.cancel()
        turnJob =
            scope?.launch {
                delay(wait)
                busy = false
                advance()
                publish()
            }
    }

    /** Après un coup : fin de partie, tour de l'adversaire du téléphone, ou coups en ligne en attente. */
    private fun advance() {
        val end = controller.end
        when {
            result != null -> Unit
            end != null -> finish(end)
            mode == MatchMode.ONLINE -> room?.let(::syncWithRoom)
            !actorIsHuman(controller.turn) -> letAiPlay()
            isFirstGame && controller.plies < COACHED_PLIES -> askHint()
        }
    }

    private fun letAiPlay() {
        thinking = true
        val at = controller.plies
        turnJob =
            scope?.launch {
                if (!deps.config.fast) delay(THINK_MS)
                val record = controller.record
                val move = deps.chooseAiMove(game, controller.state, record.level, record.seed, at, deps.config.aiCap)
                if (move != null && controller.plies == at && result == null) play(move, local = false)
            }
    }

    // ---- Aides ----

    private fun undo() {
        if (!canUndo()) return
        controller.undo(2)
        previous = null
        lastMove = null
        serial++
        selection = emptyList()
        hint = null
        deps.feedback.tap()
        deps.saveCurrent(controller.record)
        publish()
    }

    private fun canUndo(): Boolean = mode == MatchMode.AI && canTouch && controller.plies >= 2

    private fun askHint() {
        if (mode == MatchMode.ONLINE || !canTouch) return
        val at = controller.plies
        scope?.launch {
            val move = deps.getHint(game, controller.state)
            if (move != null && controller.plies == at && canTouch) {
                hint = move
                publish()
            }
        }
    }

    // ---- Pause, abandon, revanche ----

    private fun setPaused(value: Boolean) {
        paused = value
        publish()
    }

    private fun restart() {
        if (mode == MatchMode.ONLINE) return
        replay(controller.record.level)
    }

    private fun replay(level: Int) {
        if (mode == MatchMode.ONLINE) {
            // Une revanche en ligne repasse par le salon : chacun ouvre ou rejoint un nouveau code.
            deps.navigator.home(Route.Lobby(game.id))
            return
        }
        deps.clearCurrent(game.id)
        deps.navigator.replace(Route.Game(if (mode == MatchMode.AI) GameLaunch.Ai(game.id, level) else GameLaunch.Duo(game.id)))
    }

    /** Hors ligne, la partie est gardée ; en ligne, quitter une partie engagée demande confirmation. */
    private fun quit() {
        val engaged = mode == MatchMode.ONLINE && room?.isFull == true && result == null && !broken
        if (engaged) {
            confirmingQuit = true
            publish()
        } else {
            deps.navigator.home()
        }
    }

    private fun resignAndLeave() {
        val online = launch as? GameLaunch.Online
        if (online != null && result == null) scope?.launch { deps.resign(online.code, mySeat) }
        deps.navigator.home()
    }

    // ---- En ligne ----

    private fun onRoom(
        latest: Room?,
        isConnected: Boolean,
    ) {
        connected = isConnected
        if (latest != null) {
            val arrived = room?.isFull != true && latest.isFull
            room = latest
            // Le salon décide de qui commence : on s'y aligne, même s'il contient déjà des coups (partie rejointe en cours).
            if (controller.record.starter != latest.starter) rebuildFrom(latest)
            if (arrived) deps.feedback.pick()
            if (!busy) syncWithRoom(latest)
        }
        publish()
    }

    /** Aligne la partie sur le salon : joue le prochain coup reçu, ou repart du salon s'il a divergé. */
    private fun syncWithRoom(latest: Room) {
        if (result != null || broken) return
        val mine = controller.record.moves
        val theirs = latest.moves
        val shared = minOf(mine.size, theirs.size)
        when {
            mine.subList(0, shared) != theirs.subList(0, shared) -> rebuildFrom(latest)
            theirs.size > mine.size -> {
                val move = game.parse(controller.state, theirs[mine.size])
                if (move == null) markBroken() else play(move, local = false)
            }
            else -> {
                val quitter = latest.resigned
                if (quitter != null && controller.end == null) finish(GameEnd(1 - quitter, REASON_RESIGN))
            }
        }
    }

    private fun rebuildFrom(latest: Room) {
        val rebuilt = MatchController.replay(game, latest.record())
        if (rebuilt == null) {
            markBroken()
        } else {
            controller = rebuilt
            previous = null
            lastMove = null
            serial++
            selection = emptyList()
            controller.end?.let(::finish)
        }
    }

    private fun markBroken() {
        broken = true
        publish()
    }

    /** Publie un coup ; sans réseau on réessaie, et si le serveur le refuse on se réaligne sur le salon. */
    private fun publishOnline(
        index: Int,
        notation: String,
    ) {
        val online = launch as? GameLaunch.Online ?: return
        scope?.launch {
            while (true) {
                when (val r = deps.sendMove(online.code, index, notation)) {
                    is OnlineResult.Ok -> return@launch
                    is OnlineResult.Failure ->
                        if (r.error != OnlineError.NETWORK) {
                            room?.let(::rebuildFrom)
                            publish()
                            return@launch
                        }
                }
                delay(deps.config.pollMs)
            }
        }
    }

    // ---- Fin ----

    private fun finish(end: GameEnd) {
        if (result != null) return
        val record = controller.record
        val outcome = if (mode == MatchMode.DUO) duoResult() else resultFor(end.winner, mySeat)
        val saved = deps.recordResult(record, outcome, deps.clock.today())
        val verdict =
            when {
                mode == MatchMode.DUO && end.winner != null -> MatchVerdict.WIN
                outcome == MatchResult.WIN -> MatchVerdict.WIN
                outcome == MatchResult.LOSS -> MatchVerdict.LOSS
                else -> MatchVerdict.DRAW
            }
        if (verdict == MatchVerdict.LOSS) deps.feedback.defeat() else deps.feedback.victory()
        val bottom = mySeat
        result =
            ResultUi(
                verdict = verdict,
                winnerSeat = end.winner,
                title = ((record.seed + record.moves.size).mod(ResultUi.TITLES)),
                reason = end.reason,
                bottomScore = game.score(controller.state, bottom),
                topScore = game.score(controller.state, 1 - bottom),
                plies = record.moves.size,
                streakDays = saved.streak.days,
                streakAdvanced = saved.streakAdvanced,
                wins = saved.tally.wins,
                nextLevel = (record.level + 1).takeIf { mode == MatchMode.AI && outcome == MatchResult.WIN && it <= AiLevels.COUNT },
            )
        paused = false
        thinking = false
        publish()
    }

    // ---- État d'écran ----

    private fun publish() {
        _state.value = snapshot()
    }

    private fun snapshot(): MatchUiState<B> {
        val state = controller.state
        val touchable = canTouch
        val legal = if (touchable) controller.legal else emptyList()
        val board =
            adapter.project(BoardInput(state, previous, lastMove, legal, selection, hint.takeIf { touchable }, touchable, mySeat, serial))
        val ended = result != null
        return MatchUiState(
            game = game.id,
            mode = mode,
            level = controller.record.level,
            board = board,
            bottom = player(mySeat, state, ended),
            top = player(1 - mySeat, state, ended),
            status = status(ended),
            canUndo = canUndo(),
            canHint = mode != MatchMode.ONLINE && touchable,
            isPaused = paused,
            isConfirmingQuit = confirmingQuit,
            tip = (controller.plies / 2).takeIf { isFirstGame && touchable && it < TIPS },
            refusals = refusals,
            online = (launch as? GameLaunch.Online)?.let { OnlineUi(it.code, connected, broken) },
            result = result,
        )
    }

    private fun status(ended: Boolean): MatchStatus =
        when {
            ended -> MatchStatus.ENDED
            mode == MatchMode.ONLINE && room?.isFull != true -> MatchStatus.WAITING_GUEST
            mode == MatchMode.ONLINE && controller.turn != mySeat -> MatchStatus.THEIR_TURN
            mode == MatchMode.AI && controller.turn != mySeat -> MatchStatus.THINKING
            else -> MatchStatus.YOUR_TURN
        }

    private fun player(
        seat: Int,
        state: S,
        ended: Boolean,
    ): PlayerUi {
        val kind =
            when (mode) {
                MatchMode.AI -> if (seat == mySeat) PlayerKind.YOU else PlayerKind.AI
                MatchMode.DUO -> if (seat == 0) PlayerKind.FIRST else PlayerKind.SECOND
                MatchMode.ONLINE -> if (seat == mySeat) PlayerKind.YOU else PlayerKind.REMOTE
            }
        val name = if (mode == MatchMode.ONLINE) room?.name(seat) else null
        return PlayerUi(seat, kind, name, game.score(state, seat), !ended && controller.end == null && controller.turn == seat)
    }

    companion object {
        const val REASON_RESIGN = "abandon"

        /** Conseils d'apprentissage de la première partie. */
        const val TIPS = 3
        private const val COACHED_PLIES = TIPS * 2
        private const val THINK_MS = 550L
    }
}
