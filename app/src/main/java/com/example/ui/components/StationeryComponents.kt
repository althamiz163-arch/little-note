package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.NotebookWithMeta
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.bookmarkColorById
import com.example.ui.theme.coverSwatchById

val NotebookEmblems = listOf(
    "leaf" to "Leaf",
    "coffee" to "Tea",
    "compass" to "Travel",
    "moon" to "Night",
    "book" to "Reading",
    "flower" to "Floral",
    "feather" to "Write",
    "heart" to "Heart",
    "star" to "Star",
    "sparkle" to "Spark",
)

fun emblemIconById(id: String): ImageVector = when (id) {
    "leaf" -> Icons.Outlined.Eco
    "coffee" -> Icons.Outlined.LocalCafe
    "compass" -> Icons.Outlined.Explore
    "moon" -> Icons.Outlined.NightsStay
    "book" -> Icons.Outlined.MenuBook
    "flower" -> Icons.Outlined.LocalFlorist
    "feather" -> Icons.Outlined.Create
    "heart" -> Icons.Outlined.FavoriteBorder
    "star" -> Icons.Outlined.StarOutline
    "sparkle" -> Icons.Outlined.AutoAwesome
    else -> Icons.Outlined.Eco
}

@Composable
fun DeskSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalJournalPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.desk, palette.deskAlt, palette.desk)
                )
            ),
        content = content,
    )
}

@Composable
fun PaperPageSurface(
    paperStyle: String,
    modifier: Modifier = Modifier,
    showMarginLine: Boolean = true,
    showGutterShadow: Boolean = false,
    lineSpacingDp: Dp = 28.dp,
    topContentOffsetDp: Dp = 64.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalJournalPalette.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_paper_grain_1798829652157)
    } else {
        null
    }

    Box(
        modifier = modifier
            .background(palette.paper)
            .drawBehind {
                val ruleColor = palette.ruleLine
                val marginColor = palette.marginLine
                val spacing = lineSpacingDp.toPx()
                val startY = topContentOffsetDp.toPx()

                when (paperStyle) {
                    "ruled" -> {
                        var y = startY
                        while (y < size.height - 24.dp.toPx()) {
                            drawLine(
                                color = ruleColor.copy(alpha = 0.72f),
                                start = Offset(18.dp.toPx(), y),
                                end = Offset(size.width - 18.dp.toPx(), y),
                                strokeWidth = 1.dp.toPx(),
                            )
                            y += spacing
                        }
                        if (showMarginLine) {
                            drawLine(
                                color = marginColor.copy(alpha = 0.55f),
                                start = Offset(42.dp.toPx(), 0f),
                                end = Offset(42.dp.toPx(), size.height),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }
                    }

                    "dotted" -> {
                        val dotGap = 22.dp.toPx()
                        var y = 26.dp.toPx()
                        while (y < size.height - 18.dp.toPx()) {
                            var x = 22.dp.toPx()
                            while (x < size.width - 18.dp.toPx()) {
                                drawCircle(
                                    color = ruleColor.copy(alpha = 0.85f),
                                    radius = 1.3.dp.toPx(),
                                    center = Offset(x, y),
                                )
                                x += dotGap
                            }
                            y += dotGap
                        }
                    }

                    "grid" -> {
                        val cell = 22.dp.toPx()
                        var y = 18.dp.toPx()
                        while (y < size.height - 12.dp.toPx()) {
                            drawLine(
                                color = ruleColor.copy(alpha = 0.48f),
                                start = Offset(14.dp.toPx(), y),
                                end = Offset(size.width - 14.dp.toPx(), y),
                                strokeWidth = 0.8.dp.toPx(),
                            )
                            y += cell
                        }
                        var x = 14.dp.toPx()
                        while (x < size.width - 12.dp.toPx()) {
                            drawLine(
                                color = ruleColor.copy(alpha = 0.48f),
                                start = Offset(x, 18.dp.toPx()),
                                end = Offset(x, size.height - 12.dp.toPx()),
                                strokeWidth = 0.8.dp.toPx(),
                            )
                            x += cell
                        }
                    }

                    else -> Unit // blank handmade cotton paper
                }

                // Subtle left-edge spine binding gutter gradient
                if (showGutterShadow) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                palette.paperShadow.copy(alpha = if (palette.isDark) 0.45f else 0.20f),
                                Color.Transparent,
                            ),
                            startX = 0f,
                            endX = 28.dp.toPx(),
                        ),
                        size = Size(28.dp.toPx(), size.height),
                    )
                }
            },
    ) {
        // Subtle tactile cotton paper fiber overlay
        AsyncImage(
            model = R.drawable.img_paper_grain_1798829652157,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (palette.isDark) 0.06f else 0.42f),
        )
        content()
    }
}

