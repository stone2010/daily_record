package com.example.data.dao

import androidx.room.*
import com.example.data.model.NotebookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {
    @Query("SELECT * FROM notebooks ORDER BY isDefault DESC, createdAt ASC")
    fun getAllNotebooks(): Flow<List<NotebookEntity>>

    @Query("SELECT * FROM notebooks")
    suspend fun getAllNotebooksDirect(): List<NotebookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotebook(notebook: NotebookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotebooks(notebooks: List<NotebookEntity>)

    @Query("UPDATE notebooks SET name = :newName WHERE id = :id")
    suspend fun renameNotebook(id: String, newName: String)

    @Query("DELETE FROM notebooks WHERE id = :id AND isDefault = 0")
    suspend fun deleteNotebook(id: String)
}
