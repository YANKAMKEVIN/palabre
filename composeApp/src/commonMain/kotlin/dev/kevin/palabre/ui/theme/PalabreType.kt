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
import dev.kevin.palabre.resources.bricolage_grotesque_36_extrabold
import dev.kevin.palabre.resources.bricolage_grotesque_96_extrabold
import dev.kevin.palabre.resources.work_sans_bold
import dev.kevin.palabre.resources.work_sans_regular
import dev.kevin.palabre.resources.work_sans_semibold
import org.jetbrains.compose.resources.Font

/**
 * Typographie : Bricolage Grotesque ExtraBold (titres, verbe du pan de pagne, chiffres), en deux tailles
 * optiques (96 pt pour l'affiche, 36 pt pour les titres courts), et Work Sans (texte), embarquées.
 * L'encre par défaut est l'indigo du pagne ; sur l'indigo ou le rouge, les écrans passent à la crème.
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
    val affiche = FontFamily(Font(Res.font.bricolage_grotesque_96_extrabold, FontWeight.ExtraBold))
    val titre = FontFamily(Font(Res.font.bricolage_grotesque_36_extrabold, FontWeight.ExtraBold))
    val sans =
        FontFamily(
            Font(Res.font.work_sans_regular, FontWeight.Normal),
            Font(Res.font.work_sans_semibold, FontWeight.SemiBold),
            Font(Res.font.work_sans_bold, FontWeight.Bold),
        )
    val ink = PalabreColors.Indigo
    val bold = FontWeight.ExtraBold
    return PalabreTypography(
        display =
            TextStyle(fontFamily = affiche, fontWeight = bold, fontSize = 64.sp, lineHeight = 60.sp, letterSpacing = TIGHT, color = ink),
        title = TextStyle(fontFamily = affiche, fontWeight = bold, fontSize = 34.sp, lineHeight = 36.sp, letterSpacing = SNUG, color = ink),
        heading = TextStyle(fontFamily = titre, fontWeight = bold, fontSize = 21.sp, lineHeight = 25.sp, color = ink),
        body = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp, color = ink),
        bodySmall =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = PalabreColors.Brun,
            ),
        label =
            TextStyle(
                fontFamily = sans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.1.em,
                color = PalabreColors.Brun,
            ),
        button = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = ink),
        buttonPrimary = TextStyle(fontFamily = titre, fontWeight = bold, fontSize = 28.sp, lineHeight = 30.sp, color = ink),
        number = TextStyle(fontFamily = affiche, fontWeight = bold, fontSize = 40.sp, color = ink),
        code = TextStyle(fontFamily = titre, fontWeight = bold, fontSize = 30.sp, color = PalabreColors.Creme),
        caption = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, color = PalabreColors.Brun),
    )
}

private val TIGHT = (-0.03).em
private val SNUG = (-0.015).em

val LocalPalabreTypography = staticCompositionLocalOf<PalabreTypography> { error("PalabreTheme absent") }
