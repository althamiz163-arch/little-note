package com.example.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatUnderlined
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.NotePageEntity
import com.example.ui.components.JournalMarkdownTransformation
import com.example.ui.components.PaperPageSurface
import com.example.ui.components.applyWrapFormatting
import com.example.ui.components.insertBulletNewlineIfNeeded
import com.example.ui.components.toggleLinePrefix
import com.example.ui.notebook.StickyNoteEditorDialog
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay

@Composable
fun NoteEditorScreen(
    page: NotePageEntity?,
    paperStyle: String,
    notebookTitle: String,
    editorFont: String,
    onSavePage: (NotePageEntity) -> Unit,
    onAddSticky: (pageId: Long, text: String, colorId: String, style: String) -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalJournalPalette.current
    val fontScale = LocalFontScale.current

    if (page == null) {
        PaperPageSurface(paperStyle = paperStyle, modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading page…", style = MaterialTheme.typography.headlineSmall, color = palette.inkSecondary)
            }
        }
        return
    }

    var title by remember(page.id) { mutableStateOf(page.title) }
    var bodyValue by remember(page.id) { mutableStateOf(TextFieldValue(page.content)) }
    var hasDirtyChanges by remember(page.id) { mutableStateOf(false) }
    var saveStatusText by remember(page.id) { mutableStateOf("Saved") }
    var showStickyDialog by remember { mutableStateOf(false) }

    val latestPage by rememberUpdatedState(page)
    val latestTitle by rememberUpdatedState(title)
    val latestBody by rememberUpdatedState(bodyValue.text)
    val latestDirty by rememberUpdatedState(hasDirtyChanges)

    // Auto-save with gentle debounce — no Save button required!
    LaunchedEffect(title, bodyValue.text) {
        if (title != page.title || bodyValue.text != page.content) {
            hasDirtyChanges = true
            saveStatusText = "Saving…"
            delay(400)
            onSavePage(latestPage.copy(title = latestTitle, content = latestBody))
            hasDirtyChanges = false
            saveStatusText = "Saved"
        }
    }

    // Flush unsaved edits immediately when leaving the editor
    DisposableEffect(page.id) {
        onDispose {
            if (latestDirty || latestTitle != latestPage.title || latestBody != latestPage.content) {
                onSavePage(latestPage.copy(title = latestTitle, content = latestBody))
            }
        }
    }

    val handleExit: () -> Unit = {
        if (latestTitle != latestPage.title || latestBody != latestPage.content) {
            onSavePage(latestPage.copy(title = latestTitle, content = latestBody))
        }
        onBack()
    }

    BackHandler(onBack = handleExit)

    val wordCount = remember(bodyValue.text) {
        bodyValue.text
            .replace("**", "")
            .replace("__", "")
            .replace("*", "")
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }

    val bodyFontFamily = if (editorFont == "serif") LoraFontFamily else PlusJakartaSansFontFamily
    val accentPrimary = MaterialTheme.colorScheme.primary
    val transformation = remember(palette.inkTertiary, accentPrimary, fontScale) {
        JournalMarkdownTransformation(
            markerColor = palette.inkTertiary.copy(alpha = 0.42f),
            accentColor = accentPrimary,
            doneColor = palette.inkTertiary,
            headingSizeSp = 20f * fontScale,
        )
    }

    PaperPageSurface(
        paperStyle = paperStyle,
        showGutterShadow = false,
        lineSpacingDp = 28.dp,
        topContentOffsetDp = 128.dp,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // Minimal distraction-free top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = handleExit,
                    modifier = Modifier.testTag("editor_back_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.inkPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$notebookTitle · Page ${page.pageIndex + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.inkSecondary,
                        maxLines = 1,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (saveStatusText == "Saved") {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    }
                                )
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "$saveStatusText · $wordCount ${if (wordCount == 1) "word" else "words"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkTertiary,
                            modifier = Modifier.testTag("editor_save_status"),
                        )
                    }
                }
                IconButton(
                    onClick = { showStickyDialog = true },
                    modifier = Modifier.testTag("editor_add_sticky_button"),
                ) {
                    Icon(
                        Icons.Outlined.StickyNote2,
                        contentDescription = stringResource(R.string.cd_add_sticky),
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }

            HorizontalDivider(color = palette.hairline.copy(alpha = 0.6f))

            // Distraction-free scrolling writing surface
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = if (paperStyle == "ruled") 50.dp else 24.dp,
                        end = 24.dp,
                        top = 20.dp,
                        bottom = 28.dp,
                    ),
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (26f * fontScale).sp,
                        lineHeight = (32f * fontScale).sp,
                        color = palette.inkPrimary,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = false,
                    maxLines = 3,
                    decorationBox = { inner ->
                        Box {
                            if (title.isEmpty()) {
                                Text(
                                    text = "Page title",
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = (26f * fontScale).sp,
                                    color = palette.inkTertiary.copy(alpha = 0.6f),
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input"),
                )

                Spacer(Modifier.height(14.dp))

                BasicTextField(
                    value = bodyValue,
                    onValueChange = { incoming ->
                        bodyValue = insertBulletNewlineIfNeeded(bodyValue.text, incoming)
                    },
                    textStyle = TextStyle(
                        fontFamily = bodyFontFamily,
                        fontSize = (16.5f * fontScale).sp,
                        lineHeight = (28f * fontScale).sp,
                        color = palette.inkPrimary,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = transformation,
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (bodyValue.text.isEmpty()) {
                                Text(
                                    text = "Begin writing your thoughts here…\nUse the pen bar below for bold, italic, headings, bullets, or checklists.",
                                    fontFamily = bodyFontFamily,
                                    fontSize = (16f * fontScale).sp,
                                    lineHeight = (27f * fontScale).sp,
                                    color = palette.inkTertiary.copy(alpha = 0.6f),
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp)
                        .testTag("editor_body_input"),
                )
            }

            // Floating stationery formatting toolbar right above the keyboard
            Surface(
                color = palette.paperBright,
                tonalElevation = 3.dp,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(width = 0.5.dp, color = palette.hairline),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { bodyValue = applyWrapFormatting(bodyValue, "**") },
                        modifier = Modifier.testTag("fmt_bold"),
                    ) {
                        Icon(Icons.Outlined.FormatBold, contentDescription = "Bold", tint = palette.inkPrimary)
                    }
                    IconButton(
                        onClick = { bodyValue = applyWrapFormatting(bodyValue, "*") },
                        modifier = Modifier.testTag("fmt_italic"),
                    ) {
                        Icon(Icons.Outlined.FormatItalic, contentDescription = "Italic", tint = palette.inkPrimary)
                    }
                    IconButton(
                        onClick = { bodyValue = applyWrapFormatting(bodyValue, "__") },
                        modifier = Modifier.testTag("fmt_underline"),
                    ) {
                        Icon(Icons.Outlined.FormatUnderlined, contentDescription = "Underline", tint = palette.inkPrimary)
                    }
                    IconButton(
                        onClick = { bodyValue = toggleLinePrefix(bodyValue, "# ") },
                        modifier = Modifier.testTag("fmt_heading"),
                    ) {
                        Icon(Icons.Outlined.Title, contentDescription = "Heading", tint = palette.inkPrimary)
                    }
                    IconButton(
                        onClick = { bodyValue = toggleLinePrefix(bodyValue, "• ") },
                        modifier = Modifier.testTag("fmt_bullet"),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.FormatListBulleted, contentDescription = "Bullet list", tint = palette.inkPrimary)
                    }
                    IconButton(
                        onClick = { bodyValue = toggleLinePrefix(bodyValue, "[ ] ") },
                        modifier = Modifier.testTag("fmt_checklist"),
                    ) {
                        Icon(Icons.Outlined.CheckBox, contentDescription = "Checklist item", tint = palette.inkPrimary)
                    }
                }
            }
        }
    }

    if (showStickyDialog) {
        StickyNoteEditorDialog(
            onDismiss = { showStickyDialog = false },
            onSave = { text, colorId, style, _ ->
                showStickyDialog = false
                onAddSticky(page.id, text, colorId, style)
            },
        )
    }
}
