package dev.kevin.palabre.di

import dev.kevin.kit.ui.PlatformServices
import dev.kevin.palabre.app.AppController
import dev.kevin.palabre.app.GameFeedback
import dev.kevin.palabre.app.OnlineConfig
import dev.kevin.palabre.data.online.firebaseRooms
import dev.kevin.palabre.data.repository.OnlineRepositoryImpl
import dev.kevin.palabre.data.repository.ProgressRepositoryImpl
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.domain.repository.OnlineRepository
import dev.kevin.palabre.domain.repository.ProgressRepository
import dev.kevin.palabre.domain.usecase.ChooseAiMoveUseCase
import dev.kevin.palabre.domain.usecase.ClearCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.CreateRoomUseCase
import dev.kevin.palabre.domain.usecase.GetHintUseCase
import dev.kevin.palabre.domain.usecase.IsOnlineAvailableUseCase
import dev.kevin.palabre.domain.usecase.JoinRoomUseCase
import dev.kevin.palabre.domain.usecase.ObserveProgressUseCase
import dev.kevin.palabre.domain.usecase.RecordMatchResultUseCase
import dev.kevin.palabre.domain.usecase.ResetProgressUseCase
import dev.kevin.palabre.domain.usecase.ResignOnlineUseCase
import dev.kevin.palabre.domain.usecase.SaveCurrentMatchUseCase
import dev.kevin.palabre.domain.usecase.SendOnlineMoveUseCase
import dev.kevin.palabre.domain.usecase.SetPlayerNameUseCase
import dev.kevin.palabre.domain.usecase.UpdateSettingsUseCase
import dev.kevin.palabre.domain.usecase.WatchRoomUseCase
import dev.kevin.palabre.presentation.AppConfig
import dev.kevin.palabre.presentation.DayClock
import dev.kevin.palabre.presentation.Feedback
import dev.kevin.palabre.presentation.home.HomePresenter
import dev.kevin.palabre.presentation.match.MatchDeps
import dev.kevin.palabre.presentation.navigation.AppNavigator
import dev.kevin.palabre.presentation.navigation.GameLaunch
import dev.kevin.palabre.presentation.online.LobbyPresenter
import dev.kevin.palabre.presentation.settings.SettingsPresenter
import dev.kevin.palabre.viewmodel.AwaleMatchViewModel
import dev.kevin.palabre.viewmodel.DamesMatchViewModel
import dev.kevin.palabre.viewmodel.HomeViewModel
import dev.kevin.palabre.viewmodel.LobbyViewModel
import dev.kevin.palabre.viewmodel.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Services du système fournis par la plateforme (stockage, vibrations, sons) et réglages de lancement. */
fun platformModule(
    services: PlatformServices,
    config: AppConfig,
): Module =
    module {
        single { services }
        single { services.store }
        single { services.haptics }
        single { services.sounds }
        single { config }
    }

/** Données : la sauvegarde locale et les salons en ligne ([online] remplace le serveur dans les tests). */
fun dataModule(online: OnlineRepository?): Module =
    module {
        single<ProgressRepository> { ProgressRepositoryImpl(get()) }
        single<OnlineRepository> { online ?: OnlineRepositoryImpl(firebaseRooms(OnlineConfig.DATABASE_URL)) }
    }

val domainModule: Module =
    module {
        factory { ObserveProgressUseCase(get()) }
        factory { SaveCurrentMatchUseCase(get()) }
        factory { ClearCurrentMatchUseCase(get()) }
        factory { RecordMatchResultUseCase(get()) }
        factory { UpdateSettingsUseCase(get()) }
        factory { SetPlayerNameUseCase(get()) }
        factory { ResetProgressUseCase(get()) }
        factory { ChooseAiMoveUseCase() }
        factory { GetHintUseCase() }
        factory { IsOnlineAvailableUseCase(get()) }
        factory { CreateRoomUseCase(get()) }
        factory { JoinRoomUseCase(get()) }
        factory { WatchRoomUseCase(get()) }
        factory { SendOnlineMoveUseCase(get()) }
        factory { ResignOnlineUseCase(get()) }
    }

@OptIn(ExperimentalTime::class)
val presentationModule: Module =
    module {
        single { AppNavigator() }
        single<Feedback> {
            val progress = get<ObserveProgressUseCase>()
            GameFeedback(get(), get()) { progress().value.settings }
        }
        single { AppController(get(), get()) }
        single { DayClock { Clock.System.now().epochSeconds / SECONDS_PER_DAY } }
        factory {
            MatchDeps(
                observeProgress = get(),
                saveCurrent = get(),
                clearCurrent = get(),
                recordResult = get(),
                chooseAiMove = get(),
                getHint = get(),
                watchRoom = get(),
                sendMove = get(),
                resign = get(),
                navigator = get(),
                feedback = get(),
                config = get(),
                clock = get(),
            )
        }
        viewModel { HomeViewModel(HomePresenter(get(), get(), get(), get(), get())) }
        viewModel { (game: GameId) -> LobbyViewModel(LobbyPresenter(game, get(), get(), get(), get(), get(), get())) }
        viewModel { SettingsViewModel(SettingsPresenter(get(), get(), get(), get(), get(), get())) }
        viewModel { (launch: GameLaunch) -> AwaleMatchViewModel(launch, get()) }
        viewModel { (launch: GameLaunch) -> DamesMatchViewModel(launch, get()) }
    }

private const val SECONDS_PER_DAY = 86_400L

/** Tous les modules de l'appli. */
fun appModules(
    services: PlatformServices,
    config: AppConfig,
    online: OnlineRepository? = null,
): List<Module> = listOf(platformModule(services, config), dataModule(online), domainModule, presentationModule)
