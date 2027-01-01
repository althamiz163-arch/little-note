package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.json.JSONArray
import org.json.JSONObject

class LittleNotesRepository(
    private val notebookDao: NotebookDao,
    private val notePageDao: NotePageDao,
    private val stickyNoteDao: StickyNoteDao,
    private val bookmarkDao: BookmarkDao,
) {
    val allNotebooks: Flow<List<NotebookEntity>> = notebookDao.observeAllNotebooks()
    val allPages: Flow<List<NotePageEntity>> = notePageDao.observeAllPages()
    val allStickyNotes: Flow<List<StickyNoteEntity>> = stickyNoteDao.observeAllStickyNotes()
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeAllBookmarks()

    val notebooksWithMeta: Flow<List<NotebookWithMeta>> = combine(
        allNotebooks,
        allPages,
        allBookmarks,
        allStickyNotes,
    ) { notebooks, pages, bookmarks, stickies ->
        val pagesByNotebook = pages.groupBy { it.notebookId }
        val pageIdsByNotebook = pagesByNotebook.mapValues { entry -> entry.value.map { it.id }.toSet() }
        val bookmarksByNotebook = bookmarks.groupBy { it.notebookId }

        notebooks.map { nb ->
            val pIds = pageIdsByNotebook[nb.id].orEmpty()
            NotebookWithMeta(
                notebook = nb,
                pageCount = pagesByNotebook[nb.id]?.size ?: 0,
                bookmarkCount = bookmarksByNotebook[nb.id]?.size ?: 0,
                stickyCount = stickies.count { it.pageId in pIds },
            )
        }
    }

    val bookmarksWithDetails: Flow<List<BookmarkWithDetails>> = combine(
        allBookmarks,
        allNotebooks,
        allPages,
    ) { bookmarks, notebooks, pages ->
        val nbMap = notebooks.associateBy { it.id }
        val pageMap = pages.associateBy { it.id }
        bookmarks.mapNotNull { bm ->
            val nb = nbMap[bm.notebookId] ?: return@mapNotNull null
            val page = pageMap[bm.pageId] ?: return@mapNotNull null
            BookmarkWithDetails(
                bookmark = bm,
                notebookTitle = nb.title,
                notebookCoverColorId = nb.coverColorId,
                pageIndex = page.pageIndex,
                pageTitle = page.title.ifBlank { "Page ${page.pageIndex + 1}" },
                pageSnippet = page.content
                    .replace("**", "")
                    .replace("__", "")
                    .replace("*", "")
                    .lineSequence()
                    .map { it.trim() }
                    .firstOrNull { it.isNotEmpty() }
                    .orEmpty(),
            )
        }
    }

    fun observeNotebook(notebookId: Long): Flow<NotebookEntity?> =
        notebookDao.observeNotebookById(notebookId)

    fun observePages(notebookId: Long): Flow<List<NotePageEntity>> =
        notePageDao.observePagesForNotebook(notebookId)

    fun observePage(pageId: Long): Flow<NotePageEntity?> =
        notePageDao.observePageById(pageId)

    fun observeStickiesForPage(pageId: Long): Flow<List<StickyNoteEntity>> =
        stickyNoteDao.observeStickyNotesForPage(pageId)

    fun observeBookmarksForNotebook(notebookId: Long): Flow<List<BookmarkEntity>> =
        bookmarkDao.observeBookmarksForNotebook(notebookId)

    suspend fun ensureStarterDataIfEmpty() {
        if (notebookDao.getNotebookCount() > 0) return
        seedStarterNotebooks()
    }

    suspend fun seedStarterNotebooks() {
        val now = System.currentTimeMillis()
        val day = 86_400_000L

        // Notebook 1: Morning Pages
        val nb1 = notebookDao.insertNotebook(
            NotebookEntity(
                title = "Morning Pages",
                subtitle = "Quiet thoughts & gratitude",
                coverColorId = "sage",
                coverStyle = "linen",
                paperStyle = "ruled",
                ribbonColorId = "terracotta",
                emblemId = "leaf",
                sortOrder = 0,
                createdAt = now - day * 12,
                updatedAt = now - day,
            )
        )
        val p1a = notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb1,
                pageIndex = 0,
                title = "Slow Sunday Morning",
                content = "# Today's Intentions\nWarm coffee by the open window while the garden wakes up.\n\n• **Water** the rosemary and mint pots on the balcony\n• Finish reading *The Secret History* chapter six\n• Write a short postcard to Aunt Clara\n\n[x] Brew pour-over coffee\n[ ] Take a twenty-minute walk without headphones\n[ ] Sketch the eucalyptus branch in the vase",
                tabLabel = "Sun",
                tabColorId = "yellow",
                createdAt = now - day * 5,
                updatedAt = now - day,
            )
        )
        stickyNoteDao.insertSticky(
            StickyNoteEntity(
                pageId = p1a,
                text = "Buy cream envelopes\n& brass paperclips!",
                colorId = "yellow",
                posX = 0.52f,
                posY = 0.62f,
                widthDp = 152f,
                heightDp = 122f,
                rotationDeg = -2.8f,
                isPinned = false,
                style = "tape",
            )
        )
        bookmarkDao.insertBookmark(
            BookmarkEntity(
                notebookId = nb1,
                pageId = p1a,
                label = "Sunday Ritual",
                colorId = "terracotta",
                createdAt = now - day,
            )
        )

        val p1b = notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb1,
                pageIndex = 1,
                title = "Little Joys List",
                content = "Things that made this week feel warm and unhurried:\n\n• Rain tapping gently against the skylight on Tuesday\n• Fresh sourdough toast with honey and sea salt\n• Finding a pressed daisy tucked inside an old paperback\n• Golden light spilling across the wooden desk at 4 PM\n\n__Note to self:__ Keep noticing small ordinary wonders.",
                tabLabel = "Joys",
                tabColorId = "pink",
                createdAt = now - day * 3,
                updatedAt = now - day * 2,
            )
        )
        stickyNoteDao.insertSticky(
            StickyNoteEntity(
                pageId = p1b,
                text = "Quote to keep:\n\"Softness is a kind\nof quiet strength.\"",
                colorId = "pink",
                posX = 0.48f,
                posY = 0.60f,
                widthDp = 160f,
                heightDp = 126f,
                rotationDeg = 2.4f,
                isPinned = true,
                style = "clip",
            )
        )

        notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb1,
                pageIndex = 2,
                title = "Evening Unwind",
                content = "# Reflections\nA few quiet minutes before turning off the lamp.\n\n• What felt light today?\n• What can wait until tomorrow?\n• One person I appreciate right now:\n\nTomorrow starts fresh.",
                tabLabel = "Pm",
                tabColorId = "lavender",
                createdAt = now - day * 2,
                updatedAt = now - day * 2,
            )
        )

        // Notebook 2: Field Notes & Recipes
        val nb2 = notebookDao.insertNotebook(
            NotebookEntity(
                title = "Kitchen Table",
                subtitle = "Recipes & seasonal bakes",
                coverColorId = "terracotta",
                coverStyle = "vintage",
                paperStyle = "dotted",
                ribbonColorId = "gold",
                emblemId = "coffee",
                sortOrder = 1,
                createdAt = now - day * 20,
                updatedAt = now - day * 3,
            )
        )
        val p2a = notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb2,
                pageIndex = 0,
                title = "Lemon Honey Madeleines",
                content = "# Ingredients\n• **2** large eggs, room temp\n• 100g caster sugar + 1 tbsp wildflower honey\n• Zest of *one unwaxed lemon*\n• 115g melted salted butter, cooled\n• 110g flour + 1/2 tsp baking powder\n\n# Method\nRest the batter in the fridge for **one hour** for the classic hump. Bake at 190°C for 9–11 minutes until edges turn pale gold.",
                tabLabel = "Bake",
                tabColorId = "mint",
                createdAt = now - day * 10,
                updatedAt = now - day * 3,
            )
        )
        stickyNoteDao.insertSticky(
            StickyNoteEntity(
                pageId = p2a,
                text = "Add a pinch of\ncardamom next time!",
                colorId = "mint",
                posX = 0.50f,
                posY = 0.65f,
                widthDp = 154f,
                heightDp = 114f,
                rotationDeg = 3.1f,
                isPinned = false,
                style = "tape",
            )
        )
        bookmarkDao.insertBookmark(
            BookmarkEntity(
                notebookId = nb2,
                pageId = p2a,
                label = "Lemon Madeleines",
                colorId = "gold",
                createdAt = now - day * 3,
            )
        )
        notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb2,
                pageIndex = 1,
                title = "Farmers Market List",
                content = "# Saturday Morning\n[ ] Heirloom tomatoes & fresh basil\n[ ] Local blossom honey jar\n[ ] Brown butter croissants\n[ ] Peaches & rosemary sprigs\n[x] Chamomile tea tin",
                tabLabel = "List",
                tabColorId = "blue",
                createdAt = now - day * 4,
                updatedAt = now - day * 4,
            )
        )

        // Notebook 3: Travel Sketchbook
        val nb3 = notebookDao.insertNotebook(
            NotebookEntity(
                title = "Autumn Postcards",
                subtitle = "Places, trains & cafés",
                coverColorId = "slate",
                coverStyle = "leather",
                paperStyle = "grid",
                ribbonColorId = "gold",
                emblemId = "compass",
                sortOrder = 2,
                createdAt = now - day * 30,
                updatedAt = now - day * 6,
            )
        )
        val p3a = notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb3,
                pageIndex = 0,
                title = "Kyoto Bookshop Alley",
                content = "# Afternoon Stop\nFound a tiny cedar-framed bookshop tucked beside the canal.\n\n• Hand-stitched pocket notebooks in washi paper\n• Faint scent of *hinoki wood* and old ink\n• Bought two vintage botanical stamps for this journal\n\n__Address hint:__ Turn left past the stone bridge at sunset.",
                tabLabel = "Trip",
                tabColorId = "blue",
                createdAt = now - day * 6,
                updatedAt = now - day * 6,
            )
        )
        stickyNoteDao.insertSticky(
            StickyNoteEntity(
                pageId = p3a,
                text = "Return in spring\nfor cherry blossoms",
                colorId = "blue",
                posX = 0.50f,
                posY = 0.60f,
                widthDp = 152f,
                heightDp = 114f,
                rotationDeg = -2.2f,
                isPinned = false,
                style = "tape",
            )
        )

        // Notebook 4: Night Thoughts
        val nb4 = notebookDao.insertNotebook(
            NotebookEntity(
                title = "Idea Pocketbook",
                subtitle = "Stories, quotes & sketches",
                coverColorId = "plum",
                coverStyle = "ribbon",
                paperStyle = "blank",
                ribbonColorId = "rose",
                emblemId = "moon",
                sortOrder = 3,
                createdAt = now - day * 15,
                updatedAt = now - day * 7,
            )
        )
        notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb4,
                pageIndex = 0,
                title = "Chapter One Opening",
                content = "Every autumn the stationery shop at the corner of Elm Street hung a small brass bell above the door. No one ever seemed in a hurry once it rang.\n\n• **Setting:** Rainy October evening\n• **Mood:** Warm amber lamp light, cedar shelves\n• *Next beat:* She opens the linen parcel left on the counter.",
                tabLabel = "Story",
                tabColorId = "lavender",
                createdAt = now - day * 7,
                updatedAt = now - day * 7,
            )
        )

        // Notebook 5: Reading Log
        val nb5 = notebookDao.insertNotebook(
            NotebookEntity(
                title = "Reading Ledger",
                subtitle = "Books loved & borrowed",
                coverColorId = "ochre",
                coverStyle = "linen",
                paperStyle = "ruled",
                ribbonColorId = "sage",
                emblemId = "book",
                sortOrder = 4,
                createdAt = now - day * 18,
                updatedAt = now - day * 8,
            )
        )
        val p5a = notePageDao.insertPage(
            NotePageEntity(
                notebookId = nb5,
                pageIndex = 0,
                title = "Autumn Reading Stack",
                content = "# Currently Reading\n• *Piranesi* — Susanna Clarke\n• *Sweet Bean Paste* — Durian Sukegawa\n\n# Up Next\n[ ] *A Gentleman in Moscow*\n[ ] *The Stationery Shop*\n[x] *Before the Coffee Gets Cold*",
                tabLabel = "Read",
                tabColorId = "yellow",
                createdAt = now - day * 8,
                updatedAt = now - day * 8,
            )
        )
        bookmarkDao.insertBookmark(
            BookmarkEntity(
                notebookId = nb5,
                pageId = p5a,
                label = "Reading Stack",
                colorId = "sage",
                createdAt = now - day * 8,
            )
        )
    }

    suspend fun createNotebook(
        title: String,
        subtitle: String,
        coverColorId: String,
        coverStyle: String,
        paperStyle: String,
        ribbonColorId: String,
        emblemId: String,
    ): Long {
        val count = notebookDao.getNotebookCount()
        val now = System.currentTimeMillis()
        val nbId = notebookDao.insertNotebook(
            NotebookEntity(
                title = title.trim().ifBlank { "Untitled Journal" },
                subtitle = subtitle.trim(),
                coverColorId = coverColorId,
                coverStyle = coverStyle,
                paperStyle = paperStyle,
                ribbonColorId = ribbonColorId,
                emblemId = emblemId,
                sortOrder = count,
                createdAt = now,
                updatedAt = now,
            )
        )
        // Always start a fresh notebook with Page 1 ready to write
        notePageDao.insertPage(
            NotePageEntity(
                notebookId = nbId,
                pageIndex = 0,
                title = "",
                content = "",
                createdAt = now,
                updatedAt = now,
            )
        )
        return nbId
    }

    suspend fun updateNotebook(notebook: NotebookEntity) {
        notebookDao.updateNotebook(notebook.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNotebook(notebookId: Long) {
        notebookDao.deleteNotebookById(notebookId)
    }

    suspend fun addPage(notebookId: Long, title: String = "", tabLabel: String = "", tabColorId: String = ""): Long {
        val nextIndex = notePageDao.getMaxPageIndex(notebookId) + 1
        val now = System.currentTimeMillis()
        val pageId = notePageDao.insertPage(
            NotePageEntity(
                notebookId = notebookId,
                pageIndex = nextIndex,
                title = title,
                content = "",
                tabLabel = tabLabel,
                tabColorId = tabColorId,
                createdAt = now,
                updatedAt = now,
            )
        )
        notebookDao.touchNotebook(notebookId, now)
        return pageId
    }

    suspend fun updatePage(page: NotePageEntity) {
        val now = System.currentTimeMillis()
        notePageDao.updatePage(page.copy(updatedAt = now))
        notebookDao.touchNotebook(page.notebookId, now)
    }

    suspend fun deletePage(page: NotePageEntity) {
        notePageDao.deletePageById(page.id)
        val remaining = notePageDao.getPagesForNotebookOnce(page.notebookId)
        remaining.forEachIndexed { idx, item ->
            if (item.pageIndex != idx) {
                notePageDao.updatePage(item.copy(pageIndex = idx))
            }
        }
        if (remaining.isEmpty()) {
            addPage(page.notebookId)
        }
        notebookDao.touchNotebook(page.notebookId)
    }

    suspend fun addStickyNote(
        pageId: Long,
        text: String,
        colorId: String,
        style: String = "tape",
        rotationDeg: Float = ((-32..32).random() / 10f),
    ): Long {
        val now = System.currentTimeMillis()
        val posX = (0.14f + (0..38).random() / 100f).coerceIn(0.08f, 0.56f)
        val posY = (0.36f + (0..26).random() / 100f).coerceIn(0.20f, 0.66f)
        return stickyNoteDao.insertSticky(
            StickyNoteEntity(
                pageId = pageId,
                text = text,
                colorId = colorId,
                posX = posX,
                posY = posY,
                widthDp = 152f,
                heightDp = 126f,
                rotationDeg = rotationDeg,
                isPinned = style == "clip",
                style = style,
                createdAt = now,
                updatedAt = now,
            )
        )
    }

    suspend fun updateStickyNote(sticky: StickyNoteEntity) {
        stickyNoteDao.updateSticky(sticky.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteStickyNote(stickyId: Long) {
        stickyNoteDao.deleteStickyById(stickyId)
    }

    suspend fun toggleBookmark(notebookId: Long, pageId: Long, defaultLabel: String, colorId: String = "terracotta"): Boolean {
        val existing = bookmarkDao.getBookmarkForPageOnce(pageId)
        return if (existing != null) {
            bookmarkDao.deleteBookmarkById(existing.id)
            false
        } else {
            bookmarkDao.insertBookmark(
                BookmarkEntity(
                    notebookId = notebookId,
                    pageId = pageId,
                    label = defaultLabel.ifBlank { "Saved page" },
                    colorId = colorId,
                )
            )
            true
        }
    }

    suspend fun updateBookmark(bookmark: BookmarkEntity) {
        bookmarkDao.updateBookmark(bookmark)
    }

    suspend fun removeBookmark(bookmarkId: Long) {
        bookmarkDao.deleteBookmarkById(bookmarkId)
    }

    suspend fun exportToJson(): String {
        val root = JSONObject()
        root.put("app", "Little Notes")
        root.put("exportedAt", System.currentTimeMillis())

        val nbArray = JSONArray()
        notebookDao.getAllNotebooksOnce().forEach { nb ->
            nbArray.put(
                JSONObject().apply {
                    put("id", nb.id)
                    put("title", nb.title)
                    put("subtitle", nb.subtitle)
                    put("coverColorId", nb.coverColorId)
                    put("coverStyle", nb.coverStyle)
                    put("paperStyle", nb.paperStyle)
                    put("ribbonColorId", nb.ribbonColorId)
                    put("emblemId", nb.emblemId)
                }
            )
        }
        root.put("notebooks", nbArray)

        val pageArray = JSONArray()
        notePageDao.getAllPagesOnce().forEach { p ->
            pageArray.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("notebookId", p.notebookId)
                    put("pageIndex", p.pageIndex)
                    put("title", p.title)
                    put("content", p.content)
                    put("tabLabel", p.tabLabel)
                    put("tabColorId", p.tabColorId)
                }
            )
        }
        root.put("pages", pageArray)

        val stickyArray = JSONArray()
        stickyNoteDao.getAllStickyNotesOnce().forEach { s ->
            stickyArray.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("pageId", s.pageId)
                    put("text", s.text)
                    put("colorId", s.colorId)
                    put("posX", s.posX.toDouble())
                    put("posY", s.posY.toDouble())
                    put("widthDp", s.widthDp.toDouble())
                    put("heightDp", s.heightDp.toDouble())
                    put("rotationDeg", s.rotationDeg.toDouble())
                    put("isPinned", s.isPinned)
                    put("style", s.style)
                }
            )
        }
        root.put("stickyNotes", stickyArray)

        val bmArray = JSONArray()
        bookmarkDao.getAllBookmarksOnce().forEach { b ->
            bmArray.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("notebookId", b.notebookId)
                    put("pageId", b.pageId)
                    put("label", b.label)
                    put("colorId", b.colorId)
                }
            )
        }
        root.put("bookmarks", bmArray)

        return root.toString(2)
    }

    suspend fun clearAllData() {
        notebookDao.deleteAllNotebooks()
    }

    suspend fun resetWithStarterData() {
        notebookDao.deleteAllNotebooks()
        seedStarterNotebooks()
    }
}
