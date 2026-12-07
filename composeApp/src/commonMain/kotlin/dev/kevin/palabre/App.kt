package dev.kevin.palabre

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.kevin.kit.ui.PlatformServices
import dev.kevin.palabre.app.AppController
import dev.kevin.palabre.presentation.AppConfig
import dev.kevin.palabre.presentation.navigation.AppNavigator
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.ui.components.LocalUiFeedback
import dev.kevin.palabre.ui.natte.LocalIdleMotion
import dev.kevin.palabre.ui.natte.prefersReducedMotion
import dev.kevin.palabre.ui.navigation.AppNavHost
import dev.kevin.palabre.ui.navigation.LocalEdgeSwipeBack
import dev.kevin.palabre.ui.theme.PalabreTheme
import org.koin.compose.koinInject

/** Point d'entrée Compose partagé par Android, iOS et le bureau (tests). Koin est démarré par la plateforme. */
@Composable
fun App(
    services: PlatformServices = koinInject(),
    controller: AppController = koinInject(),
    navigator: AppNavigator = koinInject(),
    config: AppConfig = koinInject(),
) {
    LaunchedEffect(Unit) { controller.loadSounds { path -> Res.readBytes(path) } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { controller.onBackground(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { controller.onBackground(false) }
    // Parcours automatisés, ou animations réduites dans les réglages du système : l'ombre des feuilles s'immobilise.
    val idle = !config.fast && !prefersReducedMotion()
    PalabreTheme {
        CompositionLocalProvider(
            LocalUiFeedback provides controller::uiTap,
            LocalEdgeSwipeBack provides services.edgeSwipeBack,
            LocalIdleMotion provides idle,
        ) {
            AppNavHost(navigator)
        }
    }
}
