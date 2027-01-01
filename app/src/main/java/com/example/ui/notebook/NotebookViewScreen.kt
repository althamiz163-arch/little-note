package com.example.ui.notebook

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.NotePageEntity
import com.example.data.local.NotebookEntity
import com.example.data.local.StickyNoteEntity
import com.example.ui.bookshelf.NotebookEditorDialog
import com.example.ui.components.BookmarkRibbonTail
import com.example.ui.components.DeskSurface
import com.example.ui.components.PaperPageSurface
import com.example.ui.components.toggleCheckboxInContent
import com.example.ui.theme.BookmarkColors
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StickyPalettes
import com.example.ui.theme.bookmarkColorById
import com.example.ui.theme.coverSwatchById
import com.example.ui.theme.stickyPaletteById
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun NotebookViewScreen(
    notebook: NotebookEntity?,
    pages: List<NotePageEntity>,
    allStickies: List<StickyNoteEntity>,
    bookmarks: List<BookmarkEntity>,
    initialPageIndex: Int,
    editorFont: String,
    onBack: () -> Unit,
    onEditPage: (Long) -> Unit,
    onAddPage: (onAdded: (Long) -> Unit) -> Unit,
    onSavePage: (NotePageEntity) -> Unit,
    onDeletePage: (NotePageEntity) -> Unit,
    onUpdateNotebook: (NotebookEntity) -> Unit,
    onDeleteNotebook: (Long, String) -> Unit,
    onAddSticky: (pageId: Long, text: String, colorId: String, style: String) -> Unit,
    onUpdateSticky: (StickyNoteEntity) -> Unit,
    onDeleteSticky: (Long) -> Unit,
    onToggleBookmark: (pageId: Long, label: String, colorId: String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val palette = LocalJournalPalette.current
    val fontScale = LocalFontScale.current
    val scope = rememberCoroutineScope()

    if (notebook == null) {
        DeskSurface {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Opening journal…", style = MaterialTheme.typography.headlineSmall, color = palette.inkSecondary)
            }
        }
        return
    }

    val coverSwatch = coverSwatchById(notebook.coverColorId)
    val safeInitial = initialPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { pages.size.coerceAtLeast(1) })

    LaunchedEffect(initialPageIndex, pages.size) {
        val target = initialPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        if (pages.isNotEmpty() && pagerState.currentPage != target && initialPageIndex > 0) {
            pagerState.scrollToPage(target)
        }
    }

    val currentPage = pages.getOrNull(pagerState.currentPage)
    val currentBookmark = currentPage?.let { cp -> bookmarks.firstOrNull { it.pageId == cp.id } }

    var showNewStickyDialog by remember { mutableStateOf(false) }
    var editingSticky by remember { mutableStateOf<StickyNoteEntity?>(null) }
    var showTabDialog by remember { mutableStateOf(false) }
    var showNotebookMenu by remember { mutableStateOf(false) }
    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showDeletePageConfirm by remember { mutableStateOf(false) }
    var showDeleteNotebookConfirm by remember { mutableStateOf(false) }
    var pendingNavigateToNewPage by remember { mutableStateOf(false) }

    LaunchedEffect(pages.size, pendingNavigateToNewPage) {
        if (pendingNavigateToNewPage && pages.isNotEmpty()) {
            pendingNavigateToNewPage = false
            pagerState.animateScrollToPage(pages.lastIndex)
        }
    }

    DeskSurface {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar framed over desk surface
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("notebook_back_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.inkPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notebook.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${notebook.paperStyle.replaceFirstChar { it.uppercase() }} paper · ${pages.size} ${if (pages.size == 1) "page" else "pages"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary,
                    )
                }
                // Quick bookmark toggle
                IconButton(
                    onClick = {
                        currentPage?.let { p ->
                            onToggleBookmark(
                                p.id,
                                p.title.ifBlank { "Page ${p.pageIndex + 1}" },
                                notebook.ribbonColorId,
                            )
                        }
                    },
                    modifier = Modifier.testTag("notebook_bookmark_toggle"),
                ) {
                    Icon(
                        imageVector = if (currentBookmark != null) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark_toggle),
                        tint = if (currentBookmark != null) {
                            bookmarkColorById(currentBookmark.colorId)
                        } else {
                            palette.inkPrimary
                        },
                    )
                }
                Box {
                    IconButton(
                        onClick = { showNotebookMenu = true },
                        modifier = Modifier.testTag("notebook_view_menu"),
                    ) {
                        Icon(
                            Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.cd_notebook_options),
                            tint = palette.inkPrimary,
                        )
                    }
                    DropdownMenu(
                        expanded = showNotebookMenu,
                        onDismissRequest = { showNotebookMenu = false },
                        containerColor = palette.paper,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Customize Cover & Paper") },
                            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                            onClick = {
                                showNotebookMenu = false
                                showCustomizeDialog = true
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Page Index Tab") },
                            leadingIcon = { Icon(Icons.Outlined.Label, contentDescription = null) },
                            onClick = {
                                showNotebookMenu = false
                                showTabDialog = true
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete This Page", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                showNotebookMenu = false
                                showDeletePageConfirm = true
                            },
                        )
                    }
                }
            }

            // Open physical journal frame + sticky index tabs peeking on right edge
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 8.dp),
            ) {
                // Hardcover back board border framing the open pages
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 26.dp)
                        .shadow(10.dp, RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 16.dp, bottomEnd = 16.dp))
                        .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 16.dp, bottomEnd = 16.dp))
                        .background(coverSwatch.spine)
                        .padding(start = 6.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                ) {
                    // Underlying stacked ivory paper depth edge
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                            .background(palette.paperAged)
                            .padding(end = 4.dp, bottom = 2.dp),
                    ) {
                        if (pages.isNotEmpty()) {
                            HorizontalPager(
                                state = pagerState,
                                beyondViewportPageCount = 1,
                                modifier = Modifier.fillMaxSize(),
                            ) { idx ->
                                val page = pages[idx]
                                val pageStickies = remember(allStickies, page.id) {
                                    allStickies.filter { it.pageId == page.id }
                                }
                                val pageBookmark = remember(bookmarks, page.id) {
                                    bookmarks.firstOrNull { it.pageId == page.id }
                                }
                                val pageOffset = (pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction

                                // Realistic 3D page-turn transform anchored at the left spine
                                OpenJournalPageCard(
                                    page = page,
                                    totalPages = pages.size,
                                    paperStyle = notebook.paperStyle,
                                    editorFont = editorFont,
                                    fontScale = fontScale,
                                    stickies = pageStickies,
                                    bookmark = pageBookmark,
                                    onTapWrite = { onEditPage(page.id) },
                                    onToggleChecklist = { lineIdx ->
                                        val updated = toggleCheckboxInContent(page.content, lineIdx)
                                        onSavePage(page.copy(content = updated))
                                    },
                                    onUpdateSticky = onUpdateSticky,
                                    onEditSticky = { editingSticky = it },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            cameraDistance = 18f * density
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                                            if (pageOffset < 0f) {
                                                // Turning page out to the left
                                                rotationY = (pageOffset * 28f).coerceIn(-35f, 0f)
                                                alpha = 1f - absOffset * 0.25f
                                            } else {
                                                // Underneath page revealing smoothly
                                                scaleX = 1f - absOffset * 0.04f
                                                scaleY = 1f - absOffset * 0.03f
                                                alpha = 1f - absOffset * 0.2f
                                            }
                                        },
                                )
                            }
                        }
                    }
                }

                // Colorful sticky-note index tabs peeking along right edge of journal
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 28.dp)
                        .fillMaxHeight(0.75f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    pages.forEachIndexed { idx, p ->
                        val isActive = idx == pagerState.currentPage
                        val tabSwatch = if (p.tabColorId.isNotBlank()) {
                            stickyPaletteById(p.tabColorId)
                        } else {
                            StickyPalettes[idx % StickyPalettes.size]
                        }
                        val tabText = p.tabLabel.ifBlank { "${idx + 1}" }.take(5)
                        Box(
                            modifier = Modifier
                                .width(if (isActive) 38.dp else 30.dp)
                                .height(48.dp)
                                .shadow(if (isActive) 4.dp else 2.dp, RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                                .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                                .background(tabSwatch.background.copy(alpha = if (isActive) 1f else 0.85f))
                                .border(
                                    width = if (isActive) 1.dp else 0.5.dp,
                                    color = tabSwatch.fold,
                                    shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                                )
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                                .testTag("page_tab_$idx"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tabText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                color = tabSwatch.ink,
                                maxLines = 1,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }

            // Bottom stationery action dock
            Surface(
                color = palette.paperBright,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Page stepper
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (pagerState.currentPage > 0) {
                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                }
                            },
                            enabled = pagerState.currentPage > 0,
                            modifier = Modifier.testTag("prev_page_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Previous page")
                        }
                        Text(
                            text = "${(pagerState.currentPage + 1).coerceAtMost(pages.size.coerceAtLeast(1))} / ${pages.size.coerceAtLeast(1)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.inkSecondary,
                        )
                        IconButton(
                            onClick = {
                                if (pagerState.currentPage < pages.lastIndex) {
                                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                                }
                            },
                            enabled = pagerState.currentPage < pages.lastIndex,
                            modifier = Modifier.testTag("next_page_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Next page")
                        }
                    }

                    // Primary tactile tools
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showNewStickyDialog = true },
                            enabled = currentPage != null,
                            modifier = Modifier.testTag("add_sticky_button"),
                        ) {
                            Icon(
                                Icons.Outlined.StickyNote2,
                                contentDescription = stringResource(R.string.cd_add_sticky),
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        IconButton(
                            onClick = {
                                pendingNavigateToNewPage = true
                                onAddPage {}
                            },
                            modifier = Modifier.testTag("add_page_button"),
                        ) {
                            Icon(
                                Icons.Outlined.NoteAdd,
                                contentDescription = stringResource(R.string.cd_add_page),
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Button(
                            onClick = { currentPage?.let { onEditPage(it.id) } },
                            enabled = currentPage != null,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("write_page_button"),
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Write")
                        }
                    }
                }
            }
        }
    }

    if (showNewStickyDialog && currentPage != null) {
        StickyNoteEditorDialog(
            onDismiss = { showNewStickyDialog = false },
            onSave = { text, colorId, style, _ ->
                showNewStickyDialog = false
                onAddSticky(currentPage.id, text, colorId, style)
            },
        )
    }

    editingSticky?.let { target ->
        StickyNoteEditorDialog(
            existing = target,
            onDismiss = { editingSticky = null },
            onSave = { text, colorId, style, isPinned ->
                editingSticky = null
                onUpdateSticky(
                    target.copy(
                        text = text,
                        colorId = colorId,
                        style = style,
                        isPinned = isPinned,
                    )
                )
            },
            onDelete = {
                editingSticky = null
                onDeleteSticky(target.id)
            },
        )
    }

    if (showTabDialog && currentPage != null) {
        PageTabLabelDialog(
            currentLabel = currentPage.tabLabel,
            currentColorId = currentPage.tabColorId.ifBlank { "yellow" },
            onDismiss = { showTabDialog = false },
            onSave = { label, color ->
                showTabDialog = false
                onSavePage(currentPage.copy(tabLabel = label, tabColorId = color))
            },
        )
    }

    if (showCustomizeDialog) {
        NotebookEditorDialog(
            existingNotebook = notebook,
            defaultPaperStyle = notebook.paperStyle,
            onDismiss = { showCustomizeDialog = false },
            onSave = { title, subtitle, coverColor, coverStyle, paperStyle, ribbonColor, emblem ->
                showCustomizeDialog = false
                onUpdateNotebook(
                    notebook.copy(
                        title = title,
                        subtitle = subtitle,
                        coverColorId = coverColor,
                        coverStyle = coverStyle,
                        paperStyle = paperStyle,
                        ribbonColorId = ribbonColor,
                        emblemId = emblem,
                    )
                )
            },
            onDelete = {
                showCustomizeDialog = false
                showDeleteNotebookConfirm = true
            },
        )
    }

    if (showDeletePageConfirm && currentPage != null) {
        AlertDialog(
            onDismissRequest = { showDeletePageConfirm = false },
            containerColor = palette.paper,
            title = { Text("Remove this page?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("This page and its sticky notes will be removed.", color = palette.inkSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeletePageConfirm = false
                        onDeletePage(currentPage)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePageConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showDeleteNotebookConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteNotebookConfirm = false },
            containerColor = palette.paper,
            title = { Text("Delete \"${notebook.title}\"?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("All pages, sticky notes, and bookmarks inside will be permanently deleted.", color = palette.inkSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteNotebookConfirm = false
                        onDeleteNotebook(notebook.id, notebook.title)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteNotebookConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun OpenJournalPageCard(
    page: NotePageEntity,
    totalPages: Int,
    paperStyle: String,
    editorFont: String,
    fontScale: Float,
    stickies: List<StickyNoteEntity>,
    bookmark: BookmarkEntity?,
    onTapWrite: () -> Unit,
    onToggleChecklist: (Int) -> Unit,
    onUpdateSticky: (StickyNoteEntity) -> Unit,
    onEditSticky: (StickyNoteEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJournalPalette.current
    val density = LocalDensity.current

    PaperPageSurface(
        paperStyle = paperStyle,
        showGutterShadow = true,
        lineSpacingDp = 28.dp,
        topContentOffsetDp = 76.dp,
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 10.dp, bottomEnd = 10.dp)),
    ) {
        // Optional bookmark ribbon peeking down from the top edge
        AnimatedVisibility(
            visible = bookmark != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 26.dp),
        ) {
            BookmarkRibbonTail(
                color = bookmarkColorById(bookmark?.colorId ?: "terracotta"),
                width = 22.dp,
                height = 46.dp,
            )
        }

        // Scrollable note content + interactive checkboxes
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerW = with(density) { maxWidth.toPx() }
            val containerH = with(density) { maxHeight.toPx() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onTapWrite)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = if (paperStyle == "ruled") 50.dp else 22.dp,
                        end = 22.dp,
                        top = 24.dp,
                        bottom = 72.dp,
                    ),
            ) {
                if (page.title.isNotBlank()) {
                    Text(
                        text = page.title,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (23f * fontScale).sp,
                        lineHeight = (29f * fontScale).sp,
                        color = palette.inkPrimary,
                        modifier = Modifier.padding(end = 36.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                }

                if (page.content.isBlank() && page.title.isBlank()) {
                    Spacer(Modifier.height(36.dp))
                    Text(
                        text = "A fresh blank page awaits…",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = (18f * fontScale).sp,
                        color = palette.inkTertiary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap anywhere to start writing, or stick a pastel note to remember something small.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkTertiary,
                    )
                } else {
                    FormattedPageContent(
                        content = page.content,
                        useSerif = editorFont == "serif",
                        fontScale = fontScale,
                        onToggleChecklist = onToggleChecklist,
                    )
                }
            }

            // Bottom page number footer
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = page.tabLabel.takeIf { it.isNotBlank() }?.let { "§ $it" }.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkTertiary,
                )
                Text(
                    text = "— ${page.pageIndex + 1} of $totalPages —",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 12.sp,
                    color = palette.inkTertiary,
                )
            }

            // Interactive draggable sticky notes floating directly over the page
            stickies.forEach { sticky ->
                InteractiveStickyNote(
                    sticky = sticky,
                    containerWidthPx = containerW,
                    containerHeightPx = containerH,
                    onUpdate = onUpdateSticky,
                    onTapEdit = onEditSticky,
                )
            }
        }
    }
}