@Composable
fun WoodenShelfLedge(modifier: Modifier = Modifier) {
    val palette = LocalJournalPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        // Shelf top plane
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.shelfTop.copy(alpha = 0.92f),
                            palette.shelfTop,
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                )
        )
        // Front beveled oak face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.shelfFront, palette.shelfShadow.copy(alpha = 0.85f))
                    ),
                    shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp),
                )
        )
        // Ambient shadow under the wooden shelf
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.paperShadow.copy(alpha = if (palette.isDark) 0.65f else 0.28f),
                            Color.Transparent,
                        )
                    )
                )
        )
    }
}

@Composable
fun BookmarkRibbonTail(
    color: Color,
    width: Dp = 18.dp,
    height: Dp = 34.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val notch = w * 0.42f
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(w / 2f, h - notch)
            lineTo(0f, h)
            close()
        }
        drawPath(path = path, color = color)
        // Subtle stitched center sheen
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(w * 0.2f, 0f),
            end = Offset(w * 0.2f, h - notch * 0.5f),
            strokeWidth = 1.dp.toPx(),
        )
    }
}

@Composable
fun WashiTapeStrip(
    color: Color,
    modifier: Modifier = Modifier,
    width: Dp = 54.dp,
    height: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val zig = 3.dp.toPx()
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w - zig, h * 0.35f)
            lineTo(w, h * 0.68f)
            lineTo(w - zig * 0.7f, h)
            lineTo(zig * 0.7f, h)
            lineTo(0f, h * 0.68f)
            lineTo(zig, h * 0.35f)
            close()
        }
        drawPath(path, color = color)
        // Delicate diagonal paper stripes
        var x = 4.dp.toPx()
        while (x < w - 4.dp.toPx()) {
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(x, 1.dp.toPx()),
                end = Offset(x - 4.dp.toPx(), h - 1.dp.toPx()),
                strokeWidth = 1.2.dp.toPx(),
            )
            x += 9.dp.toPx()
        }
    }
}

@Composable
fun BrassPaperClip(
    color: Color = Color(0xFFC7A052),
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 16.dp, height = 34.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.75f, size.height * 0.14f)
            lineTo(size.width * 0.75f, size.height * 0.78f)
            cubicTo(
                size.width * 0.75f, size.height * 0.98f,
                size.width * 0.18f, size.height * 0.98f,
                size.width * 0.18f, size.height * 0.78f,
            )
            lineTo(size.width * 0.18f, size.height * 0.18f)
            cubicTo(
                size.width * 0.18f, size.height * 0.02f,
                size.width * 0.56f, size.height * 0.02f,
                size.width * 0.56f, size.height * 0.18f,
            )
            lineTo(size.width * 0.56f, size.height * 0.68f)
            cubicTo(
                size.width * 0.56f, size.height * 0.78f,
                size.width * 0.36f, size.height * 0.78f,
                size.width * 0.36f, size.height * 0.68f,
            )
            lineTo(size.width * 0.36f, size.height * 0.28f)
        }
        drawPath(path = path, color = Color.Black.copy(alpha = 0.18f), style = Stroke(width = 2.4.dp.toPx()))
        drawPath(path = path, color = color, style = stroke)
    }
}

