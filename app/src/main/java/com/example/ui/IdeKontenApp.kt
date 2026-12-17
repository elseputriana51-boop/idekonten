package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ai.ViralIdeaAiService
import com.example.data.local.ContentIdeaEntity
import com.example.data.model.ContentStage
import com.example.data.model.PresetType
import com.example.data.model.ThemeMode
import com.example.ui.screens.CreatorToolsScreen
import com.example.ui.screens.IdeaBankScreen
import com.example.ui.screens.IdeaEditorScreen
import com.example.ui.screens.InspirationScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.theme.IdeKontenTheme
import kotlinx.coroutines.launch

private object AppRoutes {
    const val BANK_IDE = "bank_ide"
    const val RACIK_IDE = "racik_ide"
    const val JADWAL = "jadwal"
    const val RUANG = "ruang"
    const val EDITOR_BASE = "editor"
    const val EDITOR_PATTERN = "editor?ideaId={ideaId}"

    fun editorRoute(ideaId: Long? = null): String =
        if (ideaId != null && ideaId > 0L) "$EDITOR_BASE?ideaId=$ideaId" else EDITOR_BASE
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = AppRoutes.BANK_IDE,
        label = "Bank Ide",
        selectedIcon = Icons.Rounded.FolderCopy,
        unselectedIcon = Icons.Outlined.FolderCopy,
        testTag = "nav_bank_ide"
    ),
    TopLevelDestination(
        route = AppRoutes.RACIK_IDE,
        label = "Racik Ide",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_racik_ide"
    ),
    TopLevelDestination(
        route = AppRoutes.JADWAL,
        label = "Jadwal",
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_jadwal"
    ),
    TopLevelDestination(
        route = AppRoutes.RUANG,
        label = "Ruang",
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_ruang"
    )
)

