package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Mode — Sunlit Vintage Stationery
val DeskLinenLight = Color(0xFFEDE4D4)
val DeskLinenAltLight = Color(0xFFE5DAC6)
val PaperCreamLight = Color(0xFFFAF4E8)
val PaperBrightLight = Color(0xFFFFFDF8)
val PaperAgedLight = Color(0xFFF1E7D5)
val InkPrimaryLight = Color(0xFF2E231D)
val InkSecondaryLight = Color(0xFF6A574B)
val InkTertiaryLight = Color(0xFF9B8677)
val RuleLineLight = Color(0xFFDDD2BE)
val MarginLineLight = Color(0xFFDFB0A4)
val HairlineLight = Color(0xFFD5C6B0)

val TerracottaPrimary = Color(0xFFB35640)
val TerracottaContainer = Color(0xFFF6DFD8)
val OnTerracottaContainer = Color(0xFF471B11)

val SageSecondary = Color(0xFF637E63)
val SageContainer = Color(0xFFDFE8DC)
val OnSageContainer = Color(0xFF1F301F)

val BrassTertiary = Color(0xFFBC9242)
val BrassContainer = Color(0xFFF5E9CE)
val OnBrassContainer = Color(0xFF3E2C0A)

val ErrorWarm = Color(0xFFBA3A32)
val ErrorContainerLight = Color(0xFFFADAD6)

// Shelf wood accents
val ShelfWoodTopLight = Color(0xFFD2B48E)
val ShelfWoodFrontLight = Color(0xFFB28B61)
val ShelfWoodShadowLight = Color(0xFF7B5738)

// Dark Mode — Candlelit Evening Study
val DeskEspressoDark = Color(0xFF181310)
val DeskEspressoAltDark = Color(0xFF211A16)
val PaperCharcoalDark = Color(0xFF27201C)
val PaperBrightDark = Color(0xFF302823)
val PaperAgedDark = Color(0xFF1E1814)
val InkPrimaryDark = Color(0xFFF0E6D8)
val InkSecondaryDark = Color(0xFFC2B2A2)
val InkTertiaryDark = Color(0xFF8C7B6E)
val RuleLineDark = Color(0xFF3A302A)
val MarginLineDark = Color(0xFF694842)
val HairlineDark = Color(0xFF433730)

val TerracottaPrimaryDark = Color(0xFFE0866E)
val TerracottaContainerDark = Color(0xFF5A2C22)
val OnTerracottaContainerDark = Color(0xFFFFDFD6)

val SageSecondaryDark = Color(0xFF9DB99A)
val SageContainerDark = Color(0xFF2D3E2D)
val OnSageContainerDark = Color(0xFFDCEBD9)

val BrassTertiaryDark = Color(0xFFE0BD74)
val BrassContainerDark = Color(0xFF4A3818)
val OnBrassContainerDark = Color(0xFFFAE9C3)

val ShelfWoodTopDark = Color(0xFF4A3528)
val ShelfWoodFrontDark = Color(0xFF36251B)
val ShelfWoodShadowDark = Color(0xFF140D09)

// Sticky Note Pastels
data class StickyPalette(
    val id: String,
    val label: String,
    val background: Color,
    val fold: Color,
    val tape: Color,
    val ink: Color,
)

val StickyPalettes = listOf(
    StickyPalette(
        id = "yellow",
        label = "Butter",
        background = Color(0xFFFCF0B1),
        fold = Color(0xFFEAD782),
        tape = Color(0x88EBD28C),
        ink = Color(0xFF3B3019),
    ),
    StickyPalette(
        id = "pink",
        label = "Blush",
        background = Color(0xFFFAD6DC),
        fold = Color(0xFFE6B6BF),
        tape = Color(0x88E7BAC2),
        ink = Color(0xFF3F2329),
    ),
    StickyPalette(
        id = "lavender",
        label = "Lavender",
        background = Color(0xFFE5DCF7),
        fold = Color(0xFFCBBCE9),
        tape = Color(0x88C8B9E6),
        ink = Color(0xFF2E2440),
    ),
    StickyPalette(
        id = "mint",
        label = "Mint",
        background = Color(0xFFD2ECDC),
        fold = Color(0xFFB1D6BF),
        tape = Color(0x88AED2BC),
        ink = Color(0xFF1E3628),
    ),
    StickyPalette(
        id = "blue",
        label = "Sky",
        background = Color(0xFFD5E6F6),
        fold = Color(0xFFB4CEE6),
        tape = Color(0x88B2CCE5),
        ink = Color(0xFF1F2F40),
    ),
)

fun stickyPaletteById(id: String): StickyPalette =
    StickyPalettes.firstOrNull { it.id == id } ?: StickyPalettes.first()

// Notebook Covers
data class NotebookCoverSwatch(
    val id: String,
    val label: String,
    val cover: Color,
    val spine: Color,
    val foil: Color,
    val isLightCover: Boolean = false,
)

val NotebookCoverSwatches = listOf(
    NotebookCoverSwatch("sage", "Sage", Color(0xFF6B8469), Color(0xFF4F664D), Color(0xFFEADCB8)),
    NotebookCoverSwatch("terracotta", "Clay", Color(0xFFB55B46), Color(0xFF8C4130), Color(0xFFF6E7CC)),
    NotebookCoverSwatch("slate", "Slate", Color(0xFF566E82), Color(0xFF3E5263), Color(0xFFE8DFCB)),
    NotebookCoverSwatch("ochre", "Ochre", Color(0xFFC59643), Color(0xFF9C732C), Color(0xFFFFF6DE)),
    NotebookCoverSwatch("rose", "Rose", Color(0xFFB57A82), Color(0xFF8D5860), Color(0xFFF8E9E4)),
    NotebookCoverSwatch("espresso", "Walnut", Color(0xFF573E30), Color(0xFF3E2A1F), Color(0xFFE5C98E)),
    NotebookCoverSwatch("plum", "Plum", Color(0xFF6F546E), Color(0xFF523C51), Color(0xFFF0DFD8)),
    NotebookCoverSwatch("oatmeal", "Linen", Color(0xFFC9BBA0), Color(0xFFA89A7E), Color(0xFF3E3127), isLightCover = true),
    NotebookCoverSwatch("forest", "Moss", Color(0xFF3F5747), Color(0xFF2B3E31), Color(0xFFE2D3A4)),
    NotebookCoverSwatch("midnight", "Ink", Color(0xFF2F3E4F), Color(0xFF1F2B38), Color(0xFFE5C98E)),
)

fun coverSwatchById(id: String): NotebookCoverSwatch =
    NotebookCoverSwatches.firstOrNull { it.id == id } ?: NotebookCoverSwatches.first()

// Bookmark Ribbon Colors
val BookmarkColors = listOf(
    "terracotta" to Color(0xFFC25E48),
    "gold" to Color(0xFFD1A447),
    "sage" to Color(0xFF6B8A6B),
    "rose" to Color(0xFFC9808C),
    "slate" to Color(0xFF5F7E99),
    "lavender" to Color(0xFF8B79AD),
)

fun bookmarkColorById(id: String): Color =
    BookmarkColors.firstOrNull { it.first == id }?.second ?: BookmarkColors.first().second
