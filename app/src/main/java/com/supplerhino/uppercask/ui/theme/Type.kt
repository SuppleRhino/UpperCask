package com.supplerhino.uppercask.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.supplerhino.uppercask.R

private fun variableFont(
    resId: Int,
    weight: FontWeight,
    wght: Int,
    style: FontStyle = FontStyle.Normal,
): Font = Font(
    resId = resId,
    weight = weight,
    style = style,
    variationSettings = FontVariation.Settings(FontVariation.weight(wght)),
)

/**
 * 19th-century woodtype for the wordmark and page titles, in the spirit of bourbon and
 * rye bottle labels. Used sparingly: big, stamped, never for running text.
 */
val Rye = FontFamily(
    Font(R.font.rye, FontWeight.Normal),
)

/**
 * Calligraphic old-style serif for bottle names, panel headings and figures — the
 * lettering family of Scotch estate and Irish distillery labels.
 */
val Alegreya = FontFamily(
    variableFont(R.font.alegreya_variable, FontWeight.Normal, 400),
    variableFont(R.font.alegreya_variable, FontWeight.Medium, 500),
    variableFont(R.font.alegreya_variable, FontWeight.SemiBold, 600),
    variableFont(R.font.alegreya_variable, FontWeight.Bold, 700),
    variableFont(R.font.alegreya_variable, FontWeight.ExtraBold, 800),
    variableFont(R.font.alegreya_italic_variable, FontWeight.Normal, 400, FontStyle.Italic),
    variableFont(R.font.alegreya_italic_variable, FontWeight.Medium, 500, FontStyle.Italic),
    variableFont(R.font.alegreya_italic_variable, FontWeight.SemiBold, 600, FontStyle.Italic),
    variableFont(R.font.alegreya_italic_variable, FontWeight.Bold, 700, FontStyle.Italic),
)

/**
 * Humanist sans for labels, facts, form entry and buttons. Small caps-style letterspaced
 * runs do the job of label typography without a second display face.
 */
val AlegreyaSans = FontFamily(
    Font(R.font.alegreya_sans_regular, FontWeight.Normal),
    Font(R.font.alegreya_sans_medium, FontWeight.Medium),
    Font(R.font.alegreya_sans_bold, FontWeight.Bold),
    Font(R.font.alegreya_sans_extrabold, FontWeight.ExtraBold),
)

/**
 * 1930s sign-painter script for tasting notes and the "small batch" voice — warmth
 * borrowed from Maker's Mark and Jameson labels. Kept at readable sizes only.
 */
val GrandHotel = FontFamily(
    Font(R.font.grand_hotel, FontWeight.Normal),
)

/** Founder-style signature script for the maker's mark (profile signature, cask nos.). */
val MrsSaintDelafield = FontFamily(
    Font(R.font.mrs_saint_delafield, FontWeight.Normal),
)

val UpperCaskTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Rye,
        fontWeight = FontWeight.Normal,
        fontSize = 42.sp,
        lineHeight = 46.sp,
        letterSpacing = 0.4.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = Rye,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = 0.3.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = Rye,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 35.sp,
        letterSpacing = 0.2.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = Alegreya,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.1).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Alegreya,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.1).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = Alegreya,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Alegreya,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 1.6.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 15.sp,
        letterSpacing = 1.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AlegreyaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 9.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.0.sp,
    ),
)
