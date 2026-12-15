package com.yatra.ai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.ExperimentalTextApi
import com.yatra.ai.R

private val journal = FontFamily(Font(R.font.dmsans))
@OptIn(ExperimentalTextApi::class)
private val heading = FontFamily(
    Font(
        R.font.nunito,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(750))
    )
)

private fun title(size: Int) = TextStyle(
    fontFamily = heading,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = (size + 6).sp
)

private fun copyStyle(size: Int) = TextStyle(
    fontFamily = journal,
    fontSize = size.sp,
    lineHeight = (size + 7).sp
)

internal val YatraTypography = Typography(
    displaySmall = title(34),
    headlineLarge = title(29),
    titleLarge = title(22),
    titleMedium = title(17),
    bodyLarge = copyStyle(16),
    bodyMedium = copyStyle(15),
    labelLarge = copyStyle(15).copy(fontWeight = FontWeight.Bold),
    labelMedium = copyStyle(12).copy(fontWeight = FontWeight.Bold)
)
