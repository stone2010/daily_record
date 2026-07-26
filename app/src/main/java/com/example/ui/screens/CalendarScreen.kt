package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiaryEntity
import com.example.data.model.NotebookEntity
import com.example.ui.components.DiaryCard
import com.example.ui.components.HeatmapView
import com.example.ui.components.MonthCalendarView
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(
    diaries: List<DiaryEntity>,
    notebooks: List<NotebookEntity>,
    selectedDateMs: Long?,
    fontSize: String,
    onSelectDate: (Long?) -> Unit,
    onDiaryClick: (DiaryEntity) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteDiary: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val notebookMap = remember(notebooks) { notebooks.associateBy { it.id } }
    val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val sdfDisplay = SimpleDateFormat("yyyy年MM月dd日 EEE", Locale.CHINESE)

    val targetMs = selectedDateMs ?: System.currentTimeMillis()
    val todayKey = sdfKey.format(Date())
    val selectedDateKey = sdfKey.format(Date(targetMs))
    val isToday = selectedDateKey == todayKey

    val dateDiaries = remember(diaries, selectedDateKey) {
        diaries.filter {
            !it.isDeleted && sdfKey.format(Date(it.createdAt)) == selectedDateKey
        }
    }

    // Stats calculations for selected date
    val totalWords = remember(dateDiaries) {
        dateDiaries.sumOf { diary ->
            maxOf(diary.wordCount, diary.content.trim().length)
        }
    }

    val totalTimeMinutes = remember(dateDiaries) {
        if (dateDiaries.isEmpty()) 0 else {
            dateDiaries.sumOf { diary ->
                val words = maxOf(diary.wordCount, diary.content.trim().length)
                maxOf(2, 2 + (words / 35))
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Contribution Heatmap
        item {
            HeatmapView(
                diaries = diaries,
                selectedDateMs = selectedDateMs,
                onSelectDate = onSelectDate
            )
        }

        // 2. Monthly Interactive Calendar
        item {
            MonthCalendarView(
                diaries = diaries,
                selectedDateMs = selectedDateMs,
                onSelectDate = onSelectDate
            )
        }

        // 3. Selected Date Header & Word/Time Statistics
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("date_stats_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = "Date",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = sdfDisplay.format(Date(targetMs)) + if (isToday) " (今天)" else "",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (!isToday) {
                            TextButton(
                                onClick = { onSelectDate(System.currentTimeMillis()) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("回到今天", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Card 1: Words Count
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = "Words",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("写作用字", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "$totalWords 字",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Card 2: Time Spent
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Time",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("写作用时", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = if (totalTimeMinutes >= 60) {
                                            "约 ${totalTimeMinutes / 60}小时${totalTimeMinutes % 60}分"
                                        } else {
                                            "约 $totalTimeMinutes 分钟"
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Section Title for Diaries list on selected date
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "【$selectedDateKey】当日日记",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "共 ${dateDiaries.size} 篇",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 5. Diary items list
        if (dateDiaries.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "📅 选中日期 ($selectedDateKey) 暂无日记",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "点击上方日历中的其他日期查看当天日记，或者切换至首页添加一条吧！",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(
                items = dateDiaries,
                key = { it.id }
            ) { diary ->
                DiaryCard(
                    diary = diary,
                    notebook = notebookMap[diary.notebookId],
                    fontSize = fontSize,
                    onClick = { onDiaryClick(diary) },
                    onTogglePin = { onTogglePin(diary.id) },
                    onToggleFavorite = { onToggleFavorite(diary.id) },
                    onDelete = { onDeleteDiary(diary.id) }
                )
            }
        }
    }
}
