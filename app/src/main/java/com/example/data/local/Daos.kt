package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {
    @Query("SELECT * FROM notebooks ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeAllNotebooks(): Flow<List<NotebookEntity>>

    @Query("SELECT * FROM notebooks ORDER BY sortOrder ASC, updatedAt DESC")
    suspend fun getAllNotebooksOnce(): List<NotebookEntity>

    @Query("SELECT * FROM notebooks WHERE id = :notebookId")
    fun observeNotebookById(notebookId: Long): Flow<NotebookEntity?>

    @Query("SELECT * FROM notebooks WHERE id = :notebookId")
    suspend fun getNotebookByIdOnce(notebookId: Long): NotebookEntity?

    @Query("SELECT COUNT(*) FROM notebooks")
    suspend fun getNotebookCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotebook(notebook: NotebookEntity): Long

    @Update
    suspend fun updateNotebook(notebook: NotebookEntity)

    @Delete
    suspend fun deleteNotebook(notebook: NotebookEntity)

    @Query("DELETE FROM notebooks WHERE id = :notebookId")
    suspend fun deleteNotebookById(notebookId: Long)

    @Query("DELETE FROM notebooks")
    suspend fun deleteAllNotebooks()

    @Query("UPDATE notebooks SET updatedAt = :timestamp WHERE id = :notebookId")
    suspend fun touchNotebook(notebookId: Long, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface NotePageDao {
    @Query("SELECT * FROM note_pages WHERE notebookId = :notebookId ORDER BY pageIndex ASC")
    fun observePagesForNotebook(notebookId: Long): Flow<List<NotePageEntity>>

    @Query("SELECT * FROM note_pages ORDER BY notebookId ASC, pageIndex ASC")
    fun observeAllPages(): Flow<List<NotePageEntity>>

    @Query("SELECT * FROM note_pages ORDER BY notebookId ASC, pageIndex ASC")
    suspend fun getAllPagesOnce(): List<NotePageEntity>

    @Query("SELECT * FROM note_pages WHERE id = :pageId")
    fun observePageById(pageId: Long): Flow<NotePageEntity?>

    @Query("SELECT * FROM note_pages WHERE id = :pageId")
    suspend fun getPageByIdOnce(pageId: Long): NotePageEntity?

    @Query("SELECT * FROM note_pages WHERE notebookId = :notebookId ORDER BY pageIndex ASC")
    suspend fun getPagesForNotebookOnce(notebookId: Long): List<NotePageEntity>

    @Query("SELECT COALESCE(MAX(pageIndex), -1) FROM note_pages WHERE notebookId = :notebookId")
    suspend fun getMaxPageIndex(notebookId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPage(page: NotePageEntity): Long

    @Update
    suspend fun updatePage(page: NotePageEntity)

    @Query("DELETE FROM note_pages WHERE id = :pageId")
    suspend fun deletePageById(pageId: Long)
}

@Dao
interface StickyNoteDao {
    @Query("SELECT * FROM sticky_notes WHERE pageId = :pageId ORDER BY createdAt ASC")
    fun observeStickyNotesForPage(pageId: Long): Flow<List<StickyNoteEntity>>

    @Query("SELECT * FROM sticky_notes ORDER BY createdAt ASC")
    fun observeAllStickyNotes(): Flow<List<StickyNoteEntity>>

    @Query("SELECT * FROM sticky_notes ORDER BY createdAt ASC")
    suspend fun getAllStickyNotesOnce(): List<StickyNoteEntity>

    @Query("SELECT * FROM sticky_notes WHERE id = :stickyId")
    suspend fun getStickyByIdOnce(stickyId: Long): StickyNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSticky(sticky: StickyNoteEntity): Long

    @Update
    suspend fun updateSticky(sticky: StickyNoteEntity)

    @Query("DELETE FROM sticky_notes WHERE id = :stickyId")
    suspend fun deleteStickyById(stickyId: Long)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Query("SELECT * FROM bookmarks WHERE notebookId = :notebookId ORDER BY createdAt DESC")
    fun observeBookmarksForNotebook(notebookId: Long): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE pageId = :pageId LIMIT 1")
    fun observeBookmarkForPage(pageId: Long): Flow<BookmarkEntity?>

    @Query("SELECT * FROM bookmarks WHERE pageId = :pageId LIMIT 1")
    suspend fun getBookmarkForPageOnce(pageId: Long): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Update
    suspend fun updateBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE pageId = :pageId")
    suspend fun deleteBookmarkByPageId(pageId: Long)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmarkById(bookmarkId: Long)
}
