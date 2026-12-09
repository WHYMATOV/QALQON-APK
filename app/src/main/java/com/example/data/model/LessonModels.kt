package com.example.data.model

import com.squareup.moshi.JsonClass

enum class QuestionType {
    MULTIPLE_CHOICE,
    WORD_BUILDER,
    MATCH_PAIRS
}

@JsonClass(generateAdapter = true)
data class DialogueLine(
    val speaker: String,
    val russian: String,
    val pronunciation: String,
    val uzbek: String
)

@JsonClass(generateAdapter = true)
data class VocabularyItem(
    val russian: String,
    val pronunciation: String,
    val uzbek: String,
    val exampleRu: String,
    val exampleUz: String
)

@JsonClass(generateAdapter = true)
data class WordPair(
    val russian: String,
    val uzbek: String
)

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val type: QuestionType,
    val promptUz: String,
    val promptRu: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val targetWords: List<String> = emptyList(),
    val distractorWords: List<String> = emptyList(),
    val pairs: List<WordPair> = emptyList(),
    val explanationUz: String = ""
)

@JsonClass(generateAdapter = true)
data class LessonContent(
    val grammarTipTitle: String,
    val grammarTipBody: String,
    val dialogue: List<DialogueLine>,
    val vocabulary: List<VocabularyItem>,
    val questions: List<QuizQuestion>
)

data class Lesson(
    val id: String,
    val orderIndex: Int,
    val titleUz: String,
    val titleRu: String,
    val level: String,
    val category: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val content: LessonContent,
    val isAiGenerated: Boolean,
    val isCompleted: Boolean,
    val bestAccuracy: Int,
    val completedAt: Long?,
    val createdAt: Long
)

data class BlockedAppOption(
    val packageName: String,
    val displayName: String,
    val categoryLabel: String,
    val defaultBlocked: Boolean = false
)

object KnownDistractingApps {
    val presets = listOf(
        BlockedAppOption("com.instagram.android", "Instagram", "Ijtimoiy tarmoq", defaultBlocked = true),
        BlockedAppOption("com.zhiliaoapp.musically", "TikTok", "Qisqa videolar", defaultBlocked = true),
        BlockedAppOption("com.ss.android.ugc.trill", "TikTok (Global)", "Qisqa videolar", defaultBlocked = true),
        BlockedAppOption("com.google.android.youtube", "YouTube", "Video platforma", defaultBlocked = true),
        BlockedAppOption("org.telegram.messenger", "Telegram", "Messenjer", defaultBlocked = false),
        BlockedAppOption("com.facebook.katana", "Facebook", "Ijtimoiy tarmoq", defaultBlocked = false),
        BlockedAppOption("com.twitter.android", "X (Twitter)", "Yangiliklar", defaultBlocked = false),
        BlockedAppOption("com.instagram.barcelona", "Threads", "Ijtimoiy tarmoq", defaultBlocked = false),
        BlockedAppOption("com.reddit.frontpage", "Reddit", "Forum", defaultBlocked = false)
    )

    fun resolveName(packageName: String): String {
        return presets.firstOrNull { it.packageName == packageName }?.displayName
            ?: packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}
