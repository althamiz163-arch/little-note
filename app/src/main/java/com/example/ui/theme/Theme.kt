package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class JournalPalette(
    val isDark: Boolean,
    val desk: Color,
    val deskAlt: Color,
    val paper: Color,
    val paperBright: Color,
    val paperAged: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val ruleLine: Color,
    val marginLine: Color,
    val hairline: Color,
    val shelfTop: Color,
    val shelfFront: Color,
    val shelfShadow: Color,
    val paperShadow: Color,
)

private val LightJournalPalette = JournalPalette(
    isDark = false,
    desk = DeskLinenLight,
    deskAlt = DeskLinenAltLight,
    paper = PaperCreamLight,
    paperBright = PaperBrightLight,
    paperAged = PaperAgedLight,
    inkPrimary = InkPrimaryLight,
    inkSecondary = InkSecondaryLight,
    inkTertiary = InkTertiaryLight,
    ruleLine = RuleLineLight,
    marginLine = MarginLineLight,
    hairline = HairlineLight,
    shelfTop = ShelfWoodTopLight,
    shelfFront = ShelfWoodFrontLight,
    shelfShadow = ShelfWoodShadowLight,
    paperShadow = Color(0x333B2718),
)

private val DarkJournalPalette = JournalPalette(
    isDark = true,
    desk = DeskEspressoDark,
    deskAlt = DeskEspressoAltDark,
    paper = PaperCharcoalDark,
    paperBright = PaperBrightDark,
    paperAged = PaperAgedDark,
    inkPrimary = InkPrimaryDark,
    inkSecondary = InkSecondaryDark,
    inkTertiary = InkTertiaryDark,
    ruleLine = RuleLineDark,
    marginLine = MarginLineDark,
    hairline = HairlineDark,
    shelfTop = ShelfWoodTopDark,
    shelfFront = ShelfWoodFrontDark,
    shelfShadow = ShelfWoodShadowDark,
    paperShadow = Color(0x66000000),
)

val LocalJournalPalette = staticCompositionLocalOf { LightJournalPalette }
val LocalFontScale = staticCompositionLocalOf { 1.0f }

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color(0xFFFFFBF7),
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SageSecondary,
    onSecondary = Color(0xFFFFFBF7),
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = BrassTertiary,
    onTertiary = Color(0xFFFFFBF7),
    tertiaryContainer = BrassContainer,
    onTertiaryContainer = OnBrassContainer,
    background = DeskLinenLight,
    onBackground = InkPrimaryLight,
    surface = PaperCreamLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = PaperAgedLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = HairlineLight,
    outlineVariant = RuleLineLight,
    error = ErrorWarm,
    errorContainer = ErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = Color(0xFF2B120C),
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = Color(0xFF132013),
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = BrassTertiaryDark,
    onTertiary = Color(0xFF261A05),
    tertiaryContainer = BrassContainerDark,
    onTertiaryContainer = OnBrassContainerDark,
    background = DeskEspressoDark,
    onBackground = InkPrimaryDark,
    surface = PaperCharcoalDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = DeskEspressoAltDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = HairlineDark,
    outlineVariant = RuleLineDark,
    error = Color(0xFFEF8B82),
    errorContainer = Color(0xFF54201B),
)

@Composable
fun LittleNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val journalPalette = if (darkTheme) DarkJournalPalette else LightJournalPalette

    CompositionLocalProvider(
        LocalJournalPalette provides journalPalette,
        LocalFontScale provides fontScale,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LittleNotesTypography,
            shapes = LittleNotesShapes,
            content = content,
        )
    }
}
