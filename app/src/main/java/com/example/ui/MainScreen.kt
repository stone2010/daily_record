package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DiaryEntity
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.DiaryTheme
import com.example.ui.viewmodel.DiaryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: DiaryViewModel) {
    val themeColor by viewModel.themeColor.collectAsStateWithLifecycle()
    val startupScreen by viewModel.startupScreen.collectAsStateWithLifecycle()

    var currentTab by remember(startupScreen) { mutableStateOf(startupScreen) }

    var currentEditingDiary by remember { mutableStateOf<DiaryEntity?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    var showAddNotebookDialog by remember { mutableStateOf(false) }

    val filteredDiaries by viewModel.filteredDiaries.collectAsStateWithLifecycle()
    val allDiaries by viewModel.allDiaries.collectAsStateWithLifecycle()
    val allNotebooks by viewModel.allNotebooks.collectAsStateWithLifecycle()
    val allTags by viewModel.allTags.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedNotebookId by viewModel.selectedNotebookId.collectAsStateWithLifecycle()
    val selectedTag by viewModel.selectedTag.collectAsStateWithLifecycle()
    val favoriteOnly by viewModel.filterFavoriteOnly.collectAsStateWithLifecycle()

    val currentQuote by viewModel.currentQuote.collectAsStateWithLifecycle()
    val customQuotes by viewModel.customQuotes.collectAsStateWithLifecycle()
    val onThisDayMemory by viewModel.onThisDayMemory.collectAsStateWithLifecycle()
    val badgesState by viewModel.badgesState.collectAsStateWithLifecycle()

    val quickMode by viewModel.quickMode.collectAsStateWithLifecycle()
    val autoSync by viewModel.autoSync.collectAsStateWithLifecycle()
    val fontSize by viewModel.fontSize.collectAsStateWithLifecycle()

    val userId by viewModel.userId.collectAsStateWithLifecycle()
    val userEmail by viewModel.userEmail.collectAsStateWithLifecycle()

    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val selectedDateMs by viewModel.selectedDateMs.collectAsStateWithLifecycle()

    val statsSummary by viewModel.statsSummary.collectAsStateWithLifecycle()
    val userLevelInfo by viewModel.userLevelInfo.collectAsStateWithLifecycle()

    val showAuthDialog by viewModel.showAuthDialog.collectAsStateWithLifecycle()
    val authIsRegisterMode by viewModel.authIsRegisterMode.collectAsStateWithLifecycle()
    val authEmailInput by viewModel.authEmailInput.collectAsStateWithLifecycle()
    val authPasswordInput by viewModel.authPasswordInput.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()

    val showExportDialog by viewModel.showExportDialog.collectAsStateWithLifecycle()
    val exportText by viewModel.exportText.collectAsStateWithLifecycle()
    val exportType by viewModel.exportType.collectAsStateWithLifecycle()

    val showImportDialog by viewModel.showImportDialog.collectAsStateWithLifecycle()
    val importInputText by viewModel.importInputText.collectAsStateWithLifecycle()
    val importMessage by viewModel.importMessage.collectAsStateWithLifecycle()

    DiaryTheme(themeColor = themeColor) {
        if (isEditing) {
            EditorScreen(
                initialDiary = currentEditingDiary,
                notebooks = allNotebooks,
                quickModeDefault = quickMode,
                onSave = { id, title, content, notebookId, tags, mood, weather, imageUri, isPinned, isFavorite, isQuickMode ->
                    viewModel.saveDiary(
                        id = id,
                        title = title,
                        content = content,
                        notebookId = notebookId,
                        tagsList = tags,
                        mood = mood,
                        weather = weather,
                        imageUri = imageUri,
                        isPinned = isPinned,
                        isFavorite = isFavorite,
                        isQuickMode = isQuickMode
                    )
                },
                onBack = {
                    isEditing = false
                    currentEditingDiary = null
                }
            )
        } else {
            Scaffold(
                topBar = {
                    // Only show TopBar for secondary screens (Search, Calendar, Stats, Settings)
                    if (currentTab != "home") {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = when (currentTab) {
                                        "search" -> "全文检索与分类"
                                        "calendar" -> "日历与热力图"
                                        "stats" -> "统计分析"
                                        "settings" -> "应用设置"
                                        else -> "我的日记"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.syncNow() },
                                    modifier = Modifier.testTag("top_sync_button")
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Sync,
                                            contentDescription = "Sync",
                                            tint = if (!userId.isNullOrEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    ) {
                        NavigationBarItem(
                            selected = currentTab == "home",
                            onClick = { currentTab = "home" },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("首页", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                            modifier = Modifier.testTag("tab_home")
                        )

                        NavigationBarItem(
                            selected = currentTab == "search",
                            onClick = { currentTab = "search" },
                            icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            label = { Text("搜索", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                            modifier = Modifier.testTag("tab_search")
                        )

                        NavigationBarItem(
                            selected = currentTab == "calendar",
                            onClick = { currentTab = "calendar" },
                            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar") },
                            label = { Text("日历", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                            modifier = Modifier.testTag("tab_calendar")
                        )

                        NavigationBarItem(
                            selected = currentTab == "stats",
                            onClick = { currentTab = "stats" },
                            icon = { Icon(Icons.Default.BarChart, contentDescription = "Stats") },
                            label = { Text("统计", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                            modifier = Modifier.testTag("tab_stats")
                        )

                        NavigationBarItem(
                            selected = currentTab == "settings",
                            onClick = { currentTab = "settings" },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                            label = { Text("设置", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                            modifier = Modifier.testTag("tab_settings")
                        )
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = {
                            currentEditingDiary = null
                            isEditing = true
                        },
                        icon = { Icon(Icons.Default.Edit, contentDescription = "New Diary") },
                        text = { Text("写日记", fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_diary_fab")
                    )
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    when (currentTab) {
                        "search" -> SearchScreen(
                            diaries = filteredDiaries,
                            notebooks = allNotebooks,
                            allTags = allTags,
                            searchQuery = searchQuery,
                            fontSize = fontSize,
                            onSearchChange = { viewModel.setSearchQuery(it) },
                            onDiaryClick = { diary ->
                                currentEditingDiary = diary
                                isEditing = true
                            },
                            onDiaryLongClick = { diary ->
                                currentEditingDiary = diary
                                isEditing = true
                            },
                            onTogglePin = { viewModel.togglePin(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onDeleteDiary = { viewModel.deleteDiary(it) }
                        )

                        "calendar" -> CalendarScreen(
                            diaries = allDiaries,
                            notebooks = allNotebooks,
                            selectedDateMs = selectedDateMs,
                            fontSize = fontSize,
                            onSelectDate = { viewModel.setSelectedDateMs(it) },
                            onDiaryClick = { diary ->
                                currentEditingDiary = diary
                                isEditing = true
                            },
                            onTogglePin = { viewModel.togglePin(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onDeleteDiary = { viewModel.deleteDiary(it) }
                        )

                        "stats" -> StatsScreen(
                            stats = statsSummary,
                            badges = badgesState,
                            userLevelInfo = userLevelInfo
                        )

                        "settings" -> SettingsScreen(
                            userEmail = userEmail,
                            userId = userId,
                            quickMode = quickMode,
                            autoSync = autoSync,
                            fontSize = fontSize,
                            themeColor = themeColor,
                            startupScreen = startupScreen,
                            isSyncing = isSyncing,
                            syncMessage = syncMessage,
                            onOpenAuthDialog = { viewModel.openAuthDialog(it) },
                            onLogout = { viewModel.logout() },
                            onSyncNow = { viewModel.syncNow() },
                            onQuickModeChange = { viewModel.setQuickMode(it) },
                            onAutoSyncChange = { viewModel.setAutoSync(it) },
                            onFontSizeChange = { viewModel.setFontSize(it) },
                            onThemeColorChange = { viewModel.setThemeColor(it) },
                            onStartupScreenChange = { viewModel.setStartupScreen(it) },
                            onExportJson = { viewModel.openExportDialog("JSON") },
                            onExportMarkdown = { viewModel.openExportDialog("Markdown") },
                            onImportJson = { viewModel.openImportDialog() },
                            customQuotes = customQuotes,
                            onAddCustomQuote = { viewModel.addCustomQuote(it) },
                            onRemoveCustomQuote = { viewModel.removeCustomQuote(it) }
                        )

                        else -> HomeScreen(
                            diaries = filteredDiaries,
                            notebooks = allNotebooks,
                            allTags = allTags,
                            selectedNotebookId = selectedNotebookId,
                            selectedTag = selectedTag,
                            favoriteOnly = favoriteOnly,
                            fontSize = fontSize,
                            userEmail = userEmail,
                            currentQuote = currentQuote,
                            onThisDayMemory = onThisDayMemory,
                            onRefreshQuote = { viewModel.refreshQuote() },
                            onSelectNotebook = { viewModel.setSelectedNotebookId(it) },
                            onSelectTag = { viewModel.setSelectedTag(it) },
                            onToggleFavoriteFilter = { viewModel.toggleFilterFavoriteOnly() },
                            onAddNotebookClick = { showAddNotebookDialog = true },
                            onRenameNotebook = { id, name -> viewModel.renameNotebook(id, name) },
                            onDeleteNotebook = { id -> viewModel.deleteNotebook(id) },
                            onMoveDiaryToNotebook = { diaryId, nbId -> viewModel.moveDiaryToNotebook(diaryId, nbId) },
                            onOpenSettingsTab = { currentTab = "settings" },
                            onDiaryClick = { diary ->
                                currentEditingDiary = diary
                                isEditing = true
                            },
                            onTogglePin = { viewModel.togglePin(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onDeleteDiary = { viewModel.deleteDiary(it) }
                        )
                    }
                }
            }
        }

        // Dialogs
        if (showAddNotebookDialog) {
            AddNotebookDialog(
                onAdd = { name, color -> viewModel.addNotebook(name, color) },
                onDismiss = { showAddNotebookDialog = false }
            )
        }

        if (showAuthDialog) {
            AuthDialog(
                isRegister = authIsRegisterMode,
                email = authEmailInput,
                password = authPasswordInput,
                errorMsg = authError,
                isLoading = authLoading,
                onEmailChange = { viewModel.setAuthEmail(it) },
                onPasswordChange = { viewModel.setAuthPassword(it) },
                onToggleMode = { viewModel.openAuthDialog(!authIsRegisterMode) },
                onSubmit = { viewModel.submitAuth() },
                onDismiss = { viewModel.closeAuthDialog() }
            )
        }

        if (showExportDialog) {
            ExportDialog(
                type = exportType,
                exportContent = exportText,
                onDismiss = { viewModel.closeExportDialog() }
            )
        }

        if (showImportDialog) {
            ImportDialog(
                inputText = importInputText,
                message = importMessage,
                onTextChange = { viewModel.setImportInputText(it) },
                onSubmit = { viewModel.submitImportJson() },
                onDismiss = { viewModel.closeImportDialog() }
            )
        }
    }
}
