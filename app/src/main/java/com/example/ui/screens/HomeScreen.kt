package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiaryEntity
import com.example.data.model.NotebookEntity
import com.example.ui.components.DiaryCard
import com.example.ui.components.DiaryQuickManageDialog
import com.example.ui.components.NotebookEditDialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    diaries: List<DiaryEntity>,
    notebooks: List<NotebookEntity>,
    allTags: List<String>,
    selectedNotebookId: String?,
    selectedTag: String?,
    favoriteOnly: Boolean,
    fontSize: String,
    userEmail: String?,
    currentQuote: String,
    onThisDayMemory: DiaryEntity?,
    onRefreshQuote: () -> Unit,
    onSelectNotebook: (String?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onToggleFavoriteFilter: () -> Unit,
    onAddNotebookClick: () -> Unit,
    onRenameNotebook: (id: String, newName: String) -> Unit,
    onDeleteNotebook: (id: String) -> Unit,
    onMoveDiaryToNotebook: (diaryId: String, newNotebookId: String) -> Unit,
    onOpenSettingsTab: () -> Unit,
    onDiaryClick: (DiaryEntity) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteDiary: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val notebookMap = remember(notebooks) { notebooks.associateBy { it.id } }

    val pinnedDiaries = remember(diaries) { diaries.filter { it.isPinned } }
    val unpinnedDiaries = remember(diaries) { diaries.filter { !it.isPinned } }

    var isPrivacyMode by remember { mutableStateOf(false) }
    var showInspirationDialog by remember { mutableStateOf(false) }

    var editingNotebook by remember { mutableStateOf<NotebookEntity?>(null) }
    var managingDiary by remember { mutableStateOf<DiaryEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Clean Top Header Row (Replaces space-taking search bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "我的日记",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (userEmail.isNullOrEmpty()) "温柔记录，发光生活" else userEmail,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Privacy Mode Eye Toggle
                IconButton(
                    onClick = { isPrivacyMode = !isPrivacyMode },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = if (isPrivacyMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Privacy mode",
                        tint = if (isPrivacyMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Profile avatar button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { onOpenSettingsTab() }
                        .testTag("profile_avatar_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userEmail?.firstOrNull()?.uppercase() ?: "G",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Compact Daily Inspiration Quote Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .clickable { showInspirationDialog = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🌸", fontSize = 13.sp, modifier = Modifier.padding(end = 6.dp))
                    Text(
                        text = currentQuote,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (onThisDayMemory != null) "✨ 时光胶囊" else "💡 灵感",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Single Merged Scrollable Category & Filter Bar (Notebooks, Favorite, Tags)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. All Notebooks Chip
            item {
                FilterChip(
                    selected = selectedNotebookId == null && !favoriteOnly && selectedTag == null,
                    onClick = {
                        onSelectNotebook(null)
                        if (favoriteOnly) onToggleFavoriteFilter()
                        if (selectedTag != null) onSelectTag(null)
                    },
                    label = { Text("全部日记", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("notebook_chip_all")
                )
            }

            // 2. Favorite Filter Chip (Merged directly here)
            item {
                FilterChip(
                    selected = favoriteOnly,
                    onClick = onToggleFavoriteFilter,
                    leadingIcon = {
                        Icon(
                            imageVector = if (favoriteOnly) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorites",
                            modifier = Modifier.size(15.dp),
                            tint = if (favoriteOnly) Color(0xFFD93025) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    label = { Text("仅收藏", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("filter_favorite_chip")
                )
            }

            // 3. Notebook Chips (Click to filter, Long press to edit/rename/delete)
            items(notebooks) { notebook ->
                val isSelected = selectedNotebookId == notebook.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.combinedClickable(
                        onClick = { onSelectNotebook(notebook.id) },
                        onLongClick = { editingNotebook = notebook }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notebook.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 4. Add Notebook Button
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.clickable { onAddNotebookClick() }.testTag("add_notebook_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add notebook",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("新日记本", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // 5. Tag Filter Chips
            if (allTags.isNotEmpty()) {
                items(allTags) { tag ->
                    val isSelected = selectedTag == tag
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectTag(tag) },
                        label = { Text("#$tag", fontSize = 12.sp) },
                        shape = CircleShape,
                        modifier = Modifier.testTag("tag_chip_$tag")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Diary List or Empty State
        if (diaries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Empty",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = if (selectedNotebookId != null || selectedTag != null || favoriteOnly)
                            "没有找到符合筛选条件的日记"
                        else
                            "暂无日记，点击右下角按钮写第一篇吧！",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pinned section
                if (pinnedDiaries.isNotEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "置顶日记",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    items(
                        items = pinnedDiaries,
                        key = { "pinned_${it.id}" }
                    ) { diary ->
                        DiaryCard(
                            diary = diary,
                            notebook = notebookMap[diary.notebookId],
                            fontSize = fontSize,
                            isPrivacyMode = isPrivacyMode,
                            onClick = { onDiaryClick(diary) },
                            onLongClick = { managingDiary = diary },
                            onTogglePin = { onTogglePin(diary.id) },
                            onToggleFavorite = { onToggleFavorite(diary.id) },
                            onDelete = { onDeleteDiary(diary.id) }
                        )
                    }

                    if (unpinnedDiaries.isNotEmpty()) {
                        item {
                            Text(
                                text = "所有日记",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                    }
                }

                // Unpinned items
                items(
                    items = unpinnedDiaries,
                    key = { it.id }
                ) { diary ->
                    DiaryCard(
                        diary = diary,
                        notebook = notebookMap[diary.notebookId],
                        fontSize = fontSize,
                        isPrivacyMode = isPrivacyMode,
                        onClick = { onDiaryClick(diary) },
                        onLongClick = { managingDiary = diary },
                        onTogglePin = { onTogglePin(diary.id) },
                        onToggleFavorite = { onToggleFavorite(diary.id) },
                        onDelete = { onDeleteDiary(diary.id) }
                    )
                }
            }
        }
    }

    // Inspiration Floating Dialog
    if (showInspirationDialog) {
        AlertDialog(
            onDismissRequest = { showInspirationDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text("🌸 治愈金句与记忆胶囊", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("每日金句", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                IconButton(onClick = onRefreshQuote, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(currentQuote, fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    if (onThisDayMemory != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showInspirationDialog = false
                                    onDiaryClick(onThisDayMemory)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("✨ 时光胶囊 · 珍贵回忆", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(onThisDayMemory.getDisplayTitle(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        showInspirationDialog = false
                                        onDiaryClick(onThisDayMemory)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text("重温", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInspirationDialog = false }) {
                    Text("知道了", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Diary Long Press Quick Management Dialog
    managingDiary?.let { diary ->
        DiaryQuickManageDialog(
            diary = diary,
            notebooks = notebooks,
            onMoveToNotebook = { targetNbId ->
                onMoveDiaryToNotebook(diary.id, targetNbId)
            },
            onTogglePin = { onTogglePin(diary.id) },
            onToggleFavorite = { onToggleFavorite(diary.id) },
            onEditContent = { onDiaryClick(diary) },
            onDelete = { onDeleteDiary(diary.id) },
            onDismiss = { managingDiary = null }
        )
    }

    // Notebook Edit/Rename/Delete Dialog
    editingNotebook?.let { nb ->
        NotebookEditDialog(
            notebook = nb,
            onRename = { newName -> onRenameNotebook(nb.id, newName) },
            onDelete = { onDeleteNotebook(nb.id) },
            onDismiss = { editingNotebook = null }
        )
    }
}
