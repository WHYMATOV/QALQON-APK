package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val titleUz: String,
    val titleRu: String,
    val level: String,
    val category: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val contentJson: String,
    val isAiGenerated: Boolean,
    val isCompleted: Boolean,
    val bestAccuracy: Int,
    val completedAt: Long?,
    val createdAt: Long
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String,
    val payloadSummary: String,
    val xpDelta: Int,
    val createdAt: Long,
    val synced: Boolean = false,
    val syncedAt: Long? = null
)
