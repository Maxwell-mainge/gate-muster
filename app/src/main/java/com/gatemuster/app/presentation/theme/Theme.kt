package com.gatemuster.app.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Colors = lightColorScheme(
    primary = Maroon, onPrimary = Color.White,
    primaryContainer = DeepMaroon, onPrimaryContainer = Color.White,
    secondary = SecondaryMaroon,
    background = AppBackground, onBackground = TextPrimary,
    surface = Color.White, onSurface = TextPrimary, onSurfaceVariant = TextSecondary,
    outline = BorderColor, error = StatusBlocked
)

private fun style(size: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontSize = size.sp, lineHeight = (size + 8).sp, fontWeight = weight)

private val Type = Typography(
    headlineSmall = style(26, FontWeight.SemiBold),  // screen titles
    titleLarge = style(20, FontWeight.SemiBold),     // section headings
    bodyLarge = style(16),
    bodyMedium = style(14),
    labelMedium = style(12)
)

@Composable
fun GateMusterTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = Colors,
    typography = Type,
    shapes = Shapes(small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(14.dp)),
    content = content
)
