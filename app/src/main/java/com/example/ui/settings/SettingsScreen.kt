package com.example.ui.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserSettings
import com.example.ui.bookshelf.PaperStyles
import com.example.ui.components.DeskSurface
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    notebookCount: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onDefaultPaperChange: (String) -> Unit,
    onEditorFontChange: (String) -> Unit,
    onExportJson: (onReady: (String) -> Unit) -> Unit,
    onRestoreStarterJournals: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJournalPalette.current
    val context = LocalContext.current

    var showClearConfirm by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }

    DeskSurface(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.displaySmall,
                        color = palette.inkPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Paper, ink, and local storage preferences",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                    )
                }
            }

            // Appearance Card
            item {
                SettingsCard(title = "Desk Lighting") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val icon = when (mode) {
                                ThemeMode.LIGHT -> Icons.Outlined.LightMode
                                ThemeMode.DARK -> Icons.Outlined.DarkMode
                                ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                            }
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_mode_${mode.id}"),
                            )
                        }
                    }
                }
            }

            // Typography & Font Scale Card
            item {
                SettingsCard(title = "Writing Typography") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = settings.editorFont == "serif",
                            onClick = { onEditorFontChange("serif") },
                            leadingIcon = { Icon(Icons.Outlined.FontDownload, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Classic Serif") },
                            modifier = Modifier.testTag("editor_font_serif"),
                        )
                        FilterChip(
                            selected = settings.editorFont == "sans",
                            onClick = { onEditorFontChange("sans") },
                            label = { Text("Clean Sans") },
                            modifier = Modifier.testTag("editor_font_sans"),
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Text Size", style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                        Text(
                            text = "${(settings.fontScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = settings.fontScale,
                        onValueChange = onFontScaleChange,
                        valueRange = 0.85f..1.35f,
                        steps = 9,
                        modifier = Modifier.testTag("font_scale_slider"),
                    )

                    // Live paper sample preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.paperAged)
                            .border(1.dp, palette.ruleLine, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                    ) {
                        Text(
                            text = "Warm tea, open window, and a fresh cream page waiting for today's notes.",
                            fontFamily = if (settings.editorFont == "serif") LoraFontFamily else PlusJakartaSansFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = (15.5f * settings.fontScale).sp,
                            lineHeight = (24f * settings.fontScale).sp,
                            color = palette.inkPrimary,
                        )
                    }
                }
            }

            // Default Paper Style
            item {
                SettingsCard(title = "Default Paper for New Journals") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PaperStyles.forEach { (id, label) ->
                            FilterChip(
                                selected = settings.defaultPaperStyle == id,
                                onClick = { onDefaultPaperChange(id) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("default_paper_$id"),
                            )
                        }
                    }
                }
            }

            // Data Management Card
            item {
                SettingsCard(title = "Data & Backup") {
                    Text(
                        text = "Currently storing $notebookCount ${if (notebookCount == 1) "journal" else "journals"} offline on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            onExportJson { json ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Little Notes Backup")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Export Little Notes Backup"))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_export_button"),
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Journals as JSON")
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showRestoreConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_restore_button"),
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Reset to Sample Journals")
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = palette.hairline)
                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_button"),
                    ) {
                        Icon(
                            Icons.Outlined.DeleteForever,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Delete All Journals", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Offline Privacy Badge
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        Icons.Outlined.OfflinePin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "100% offline · Private Room storage on device",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkTertiary,
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = palette.paper,
            title = { Text("Delete all journals?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "This permanently removes every notebook, page, sticky note, and bookmark on this device.",
                    color = palette.inkSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            containerColor = palette.paper,
            title = { Text("Reset to sample journals?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "Replaces current journals with the starter Little Notes collection.",
                    color = palette.inkSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreConfirm = false
                        onRestoreStarterJournals()
                    },
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val palette = LocalJournalPalette.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.paper,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.hairline, RoundedCornerShape(20.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
