package com.example.ui.screens

import androidx.compose.animation.*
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
import com.example.ui.components.HorizontalDistributionChart
import com.example.ui.components.MonthlyTrendChart
import com.example.ui.viewmodel.DiaryViewModel.StatsSummary

enum class MetricDimension {
    WORDS,   // 字数维度
    TIME,    // 时间维度
    PANORAMA // 综合全景
}

enum class TimeRangeFilter(val label: String) {
    LAST_7_DAYS("⚡ 近7天"),
    LAST_30_DAYS("🗓️ 近30天"),
    THIS_MONTH("📅 本月"),
    THIS_YEAR("🌟 今年度"),
    ALL_TIME("♾️ 全部")
}

@Composable
fun StatsScreen(
    stats: StatsSummary,
    moodDistribution: List<Pair<String, Int>> = emptyList(),
    badges: List<com.example.data.model.BadgeItem> = emptyList(),
    userLevelInfo: com.example.data.model.UserLevelInfo? = null,
    modifier: Modifier = Modifier
) {
    var selectedDimension by remember { mutableStateOf(MetricDimension.WORDS) }
    var selectedTimeRange by remember { mutableStateOf(TimeRangeFilter.ALL_TIME) }

    var selectedBadgeCategory by remember { mutableStateOf("全部") }
    var selectedDetailBadge by remember { mutableStateOf<com.example.data.model.BadgeItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Dimension Toggle Segmented Control (字数 / 时间 / 综合)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "🎯 选择统计主衡量维度",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DimensionChip(
                            label = "✍️ 字数产出",
                            isSelected = selectedDimension == MetricDimension.WORDS,
                            onClick = { selectedDimension = MetricDimension.WORDS },
                            modifier = Modifier.weight(1f)
                        )
                        DimensionChip(
                            label = "⏱️ 时间频率",
                            isSelected = selectedDimension == MetricDimension.TIME,
                            onClick = { selectedDimension = MetricDimension.TIME },
                            modifier = Modifier.weight(1f)
                        )
                        DimensionChip(
                            label = "📊 综合全景",
                            isSelected = selectedDimension == MetricDimension.PANORAMA,
                            onClick = { selectedDimension = MetricDimension.PANORAMA },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Time Range Selection Chips
        item {
            Column {
                Text(
                    text = "📅 统计时间跨度",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(TimeRangeFilter.values()) { range ->
                        FilterChip(
                            selected = selectedTimeRange == range,
                            onClick = { selectedTimeRange = range },
                            label = { Text(range.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        // 3. Dynamic Cards grid according to selected dimension
        item {
            when (selectedDimension) {
                MetricDimension.WORDS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "累计字数",
                                value = "${stats.totalWords}",
                                unit = "字",
                                icon = Icons.Default.EditNote,
                                iconColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f).testTag("stat_card_total_words")
                            )

                            MetricCard(
                                title = "篇均字数",
                                value = "${stats.avgWordCount}",
                                unit = "字",
                                icon = Icons.Default.ShortText,
                                iconColor = Color(0xFF0B57D0),
                                modifier = Modifier.weight(1f).testTag("stat_card_avg_words")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "单篇长文峰值",
                                value = "${stats.maxWordCount}",
                                unit = "字",
                                icon = Icons.Default.VerticalAlignTop,
                                iconColor = Color(0xFF146C2E),
                                modifier = Modifier.weight(1f).testTag("stat_card_max_words")
                            )

                            MetricCard(
                                title = "总记录篇数",
                                value = "${stats.totalDiaries}",
                                unit = "篇",
                                icon = Icons.Default.LibraryBooks,
                                iconColor = Color(0xFFB06000),
                                modifier = Modifier.weight(1f).testTag("stat_card_total")
                            )
                        }
                    }
                }

                MetricDimension.TIME -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "连续打卡",
                                value = "${stats.streakDays}",
                                unit = "天",
                                icon = Icons.Default.LocalFireDepartment,
                                iconColor = Color(0xFFB06000),
                                modifier = Modifier.weight(1f).testTag("stat_card_streak")
                            )

                            MetricCard(
                                title = "创作活跃天数",
                                value = "${stats.activeDaysCount}",
                                unit = "天",
                                icon = Icons.Default.Today,
                                iconColor = Color(0xFF146C2E),
                                modifier = Modifier.weight(1f).testTag("stat_card_active_days")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "本月篇数",
                                value = "${stats.thisMonthDiaries}",
                                unit = "篇",
                                icon = Icons.Default.CalendarMonth,
                                iconColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f).testTag("stat_card_month")
                            )

                            MetricCard(
                                title = "黄金灵感时段",
                                value = stats.peakHourLabel,
                                unit = "",
                                icon = Icons.Default.Schedule,
                                iconColor = Color(0xFF0B57D0),
                                modifier = Modifier.weight(1f).testTag("stat_card_peak_hour")
                            )
                        }
                    }
                }

                MetricDimension.PANORAMA -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "总篇数",
                                value = "${stats.totalDiaries}",
                                unit = "篇",
                                icon = Icons.Default.LibraryBooks,
                                iconColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "总字数",
                                value = "${stats.totalWords}",
                                unit = "字",
                                icon = Icons.Default.EditNote,
                                iconColor = Color(0xFF146C2E),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "连续打卡",
                                value = "${stats.streakDays}",
                                unit = "天",
                                icon = Icons.Default.LocalFireDepartment,
                                iconColor = Color(0xFFB06000),
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "篇均字数",
                                value = "${stats.avgWordCount}",
                                unit = "字",
                                icon = Icons.Default.ShortText,
                                iconColor = Color(0xFF0B57D0),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 4. Time Habits or Word Distributions based on focus
        if (selectedDimension == MetricDimension.TIME || selectedDimension == MetricDimension.PANORAMA) {
            // Time of day distribution
            item {
                HorizontalDistributionChart(
                    title = "⏱️ 写作黄金时段分布",
                    data = stats.timeOfDayDistribution
                )
            }

            // Day of week distribution
            item {
                HorizontalDistributionChart(
                    title = "🗓️ 星期书写习惯分布",
                    data = stats.dayOfWeekDistribution
                )
            }
        }

        if (selectedDimension == MetricDimension.WORDS || selectedDimension == MetricDimension.PANORAMA) {
            // 12-Month trend chart
            item {
                MonthlyTrendChart(data = stats.monthlyTrend)
            }

            // Notebooks distribution
            if (stats.notebookDistribution.isNotEmpty()) {
                item {
                    HorizontalDistributionChart(
                        title = "📚 各日记本文字贡献",
                        data = stats.notebookDistribution
                    )
                }
            }

            // Top Tags distribution
            if (stats.tagDistribution.isNotEmpty()) {
                item {
                    HorizontalDistributionChart(
                        title = "🏷️ 常用高频主题标签",
                        data = stats.tagDistribution
                    )
                }
            }
        }

        // Mood distribution
        if (moodDistribution.isNotEmpty()) {
            item {
                HorizontalDistributionChart(
                    title = "🎨 心情图谱与情绪分布",
                    data = moodDistribution
                )
            }
        }

        // Achievements & Badges Grid
        if (badges.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("achievement_hall_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "Badges",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "🏆 成就殿堂与成长等级",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            val unlockedCount = badges.count { it.isUnlocked }
                            val unlockRatePercent = if (badges.isNotEmpty()) (unlockedCount * 100 / badges.size) else 0

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = "解锁率 $unlockRatePercent%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // User Level Banner Card
                        if (userLevelInfo != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("👑", fontSize = 18.sp)
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Column {
                                                Text(
                                                    text = userLevelInfo.title,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "累计经验值 ${userLevelInfo.currentXp} XP",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Lv.${userLevelInfo.level}",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "${userLevelInfo.totalUnlockedBadges}/${userLevelInfo.totalBadgesCount} 勋章",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    val progressRange = userLevelInfo.nextLevelXp - userLevelInfo.currentLevelBaseXp
                                    val progressVal = if (progressRange > 0) {
                                        ((userLevelInfo.currentXp - userLevelInfo.currentLevelBaseXp).toFloat() / progressRange).coerceIn(0f, 1f)
                                    } else 1f

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "下一等级进展",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${userLevelInfo.currentXp} / ${userLevelInfo.nextLevelXp} XP",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    LinearProgressIndicator(
                                        progress = { progressVal },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Category Filter Chips
                        val categories = listOf("全部", "打卡", "字数", "习惯", "探索", "已解锁", "未解锁")
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = selectedBadgeCategory == cat,
                                    onClick = { selectedBadgeCategory = cat },
                                    label = { Text(cat, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Filtered Badges List
                        val filteredBadges = remember(badges, selectedBadgeCategory) {
                            when (selectedBadgeCategory) {
                                "已解锁" -> badges.filter { it.isUnlocked }
                                "未解锁" -> badges.filter { !it.isUnlocked }
                                "全部" -> badges
                                else -> badges.filter { it.category == selectedBadgeCategory }
                            }
                        }

                        if (filteredBadges.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "暂无符合条件的勋章",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredBadges.forEach { badge ->
                                    val tierColor = when (badge.levelTier) {
                                        "钻石" -> Color(0xFF00B4D8)
                                        "黄金" -> Color(0xFFD4AF37)
                                        "白银" -> Color(0xFF8E9AAF)
                                        else -> Color(0xFFB87333) // 青铜
                                    }

                                    val progressVal = if (badge.targetValue > 0) {
                                        (badge.currentValue.toFloat() / badge.targetValue).coerceIn(0f, 1f)
                                    } else 0f

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (badge.isUnlocked)
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (badge.isUnlocked) tierColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedDetailBadge = badge }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(42.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (badge.isUnlocked) tierColor.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.1f)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = badge.icon,
                                                            fontSize = 22.sp
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(10.dp))

                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = badge.title,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (badge.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                                            )

                                                            Spacer(modifier = Modifier.width(6.dp))

                                                            // Tier Chip
                                                            Surface(
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = tierColor.copy(alpha = 0.15f)
                                                            ) {
                                                                Text(
                                                                    text = badge.levelTier,
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = tierColor,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(2.dp))

                                                        Text(
                                                            text = badge.desc,
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Column(horizontalAlignment = Alignment.End) {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = if (badge.isUnlocked)
                                                            MaterialTheme.colorScheme.primary
                                                        else
                                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                    ) {
                                                        Text(
                                                            text = if (badge.isUnlocked) "已解锁" else "+${badge.xpReward} XP",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (badge.isUnlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }

                                                    if (!badge.isUnlocked) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = badge.progressText,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }

                                            // Progress bar for non-unlocked badges
                                            if (!badge.isUnlocked) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                LinearProgressIndicator(
                                                    progress = { progressVal },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(2.dp)),
                                                    color = tierColor,
                                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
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


        // 5. Database & Security Assurance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Security Status",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "🛡️ 100% 本地数据库与离线安全保证",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "数据库架构: Android Room (SQLite 本地物理文件)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• 本软件日记数据完全保存在手机本地沙盒，绝无云端偷跑或未授权数据上传。\n" +
                                "• 本地数据库仅在您手动发起离线 JSON 备份导出时输出，数据完全归您个人自主掌控。",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }

    if (selectedDetailBadge != null) {
        val b = selectedDetailBadge!!
        val tierColor = when (b.levelTier) {
            "钻石" -> Color(0xFF00B4D8)
            "黄金" -> Color(0xFFD4AF37)
            "白银" -> Color(0xFF8E9AAF)
            else -> Color(0xFFB87333)
        }

        AlertDialog(
            onDismissRequest = { selectedDetailBadge = null },
            confirmButton = {
                TextButton(onClick = { selectedDetailBadge = null }) {
                    Text("我知道了", fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(b.icon, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(b.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tierColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = b.levelTier,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tierColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "所属分类：${b.category}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = b.desc,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("解锁奖励", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+${b.xpReward} XP 经验值", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("当前进度", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (b.isUnlocked) "已达成 (100%)" else b.progressText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (b.isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            val pVal = if (b.targetValue > 0) (b.currentValue.toFloat() / b.targetValue).coerceIn(0f, 1f) else 0f
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { pVal },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = tierColor,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (b.isUnlocked)
                                "🎉 恭喜！您已成功斩获此枚勋章，真棒！继续书写，解锁更多传奇称号！"
                            else
                                "💡 种一棵树最好的时间是十年前，其次就是现在。保持书写习惯，记录属于你的独特时光！",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun DimensionChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (unit.isNotBlank()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = unit,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
