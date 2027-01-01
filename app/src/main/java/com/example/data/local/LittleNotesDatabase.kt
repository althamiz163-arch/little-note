package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NotebookEntity::class,
        NotePageEntity::class,
        StickyNoteEntity::class,
        BookmarkEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LittleNotesDatabase : RoomDatabase() {
    abstract fun notebookDao(): NotebookDao
    abstract fun notePageDao(): NotePageDao
    abstract fun stickyNoteDao(): StickyNoteDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: LittleNotesDatabase? = null

        fun getInstance(context: Context): LittleNotesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LittleNotesDatabase::class.java,
                    "little_notes.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
