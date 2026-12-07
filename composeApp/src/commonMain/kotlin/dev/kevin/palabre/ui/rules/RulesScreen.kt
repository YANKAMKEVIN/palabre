package dev.kevin.palabre.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.kevin.palabre.domain.game.GameId
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.rules_awale
import dev.kevin.palabre.resources.rules_awale_subtitle
import dev.kevin.palabre.resources.rules_dames
import dev.kevin.palabre.resources.rules_dames_subtitle
import dev.kevin.palabre.resources.rules_title
import dev.kevin.palabre.ui.components.MenuScaffold
import dev.kevin.palabre.ui.components.Panel
import dev.kevin.palabre.ui.theme.PalabreColors
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.etiquette
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** Les règles du jeu choisi, en quelques phrases numérotées sur des cartes pointillées. Écran sans état : pas de ViewModel. */
@Composable
fun RulesScreen(
    game: GameId,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rules = stringArrayResource(if (game == GameId.AWALE) Res.array.rules_awale else Res.array.rules_dames)
    MenuScaffold(
        title = stringResource(Res.string.rules_title),
        onBack = onBack,
        tag = "ecran-regles",
        modifier = modifier,
        subtitle = stringResource(if (game == GameId.AWALE) Res.string.rules_awale_subtitle else Res.string.rules_dames_subtitle),
    ) {
        rules.forEachIndexed { i, rule ->
            Panel(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    // Le numéro, sur un petit carré de safran comme un rond du pagne.
                    Box(Modifier.size(NUMBER).etiquette(PalabreColors.Safran), contentAlignment = Alignment.Center) {
                        Text((i + 1).toString(), style = PalabreTheme.type.heading)
                    }
                    Text(rule, style = PalabreTheme.type.body, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Preview
@Composable
private fun RulesScreenPreview() {
    PalabreTheme { RulesScreen(GameId.DAMES, onBack = {}) }
}

private val NUMBER = 32.dp
