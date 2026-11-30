package pl.dn.morsik.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.rubik_bold
import pl.dn.morsik.resources.rubik_extrabold
import pl.dn.morsik.resources.rubik_regular
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Kontrastu kolorów (WCAG 2.1 AA) pilnuje ThemeContrastTest.
val MorsikGreen = Color(0xFF2E7D1C)

// Strefa suwaka szybsza niż `MainUiState.SafeUnitMs`.
val MorsikGreenMuted = Color(0xFF7A9471)

val MorsikGrey = Color(0xFFD9D5D3)

val MorsikRed = Color(0xFFC81E00)

val MorsikInk = Color(0xFF14100E)

val MorsikInkMuted = Color(0xFF4A4340)

private val MorsikColors = lightColorScheme(
    primary = MorsikGreen,
    onPrimary = Color.White,
    secondary = MorsikInk,
    onSecondary = Color.White,
    surface = Color.White,
    onSurface = MorsikInk,
    surfaceVariant = MorsikGrey,
    onSurfaceVariant = MorsikInk,
    background = Color.White,
    onBackground = MorsikInk,
    error = MorsikRed,
    onError = Color.White,
)

// Używaj tylko tych wag; pośrednie wypadają na najbliższą dostępną.
@Composable
private fun rememberMorsikFontFamily(): FontFamily = FontFamily(
    Font(Res.font.rubik_regular, FontWeight.Normal),
    Font(Res.font.rubik_bold, FontWeight.Bold),
    Font(Res.font.rubik_extrabold, FontWeight.ExtraBold),
)

private fun morsikTypography(font: FontFamily) = Typography(
    headlineMedium = TextStyle(fontFamily = font, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = font, fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontFamily = font, fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = font, fontSize = 18.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontFamily = font, fontSize = 17.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontFamily = font, fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp),
    labelLarge = TextStyle(fontFamily = font, fontSize = 16.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontFamily = font, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
)

private val MorsikShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun MorsikTheme(content: @Composable () -> Unit) {
    val typography = morsikTypography(rememberMorsikFontFamily())
    MaterialTheme(
        colorScheme = MorsikColors,
        typography = typography,
        shapes = MorsikShapes,
    ) {
        ProvideTextStyle(typography.bodyLarge, content)
    }
}