@Composable
private fun FormattedPageContent(
    content: String,
    useSerif: Boolean,
    fontScale: Float,
    onToggleChecklist: (Int) -> Unit,
) {
    val palette = LocalJournalPalette.current
    val bodyFont = if (useSerif) LoraFontFamily else PlusJakartaSansFontFamily
    val lines = remember(content) { content.split("\n") }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        lines.forEachIndexed { idx, line ->
            when {
                line.startsWith("# ") -> {
                    Text(
                        text = parseInlineRichText(line.removePrefix("# ")),
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (18.5f * fontScale).sp,
                        lineHeight = (26f * fontScale).sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                    )
                }
                line.startsWith("[x] ") || line.startsWith("[X] ") -> {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToggleChecklist(idx) }
                            .padding(vertical = 2.dp),
                    ) {
                        Icon(
                            Icons.Outlined.CheckBox,
                            contentDescription = "Completed task, tap to uncheck",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .padding(top = 3.dp, end = 8.dp)
                                .size(19.dp),
                        )
                        Text(
                            text = parseInlineRichText(line.drop(4)),
                            fontFamily = bodyFont,
                            fontSize = (15.5f * fontScale).sp,
                            lineHeight = (24f * fontScale).sp,
                            color = palette.inkTertiary,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                }
                line.startsWith("[ ] ") -> {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToggleChecklist(idx) }
                            .padding(vertical = 2.dp),
                    ) {
                        Icon(
                            Icons.Outlined.CheckBoxOutlineBlank,
                            contentDescription = "Task, tap to check off",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 3.dp, end = 8.dp)
                                .size(19.dp),
                        )
                        Text(
                            text = parseInlineRichText(line.drop(4)),
                            fontFamily = bodyFont,
                            fontSize = (15.5f * fontScale).sp,
                            lineHeight = (24f * fontScale).sp,
                            color = palette.inkPrimary,
                        )
                    }
                }
                line.startsWith("• ") || line.startsWith("- ") -> {
                    Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = (16f * fontScale).sp,
                            modifier = Modifier.padding(end = 8.dp, start = 4.dp),
                        )
                        Text(
                            text = parseInlineRichText(line.drop(2)),
                            fontFamily = bodyFont,
                            fontSize = (15.5f * fontScale).sp,
                            lineHeight = (25f * fontScale).sp,
                            color = palette.inkPrimary,
                        )
                    }
                }
                line.isBlank() -> {
                    Spacer(Modifier.height(10.dp))
                }
                else -> {
                    Text(
                        text = parseInlineRichText(line),
                        fontFamily = bodyFont,
                        fontSize = (15.5f * fontScale).sp,
                        lineHeight = (26f * fontScale).sp,
                        color = palette.inkPrimary,
                    )
                }
            }
        }
    }
}

