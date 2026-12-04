package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val WarmCivicPaperColorScheme = lightColorScheme(
    primary = DeepCivicCobalt,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = WarningAmber,
    onSecondary = Color.White,
    secondaryContainer = WarningAmberContainer,
    onSecondaryContainer = OnWarningAmberContainer,
    tertiary = PassGreen,
    onTertiary = Color.White,
    tertiaryContainer = PassGreenContainer,
    onTertiaryContainer = OnPassGreenContainer,
    background = WarmAlabasterBackground,
    onBackground = PrimaryInkLight,
    surface = PureWhiteSurface,
    onSurface = PrimaryInkLight,
    surfaceVariant = SoftPaperVariant,
    onSurfaceVariant = SecondaryInkLight,
    outline = HairlineBorderLight,
    outlineVariant = HairlineBorderLight,
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = OnAlertCrimsonContainer,
)

val ObsidianInkColorScheme = darkColorScheme(
    primary = CobaltDarkPrimary,
    onPrimary = Color(0xFF0B1120),
    primaryContainer = CobaltDarkContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = WarningAmberDark,
    onSecondary = Color(0xFF1F1300),
    secondaryContainer = WarningAmberDarkContainer,
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = PassGreenDark,
    onTertiary = Color(0xFF052E16),
    tertiaryContainer = PassGreenDarkContainer,
    onTertiaryContainer = Color(0xFFDCFCE7),
    background = ObsidianBackground,
    onBackground = ObsidianInkPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianInkPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianInkSecondary,
    outline = ObsidianHairline,
    outlineVariant = ObsidianHairline,
    error = AlertCrimsonDark,
    onError = Color(0xFF450A0A),
    errorContainer = AlertCrimsonDarkContainer,
    onErrorContainer = Color(0xFFFEE2E2),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

@Composable
fun SiapCpnsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) ObsidianInkColorScheme else WarmCivicPaperColorScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
