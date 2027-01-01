package com.example.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.SearchHit
import com.example.ui.SearchHitType
import com.example.ui.components.DeskSurface
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.LocalJournalPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.coverSwatchById
import com.example.ui.theme.stickyPaletteById

@Composable
fun SearchScreen(
    query: String,
    results: List<SearchHit>,
    onQueryChange: (String) -> Unit,
    onSelectHit: (SearchHit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJournalPalette.current

    DeskSurface(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "Index Search",
                style = MaterialTheme.typography.displaySmall,
                color = palette.inkPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Find a journal, page, or sticky note…") },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.inkTertiary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.paperBright,
                    unfocusedContainerColor = palette.paper,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = palette.hairline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
            )

            Spacer(Modifier.height(14.dp))

            if (query.isBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(palette.paper)
                        .border(1.dp, palette.hairline, RoundedCornerShape(22.dp))
                        .padding(26.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            tint = palette.inkTertiary,
                            modifier = Modifier.size(38.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Flip straight to any memory",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.inkPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Search across notebook covers, page titles, written entries, and pastel sticky notes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No notes matching \"$query\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkSecondary,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(results, key = { it.id }) { hit ->
                        val coverSwatch = coverSwatchById(hit.coverColorId)
                        val isSticky = hit.type == SearchHitType.STICKY
                        val stickySwatch = hit.stickyColorId?.let { stickyPaletteById(it) }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = stickySwatch?.background ?: palette.paper,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, stickySwatch?.fold ?: palette.hairline, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectHit(hit) }
                                .testTag("search_hit_${hit.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (hit.type) {
                                                SearchHitType.NOTEBOOK -> coverSwatch.cover
                                                SearchHitType.PAGE -> palette.paperAged
                                                SearchHitType.STICKY -> stickySwatch?.fold ?: palette.paperAged
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = when (hit.type) {
                                            SearchHitType.NOTEBOOK -> Icons.Outlined.MenuBook
                                            SearchHitType.PAGE -> Icons.Outlined.Description
                                            SearchHitType.STICKY -> Icons.Outlined.StickyNote2
                                        },
                                        contentDescription = null,
                                        tint = when (hit.type) {
                                            SearchHitType.NOTEBOOK -> coverSwatch.foil
                                            SearchHitType.PAGE -> MaterialTheme.colorScheme.primary
                                            SearchHitType.STICKY -> stickySwatch?.ink ?: palette.inkPrimary
                                        },
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hit.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = stickySwatch?.ink?.copy(alpha = 0.7f) ?: palette.inkSecondary,
                                    )
                                    Text(
                                        text = hit.title,
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = stickySwatch?.ink ?: palette.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (hit.snippet.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = hit.snippet,
                                            fontFamily = if (isSticky) CaveatFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = stickySwatch?.ink?.copy(alpha = 0.85f) ?: palette.inkTertiary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