@Composable
fun IdeKontenApp(
    viewModel: CreatorViewModel,
    aiService: ViralIdeaAiService = remember { ViralIdeaAiService() }
) {
    val aiViewModel: AiIdeaViewModel = viewModel(
        factory = remember(aiService) { AiIdeaViewModelFactory(aiService) }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()

    val systemDark = isSystemInDarkTheme()
    val isDarkActive = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    IdeKontenTheme(darkTheme = isDarkActive) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val isTopLevelRoute = topLevelDestinations.any { it.route == currentRoute }

        var pendingPrefill by remember { mutableStateOf<EditorPrefill?>(null) }
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current

        fun showMessage(msg: String) {
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }

        fun copyTextToClipboard(text: String, feedbackMessage: String) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("IdeKonten", text))
            showMessage(feedbackMessage)
        }

        fun openNewEditor(prefill: EditorPrefill? = null) {
            pendingPrefill = prefill
            navController.navigate(AppRoutes.editorRoute())
        }

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (isTopLevelRoute && !useNavigationRail) {
                        NavigationBar {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (isTopLevelRoute && (currentRoute == AppRoutes.BANK_IDE || currentRoute == AppRoutes.JADWAL)) {
                        ExtendedFloatingActionButton(
                            onClick = { openNewEditor(null) },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Tulis Ide") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_create_idea")
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevelRoute && useNavigationRail) {
                        NavigationRail(
                            header = {
                                FloatingActionButton(
                                    onClick = { openNewEditor(null) },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .padding(top = 8.dp)
                                        .testTag("rail_create_idea")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Tulis Ide Baru")
                                }
                            }
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.BANK_IDE,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(AppRoutes.BANK_IDE) {
                            IdeaBankScreen(
                                uiState = uiState,
                                isDarkActive = isDarkActive,
                                onToggleDarkMode = { viewModel.toggleQuickDarkMode(isDarkActive) },
                                onSelectPlatform = viewModel::setPlatformFilter,
                                onSelectStage = viewModel::setStageFilter,
                                onSearchChange = viewModel::setSearchQuery,
                                onCreateNewIdea = { openNewEditor(null) },
                                onOpenInspiration = { navigateTopLevel(AppRoutes.RACIK_IDE) },
                                onOpenIdea = { ideaId ->
                                    pendingPrefill = null
                                    navController.navigate(AppRoutes.editorRoute(ideaId))
                                },
                                onCopyIdea = { idea ->
                                    val text = viewModel.buildCopyableCaption(idea)
                                    if (text.isNotBlank()) {
                                        copyTextToClipboard(text, "Naskah disalin, siap ditempel!")
                                    } else {
                                        copyTextToClipboard(idea.title, "Judul ide disalin!")
                                    }
                                },
                                onTogglePin = viewModel::togglePin,
                                onChangeStage = viewModel::updateIdeaStage,
                                onRepurposeIdea = { source, targetPlatform ->
                                    viewModel.duplicateToPlatform(source.id, targetPlatform) { newId ->
                                        showMessage("Disalin ke versi ${targetPlatform.label}!")
                                        if (newId != null) {
                                            navController.navigate(AppRoutes.editorRoute(newId))
                                        }
                                    }
                                }
                            )
                        }

                        composable(AppRoutes.RACIK_IDE) {
                            val customHooks = remember(uiState.presets) {
                                uiState.presets.filter { it.type == PresetType.HOOK }
                            }
                            InspirationScreen(
                                savedHooks = customHooks,
                                aiState = aiState,
                                onGenerateAiIdeas = aiViewModel::generateViralIdeas,
                                onSaveAiIdeaDirectly = { aiIdea ->
                                    val entity = ContentIdeaEntity(
                                        title = aiIdea.title,
                                        platform = aiIdea.platform,
                                        format = aiIdea.format,
                                        pillar = aiIdea.pillar,
                                        stage = ContentStage.IDEA,
                                        hook = aiIdea.hook,
                                        body = aiIdea.body,
                                        cta = aiIdea.cta,
                                        hashtags = aiIdea.hashtags,
                                        visualNotes = aiIdea.visualNotes
                                    )
                                    viewModel.saveIdea(entity) {
                                        aiViewModel.markIdeaSaved(aiIdea)
                                        showMessage("Ide AI tersimpan ke Bank Ide lokal!")
                                    }
                                },
                                onCopyAiIdea = { aiIdea ->
                                    val entity = ContentIdeaEntity(
                                        title = aiIdea.title,
                                        platform = aiIdea.platform,
                                        format = aiIdea.format,
                                        hook = aiIdea.hook,
                                        body = aiIdea.body,
                                        cta = aiIdea.cta,
                                        hashtags = aiIdea.hashtags
                                    )
                                    copyTextToClipboard(
                                        viewModel.buildCopyableCaption(entity),
                                        "Naskah AI disalin, siap ditempel!"
                                    )
                                },
                                onDismissAiError = aiViewModel::resetError,
                                onCopyText = { text ->
                                    copyTextToClipboard(text, "Hook disalin!")
                                },
                                onUsePrefill = { prefill ->
                                    openNewEditor(prefill)
                                },
                                onSaveCustomHook = { title, hookText, platformHint ->
                                    viewModel.savePreset(PresetType.HOOK, title, hookText, platformHint)
                                    showMessage("Hook pribadimu tersimpan!")
                                },
                                onDeleteCustomHook = { id ->
                                    viewModel.deletePreset(id)
                                    showMessage("Hook dihapus.")
                                }
                            )
                        }

                        composable(AppRoutes.JADWAL) {
                            ScheduleScreen(
                                ideas = uiState.allIdeas,
                                onOpenIdea = { ideaId ->
                                    pendingPrefill = null
                                    navController.navigate(AppRoutes.editorRoute(ideaId))
                                },
                                onToggleChecklistStep = viewModel::toggleChecklistStep,
                                onMarkPublished = { id ->
                                    viewModel.updateIdeaStage(id, ContentStage.PUBLISHED)
                                    showMessage("Mantap! Konten ditandai Sudah Tayang.")
                                }
                            )
                        }

                        composable(AppRoutes.RUANG) {
                            CreatorToolsScreen(
                                uiState = uiState,
                                onSelectThemeMode = viewModel::setThemeMode,
                                onUpdateCreatorName = { name ->
                                    viewModel.setCreatorName(name)
                                    showMessage("Nama studio diperbarui!")
                                },
                                onSavePreset = { type, title, content ->
                                    viewModel.savePreset(type, title, content)
                                    showMessage("${type.label} tersimpan ke database lokal!")
                                },
                                onDeletePreset = { id ->
                                    viewModel.deletePreset(id)
                                    showMessage("Item dihapus dari brankas.")
                                },
                                onCopyText = { text ->
                                    copyTextToClipboard(text, "Berhasil disalin!")
                                }
                            )
                        }

                        composable(
                            route = AppRoutes.EDITOR_PATTERN,
                            arguments = listOf(
                                navArgument("ideaId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                }
                            )
                        ) { entry ->
                            val rawId = entry.arguments?.getLong("ideaId") ?: -1L
                            val ideaId = if (rawId > 0L) rawId else null
                            IdeaEditorScreen(
                                ideaId = ideaId,
                                prefill = if (ideaId == null) pendingPrefill else null,
                                presets = uiState.presets,
                                loadIdea = viewModel::loadIdeaById,
                                onBack = { navController.popBackStack() },
                                onSave = { entity ->
                                    viewModel.saveIdea(entity) {
                                        pendingPrefill = null
                                        showMessage("Ide tersimpan di database lokal!")
                                        navController.popBackStack()
                                    }
                                },
                                onDelete = { id ->
                                    viewModel.deleteIdea(id) {
                                        showMessage("Ide dihapus.")
                                        navController.popBackStack()
                                    }
                                },
                                onCopyCaption = { entity ->
                                    val text = viewModel.buildCopyableCaption(entity)
                                    if (text.isNotBlank()) {
                                        copyTextToClipboard(text, "Naskah disalin!")
                                    } else {
                                        showMessage("Belum ada teks hook atau naskah untuk disalin.")
                                    }
                                },
                                onRepurpose = { entity, targetPlatform ->
                                    viewModel.saveIdea(entity) { savedId ->
                                        viewModel.duplicateToPlatform(savedId, targetPlatform) { newId ->
                                            showMessage("Dibuat versi ${targetPlatform.label}!")
                                            if (newId != null) {
                                                navController.popBackStack()
                                                navController.navigate(AppRoutes.editorRoute(newId))
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
