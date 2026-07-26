package com.example.data.dao

import androidx.room.*
import com.example.data.model.DiaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diaries WHERE isDeleted = 0 ORDER BY isPinned DESC, createdAt DESC")
    fun getAllDiaries(): Flow<List<DiaryEntity>>

    @Query("SELECT * FROM diaries WHERE isDeleted = 0 AND id = :id LIMIT 1")
    fun getDiaryById(id: String): Flow<DiaryEntity?>

    @Query("SELECT * FROM diaries WHERE isDeleted = 0 AND id = :id LIMIT 1")
    suspend fun getDiaryByIdOnce(id: String): DiaryEntity?

    @Query("SELECT * FROM diaries WHERE isDeleted = 0 AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') ORDER BY isPinned DESC, createdAt DESC")
    fun searchDiaries(query: String): Flow<List<DiaryEntity>>

    @Query("SELECT * FROM diaries WHERE isDeleted = 0 AND isFavorite = 1 ORDER BY isPinned DESC, createdAt DESC")
    fun getFavoriteDiaries(): Flow<List<DiaryEntity>>

    @Query("SELECT * FROM diaries WHERE isDeleted = 0 AND notebookId = :notebookId ORDER BY isPinned DESC, createdAt DESC")
    fun getDiariesByNotebook(notebookId: String): Flow<List<DiaryEntity>>

    @Query("UPDATE diaries SET notebookId = :newNotebookId, updatedAt = :updatedAt, isSynced = 0 WHERE id = :diaryId")
    suspend fun moveDiaryToNotebook(diaryId: String, newNotebookId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE diaries SET notebookId = 'default_personal', updatedAt = :updatedAt, isSynced = 0 WHERE notebookId = :oldNotebookId")
    suspend fun moveDiariesToDefaultNotebook(oldNotebookId: String, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiary(diary: DiaryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiaries(diaries: List<DiaryEntity>)

    @Update
    suspend fun updateDiary(diary: DiaryEntity)

    @Query("UPDATE diaries SET isDeleted = 1, updatedAt = :updatedAt, isSynced = 0 WHERE id = :id")
    suspend fun softDeleteDiary(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM diaries WHERE id = :id")
    suspend fun hardDeleteDiary(id: String)

    @Query("SELECT * FROM diaries WHERE isSynced = 0")
    suspend fun getUnsyncedDiaries(): List<DiaryEntity>

    @Query("SELECT * FROM diaries")
    suspend fun getAllDiariesDirect(): List<DiaryEntity>

    @Query("DELETE FROM diaries")
    suspend fun deleteAllDiaries()
}
