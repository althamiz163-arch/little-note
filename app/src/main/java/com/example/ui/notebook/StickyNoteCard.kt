package com.example.ui.notebook

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.StickyNoteEntity
import com.example.ui.components.BrassPaperClip
import com.example.ui.components.WashiTapeStrip
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.StickyPalettes
import com.example.ui.theme.stickyPaletteById
import kotlin.math.roundToInt

@Composable
fun InteractiveStickyNote(
    sticky: StickyNoteEntity,
    containerWidthPx: Float,
    containerHeightPx: Float,
    onUpdate: (StickyNoteEntity) -> Unit,
    onTapEdit: (StickyNoteEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val palette = stickyPaletteById(sticky.colorId)

    var posX by remember(sticky.id) { mutableFloatStateOf(sticky.posX) }
    var posY by remember(sticky.id) { mutableFloatStateOf(sticky.posY) }
    var widthDp by remember(sticky.id) { mutableFloatStateOf(sticky.widthDp) }
    var heightDp by remember(sticky.id) { mutableFloatStateOf(sticky.heightDp) }

    // Sync from DB when not actively dragging
    LaunchedEffect(sticky.posX, sticky.posY, sticky.widthDp, sticky.heightDp) {
        posX = sticky.posX
        posY = sticky.posY
        widthDp = sticky.widthDp
        heightDp = sticky.heightDp
    }

    val widthPx = with(density) { widthDp.dp.toPx() }
    val heightPx = with(density) { heightDp.dp.toPx() }
    val maxX = (containerWidthPx - widthPx).coerceAtLeast(1f)
    val maxY = (containerHeightPx - heightPx).coerceAtLeast(1f)

    val offsetX = (posX * containerWidthPx).coerceIn(8f, maxX).roundToInt()
    val offsetY = (posY * containerHeightPx).coerceIn(8f, maxY).roundToInt()

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX, offsetY) }
            .rotate(sticky.rotationDeg)
            .width(widthDp.dp)
            .height(heightDp.dp)
            .testTag("sticky_note_${sticky.id}"),
    ) {
        // Real folded paper body
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
                .shadow(
                    elevation = if (sticky.isPinned) 5.dp else 7.dp,
                    shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
                    ambientColor = Color(0x442C1E10),
                    spotColor = Color(0x442C1E10),
                )
                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp, bottomStart = 4.dp, bottomEnd = 18.dp))
                .background(palette.background)
                .pointerInput(sticky.id, sticky.isPinned, containerWidthPx, containerHeightPx) {
                    if (!sticky.isPinned && containerWidthPx > 1f && containerHeightPx > 1f) {
                        detectDragGestures(
                            onDragEnd = {
                                onUpdate(
                                    sticky.copy(
                                        posX = posX.coerceIn(0f, 0.92f),
                                        posY = posY.coerceIn(0f, 0.92f),
                                    )
                                )
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val nextPxX = (posX * containerWidthPx + dragAmount.x).coerceIn(8f, maxX)
                                val nextPxY = (posY * containerHeightPx + dragAmount.y).coerceIn(8f, maxY)
                                posX = nextPxX / containerWidthPx
                                posY = nextPxY / containerHeightPx
                            },
                        )
                    }
                }
                .clickable { onTapEdit(sticky) },
        ) {
            // Subtle bottom-right curled dog-ear fold
            Canvas(modifier = Modifier.fillMaxSize()) {
                val curl = 18.dp.toPx()
                val foldPath = Path().apply {
                    moveTo(size.width - curl, size.height)
                    lineTo(size.width, size.height - curl)
                    lineTo(size.width - curl, size.height - curl)
                    close()
                }
                drawPath(foldPath, color = palette.fold)
                // Soft hairline shadow along fold edge
                drawLine(
                    color = Color.Black.copy(alpha = 0.09f),
                    start = Offset(size.width - curl, size.height),
                    end = Offset(size.width, size.height - curl),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
            ) {
                Text(
                    text = sticky.text.ifBlank { "Tap to write…" },
                    fontFamily = CaveatFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    color = if (sticky.text.isBlank()) palette.ink.copy(alpha = 0.45f) else palette.ink,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Pin indicator dot if locked
            if (sticky.isPinned) {
                Icon(
                    imageVector = Icons.Filled.PushPin,
                    contentDescription = "Pinned",
                    tint = palette.ink.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(13.dp),
                )
            }

            // Resize handle on bottom-right corner
            if (!sticky.isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(34.dp)
                        .pointerInput(sticky.id) {
                            detectDragGestures(
                                onDragEnd = {
                                    onUpdate(sticky.copy(widthDp = widthDp, heightDp = heightDp))
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val dw = with(density) { dragAmount.x.toDp().value }
                                    val dh = with(density) { dragAmount.y.toDp().value }
                                    widthDp = (widthDp + dw).coerceIn(108f, 260f)
                                    heightDp = (heightDp + dh).coerceIn(92f, 250f)
                                },
                            )
                        },
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInFull,
                        contentDescription = "Resize sticky note",
                        tint = palette.ink.copy(alpha = 0.35f),
                        modifier = Modifier
                            .padding(5.dp)
                            .size(12.dp),
                    )
                }
            }
        }

        // Top stationery attachment detail: Washi tape, Brass Paperclip, or Pushpin
        when (sticky.style) {
            "clip" -> BrassPaperClip(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp),
            )
            "tape" -> WashiTapeStrip(
                color = palette.tape,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 0.dp)
                    .rotate(-1.5f),
            )
            else -> Unit
        }
    }
}

