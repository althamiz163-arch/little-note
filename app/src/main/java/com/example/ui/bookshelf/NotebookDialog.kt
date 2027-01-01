package com.example.ui.bookshelf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.NotebookEntity
import com.example.ui.components.MiniNotebookPreview
import com.example.ui.components.NotebookEmblems
import com.example.ui.components.emblemIconById
import com.example.ui.theme.BookmarkColors
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.NotebookCoverSwatches

private val CoverStyles = listOf(
    "linen" to "Linen",
    "vintage" to "Vintage",
    "leather" to "Stitched",
    "ribbon" to "Band",
)

val PaperStyles = listOf(
    "ruled" to "Ruled",
    "dotted" to "Dotted",
    "grid" to "Grid",
    "blank" to "Blank",
)

@Composable
fun NotebookEditorDialog(
    existingNotebook: NotebookEntity? = null,
    defaultPaperStyle: String = "ruled",
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitle: String,
        coverColorId: String,
        coverStyle: String,
        paperStyle: String,
        ribbonColorId: String,
        emblemId: String,
    ) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val palette = LocalJournalPalette.current
    var title by remember { mutableStateOf(existingNotebook?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(existingNotebook?.subtitle.orEmpty()) }
    var coverColorId by remember { mutableStateOf(existingNotebook?.coverColorId ?: "sage") }
    var coverStyle by remember { mutableStateOf(existingNotebook?.coverStyle ?: "linen") }
    var paperStyle by remember { mutableStateOf(existingNotebook?.paperStyle ?: defaultPaperStyle) }
    var ribbonColorId by remember { mutableStateOf(existingNotebook?.ribbonColorId ?: "terracotta") }
    var emblemId by remember { mutableStateOf(existingNotebook?.emblemId ?: "leaf") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp)),
            color = palette.paper,
            tonalElevation = 6.dp,
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (existingNotebook == null) "New Journal" else "Customize Journal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary,
                    )
                    if (onDelete != null) {
                        TextButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_notebook_button"),
                        ) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Live cover preview beside inputs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiniNotebookPreview(
                        title = title,
                        coverColorId = coverColorId,
                        coverStyle = coverStyle,
                        ribbonColorId = ribbonColorId,
                        emblemId = emblemId,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { if (it.length <= 40) title = it },
                            label = { Text("Title") },
                            placeholder = { Text("Morning Pages") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notebook_title_input"),
                        )
                        OutlinedTextField(
                            value = subtitle,
                            onValueChange = { if (it.length <= 50) subtitle = it },
                            label = { Text("Subtitle") },
                            placeholder = { Text("Optional note") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notebook_subtitle_input"),
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text("Cover Cloth", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NotebookCoverSwatches.forEach { swatch ->
                        val selected = swatch.id == coverColorId
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { coverColorId = swatch.id }
                                .testTag("cover_color_${swatch.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatch.cover)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else palette.hairline,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = "${swatch.label} selected",
                                        tint = swatch.foil,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Binding Style", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CoverStyles.forEach { (id, label) ->
                        FilterChip(
                            selected = coverStyle == id,
                            onClick = { coverStyle = id },
                            label = { Text(label) },
                            modifier = Modifier.testTag("cover_style_$id"),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Paper Style", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PaperStyles.forEach { (id, label) ->
                        FilterChip(
                            selected = paperStyle == id,
                            onClick = { paperStyle = id },
                            label = { Text(label) },
                            modifier = Modifier.testTag("paper_style_$id"),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Foil Emblem", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    NotebookEmblems.forEach { (id, label) ->
                        val selected = emblemId == id
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { emblemId = id }
                                .testTag("emblem_$id"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer else palette.paperAged
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else palette.paperAged,
                                        shape = RoundedCornerShape(10.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = emblemIconById(id),
                                    contentDescription = label,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else palette.inkSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Ribbon Color", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BookmarkColors.forEach { (id, color) ->
                        val selected = ribbonColorId == id
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { ribbonColorId = id }
                                .testTag("ribbon_$id"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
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

                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notebook_dialog_cancel"),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onSave(
                                title.trim().ifBlank { "Untitled Journal" },
                                subtitle.trim(),
                                coverColorId,
                                coverStyle,
                                paperStyle,
                                ribbonColorId,
                                emblemId,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notebook_dialog_save"),
                    ) {
                        Text(if (existingNotebook == null) "Create" else "Save")
                    }
                }
            }
        }
    }
}
