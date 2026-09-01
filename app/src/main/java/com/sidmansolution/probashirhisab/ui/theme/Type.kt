package com.sidmansolution.probashirhisab.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sidmansolution.probashirhisab.R

/** Hind Siliguri — the Bengali body font, bundled in res/font (works fully offline). */
val HindSiliguri = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold)
)

/** Nunito — used for numbers/headings, exactly like the demo. */
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black)
)

/**
 * Typography mirroring the demo CSS:
 *  - body text → Hind Siliguri
 *  - numbers / card values / headings → Nunito (800–900)
 */
fun AppTypography(dark: Boolean): Typography {
    val body = HindSiliguri
    val num = Nunito
    return Typography(
        displayLarge = TextStyle(fontFamily = num, fontWeight = FontWeight.Black, fontSize = 38.sp, letterSpacing = (-1).sp),
        displayMedium = TextStyle(fontFamily = num, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp),
        headlineMedium = TextStyle(fontFamily = num, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
        headlineSmall = TextStyle(fontFamily = num, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp),
        titleLarge = TextStyle(fontFamily = num, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
        titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 14.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 12.sp),
        labelLarge = TextStyle(fontFamily = num, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
        labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
    )
}
