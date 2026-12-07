package dev.kevin.palabre.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Thème de l'appli : la natte de paille, l'encre violette, l'orange pour l'action, le titre en Baloo Bhai 2. */
@Composable
fun PalabreTheme(content: @Composable () -> Unit) {
    val scheme =
        lightColorScheme(
            primary = PalabreColors.Violet,
            onPrimary = PalabreColors.PailleClaire,
            primaryContainer = PalabreColors.PailleOmbre,
            onPrimaryContainer = PalabreColors.Violet,
            secondary = PalabreColors.Orange,
            onSecondary = PalabreColors.BoisSombre,
            tertiary = PalabreColors.Bois,
            background = PalabreColors.Paille,
            onBackground = PalabreColors.Violet,
            surface = PalabreColors.PailleClaire,
            onSurface = PalabreColors.Violet,
            surfaceVariant = PalabreColors.PailleOmbre,
            onSurfaceVariant = PalabreColors.VioletDoux,
            outline = PalabreColors.VioletDoux,
            error = PalabreColors.Rouge,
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
