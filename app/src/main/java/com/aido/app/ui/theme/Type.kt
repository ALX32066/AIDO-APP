package com.aido.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aido.app.R

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun inter(weight: Int) = Font(
    resId = R.font.inter,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val InterFamily = FontFamily(inter(400), inter(500), inter(600), inter(700), inter(800))

private fun style(size: Int, weight: FontWeight, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = InterFamily,
    fontSize = size.sp,
    fontWeight = weight,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
    color = AidoColors.Navy,
)

val AidoTypography = Typography(
    headlineLarge = style(32, FontWeight.ExtraBold, 38, -0.5),
    headlineMedium = style(26, FontWeight.ExtraBold, 32, -0.3),
    headlineSmall = style(22, FontWeight.Bold, 28),
    titleLarge = style(20, FontWeight.Bold, 26),
    titleMedium = style(18, FontWeight.SemiBold, 24),
    titleSmall = style(16, FontWeight.SemiBold, 22),
    bodyLarge = style(17, FontWeight.Medium, 24),
    bodyMedium = style(16, FontWeight.Normal, 22),
    bodySmall = style(14, FontWeight.Normal, 20),
    labelLarge = style(17, FontWeight.SemiBold, 22),
    labelMedium = style(14, FontWeight.Medium, 18),
    labelSmall = style(12, FontWeight.Medium, 16),
)
