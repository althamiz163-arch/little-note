package com.example.ui.bookmarks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.BookmarkEntity
import com.example.data.local.BookmarkWithDetails
import com.example.ui.components.BookmarkRibbonTail
import com.example.ui.components.DeskSurface
import com.example.ui.theme.BookmarkColors
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.bookmarkColorById
import com.example.ui.theme.coverSwatchById

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkWithDetails>,
    onOpenPage: (notebookId: Long, pageIndex: Int) -> Unit,
    onUpdateBookmark: (BookmarkEntity) -> Unit,
    onRemoveBookmark: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJournalPalette.current
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }

    DeskSurface(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                    Text(
                        text = "Bookmarks",
                        style = MaterialTheme.typography.displaySmall,
                        color = palette.inkPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (bookmarks.isEmpty()) {
                            "Tuck silk ribbons into pages you want to revisit"
                        } else {
                            "${bookmarks.size} saved ${if (bookmarks.size == 1) "page" else "pages"} across your shelf"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                    )
                }
            }

            if (bookmarks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 36.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(palette.paper)
                            .border(1.dp, palette.hairline, RoundedCornerShape(22.dp))
                            .padding(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Bookmarks,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No ribbons yet",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.inkPrimary,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Open any journal and tap the bookmark icon in the top corner to save your place.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(bookmarks, key = { it.bookmark.id }) { item ->
                    val ribbonColor = bookmarkColorById(item.bookmark.colorId)
                    val coverSwatch = coverSwatchById(item.notebookCoverColorId)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.paper,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenPage(item.bookmark.notebookId, item.pageIndex) }
                            .testTag("bookmark_card_${item.bookmark.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 0.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            BookmarkRibbonTail(
                                color = ribbonColor,
                                width = 22.dp,
                                height = 44.dp,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 14.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(coverSwatch.cover)
                                    )
                                    Text(
                                        text = "${item.notebookTitle} · Page ${item.pageIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.bookmark.label.ifBlank { item.pageTitle },
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.pageSnippet.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = item.pageSnippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkTertiary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Row(modifier = Modifier.padding(top = 6.dp)) {
                                IconButton(
                                    onClick = { editingBookmark = item.bookmark },
                                    modifier = Modifier.testTag("bookmark_edit_${item.bookmark.id}"),
                                ) {
                                    Icon(
                                        Icons.Outlined.Edit,
                                        contentDescription = "Edit bookmark ribbon",
                                        tint = palette.inkSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveBookmark(item.bookmark.id) },
                                    modifier = Modifier.testTag("bookmark_remove_${item.bookmark.id}"),
                                ) {
                                    Icon(
                                        Icons.Outlined.BookmarkRemove,
                                        contentDescription = "Remove bookmark",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingBookmark?.let { current ->
        EditBookmarkRibbonDialog(
            bookmark = current,
            onDismiss = { editingBookmark = null },
            onSave = { label, colorId ->
                editingBookmark = null
                onUpdateBookmark(current.copy(label = label, colorId = colorId))
            },
        )
    }
}

@Composable
private fun EditBookmarkRibbonDialog(
    bookmark: BookmarkEntity,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    val palette = LocalJournalPalette.current
    var label by remember { mutableStateOf(bookmark.label) }
    var colorId by remember { mutableStateOf(bookmark.colorId) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.paper,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Edit Ribbon", style = MaterialTheme.typography.headlineSmall, color = palette.inkPrimary)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { if (it.length <= 36) label = it },
                    label = { Text("Label") },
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
                    BookmarkColors.forEach { (id, color) ->
                        val selected = id == colorId
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { colorId = id },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.inkPrimary else palette.hairline,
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