@Composable
fun RealisticNotebookCover(
    meta: NotebookWithMeta,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nb = meta.notebook
    val swatch = coverSwatchById(nb.coverColorId)
    val ribbonColor = bookmarkColorById(nb.ribbonColorId)
    val palette = LocalJournalPalette.current

    Box(
        modifier = modifier
            .height(216.dp)
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Hanging ribbon bookmark tail peeking below bottom edge
        BookmarkRibbonTail(
            color = ribbonColor,
            width = 16.dp,
            height = 28.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 28.dp, y = 8.dp),
        )

        // Stacked ivory page edges visible on the right and bottom of the book
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 6.dp, top = 4.dp, bottom = 2.dp)
                .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp))
                .background(if (palette.isDark) Color(0xFFD9CDB8) else Color(0xFFF6EFE0))
                .border(
                    width = 1.dp,
                    color = Color(0xFFCBBBA0),
                    shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp),
                )
        )

        // Main hardcover surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 5.dp, bottom = 5.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 14.dp, bottomEnd = 14.dp),
                    ambientColor = palette.paperShadow,
                    spotColor = palette.paperShadow,
                )
                .clip(RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 14.dp, bottomEnd = 14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            swatch.cover.copy(alpha = 0.96f),
                            swatch.cover,
                            swatch.spine.copy(alpha = 0.92f),
                        )
                    )
                )
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Open ${nb.title}",
                    onClick = onClick,
                )
                .testTag("notebook_cover_${nb.id}")
                .drawBehind {
                    val w = size.width
                    val h = size.height

                    // Raised leather/cloth spine strip on left
                    val spineW = 18.dp.toPx()
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                swatch.spine,
                                swatch.cover.copy(alpha = 0.85f),
                                Color.Black.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.12f),
                            ),
                            startX = 0f,
                            endX = spineW + 4.dp.toPx(),
                        ),
                        size = Size(spineW + 4.dp.toPx(), h),
                    )

                    // Optional cover style decorations
                    when (nb.coverStyle) {
                        "vintage" -> {
                            drawRoundRect(
                                color = swatch.foil.copy(alpha = 0.48f),
                                topLeft = Offset(spineW + 10.dp.toPx(), 12.dp.toPx()),
                                size = Size(w - spineW - 20.dp.toPx(), h - 24.dp.toPx()),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                        "leather" -> {
                            drawRoundRect(
                                color = swatch.foil.copy(alpha = 0.36f),
                                topLeft = Offset(spineW + 8.dp.toPx(), 10.dp.toPx()),
                                size = Size(w - spineW - 16.dp.toPx(), h - 20.dp.toPx()),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)),
                                ),
                            )
                        }
                        "ribbon" -> {
                            // Vertical elastic band on right edge
                            drawRect(
                                color = ribbonColor.copy(alpha = 0.85f),
                                topLeft = Offset(w - 22.dp.toPx(), 0f),
                                size = Size(8.dp.toPx(), h),
                            )
                        }
                        else -> {
                            // Subtle linen weave hatch
                            val step = 7.dp.toPx()
                            var y = 0f
                            while (y < h) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.045f),
                                    start = Offset(spineW, y),
                                    end = Offset(w, y),
                                    strokeWidth = 0.8.dp.toPx(),
                                )
                                y += step
                            }
                        }
                    }

                    // Spine binding bands
                    val bandYs = listOf(h * 0.16f, h * 0.84f)
                    bandYs.forEach { by ->
                        drawLine(
                            color = swatch.foil.copy(alpha = 0.32f),
                            start = Offset(2.dp.toPx(), by),
                            end = Offset(spineW - 1.dp.toPx(), by),
                            strokeWidth = 1.2.dp.toPx(),
                        )
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 26.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Foil emblem medallion
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .border(1.dp, swatch.foil.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .background(swatch.foil.copy(alpha = 0.10f), RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = emblemIconById(nb.emblemId),
                        contentDescription = null,
                        tint = swatch.foil,
                        modifier = Modifier.size(20.dp),
                    )
                }

                // Title & subtitle in elegant serif
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = nb.title,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        lineHeight = 21.sp,
                        color = swatch.foil,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (nb.subtitle.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = nb.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = swatch.foil.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Page & bookmark count footer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${meta.pageCount} ${if (meta.pageCount == 1) "page" else "pages"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = swatch.foil.copy(alpha = 0.80f),
                    )
                    if (meta.bookmarkCount > 0) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = swatch.foil.copy(alpha = 0.80f),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "${meta.bookmarkCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = swatch.foil.copy(alpha = 0.80f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniNotebookPreview(
    title: String,
    coverColorId: String,
    coverStyle: String,
    ribbonColorId: String,
    emblemId: String,
    modifier: Modifier = Modifier,
) {
    val swatch = coverSwatchById(coverColorId)
    val ribbonColor = bookmarkColorById(ribbonColorId)

    Box(
        modifier = modifier
            .width(104.dp)
            .height(136.dp),
    ) {
        BookmarkRibbonTail(
            color = ribbonColor,
            width = 12.dp,
            height = 22.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 18.dp, y = 8.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 4.dp, top = 3.dp, end = 0.dp, bottom = 0.dp)
                .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                .background(Color(0xFFF6EFE0))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 3.dp, bottom = 3.dp)
                .shadow(4.dp, RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
                .background(swatch.cover)
                .drawBehind {
                    val spineW = 12.dp.toPx()
                    drawRect(
                        color = swatch.spine.copy(alpha = 0.7f),
                        size = Size(spineW, size.height),
                    )
                    if (coverStyle == "vintage") {
                        drawRoundRect(
                            color = swatch.foil.copy(alpha = 0.5f),
                            topLeft = Offset(spineW + 6.dp.toPx(), 8.dp.toPx()),
                            size = Size(size.width - spineW - 12.dp.toPx(), size.height - 16.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            style = Stroke(1.dp.toPx()),
                        )
                    } else if (coverStyle == "ribbon") {
                        drawRect(
                            color = ribbonColor,
                            topLeft = Offset(size.width - 14.dp.toPx(), 0f),
                            size = Size(6.dp.toPx(), size.height),
                        )
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = emblemIconById(emblemId),
                    contentDescription = null,
                    tint = swatch.foil,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title.ifBlank { "My Journal" },
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = swatch.foil,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
