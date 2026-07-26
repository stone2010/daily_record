package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userEmail: String?,
    userId: String?,
    quickMode: Boolean,
    autoSync: Boolean,
    fontSize: String,
    themeColor: String,
    startupScreen: String,
    isSyncing: Boolean,
    syncMessage: String?,
    onOpenAuthDialog: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onSyncNow: () -> Unit,
    onQuickModeChange: (Boolean) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onFontSizeChange: (String) -> Unit,
    onThemeColorChange: (String) -> Unit,
    onStartupScreenChange: (String) -> Unit,
    onExportJson: () -> Unit,
    onExportMarkdown: () -> Unit,
    onImportJson: () -> Unit,
    customQuotes: List<String> = emptyList(),
    onAddCustomQuote: (String) -> Unit = {},
    onRemoveCustomQuote: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isLoggedIn = !userId.isNullOrEmpty()
    var showAddQuoteDialog by remember { mutableStateOf(false) }
    var newQuoteInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Account Profile Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .testTag("account_profile_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoggedIn) {
                                Text(
                                    text = userEmail?.firstOrNull()?.uppercase() ?: "G",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isLoggedIn) (userEmail ?: "已登录账户") else "未登录云端账户",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isLoggedIn) "Supabase 云端数据库已关联" else "登录后即可开启云端实时同步与备份",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isLoggedIn) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !isSyncing,
                                modifier = Modifier.weight(1f).testTag("sync_now_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.Sync, contentDescription = "Sync", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("立即云同步", fontSize = 13.sp)
                                }
                            }

                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier.testTag("logout_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("退出登录", fontSize = 13.sp)
                            }
                        } else {
                            Button(
                                onClick = { onOpenAuthDialog(false) },
                                modifier = Modifier.weight(1f).testTag("login_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("登录账户", fontSize = 13.sp)
                            }

                            OutlinedButton(
                                onClick = { onOpenAuthDialog(true) },
                                modifier = Modifier.weight(1f).testTag("register_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("注册新账号", fontSize = 13.sp)
                            }
                        }
                    }

                    if (!syncMessage.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = syncMessage,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Feature Preferences Section
        item {
            SettingsGroupCard(title = "功能设置") {
                SwitchSettingRow(
                    title = "随手记模式 (快速撰写)",
                    subtitle = "开启后标题变为可选，未填写标题时自动提取正文前20字",
                    checked = quickMode,
                    onCheckedChange = onQuickModeChange,
                    testTag = "quick_mode_switch"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

                SwitchSettingRow(
                    title = "保存自动同步云端",
                    subtitle = "编辑保存日记时自动将更新同步至 Supabase 云端",
                    checked = autoSync,
                    onCheckedChange = onAutoSyncChange,
                    testTag = "auto_sync_switch"
                )
            }
        }

        // Personalization Section
        item {
            SettingsGroupCard(title = "个性化设置") {
                // Font size selector
                Column {
                    Text(text = "字体大小", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Small" to "小号", "Medium" to "标准", "Large" to "大号").forEachIndexed { index, pair ->
                            SegmentedButton(
                                selected = fontSize == pair.first,
                                onClick = { onFontSizeChange(pair.first) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                            ) {
                                Text(pair.second, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Theme selector with rich theme styles
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "UI 视觉主题风格", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = "8 款沉浸主题",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val themesList = listOf(
                        Triple("Indigo", "极光蓝", GoogleBluePrimary),
                        Triple("Amber", "治愈暖阳", WarmAmberPrimary),
                        Triple("Parchment", "古风羊皮纸", ParchmentPrimary),
                        Triple("Cyberpunk", "赛博夜空", CyberPrimary),
                        Triple("Matcha", "清新抹茶", MatchaPrimary),
                        Triple("Rose", "莫兰迪柔粉", MorandiPinkPrimary),
                        Triple("Mono", "极简水墨", MonoPrimary),
                        Triple("Teal", "深海翠青", GoogleTealPrimary)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(themesList) { (key, name, mainColor) ->
                            val isSelected = themeColor == key
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                ),
                                modifier = Modifier
                                    .clickable { onThemeColorChange(key) }
                                    .testTag("theme_chip_$key")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(mainColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = name,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Startup screen selector
                Column {
                    Text(text = "默认启动页", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("home" to "首页", "calendar" to "日历", "stats" to "统计").forEachIndexed { index, pair ->
                            SegmentedButton(
                                selected = startupScreen == pair.first,
                                onClick = { onStartupScreenChange(pair.first) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                            ) {
                                Text(pair.second, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Data Import & Export Section
        item {
            SettingsGroupCard(title = "数据备份与导入导出") {
                SettingActionRow(
                    icon = Icons.Default.Code,
                    title = "导出 JSON 数据",
                    subtitle = "导出包含完整结构的完整 JSON 数据备份",
                    onClick = onExportJson,
                    testTag = "export_json_row"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

                SettingActionRow(
                    icon = Icons.Default.Article,
                    title = "导出 Markdown 纯文本",
                    subtitle = "将所有日记导出为标准 Markdown 纯文本",
                    onClick = onExportMarkdown,
                    testTag = "export_markdown_row"
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

                SettingActionRow(
                    icon = Icons.Default.FileUpload,
                    title = "导入 JSON 数据",
                    subtitle = "从 JSON 文本数据一键恢复日记",
                    onClick = onImportJson,
                    testTag = "import_json_row"
                )
            }
        }

        // Custom Quotes & Inspiration Section
        item {
            SettingsGroupCard(title = "🌸 灵感金句与自定义鸡汤") {
                Text(
                    text = "系统已精选 100+ 治愈金句，您还可以撰写专属于自己的鼓励语，将在首页顶部栏随机滚动展示。",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        newQuoteInput = ""
                        showAddQuoteDialog = true
                    },
                    modifier = Modifier.fillMaxWidth().testTag("add_custom_quote_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Quote", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("添加自定义鸡汤/金句", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                if (customQuotes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "已自定义的句库 (${customQuotes.size}条):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        customQuotes.forEach { quote ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = quote,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onRemoveCustomQuote(quote) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete Quote",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Custom Quote Dialog
    if (showAddQuoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddQuoteDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("🌸 添加自定义励志金句", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        "输入您喜欢的名言、鼓励语或给自己的寄语，保存后将在首页随机轮播展现。",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newQuoteInput,
                        onValueChange = { newQuoteInput = it },
                        placeholder = { Text("例: 保持热爱，奔赴山海。", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("custom_quote_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = false,
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newQuoteInput.isNotBlank()) {
                            onAddCustomQuote(newQuoteInput)
                            showAddQuoteDialog = false
                        }
                    },
                    enabled = newQuoteInput.isNotBlank(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("保存添加", fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddQuoteDialog = false }) {
                    Text("取消", fontSize = 13.sp)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Go",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

