package dev.kevin.palabre.presentation.match

import dev.kevin.palabre.domain.usecase.ChooseAiMoveUseCase
import dev.kevin.palabre.domain.usecase.ClearCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.GetHintUseCase
import dev.kevin.palabre.domain.usecase.ObserveProgressUseCase
import dev.kevin.palabre.domain.usecase.RecordMatchResultUseCase
import dev.kevin.palabre.domain.usecase.ResignOnlineUseCase
import dev.kevin.palabre.domain.usecase.SaveCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.SendOnlineMoveUseCase
import dev.kevin.palabre.domain.usecase.WatchRoomUseCase
import dev.kevin.palabre.presentation.AppConfig
import dev.kevin.palabre.presentation.DayClock
import dev.kevin.palabre.presentation.Feedback
import dev.kevin.palabre.presentation.navigation.AppNavigator
import kotlin.random.Random

/** Ce dont une partie a besoin, regroupé pour l'injection. */
@Suppress("LongParameterList")
class MatchDeps(
    val observeProgress: ObserveProgressUseCase,
    val saveCurrent: SaveCurrentMatchUseCase,
    val clearCurrent: ClearCurrentMatchUseCase,
    val recordResult: RecordMatchResultUseCase,
    val chooseAiMove: ChooseAiMoveUseCase,
    val getHint: GetHintUseCase,
    val watchRoom: WatchRoomUseCase,
    val sendMove: SendOnlineMoveUseCase,
    val resign: ResignOnlineUseCase,
    val navigator: AppNavigator,
    val feedback: Feedback,
    val config: AppConfig,
    val clock: DayClock,
    val random: Random = Random.Default,
)
