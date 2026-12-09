package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY orderIndex ASC, createdAt ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons ORDER BY orderIndex ASC, createdAt ASC")
    suspend fun getAllLessonsOnce(): List<LessonEntity>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): LessonEntity?

    @Query("SELECT * FROM lessons WHERE isCompleted = 0 ORDER BY orderIndex ASC, createdAt ASC LIMIT 1")
    suspend fun getNextUncompletedLesson(): LessonEntity?

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM lessons WHERE isCompleted = 0")
    suspend fun getUncompletedCount(): Int

    @Query("SELECT MAX(orderIndex) FROM lessons")
    suspend fun getMaxOrderIndex(): Int?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(lesson: LessonEntity)

    @Query("UPDATE lessons SET isCompleted = 1, bestAccuracy = CASE WHEN :accuracy > bestAccuracy THEN :accuracy ELSE bestAccuracy END, completedAt = :completedAt WHERE id = :lessonId")
    suspend fun markLessonCompleted(lessonId: String, accuracy: Int, completedAt: Long)

    @Insert
    suspend fun enqueueSyncEvent(event: SyncQueueEntity)

    @Query("SELECT * FROM sync_queue WHERE synced = 0 ORDER BY createdAt ASC")
    suspend fun getPendingSyncEvents(): List<SyncQueueEntity>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE synced = 0")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT * FROM sync_queue ORDER BY createdAt DESC LIMIT 20")
    fun observeRecentSyncEvents(): Flow<List<SyncQueueEntity>>

    @Query("UPDATE sync_queue SET synced = 1, syncedAt = :syncedAt WHERE id IN (:ids)")
    suspend fun markEventsSynced(ids: List<Long>, syncedAt: Long)
}
