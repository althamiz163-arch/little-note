package com.example

import android.app.Application
import com.example.data.local.LittleNotesDatabase
import com.example.data.local.LittleNotesRepository
import com.example.data.preferences.SettingsRepository

class AppContainer(application: Application) {
    val database: LittleNotesDatabase by lazy { LittleNotesDatabase.getInstance(application) }
    val repository: LittleNotesRepository by lazy {
        LittleNotesRepository(
            notebookDao = database.notebookDao(),
            notePageDao = database.notePageDao(),
            stickyNoteDao = database.stickyNoteDao(),
            bookmarkDao = database.bookmarkDao(),
        )
    }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(application) }
}
