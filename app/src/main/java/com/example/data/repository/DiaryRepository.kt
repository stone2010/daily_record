package com.example.data.repository

import com.example.data.dao.DiaryDao
import com.example.data.dao.NotebookDao
import com.example.data.model.DiaryEntity
import com.example.data.model.NotebookEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.SupabaseService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class DiaryRepository(
    private val diaryDao: DiaryDao,
    private val notebookDao: NotebookDao,
    private val userPreferences: UserPreferencesRepository,
    private val supabaseService: SupabaseService = SupabaseService()
) {
    val allDiaries: Flow<List<DiaryEntity>> = diaryDao.getAllDiaries()
    val allNotebooks: Flow<List<NotebookEntity>> = notebookDao.getAllNotebooks()
    val favoriteDiaries: Flow<List<DiaryEntity>> = diaryDao.getFavoriteDiaries()

    val quickModeFlow = userPreferences.quickModeFlow
    val autoSyncFlow = userPreferences.autoSyncFlow
    val fontSizeFlow = userPreferences.fontSizeFlow
    val themeColorFlow = userPreferences.themeColorFlow
    val startupScreenFlow = userPreferences.startupScreenFlow
    val customQuotesFlow = userPreferences.customQuotesFlow
    val userIdFlow = userPreferences.userIdFlow
    val userEmailFlow = userPreferences.userEmailFlow

    fun getDiaryById(id: String): Flow<DiaryEntity?> = diaryDao.getDiaryById(id)

    fun searchDiaries(query: String): Flow<List<DiaryEntity>> = diaryDao.searchDiaries(query)

    fun getDiariesByNotebook(notebookId: String): Flow<List<DiaryEntity>> =
        diaryDao.getDiariesByNotebook(notebookId)

    suspend fun saveDiary(diary: DiaryEntity) {
        val wordCount = diary.content.trim().count { !it.isWhitespace() }
        val now = System.currentTimeMillis()
        val userId = userPreferences.userIdFlow.first() ?: ""
        val token = userPreferences.userTokenFlow.first()
        val autoSync = userPreferences.autoSyncFlow.first()

        var updatedDiary = diary.copy(
            wordCount = wordCount,
            updatedAt = now,
            userId = if (userId.isNotEmpty()) userId else diary.userId
        )

        // If auto sync is on and user is logged in, attempt to sync to Supabase right away
        if (autoSync && userId.isNotEmpty() && !token.isNullOrEmpty()) {
            val success = supabaseService.upsertRemoteDiaries(listOf(updatedDiary), userId, token)
            if (success) {
                updatedDiary = updatedDiary.copy(isSynced = true, syncedAt = now)
            }
        }

        diaryDao.insertDiary(updatedDiary)
    }

    suspend fun togglePin(id: String) {
        val diary = diaryDao.getDiaryByIdOnce(id) ?: return
        val updated = diary.copy(
            isPinned = !diary.isPinned,
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        saveDiary(updated)
    }

    suspend fun toggleFavorite(id: String) {
        val diary = diaryDao.getDiaryByIdOnce(id) ?: return
        val updated = diary.copy(
            isFavorite = !diary.isFavorite,
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )
        saveDiary(updated)
    }

    suspend fun deleteDiary(id: String) {
        val userId = userPreferences.userIdFlow.first() ?: ""
        val token = userPreferences.userTokenFlow.first()
        val autoSync = userPreferences.autoSyncFlow.first()
        val now = System.currentTimeMillis()

        diaryDao.softDeleteDiary(id, now)

        if (autoSync && userId.isNotEmpty() && !token.isNullOrEmpty()) {
            val diary = diaryDao.getDiaryByIdOnce(id)
            if (diary != null) {
                supabaseService.upsertRemoteDiaries(listOf(diary), userId, token)
            }
        }
    }

    suspend fun syncWithCloud(): Result<String> {
        val userId = userPreferences.userIdFlow.first()
        val token = userPreferences.userTokenFlow.first()

        if (userId.isNullOrEmpty() || token.isNullOrEmpty()) {
            return Result.failure(Exception("请先在设置中登录账号"))
        }

        return try {
            // 1. Push local unsynced entries
            val unsynced = diaryDao.getUnsyncedDiaries()
            if (unsynced.isNotEmpty()) {
                val pushSuccess = supabaseService.upsertRemoteDiaries(unsynced, userId, token)
                if (pushSuccess) {
                    val now = System.currentTimeMillis()
                    val syncedLocal = unsynced.map { it.copy(isSynced = true, syncedAt = now) }
                    diaryDao.insertDiaries(syncedLocal)
                }
            }

            // 2. Fetch remote entries
            val remoteDiaries = supabaseService.fetchRemoteDiaries(userId, token)
            var mergedCount = 0

            for (remote in remoteDiaries) {
                val local = diaryDao.getDiaryByIdOnce(remote.id)
                if (local == null) {
                    diaryDao.insertDiary(remote.copy(isSynced = true))
                    mergedCount++
                } else {
                    // Conflict resolution: compare updatedAt
                    if (remote.updatedAt > local.updatedAt) {
                        diaryDao.insertDiary(remote.copy(isSynced = true))
                        mergedCount++
                    } else if (local.updatedAt > remote.updatedAt) {
                        // Push local version to cloud
                        supabaseService.upsertRemoteDiaries(listOf(local), userId, token)
                        diaryDao.insertDiary(local.copy(isSynced = true, syncedAt = System.currentTimeMillis()))
                    }
                }
            }

            Result.success("同步成功！已同步云端 ${remoteDiaries.size} 条数据")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Notebook management
    suspend fun addNotebook(name: String, colorHex: String = "#3B82F6") {
        val newNotebook = NotebookEntity(
            id = "custom_" + System.currentTimeMillis(),
            name = name,
            colorHex = colorHex,
            isDefault = false
        )
        notebookDao.insertNotebook(newNotebook)
    }

    suspend fun renameNotebook(id: String, newName: String) {
        if (newName.isNotBlank()) {
            notebookDao.renameNotebook(id, newName.trim())
        }
    }

    suspend fun deleteNotebook(id: String) {
        diaryDao.moveDiariesToDefaultNotebook(id)
        notebookDao.deleteNotebook(id)
    }

    suspend fun moveDiaryToNotebook(diaryId: String, newNotebookId: String) {
        diaryDao.moveDiaryToNotebook(diaryId, newNotebookId)
    }

    // Auth actions
    suspend fun signUp(email: String, password: String): SupabaseService.AuthResult {
        val result = supabaseService.signUp(email, password)
        if (result.success && result.userId != null && result.token != null) {
            userPreferences.setUserSession(result.userId, email, result.token)
        }
        return result
    }

    suspend fun signIn(email: String, password: String): SupabaseService.AuthResult {
        val result = supabaseService.signIn(email, password)
        if (result.success && result.userId != null && result.token != null) {
            userPreferences.setUserSession(result.userId, email, result.token)
        }
        return result
    }

    suspend fun signOut() {
        userPreferences.clearUserSession()
    }

    // Export & Import
    suspend fun exportToJson(): String {
        val diaries = diaryDao.getAllDiariesDirect()
        val array = JSONArray()
        for (d in diaries) {
            val obj = JSONObject().apply {
                put("id", d.id)
                put("userId", d.userId)
                put("notebookId", d.notebookId)
                put("title", d.title)
                put("content", d.content)
                put("tags", d.tags)
                put("createdAt", d.createdAt)
                put("updatedAt", d.updatedAt)
                put("isPinned", d.isPinned)
                put("isFavorite", d.isFavorite)
                put("wordCount", d.wordCount)
            }
            array.put(obj)
        }
        return array.toString(2)
    }

    suspend fun exportToMarkdown(): String {
        val diaries = diaryDao.getAllDiariesDirect()
        val sb = StringBuilder()
        sb.append("# 个人日记导出文件\n\n")
        sb.append("导出时间: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}\n")
        sb.append("总条数: ${diaries.size}\n\n---\n\n")

        for (d in diaries) {
            val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(d.createdAt))
            sb.append("## ${d.getDisplayTitle()}\n\n")
            sb.append("- **时间**: $dateStr\n")
            if (d.tags.isNotBlank()) {
                sb.append("- **标签**: ${d.tags}\n")
            }
            sb.append("\n${d.content}\n\n---\n\n")
        }
        return sb.toString()
    }

    suspend fun importFromJson(jsonStr: String): Result<Int> {
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<DiaryEntity>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    DiaryEntity(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        userId = obj.optString("userId", ""),
                        notebookId = obj.optString("notebookId", "default_personal"),
                        title = obj.optString("title", ""),
                        content = obj.optString("content", ""),
                        tags = obj.optString("tags", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false),
                        isFavorite = obj.optBoolean("isFavorite", false),
                        wordCount = obj.optInt("wordCount", 0)
                    )
                )
            }
            diaryDao.insertDiaries(list)
            Result.success(list.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Preferences setters
    suspend fun setQuickMode(enabled: Boolean) = userPreferences.setQuickMode(enabled)
    suspend fun setAutoSync(enabled: Boolean) = userPreferences.setAutoSync(enabled)
    suspend fun setFontSize(size: String) = userPreferences.setFontSize(size)
    suspend fun setThemeColor(color: String) = userPreferences.setThemeColor(color)
    suspend fun setStartupScreen(screen: String) = userPreferences.setStartupScreen(screen)
    suspend fun addCustomQuote(quote: String) = userPreferences.addCustomQuote(quote)
    suspend fun removeCustomQuote(quote: String) = userPreferences.removeCustomQuote(quote)
}