@Composable
fun StickyNoteEditorDialog(
    existing: StickyNoteEntity? = null,
    onDismiss: () -> Unit,
    onSave: (text: String, colorId: String, style: String, isPinned: Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val palette = LocalJournalPalette.current
    var text by remember { mutableStateOf(existing?.text.orEmpty()) }
    var colorId by remember { mutableStateOf(existing?.colorId ?: "yellow") }
    var style by remember { mutableStateOf(existing?.style ?: "tape") }
    var isPinned by remember { mutableStateOf(existing?.isPinned ?: false) }

    val activeSwatch = stickyPaletteById(colorId)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(24.dp),
            color = palette.paper,
            tonalElevation = 6.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (existing == null) "New Sticky Note" else "Edit Sticky Note",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary,
                    )
                    if (onDelete != null) {
                        TextButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_sticky_button"),
                        ) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Remove", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Pastel paper text input preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(activeSwatch.background)
                        .border(1.dp, activeSwatch.fold, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= 220) text = it },
                        placeholder = {
                            Text(
                                "Jot a quick thought, quote, or reminder…",
                                color = activeSwatch.ink.copy(alpha = 0.5f),
                                fontFamily = CaveatFontFamily,
                                fontSize = 20.sp,
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = CaveatFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            color = activeSwatch.ink,
                        ),
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sticky_text_input"),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text("Paper Color", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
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
                                .clickable { colorId = swatch.id }
                                .testTag("sticky_color_${swatch.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatch.background)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.inkPrimary else swatch.fold,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = swatch.label,
                                        tint = swatch.ink,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Fastener", style = MaterialTheme.typography.labelLarge, color = palette.inkSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("tape" to "Washi Tape", "clip" to "Paper Clip", "plain" to "Plain").forEach { (id, label) ->
                        FilterChip(
                            selected = style == id,
                            onClick = { style = id },
                            label = { Text(label) },
                            modifier = Modifier.testTag("sticky_style_$id"),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = null,
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Pin to page", style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                            Text("Locks position so you can't bump it", style = MaterialTheme.typography.bodySmall, color = palette.inkTertiary)
                        }
                    }
                    Switch(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it },
                        modifier = Modifier.testTag("sticky_pin_switch"),
                    )
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onSave(text.trim(), colorId, style, isPinned) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sticky_save_button"),
                    ) {
                        Text(if (existing == null) "Stick" else "Save")
                    }
                }
            }
        }
    }
}
