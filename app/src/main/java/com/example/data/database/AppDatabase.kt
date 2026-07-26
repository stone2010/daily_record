package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.DiaryDao
import com.example.data.dao.NotebookDao
import com.example.data.model.DiaryEntity
import com.example.data.model.NotebookEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [DiaryEntity::class, NotebookEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun diaryDao(): DiaryDao
    abstract fun notebookDao(): NotebookDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "diary_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate default notebooks
                        CoroutineScope(Dispatchers.IO).launch {
                            getDatabase(context).notebookDao().insertNotebooks(
                                listOf(
                                    NotebookEntity(
                                        id = "default_personal",
                                        name = "个人日记",
                                        iconName = "person",
                                        colorHex = "#3B82F6",
                                        isDefault = true
                                    ),
                                    NotebookEntity(
                                        id = "default_work",
                                        name = "工作记录",
                                        iconName = "work",
                                        colorHex = "#8B5CF6",
                                        isDefault = true
                                    ),
                                    NotebookEntity(
                                        id = "default_inspiration",
                                        name = "灵感笔记",
                                        iconName = "lightbulb",
                                        colorHex = "#10B981",
                                        isDefault = true
                                    )
                                )
                            )
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
