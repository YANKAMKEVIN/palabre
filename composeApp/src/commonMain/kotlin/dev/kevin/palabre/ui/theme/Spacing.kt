package dev.kevin.palabre.ui.theme

import androidx.compose.ui.unit.dp

/** Espacements (tokens) : jamais de valeur en dur dans les écrans. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/** Tailles des éléments récurrents. Toute cible tactile fait au moins [touch]. */
object Dimens {
    val touch = 48.dp
    val buttonHeight = 48.dp
    val primaryHeight = 64.dp
    val primaryMinWidth = 248.dp
    val iconButton = 48.dp
    val icon = 22.dp
    val avatar = 30.dp
    val emblem = 76.dp
    val contentMaxWidth = 560.dp
    val homeMaxWidth = 980.dp
    val menuMaxWidth = 360.dp
    val boardMaxWidth = 520.dp
    val gameCardHeight = 88.dp
    val codeLetter = 44.dp
}
