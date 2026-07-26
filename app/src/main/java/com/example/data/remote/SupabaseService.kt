package com.example.data.remote

import com.example.data.model.DiaryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class SupabaseService {

    private val supabaseUrl = "https://buiwmwjbizeesfhmoxsc.supabase.co"
    private val anonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImJ1aXdtd2piaXplZXNmaG1veHNjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMxNDUzNTcsImV4cCI6MjA5ODcyMTM1N30.jWFvuLLbGd5ZrFJ-aI4YvgsOu6OdzqpE8FUyFkgAcFE"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    data class AuthResult(
        val success: Boolean,
        val userId: String? = null,
        val email: String? = null,
        val token: String? = null,
        val errorMessage: String? = null
    )

    suspend fun signUp(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("email", email)
                put("password", password)
            }
            val request = Request.Builder()
                .url("$supabaseUrl/auth/v1/signup")
                .addHeader("apikey", anonKey)
                .post(jsonBody.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val responseStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val jsonObj = JSONObject(responseStr)
                    val userObj = jsonObj.optJSONObject("user")
                    val userId = userObj?.optString("id") ?: jsonObj.optString("id")
                    val token = jsonObj.optString("access_token", anonKey)
                    AuthResult(success = true, userId = userId, email = email, token = token)
                } else {
                    val errMsg = try {
                        JSONObject(responseStr).optString("msg", responseStr)
                    } catch (e: Exception) {
                        "注册失败: HTTP ${response.code}"
                    }
                    AuthResult(success = false, errorMessage = errMsg)
                }
            }
        } catch (e: Exception) {
            AuthResult(success = false, errorMessage = e.message ?: "网络连接失败")
        }
    }

    suspend fun signIn(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("email", email)
                put("password", password)
            }
            val request = Request.Builder()
                .url("$supabaseUrl/auth/v1/token?grant_type=password")
                .addHeader("apikey", anonKey)
                .post(jsonBody.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val responseStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val jsonObj = JSONObject(responseStr)
                    val token = jsonObj.optString("access_token")
                    val userObj = jsonObj.optJSONObject("user")
                    val userId = userObj?.optString("id") ?: ""
                    AuthResult(success = true, userId = userId, email = email, token = token)
                } else {
                    val errMsg = try {
                        JSONObject(responseStr).optString("error_description", "登录失败，请检查账号密码")
                    } catch (e: Exception) {
                        "登录失败"
                    }
                    AuthResult(success = false, errorMessage = errMsg)
                }
            }
        } catch (e: Exception) {
            AuthResult(success = false, errorMessage = e.message ?: "网络连接失败")
        }
    }

    suspend fun fetchRemoteDiaries(userId: String, token: String): List<DiaryEntity> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/diaries?user_id=eq.$userId&is_deleted=eq.false")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $token")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val responseStr = response.body?.string() ?: "[]"
                val jsonArray = JSONArray(responseStr)
                val list = mutableListOf<DiaryEntity>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val tagsJson = obj.optJSONArray("tags")
                    val tagsList = mutableListOf<String>()
                    if (tagsJson != null) {
                        for (j in 0 until tagsJson.length()) {
                            tagsList.add(tagsJson.getString(j))
                        }
                    }
                    val createdAtIso = obj.optString("created_at")
                    val updatedAtIso = obj.optString("updated_at")

                    val createdAtMs = parseIsoToMs(createdAtIso)
                    val updatedAtMs = parseIsoToMs(updatedAtIso)

                    list.add(
                        DiaryEntity(
                            id = obj.getString("id"),
                            userId = obj.optString("user_id", userId),
                            notebookId = obj.optString("notebook_id", "default_personal"),
                            title = obj.optString("title", ""),
                            content = obj.optString("content", ""),
                            tags = tagsList.joinToString(","),
                            createdAt = createdAtMs,
                            updatedAt = updatedAtMs,
                            isDeleted = obj.optBoolean("is_deleted", false),
                            isSynced = true,
                            syncedAt = System.currentTimeMillis(),
                            isPinned = obj.optBoolean("is_pinned", false),
                            isFavorite = obj.optBoolean("is_favorite", false),
                            wordCount = obj.optInt("word_count", 0)
                        )
                    )
                }
                list
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun upsertRemoteDiaries(diaries: List<DiaryEntity>, userId: String, token: String): Boolean = withContext(Dispatchers.IO) {
        if (diaries.isEmpty()) return@withContext true
        try {
            val jsonArray = JSONArray()
            for (d in diaries) {
                val tagsArr = JSONArray()
                d.getTagList().forEach { tagsArr.put(it) }

                val obj = JSONObject().apply {
                    put("id", d.id)
                    put("user_id", if (d.userId.isNotEmpty()) d.userId else userId)
                    put("notebook_id", d.notebookId)
                    put("title", d.title)
                    put("content", d.content)
                    put("tags", tagsArr)
                    put("is_deleted", d.isDeleted)
                    put("is_pinned", d.isPinned)
                    put("is_favorite", d.isFavorite)
                    put("word_count", d.wordCount)
                    put("created_at", formatMsToIso(d.createdAt))
                    put("updated_at", formatMsToIso(d.updatedAt))
                }
                jsonArray.put(obj)
            }

            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/diaries")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Prefer", "resolution=merge-duplicates")
                .post(jsonArray.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun parseIsoToMs(isoStr: String?): Long {
        if (isoStr.isNull_orBlank()) return System.currentTimeMillis()
        return try {
            Instant.parse(isoStr).toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    private fun formatMsToIso(ms: Long): String {
        return try {
            Instant.ofEpochMilli(ms).toString()
        } catch (e: Exception) {
            Instant.now().toString()
        }
    }

    private fun String?.isNull_orBlank(): Boolean = this == null || this.trim().isEmpty()
}
