package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiaryEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HeatmapView(
    diaries: List<DiaryEntity>,
    selectedDateMs: Long?,
    onSelectDate: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Group entries count by date string "yyyy-MM-dd"
    val dateCountMap = diaries.filter { !it.isDeleted }.groupBy {
        sdf.format(Date(it.createdAt))
    }.mapValues { it.value.size }

    // Generate past 16 weeks (112 days) up to today
    val cal = Calendar.getInstance()
    cal.firstDayOfWeek = Calendar.MONDAY
    // Set to current Sunday/End of week
    while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }

    val weeks = mutableListOf<List<DayItem>>()
    val dayNames = listOf("一", "", "三", "", "五", "", "日")

    val numWeeks = 16
    val daysList = mutableListOf<DayItem>()

    val tempCal = cal.clone() as Calendar
    val totalDays = numWeeks * 7
    tempCal.add(Calendar.DAY_OF_YEAR, -(totalDays - 1))

    for (i in 0 until totalDays) {
        val dateMs = tempCal.timeInMillis
        val dateKey = sdf.format(tempCal.time)
        val count = dateCountMap[dateKey] ?: 0

        daysList.add(DayItem(dateMs = dateMs, dateKey = dateKey, count = count))
        tempCal.add(Calendar.DAY_OF_YEAR, 1)
    }

    // Chunk into columns of 7 days (Monday to Sunday)
    for (i in 0 until numWeeks) {
        val weekDays = daysList.subList(i * 7, (i + 1) * 7)
        weeks.add(weekDays)
    }

    val selectedDateKey = selectedDateMs?.let { sdf.format(Date(it)) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("heatmap_view"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "打卡热力图 (近16周)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "少", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(0, 1, 2, 3).forEach { lvl ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(getHeatmapColor(lvl))
                        )
                    }
                    Text(text = "多", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                // Day names labels column
                Column(
                    modifier = Modifier.padding(end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dayNames.forEach { dayName ->
                        Box(
                            modifier = Modifier.size(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayName,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Horizontal scrolling weeks grid
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(weeks) { week ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { day ->
                                val isSelected = selectedDateKey == day.dateKey
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(getHeatmapColor(day.count))
                                        .clickable {
                                            if (isSelected) onSelectDate(null) else onSelectDate(day.dateMs)
                                        }
                                )
                            }
                        }
                    }
                }
            }

            if (selectedDateKey != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val selectedCount = dateCountMap[selectedDateKey] ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "已筛选日期: $selectedDateKey ($selectedCount 篇日记)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "清除筛选",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.clickable { onSelectDate(null) }
                    )
                }
            }
        }
    }
}

private data class DayItem(
    val dateMs: Long,
    val dateKey: String,
    val count: Int
)

@Composable
private fun getHeatmapColor(count: Int): Color {
    val primary = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    return when (count) {
        0 -> surfaceVariant
        1 -> primary.copy(alpha = 0.35f)
        2 -> primary.copy(alpha = 0.65f)
        else -> primary
    }
}