private fun parseInlineRichText(input: String) = buildAnnotatedString {
    var i = 0
    while (i < input.length) {
        when {
            input.startsWith("**", i) -> {
                val close = input.indexOf("**", i + 2)
                if (close > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(input.substring(i + 2, close))
                    }
                    i = close + 2
                } else {
                    append(input[i]); i++
                }
            }
            input.startsWith("__", i) -> {
                val close = input.indexOf("__", i + 2)
                if (close > i + 2) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                        append(input.substring(i + 2, close))
                    }
                    i = close + 2
                } else {
                    append(input[i]); i++
                }
            }
            input[i] == '*' -> {
                val close = input.indexOf('*', i + 1)
                if (close > i + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(input.substring(i + 1, close))
                    }
                    i = close + 1
                } else {
                    append(input[i]); i++
                }
            }
            else -> {
                append(input[i]); i++
            }
        }
    }
}

@Composable
private fun PageTabLabelDialog(
    currentLabel: String,
    currentColorId: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    val palette = LocalJournalPalette.current
    var label by remember { mutableStateOf(currentLabel) }
    var colorId by remember { mutableStateOf(currentColorId) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.paper,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Page Edge Tab", style = MaterialTheme.typography.headlineSmall, color = palette.inkPrimary)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { if (it.length <= 10) label = it },
                    label = { Text("Short label (e.g. Sun, Trip)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StickyPalettes.forEach { swatch ->
                        val selected = swatch.id == colorId
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { colorId = swatch.id },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatch.background)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.inkPrimary else swatch.fold,
                                        shape = CircleShape,
                                    ),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(onClick = { onSave(label.trim(), colorId) }, modifier = Modifier.weight(1f)) { Text("Save") }
                }
            }
        }
    }
}
