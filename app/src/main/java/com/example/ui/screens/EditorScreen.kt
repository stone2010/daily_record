package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiaryEntity
import com.example.data.model.NotebookEntity
import com.example.ui.components.MarkdownText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initialDiary: DiaryEntity?,
    notebooks: List<NotebookEntity>,
    quickModeDefault: Boolean,
    onSave: (
        id: String?,
        title: String,
        content: String,
        notebookId: String,
        tags: List<String>,
        mood: String,
        weather: String,
        imageUri: String,
        isPinned: Boolean,
        isFavorite: Boolean,
        isQuickMode: Boolean
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(initialDiary?.title ?: "") }
    var content by remember { mutableStateOf(initialDiary?.content ?: "") }
    var selectedNotebookId by remember {
        mutableStateOf(initialDiary?.notebookId ?: notebooks.firstOrNull()?.id ?: "default_personal")
    }
    var tags by remember { mutableStateOf(initialDiary?.getTagList() ?: emptyList()) }
    var isPinned by remember { mutableStateOf(initialDiary?.isPinned ?: false) }
    var isFavorite by remember { mutableStateOf(initialDiary?.isFavorite ?: false) }
    var isQuickMode by remember { mutableStateOf(quickModeDefault) }

    var isPreviewMode by remember { mutableStateOf(false) }

    val maxTitleLength = 200
    val maxContentLength = 20000

    val wordCount = remember(content) {
        content.trim().count { !it.isWhitespace() }
    }

    val selectedNotebook = notebooks.find { it.id == selectedNotebookId } ?: notebooks.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (initialDiary == null) "新建日记" else "编辑日记",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        // Mode badge toggle
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isQuickMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clickable { isQuickMode = !isQuickMode }
                                .testTag("editor_mode_badge")
                        ) {
                            Text(
                                text = if (isQuickMode) "随手记模式" else "普通模式",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isQuickMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Preview toggle button
                    IconButton(
                        onClick = { isPreviewMode = !isPreviewMode },
                        modifier = Modifier.testTag("editor_preview_toggle")
                    ) {
                        Icon(
                            imageVector = if (isPreviewMode) Icons.Default.Edit else Icons.Default.Visibility,
                            contentDescription = "Preview",
                            tint = if (isPreviewMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Pin toggle
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Favorite toggle
                    IconButton(onClick = { isFavorite = !isFavorite }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Save action
                    Button(
                        onClick = {
                            if (title.isBlank() && content.isBlank()) {
                                Toast.makeText(context, "请输入日记内容", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (content.length > maxContentLength) {
                                Toast.makeText(context, "内容超出 20000 字符限制", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            onSave(
                                initialDiary?.id,
                                title.trim(),
                                content,
                                selectedNotebookId,
                                tags,
                                "", // mood (removed per user request)
                                "", // weather (removed per user request)
                                "", // imageUri
                                isPinned,
                                isFavorite,
                                isQuickMode
                            )
                            Toast.makeText(context, "日记保存成功", Toast.LENGTH_SHORT).show()
                            onBack()
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("editor_save_button"),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("保存")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Notebook selector & compact word count
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                // Scrollable Notebook Selection Bar with tiny word counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "日记本:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        items(notebooks) { nb ->
                            val isSelected = selectedNotebookId == nb.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedNotebookId = nb.id },
                                label = { Text(nb.name, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "$wordCount/20000字",
                        fontSize = 11.sp,
                        color = if (content.length > maxContentLength) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Main Edit or Preview Canvas
            if (isPreviewMode) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Text(
                        text = if (title.isNotBlank()) title else if (isQuickMode && content.isNotBlank()) content.take(20) else "无标题日记",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    MarkdownText(markdown = content)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Title Input
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            if (it.length <= maxTitleLength) title = it
                        },
                        placeholder = {
                            Text(
                                text = "日记标题 (选填)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    // Content Input
                    OutlinedTextField(
                        value = content,
                        onValueChange = {
                            if (it.length <= maxContentLength) content = it
                        },
                        placeholder = { Text("记录今天的点滴... 支持 Markdown 语法格式", fontSize = 15.sp) },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("editor_content_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }
        }
    }
}
