package dev.kevin.palabre.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** Les règles du jeu choisi, en quelques phrases numérotées. Écran sans état : pas de ViewModel. */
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
                    Text((i + 1).toString(), style = PalabreTheme.type.number.copy(color = PalabreColors.Bois))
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
