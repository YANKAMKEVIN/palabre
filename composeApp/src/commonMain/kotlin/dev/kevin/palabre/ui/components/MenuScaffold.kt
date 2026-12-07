package dev.kevin.palabre.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.back
import dev.kevin.palabre.ui.theme.Dimens
import dev.kevin.palabre.ui.theme.PalabreTheme
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.Crans
import dev.kevin.palabre.ui.wax.Pagne
import dev.kevin.palabre.ui.wax.panneauCreme
import org.jetbrains.compose.resources.stringResource

/**
 * Gabarit des écrans de menu (règles, réglages, salon) : une bande de pagne en haut portant le bouton
 * retour, puis le grand panneau crème cranté avec le titre calé à gauche et le contenu, qui défile et
 * entre en fondu.
 */
@Composable
fun MenuScaffold(
    title: String,
    onBack: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(ENTER_MS)) }
    Pagne(modifier.testTag(tag)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(start = Spacing.l, end = Spacing.l, top = Spacing.m, bottom = Spacing.l),
            ) {
                IconPlaque(PalabreIcons.Back, stringResource(Res.string.back), onBack, Modifier.testTag("retour"))
            }
            Box(Modifier.weight(1f).fillMaxWidth().panneauCreme(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                            .padding(start = Spacing.l, end = Spacing.l, top = Crans.profondeur + Spacing.l, bottom = Spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .widthIn(max = Dimens.contentMaxWidth)
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = enter.value
                                    translationY = (1 - enter.value) * ENTER_PX
                                },
                        verticalArrangement = Arrangement.spacedBy(Spacing.m),
                    ) {
                        Column(Modifier.padding(bottom = Spacing.s)) {
                            Text(title, style = PalabreTheme.type.title, modifier = Modifier.semantics { heading() })
                            if (subtitle != null) Text(subtitle, style = PalabreTheme.type.bodySmall)
                        }
                        content()
                    }
                }
            }
        }
    }
}

private const val ENTER_MS = 320
private const val ENTER_PX = 24f
