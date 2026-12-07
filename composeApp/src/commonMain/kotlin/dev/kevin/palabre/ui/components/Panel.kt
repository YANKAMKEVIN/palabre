package dev.kevin.palabre.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.kevin.palabre.ui.natte.carreDeNatte
import dev.kevin.palabre.ui.theme.Spacing

/** Un carré de natte fine ourlé d'un point de couture, pour regrouper un contenu (règles, réglages, salon). */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.carreDeNatte().padding(horizontal = Spacing.l + Spacing.xs, vertical = Spacing.l),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
        content = content,
    )
}
