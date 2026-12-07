package dev.kevin.palabre.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.kevin.palabre.ui.theme.Spacing
import dev.kevin.palabre.ui.wax.pointilles

/** Une carte posée sur le panneau crème, bordée de pointillés indigo : elle regroupe un contenu (règle, réglage, salon). */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.pointilles().padding(horizontal = Spacing.l, vertical = Spacing.l),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
        content = content,
    )
}
