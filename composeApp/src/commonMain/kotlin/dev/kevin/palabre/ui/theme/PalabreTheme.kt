package dev.kevin.palabre.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Thème de l'appli : le pagne indigo, le panneau crème, le safran pour l'action, les titres en Bricolage Grotesque. */
@Composable
fun PalabreTheme(content: @Composable () -> Unit) {
    val scheme =
        lightColorScheme(
            primary = PalabreColors.Indigo,
            onPrimary = PalabreColors.Creme,
            primaryContainer = PalabreColors.Beige,
            onPrimaryContainer = PalabreColors.Indigo,
            secondary = PalabreColors.Safran,
            onSecondary = PalabreColors.Indigo,
            tertiary = PalabreColors.Rouge,
            background = PalabreColors.Creme,
            onBackground = PalabreColors.Indigo,
            surface = PalabreColors.Creme,
            onSurface = PalabreColors.Indigo,
            surfaceVariant = PalabreColors.Beige,
            onSurfaceVariant = PalabreColors.Brun,
            outline = PalabreColors.Indigo,
            error = PalabreColors.Alerte,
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
