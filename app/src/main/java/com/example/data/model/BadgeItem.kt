package com.example.data.model

data class BadgeItem(
    val id: String,
    val title: String,
    val desc: String,
    val icon: String,
    val isUnlocked: Boolean,
    val progressText: String,
    val category: String = "基础", // "打卡", "字数", "习惯", "探索"
    val currentValue: Int = 0,
    val targetValue: Int = 1,
    val xpReward: Int = 50,
    val levelTier: String = "青铜" // "青铜", "白银", "黄金", "钻石"
)

data class UserLevelInfo(
    val level: Int,
    val title: String,
    val currentXp: Int,
    val nextLevelXp: Int,
    val currentLevelBaseXp: Int,
    val totalUnlockedBadges: Int,
    val totalBadgesCount: Int
)

