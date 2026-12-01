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
import dev.kevin.palabre.resources.baloo_extrabold
import dev.kevin.palabre.resources.nunito_bold
import dev.kevin.palabre.resources.nunito_extrabold
import dev.kevin.palabre.resources.nunito_regular
import org.jetbrains.compose.resources.Font

/** Typographie : Baloo 2 (titres ronds et francs) et Nunito (texte, chiffres), embarquées. */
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
    val round = FontFamily(Font(Res.font.baloo_extrabold, FontWeight.ExtraBold))
    val sans =
        FontFamily(
            Font(Res.font.nunito_regular, FontWeight.Normal),
            Font(Res.font.nunito_bold, FontWeight.Bold),
            Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
        )
    val cream = PalabreColors.Cream
    return PalabreTypography(
        display = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 52.sp, lineHeight = 56.sp, color = cream),
        title = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 36.sp, color = cream),
        heading = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, lineHeight = 26.sp, color = cream),
        body = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp, color = cream),
        bodySmall =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = PalabreColors.CreamDim,
            ),
        label =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.06.em,
                color = PalabreColors.Saffron,
            ),
        button = TextStyle(fontFamily = sans, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = cream),
        buttonPrimary = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = PalabreColors.Cream),
        number = TextStyle(fontFamily = round, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, color = cream),
        code =
            TextStyle(
                fontFamily = round,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = PalabreColors.Ink,
            ),
        caption = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = PalabreColors.CreamFaint),
    )
}

val LocalPalabreTypography = staticCompositionLocalOf<PalabreTypography> { error("PalabreTheme absent") }
