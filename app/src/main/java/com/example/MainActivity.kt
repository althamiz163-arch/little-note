package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.preferences.ThemeMode
import com.example.ui.LittleNotesViewModel
import com.example.ui.SearchHitType
import com.example.ui.bookmarks.BookmarksScreen
import com.example.ui.bookshelf.BookshelfScreen
import com.example.ui.editor.NoteEditorScreen
import com.example.ui.notebook.NotebookViewScreen
import com.example.ui.search.SearchScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.LittleNotesTheme
import com.example.ui.theme.LocalJournalPalette

private const val ROUTE_SHELF = "shelf"
private const val ROUTE_BOOKMARKS = "bookmarks"
private const val ROUTE_SEARCH = "search"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_NOTEBOOK = "notebook/{notebookId}/{pageIndex}"
private const val ROUTE_EDITOR = "editor/{notebookId}/{pageId}"

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TopDestinations = listOf(
    TopDestination(ROUTE_SHELF, R.string.nav_bookshelf, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_shelf"),
    TopDestination(ROUTE_BOOKMARKS, R.string.nav_bookmarks, Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "nav_bookmarks"),
    TopDestination(ROUTE_SEARCH, R.string.nav_search, Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    TopDestination(ROUTE_SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = AppContainer(application)
        setContent {
            val vm: LittleNotesViewModel = viewModel(
                factory = LittleNotesViewModel.Factory(container.repository, container.settingsRepository)
            )
            val settings by vm.userSettings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            LittleNotesTheme(darkTheme = darkTheme, fontScale = settings.fontScale) {
                LittleNotesRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun LittleNotesRoot(viewModel: LittleNotesViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopChrome = currentRoute in TopDestinations.map { it.route }

    val notebooks by viewModel.notebooksWithMeta.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarksWithDetails.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSeeded by viewModel.isSeeded.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val palette = LocalJournalPalette.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = palette.desk,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopChrome && !useRail) {
                    NavigationBar(
                        containerColor = palette.paperBright,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_SHELF) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = palette.inkSecondary,
                                    unselectedTextColor = palette.inkSecondary,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showTopChrome && useRail) {
                    NavigationRail(
                        containerColor = palette.paperBright,
                        windowInsets = WindowInsets.statusBars,
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_SHELF) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_SHELF,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() },
                    ) {
                        composable(ROUTE_SHELF) {
                            BookshelfScreen(
                                notebooks = notebooks,
                                defaultPaperStyle = settings.defaultPaperStyle,
                                isSeeded = isSeeded,
                                onOpenNotebook = { nbId ->
                                    navController.navigate("notebook/$nbId/0")
                                },
                                onOpenSearch = {
                                    navController.navigate(ROUTE_SEARCH) {
                                        popUpTo(ROUTE_SHELF) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onCreateNotebook = { title, subtitle, color, style, paper, ribbon, emblem ->
                                    viewModel.createNotebook(
                                        title, subtitle, color, style, paper, ribbon, emblem
                                    ) { newId ->
                                        navController.navigate("notebook/$newId/0")
                                    }
                                },
                                onUpdateNotebook = viewModel::updateNotebook,
                                onDeleteNotebook = viewModel::deleteNotebook,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                            )
                        }

                        composable(ROUTE_BOOKMARKS) {
                            BookmarksScreen(
                                bookmarks = bookmarks,
                                onOpenPage = { nbId, pageIdx ->
                                    navController.navigate("notebook/$nbId/$pageIdx")
                                },
                                onUpdateBookmark = viewModel::updateBookmark,
                                onRemoveBookmark = viewModel::removeBookmark,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                            )
                        }

                        composable(ROUTE_SEARCH) {
                            SearchScreen(
                                query = searchQuery,
                                results = searchResults,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSelectHit = { hit ->
                                    when (hit.type) {
                                        SearchHitType.NOTEBOOK -> navController.navigate("notebook/${hit.notebookId}/0")
                                        SearchHitType.PAGE, SearchHitType.STICKY -> {
                                            navController.navigate("notebook/${hit.notebookId}/${hit.pageIndex ?: 0}")
                                        }
                                    }
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                notebookCount = notebooks.size,
                                onThemeModeChange = viewModel::setThemeMode,
                                onFontScaleChange = viewModel::setFontScale,
                                onDefaultPaperChange = viewModel::setDefaultPaperStyle,
                                onEditorFontChange = viewModel::setEditorFont,
                                onExportJson = viewModel::exportAllData,
                                onRestoreStarterJournals = viewModel::restoreStarterJournals,
                                onClearAllData = viewModel::clearAllData,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                            )
                        }

                        composable(
                            route = ROUTE_NOTEBOOK,
                            arguments = listOf(
                                navArgument("notebookId") { type = NavType.LongType },
                                navArgument("pageIndex") { type = NavType.IntType },
                            ),
                        ) { entry ->
                            val nbId = entry.arguments?.getLong("notebookId") ?: return@composable
                            val pageIndex = entry.arguments?.getInt("pageIndex") ?: 0

                            val notebook by remember(nbId) { viewModel.observeNotebook(nbId) }
                                .collectAsStateWithLifecycle(initialValue = null)
                            val pages by remember(nbId) { viewModel.observePages(nbId) }
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            val allStickies by viewModel.observeAllStickies()
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            val nbBookmarks by remember(nbId) { viewModel.observeBookmarksForNotebook(nbId) }
                                .collectAsStateWithLifecycle(initialValue = emptyList())

                            NotebookViewScreen(
                                notebook = notebook,
                                pages = pages,
                                allStickies = allStickies,
                                bookmarks = nbBookmarks,
                                initialPageIndex = pageIndex,
                                editorFont = settings.editorFont,
                                onBack = { navController.popBackStack() },
                                onEditPage = { pId ->
                                    navController.navigate("editor/$nbId/$pId")
                                },
                                onAddPage = { onAdded ->
                                    viewModel.addPage(nbId, onAdded = onAdded)
                                },
                                onSavePage = viewModel::savePage,
                                onDeletePage = viewModel::deletePage,
                                onUpdateNotebook = viewModel::updateNotebook,
                                onDeleteNotebook = viewModel::deleteNotebook,
                                onAddSticky = viewModel::addStickyNote,
                                onUpdateSticky = viewModel::updateStickyNote,
                                onDeleteSticky = viewModel::deleteStickyNote,
                                onToggleBookmark = { pageId, label, colorId ->
                                    viewModel.toggleBookmark(nbId, pageId, label, colorId)
                                },
                            )
                        }

                        composable(
                            route = ROUTE_EDITOR,
                            arguments = listOf(
                                navArgument("notebookId") { type = NavType.LongType },
                                navArgument("pageId") { type = NavType.LongType },
                            ),
                        ) { entry ->
                            val nbId = entry.arguments?.getLong("notebookId") ?: return@composable
                            val pageId = entry.arguments?.getLong("pageId") ?: return@composable

                            val notebook by remember(nbId) { viewModel.observeNotebook(nbId) }
                                .collectAsStateWithLifecycle(initialValue = null)
                            val page by remember(pageId) { viewModel.observePage(pageId) }
                                .collectAsStateWithLifecycle(initialValue = null)

                            NoteEditorScreen(
                                page = page,
                                paperStyle = notebook?.paperStyle ?: "ruled",
                                notebookTitle = notebook?.title.orEmpty(),
                                editorFont = settings.editorFont,
                                onSavePage = viewModel::savePage,
                                onAddSticky = viewModel::addStickyNote,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
