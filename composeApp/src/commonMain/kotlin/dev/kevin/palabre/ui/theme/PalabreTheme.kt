package dev.kevin.palabre.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Thème de l'appli : nuit indigo, safran pour l'action, typographie embarquée. */
@Composable
fun PalabreTheme(content: @Composable () -> Unit) {
    val scheme =
        darkColorScheme(
            primary = PalabreColors.Saffron,
            onPrimary = PalabreColors.Ink,
            secondary = PalabreColors.Orange,
            onSecondary = PalabreColors.Cream,
            tertiary = PalabreColors.Jade,
            background = PalabreColors.Night,
            onBackground = PalabreColors.Cream,
            surface = PalabreColors.Indigo,
            onSurface = PalabreColors.Cream,
            surfaceVariant = PalabreColors.Panel,
            onSurfaceVariant = PalabreColors.CreamDim,
            outline = PalabreColors.PanelLine,
            error = PalabreColors.Rose,
        )
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalPalabreTypography provides palabreTypography(), content = content)
    }
}

/** Accès court aux styles : `PalabreTheme.type.title`. */
object PalabreTheme {
    val type: PalabreTypography
        @Composable @ReadOnlyComposable
        get() = LocalPalabreTypography.current
}
