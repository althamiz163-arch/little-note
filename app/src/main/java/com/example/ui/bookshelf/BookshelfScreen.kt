package com.example.ui.bookshelf

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.NotebookEntity
import com.example.data.local.NotebookWithMeta
import com.example.ui.components.DeskSurface
import com.example.ui.components.RealisticNotebookCover
import com.example.ui.components.WoodenShelfLedge
import com.example.ui.theme.LocalJournalPalette

@Composable
fun BookshelfScreen(
    notebooks: List<NotebookWithMeta>,
    defaultPaperStyle: String,
    isSeeded: Boolean,
    onOpenNotebook: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    onCreateNotebook: (
        title: String,
        subtitle: String,
        coverColorId: String,
        coverStyle: String,
        paperStyle: String,
        ribbonColorId: String,
        emblemId: String,
    ) -> Unit,
    onUpdateNotebook: (NotebookEntity) -> Unit,
    onDeleteNotebook: (Long, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJournalPalette.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingNotebook by remember { mutableStateOf<NotebookEntity?>(null) }
    var deletingNotebook by remember { mutableStateOf<NotebookEntity?>(null) }

    val totalPages = remember(notebooks) { notebooks.sumOf { it.pageCount } }
    val totalBookmarks = remember(notebooks) { notebooks.sumOf { it.bookmarkCount } }

    Box(modifier = modifier.fillMaxSize()) {
        DeskSurface {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> 4
                    maxWidth >= 560.dp -> 3
                    else -> 2
                }
                val rows = remember(notebooks, columns) { notebooks.chunked(columns) }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 112.dp),
                ) {
                    // Editorial sunlit desk banner header
                    item {
                        BookshelfHeaderBanner(
                            notebookCount = notebooks.size,
                            pageCount = totalPages,
                            bookmarkCount = totalBookmarks,
                            onSearchClick = onOpenSearch,
                        )
                    }

                    // Empty State when no notebooks remain
                    if (notebooks.isEmpty() && isSeeded) {
                        item {
                            EmptyShelfState(
                                onCreateFirst = { showCreateDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 28.dp),
                            )
                        }
                    } else {
                        // Wooden bookshelf rows
                        itemsIndexed(rows, key = { idx, row -> "shelf_${idx}_${row.firstOrNull()?.notebook?.id}" }) { rowIdx, rowItems ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically { it / 6 },
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = if (rowIdx == 0) 20.dp else 12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                                        verticalAlignment = Alignment.Bottom,
                                    ) {
                                        rowItems.forEach { meta ->
                                            var menuExpanded by remember { mutableStateOf(false) }
                                            Box(modifier = Modifier.weight(1f)) {
                                                RealisticNotebookCover(
                                                    meta = meta,
                                                    onClick = { onOpenNotebook(meta.notebook.id) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )

                                                // Subtle top-right overflow trigger (48dp touch target)
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(top = 0.dp, end = 2.dp),
                                                ) {
                                                    IconButton(
                                                        onClick = { menuExpanded = true },
                                                        modifier = Modifier.testTag("notebook_menu_${meta.notebook.id}"),
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.Black.copy(alpha = 0.24f)),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(
                                                                Icons.Outlined.MoreVert,
                                                                contentDescription = stringResource(R.string.cd_notebook_options),
                                                                tint = Color(0xFFFFF8EC),
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        }
                                                    }
                                                    DropdownMenu(
                                                        expanded = menuExpanded,
                                                        onDismissRequest = { menuExpanded = false },
                                                        containerColor = palette.paper,
                                                    ) {
                                                        DropdownMenuItem(
                                                            text = { Text("Rename & Customize") },
                                                            leadingIcon = {
                                                                Icon(Icons.Outlined.Edit, contentDescription = null)
                                                            },
                                                            onClick = {
                                                                menuExpanded = false
                                                                editingNotebook = meta.notebook
                                                            },
                                                            modifier = Modifier.testTag("menu_edit_${meta.notebook.id}"),
                                                        )
                                                        DropdownMenuItem(
                                                            text = {
                                                                Text(
                                                                    "Delete Journal",
                                                                    color = MaterialTheme.colorScheme.error,
                                                                )
                                                            },
                                                            leadingIcon = {
                                                                Icon(
                                                                    Icons.Outlined.DeleteOutline,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.error,
                                                                )
                                                            },
                                                            onClick = {
                                                                menuExpanded = false
                                                                deletingNotebook = meta.notebook
                                                            },
                                                            modifier = Modifier.testTag("menu_delete_${meta.notebook.id}"),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        // Fill empty slots so covers stay uniformly proportioned
                                        repeat(columns - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                    // Tactile wooden shelf ledge directly beneath books
                                    WoodenShelfLedge(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sealing-wax Terracotta Floating Add Button
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 18.dp)
                .testTag("fab_add_notebook"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.cd_add_notebook),
                modifier = Modifier.size(26.dp),
            )
        }
    }

    if (showCreateDialog) {
        NotebookEditorDialog(
            defaultPaperStyle = defaultPaperStyle,
            onDismiss = { showCreateDialog = false },
            onSave = { title, subtitle, coverColor, coverStyle, paperStyle, ribbonColor, emblem ->
                showCreateDialog = false
                onCreateNotebook(title, subtitle, coverColor, coverStyle, paperStyle, ribbonColor, emblem)
            },
        )
    }

    editingNotebook?.let { current ->
        NotebookEditorDialog(
            existingNotebook = current,
            defaultPaperStyle = current.paperStyle,
            onDismiss = { editingNotebook = null },
            onSave = { title, subtitle, coverColor, coverStyle, paperStyle, ribbonColor, emblem ->
                editingNotebook = null
                onUpdateNotebook(
                    current.copy(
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
                editingNotebook = null
                deletingNotebook = current
            },
        )
    }

    deletingNotebook?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingNotebook = null },
            containerColor = palette.paper,
            title = { Text("Delete \"${target.title}\"?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "All pages, sticky notes, and bookmarks inside this journal will be permanently removed.",
                    color = palette.inkSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingNotebook = null
                        onDeleteNotebook(target.id, target.title)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_notebook"),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingNotebook = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun BookshelfHeaderBanner(
    notebookCount: Int,
    pageCount: Int,
    bookmarkCount: Int,
    onSearchClick: () -> Unit,
) {
    val palette = LocalJournalPalette.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_desk_header_1798829651233)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, palette.hairline, RoundedCornerShape(22.dp)),
    ) {
        AsyncImage(
            model = R.drawable.img_desk_header_1798829651233,
            contentDescription = stringResource(R.string.cd_desk_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 7.8f),
        )
        // Warm scrim for high-contrast editorial serif title overlay
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = if (palette.isDark) {
                            listOf(Color(0xE81B1410), Color(0xBB1B1410), Color(0x661B1410))
                        } else {
                            listOf(Color(0xF0FAF4E8), Color(0xCCFAF4E8), Color(0x40FAF4E8))
                        }
                    )
                )
        )
        Column(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$notebookCount journals · $pageCount pages · $bookmarkCount saved",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
            // Paper-pill quick search trigger
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.paperBright.copy(alpha = 0.92f),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(48.dp)
                    .border(1.dp, palette.hairline, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onSearchClick)
                    .testTag("bookshelf_search_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = null,
                        tint = palette.inkTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Search journals & notes…",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkTertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyShelfState(
    onCreateFirst: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJournalPalette.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_journal_1798829652461)
    } else {
        null
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(palette.paper)
            .border(1.dp, palette.hairline, RoundedCornerShape(24.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = R.drawable.img_empty_journal_1798829652461,
            contentDescription = stringResource(R.string.cd_empty_shelf),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp)),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Your shelf is waiting",
            style = MaterialTheme.typography.headlineSmall,
            color = palette.inkPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Start a fresh journal for morning thoughts, recipes, reading notes, or quiet doodles.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onCreateFirst,
            modifier = Modifier.testTag("empty_create_notebook_button"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Create your first journal")
        }
    }
}
