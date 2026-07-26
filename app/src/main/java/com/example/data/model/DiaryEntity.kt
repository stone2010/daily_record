package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "diaries")
data class DiaryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val notebookId: String = "default_personal",
    val title: String = "",
    val content: String = "",
    val tags: String = "", // Comma-separated tags, e.g. "Work,Idea"
    val mood: String = "", // e.g. "开心", "宁静", "焦虑", "沮丧", "充沛", "治愈"
    val weather: String = "", // e.g. "晴朗", "多云", "阴天", "下雨", "雪天"
    val imageUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val isSynced: Boolean = false,
    val syncedAt: Long? = null,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val wordCount: Int = 0,
    val lastAccessedAt: Long? = System.currentTimeMillis()
) {
    fun getTagList(): List<String> {
        if (tags.isBlank()) return emptyList()
        return tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun getDisplayTitle(): String {
        if (title.isNotBlank()) return title
        if (content.isBlank()) return "无标题日记"
        val cleanContent = content.trim()
        return if (cleanContent.length <= 20) cleanContent else cleanContent.take(20) + "..."
    }
}
