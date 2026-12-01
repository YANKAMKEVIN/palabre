package dev.kevin.palabre.ui.game

import androidx.compose.runtime.Composable
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.presentation.navigation.GameLaunch

/** L'écran de partie du jeu demandé. */
@Composable
fun GameScreen(launch: GameLaunch) {
    when (launch.game) {
        GameId.AWALE -> AwaleGameScreen(launch)
        GameId.DAMES -> DamesGameScreen(launch)
    }
}
