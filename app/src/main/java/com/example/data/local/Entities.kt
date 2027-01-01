package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "notebooks")
data class NotebookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subtitle: String = "",
    val coverColorId: String = "sage",
    val coverStyle: String = "linen",
    val paperStyle: String = "ruled",
    val ribbonColorId: String = "terracotta",
    val emblemId: String = "leaf",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "note_pages",
    foreignKeys = [
        ForeignKey(
            entity = NotebookEntity::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("notebookId")],
)
data class NotePageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val notebookId: Long,
    val pageIndex: Int,
    val title: String = "",
    val content: String = "",
    val tabLabel: String = "",
    val tabColorId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sticky_notes",
    foreignKeys = [
        ForeignKey(
            entity = NotePageEntity::class,
            parentColumns = ["id"],
            childColumns = ["pageId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("pageId")],
)
data class StickyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val pageId: Long,
    val text: String = "",
    val colorId: String = "yellow",
    val posX: Float = 0.50f,
    val posY: Float = 0.52f,
    val widthDp: Float = 152f,
    val heightDp: Float = 128f,
    val rotationDeg: Float = -2.2f,
    val isPinned: Boolean = false,
    val style: String = "tape",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = NotebookEntity::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = NotePageEntity::class,
            parentColumns = ["id"],
            childColumns = ["pageId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("notebookId"), Index(value = ["pageId"], unique = true)],
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val notebookId: Long,
    val pageId: Long,
    val label: String = "",
    val colorId: String = "terracotta",
    val createdAt: Long = System.currentTimeMillis(),
)

data class NotebookWithMeta(
    val notebook: NotebookEntity,
    val pageCount: Int,
    val bookmarkCount: Int,
    val stickyCount: Int,
)

data class BookmarkWithDetails(
    val bookmark: BookmarkEntity,
    val notebookTitle: String,
    val notebookCoverColorId: String,
    val pageIndex: Int,
    val pageTitle: String,
    val pageSnippet: String,
)
