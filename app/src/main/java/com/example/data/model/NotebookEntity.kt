package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notebooks")
data class NotebookEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String = "book",
    val colorHex: String = "#3B82F6",
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
