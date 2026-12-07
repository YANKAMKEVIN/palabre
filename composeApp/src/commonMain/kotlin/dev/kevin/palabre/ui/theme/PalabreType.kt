package dev.kevin.palabre.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.kevin.palabre.resources.Res
import dev.kevin.palabre.resources.baloo_bhai2_extrabold
import dev.kevin.palabre.resources.nunito_bold
import dev.kevin.palabre.resources.nunito_extrabold
import dev.kevin.palabre.resources.nunito_regular
import org.jetbrains.compose.resources.Font

/**
 * Typographie : Baloo Bhai 2 (titres, verbe des boutons, chiffres des cauris) et Nunito (texte), embarquées.
 * L'encre par défaut est le violet de la bordure de la natte ; sur le bois, les écrans passent à la paille.
 */
@Immutable
data class PalabreTypography(
    val display: TextStyle,
    val title: TextStyle,
    val heading: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
    val button: TextStyle,
    val buttonPrimary: TextStyle,
    val number: TextStyle,
    val code: TextStyle,
    val caption: TextStyle,
)

@Composable
fun palabreTypography(): PalabreTypography {
    val round = FontFamily(Font(Res.font.baloo_bhai2_extrabold, FontWeight.ExtraBold))
    val sans =
        FontFamily(
            Font(Res.font.nunito_regular, FontWeight.Normal),
            Font(Res.font.nunito_bold, FontWeight.Bold),
            Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
        )
    val ink = PalabreColors.Violet
    return PalabreTypography(
        display = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 58.sp, lineHeight = 58.sp, color = ink),
        title = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 36.sp, color = ink),
        heading = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, lineHeight = 26.sp, color = ink),
        body = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp, color = ink),
        bodySmall =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = PalabreColors.VioletDoux,
            ),
        label =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.06.em,
                color = PalabreColors.Bois,
            ),
        button = TextStyle(fontFamily = sans, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = ink),
        buttonPrimary =
            TextStyle(
                fontFamily = round,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 25.sp,
                lineHeight = 28.sp,
                color = PalabreColors.BoisSombre,
            ),
        number = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, color = ink),
        code =
            TextStyle(
                fontFamily = round,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = PalabreColors.Violet,
            ),
        caption = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = PalabreColors.VioletDoux),
    )
}

val LocalPalabreTypography = staticCompositionLocalOf<PalabreTypography> { error("PalabreTheme absent") }
