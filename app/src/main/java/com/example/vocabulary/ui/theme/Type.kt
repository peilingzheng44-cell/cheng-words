package com.example.vocabulary.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.example.vocabulary.R

val ChengChinese = FontFamily(Font(R.font.cheng_serif))
val ChengLatin = FontFamily(Font(R.font.cheng_latin_bold))
val ChengGothic = FontFamily(Font(R.font.cheng_gothic))
val ChengScript = FontFamily(Font(R.font.cheng_script))
private val base = Typography()
private fun TextStyle.cheng() = copy(fontFamily = ChengChinese, letterSpacing = 0.sp, lineHeight = TextUnit.Unspecified)
val Typography = Typography(
    displayLarge=base.displayLarge.cheng(), displayMedium=base.displayMedium.cheng(), displaySmall=base.displaySmall.cheng(),
    headlineLarge=base.headlineLarge.cheng(), headlineMedium=base.headlineMedium.cheng(), headlineSmall=base.headlineSmall.cheng(),
    titleLarge=base.titleLarge.cheng(), titleMedium=base.titleMedium.cheng(), titleSmall=base.titleSmall.cheng(),
    bodyLarge=base.bodyLarge.cheng(), bodyMedium=base.bodyMedium.cheng(), bodySmall=base.bodySmall.cheng(),
    labelLarge=base.labelLarge.cheng(), labelMedium=base.labelMedium.cheng(), labelSmall=base.labelSmall.cheng()
)
