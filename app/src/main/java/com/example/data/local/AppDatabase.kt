package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Lesson
import com.example.data.model.LessonContent
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Database(
    entities = [LessonEntity::class, SyncQueueEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonDao(): LessonDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val moshi: Moshi by lazy {
            Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
        }

        private val contentAdapter by lazy {
            moshi.adapter(LessonContent::class.java)
        }

        fun toEntity(lesson: Lesson): LessonEntity {
            return LessonEntity(
                id = lesson.id,
                orderIndex = lesson.orderIndex,
                titleUz = lesson.titleUz,
                titleRu = lesson.titleRu,
                level = lesson.level,
                category = lesson.category,
                durationMinutes = lesson.durationMinutes,
                xpReward = lesson.xpReward,
                contentJson = contentAdapter.toJson(lesson.content),
                isAiGenerated = lesson.isAiGenerated,
                isCompleted = lesson.isCompleted,
                bestAccuracy = lesson.bestAccuracy,
                completedAt = lesson.completedAt,
                createdAt = lesson.createdAt
            )
        }

        fun fromEntity(entity: LessonEntity): Lesson? {
            val content = runCatching { contentAdapter.fromJson(entity.contentJson) }.getOrNull()
                ?: return null
            return Lesson(
                id = entity.id,
                orderIndex = entity.orderIndex,
                titleUz = entity.titleUz,
                titleRu = entity.titleRu,
                level = entity.level,
                category = entity.category,
                durationMinutes = entity.durationMinutes,
                xpReward = entity.xpReward,
                content = content,
                isAiGenerated = entity.isAiGenerated,
                isCompleted = entity.isCompleted,
                bestAccuracy = entity.bestAccuracy,
                completedAt = entity.completedAt,
                createdAt = entity.createdAt
            )
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "qalqon_russian_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
