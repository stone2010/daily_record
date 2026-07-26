package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiaryEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MonthCalendarView(
    diaries: List<DiaryEntity>,
    selectedDateMs: Long?,
    onSelectDate: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayCal = Calendar.getInstance()
    val todayKey = sdf.format(todayCal.time)

    // Current displayed Year & Month in calendar
    var calendarYear by remember { mutableStateOf(todayCal.get(Calendar.YEAR)) }
    var calendarMonth by remember { mutableStateOf(todayCal.get(Calendar.MONTH)) } // 0-indexed

    // Sync displayed month to selected date if selected
    LaunchedEffect(selectedDateMs) {
        if (selectedDateMs != null) {
            val selCal = Calendar.getInstance().apply { timeInMillis = selectedDateMs }
            calendarYear = selCal.get(Calendar.YEAR)
            calendarMonth = selCal.get(Calendar.MONTH)
        }
    }

    // Group active non-deleted diaries by date string "yyyy-MM-dd"
    val diaryCountByDate = remember(diaries) {
        diaries.filter { !it.isDeleted }
            .groupBy { sdf.format(Date(it.createdAt)) }
            .mapValues { it.value.size }
    }

    val selectedDateKey = selectedDateMs?.let { sdf.format(Date(it)) }

    // Compute days grid for displayed month
    val daysInMonthGrid = remember(calendarYear, calendarMonth) {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.YEAR, calendarYear)
        cal.set(Calendar.MONTH, calendarMonth)
        cal.set(Calendar.DAY_OF_MONTH, 1)

        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // DAY_OF_WEEK: Sunday=1, Monday=2, ..., Saturday=7
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        // Convert to Monday=0, Tuesday=1 ... Sunday=6
        val offset = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2

        val items = mutableListOf<CalendarDayItem?>()
        // Leading empty slots
        for (i in 0 until offset) {
            items.add(null)
        }
        // Month days
        for (day in 1..maxDays) {
            val dayCal = cal.clone() as Calendar
            dayCal.set(Calendar.DAY_OF_MONTH, day)
            val dateMs = dayCal.timeInMillis
            val dateKey = sdf.format(dayCal.time)
            items.add(
                CalendarDayItem(
                    dayNumber = day,
                    dateMs = dateMs,
                    dateKey = dateKey,
                    isToday = dateKey == todayKey
                )
            )
        }
        items
    }

    val weekHeaderNames = listOf("一", "二", "三", "四", "五", "六", "日")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("month_calendar_view"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Month Header & Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${calendarYear}年 ${calendarMonth + 1}月",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (calendarYear != todayCal.get(Calendar.YEAR) || calendarMonth != todayCal.get(Calendar.MONTH)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.clickable {
                                calendarYear = todayCal.get(Calendar.YEAR)
                                calendarMonth = todayCal.get(Calendar.MONTH)
                                onSelectDate(todayCal.timeInMillis)
                            }
                        ) {
                            Text(
                                text = "回到今天",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (calendarMonth == 0) {
                                calendarMonth = 11
                                calendarYear -= 1
                            } else {
                                calendarMonth -= 1
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Month", modifier = Modifier.size(20.dp))
                    }

                    IconButton(
                        onClick = {
                            if (calendarMonth == 11) {
                                calendarMonth = 0
                                calendarYear += 1
                            } else {
                                calendarMonth += 1
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Weekday Headers
            Row(modifier = Modifier.fillMaxWidth()) {
                weekHeaderNames.forEach { name ->
                    Text(
                        text = name,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Days Grid (7 columns)
            val chunkedRows = remember(daysInMonthGrid) { daysInMonthGrid.chunked(7) }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chunkedRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in 0 until 7) {
                            val item = rowItems.getOrNull(i)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item != null) {
                                    val count = diaryCountByDate[item.dateKey] ?: 0
                                    val isSelected = selectedDateKey == item.dateKey

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            item.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                            count > 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            else -> Color.Transparent
                                        },
                                        border = if (item.isToday && !isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clickable {
                                                if (isSelected) onSelectDate(null) else onSelectDate(item.dateMs)
                                            }
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(2.dp)
                                        ) {
                                            Text(
                                                text = "${item.dayNumber}",
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected || item.isToday || count > 0) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    item.isToday -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )

                                            if (count > 0) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                                        )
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
        }
    }
}

private data class CalendarDayItem(
    val dayNumber: Int,
    val dateMs: Long,
    val dateKey: String,
    val isToday: Boolean
)
