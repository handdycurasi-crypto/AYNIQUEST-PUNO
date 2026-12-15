package pe.edu.unap.ayniquest.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Lake = Color(0xFF005CCC)
val Ink = Color(0xFF092B50)
val Gold = Color(0xFFFFCA52)
val Clay = Color(0xFFBE4308)
val Turquoise = Color(0xFF00BFA9)
val Teal = Color(0xFF006D65)
val Mint = Color(0xFFD6F6EF)
val Orange = Color(0xFFFF6B19)
val Mist = Color(0xFFE6F2F6)

private val Colors = lightColorScheme(
    primary = Lake,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEFF),
    onPrimaryContainer = Ink,
    secondary = Clay,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE7D5),
    onSecondaryContainer = Color(0xFF69321F),
    tertiary = Color(0xFF755100),
    tertiaryContainer = Color(0xFFFFF0C5),
    onTertiaryContainer = Color(0xFF493705),
    background = Color(0xFFF5F8FB),
    onBackground = Ink,
    surface = Color(0xFFF5F8FB),
    onSurface = Ink,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEAF3FA),
    surfaceContainerLow = Color.White,
    surfaceVariant = Mist,
    onSurfaceVariant = Color(0xFF435D76),
    outline = Color(0xFF74819B),
    outlineVariant = Color(0xFFD7E3EC)
)

private val QuestTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 41.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 37.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 1.sp)
)

@Composable
fun AyniQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = QuestTypography,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}
