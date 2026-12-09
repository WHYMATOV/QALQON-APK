package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.model.DialogueLine
import com.example.data.model.Lesson
import com.example.data.model.LessonContent
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestion
import com.example.data.model.VocabularyItem
import com.example.data.model.WordPair
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.UUID
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val responseMimeType: String = "application/json"
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig()
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent?)

@JsonClass(generateAdapter = true)
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

@JsonClass(generateAdapter = true)
data class GeneratedLessonDto(
    val titleUz: String,
    val titleRu: String,
    val level: String,
    val category: String,
    val durationMinutes: Int,
    val xpReward: Int,
    val grammarTipTitle: String,
    val grammarTipBody: String,
    val dialogue: List<DialogueLine>,
    val vocabulary: List<VocabularyItem>,
    val questions: List<GeneratedQuestionDto>
)

@JsonClass(generateAdapter = true)
data class GeneratedQuestionDto(
    val type: String,
    val promptUz: String,
    val promptRu: String? = "",
    val options: List<String>? = emptyList(),
    val correctIndex: Int? = 0,
    val targetWords: List<String>? = emptyList(),
    val distractorWords: List<String>? = emptyList(),
    val pairs: List<WordPair>? = emptyList(),
    val explanationUz: String? = ""
)

interface GeminiRestApi {
    @POST("v1beta/models/gemini-4-hydrogen:generateContent")
    suspend fun generateLesson(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

class GeminiLessonService {
    private val api: GeminiRestApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(AppDatabase.moshi))
            .build()
            .create(GeminiRestApi::class.java)
    }

    private val dtoAdapter by lazy {
        AppDatabase.moshi.adapter(GeneratedLessonDto::class.java)
    }

    suspend fun fetchFreshLesson(
        existingTitles: List<String>,
        targetLevel: String,
        nextOrderIndex: Int
    ): Result<Lesson> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return Result.failure(
                IllegalStateException("Yangi AI darslar uchun Settings > Secrets bo'limida GEMINI_API_KEY kiriting.")
            )
        }

        val avoidList = existingTitles.takeLast(15).joinToString(", ")
        val prompt = """
            Sen o'zbek tilida so'zlashuvchi o'quvchilar uchun rus tili o'qituvchisisisan.
            Foydalanuvchi darajasi: $targetLevel.
            Quyidagi mavzular allaqachon bor, ularni TAKRORLAMA: [$avoidList].
            
            Yangi, amaliy va tez natija beradigan bitta rus tili darsi yarat (masalan: Bank va pul almashtirish, Mehmonxona bron qilish, Taksi va tirbandlik, Do'stlar bilan uchrashuv, Sport va salomatlik, Ijaraga uy olish, Texnologiya va internet, Hissiyotlar va fikr bildirish, Bozor savdolashuvi va hokazo).
            
            Faqat quyidagi JSON formatda javob qaytar:
            {
              "titleUz": "O'zbekcha qisqa sarlavha",
              "titleRu": "Ruscha sarlavha",
              "level": "$targetLevel",
              "category": "Mavzu toifasi (1-2 so'z)",
              "durationMinutes": 2,
              "xpReward": 75,
              "grammarTipTitle": "O'zbekcha 1 ta oltin qoida sarlavhasi",
              "grammarTipBody": "2-3 gaplik aniq va sodda o'zbekcha tushuntirish",
              "dialogue": [
                { "speaker": "Ism", "russian": "Ruscha gap", "pronunciation": "Lotincha talaffuzi", "uzbek": "O'zbekcha tarjimasi" }
              ],
              "vocabulary": [
                { "russian": "Ruscha so'z", "pronunciation": "Talaffuzi", "uzbek": "O'zbekcha ma'nosi", "exampleRu": "Ruscha misol", "exampleUz": "O'zbekcha tarjimasi" }
              ],
              "questions": [
                {
                  "type": "MULTIPLE_CHOICE",
                  "promptUz": "O'zbekcha savol",
                  "promptRu": "Ruscha kalit so'z",
                  "options": ["Variant 1", "Variant 2", "Variant 3", "Variant 4"],
                  "correctIndex": 0,
                  "explanationUz": "Qisqa izoh"
                },
                {
                  "type": "WORD_BUILDER",
                  "promptUz": "Gap tuzing: '...'",
                  "targetWords": ["So'z1", "So'z2", "So'z3"],
                  "distractorWords": ["Chalg'ituvchi1", "Chalg'ituvchi2"],
                  "explanationUz": "Qisqa izoh"
                },
                {
                  "type": "MATCH_PAIRS",
                  "promptUz": "So'zlarni juftlang",
                  "pairs": [
                    { "russian": "Rus1", "uzbek": "Uz1" },
                    { "russian": "Rus2", "uzbek": "Uz2" },
                    { "russian": "Rus3", "uzbek": "Uz3" },
                    { "russian": "Rus4", "uzbek": "Uz4" }
                  ],
                  "explanationUz": "Qisqa izoh"
                },
                {
                  "type": "MULTIPLE_CHOICE",
                  "promptUz": "Yana bir amaliy savol",
                  "promptRu": "Ruscha ibora",
                  "options": ["A", "B", "C", "D"],
                  "correctIndex": 1,
                  "explanationUz": "Qisqa izoh"
                }
              ]
            }
            Kamida 3 ta dialog qatori, 5 ta lug'at so'zi va 4 ta test savoli bo'lsin.
        """.trimIndent()

        return runCatching {
            val response = api.generateLesson(
                apiKey = apiKey,
                request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt))))
                )
            )
            val rawText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?.trim()
                ?: error("AI bo'sh javob qaytardi")

            val cleaned = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val dto = dtoAdapter.fromJson(cleaned)
                ?: error("AI javobini tahlil qilib bo'lmadi")

            val mappedQuestions = dto.questions.mapNotNull { q ->
                val type = when (q.type.uppercase()) {
                    "WORD_BUILDER" -> QuestionType.WORD_BUILDER
                    "MATCH_PAIRS" -> QuestionType.MATCH_PAIRS
                    else -> QuestionType.MULTIPLE_CHOICE
                }
                when (type) {
                    QuestionType.MULTIPLE_CHOICE -> {
                        val opts = q.options.orEmpty()
                        if (opts.size < 2) null else QuizQuestion(
                            type = type,
                            promptUz = q.promptUz,
                            promptRu = q.promptRu.orEmpty(),
                            options = opts,
                            correctIndex = (q.correctIndex ?: 0).coerceIn(0, opts.lastIndex),
                            explanationUz = q.explanationUz.orEmpty()
                        )
                    }
                    QuestionType.WORD_BUILDER -> {
                        val target = q.targetWords.orEmpty()
                        if (target.isEmpty()) null else QuizQuestion(
                            type = type,
                            promptUz = q.promptUz,
                            targetWords = target,
                            distractorWords = q.distractorWords.orEmpty(),
                            explanationUz = q.explanationUz.orEmpty()
                        )
                    }
                    QuestionType.MATCH_PAIRS -> {
                        val pairs = q.pairs.orEmpty()
                        if (pairs.size < 2) null else QuizQuestion(
                            type = type,
                            promptUz = q.promptUz,
                            pairs = pairs.take(4),
                            explanationUz = q.explanationUz.orEmpty()
                        )
                    }
                }
            }

            require(dto.dialogue.isNotEmpty() && dto.vocabulary.isNotEmpty() && mappedQuestions.isNotEmpty()) {
                "Yaratilgan dars to'liq emas"
            }

            Lesson(
                id = "ai_${UUID.randomUUID().toString().take(8)}",
                orderIndex = nextOrderIndex,
                titleUz = dto.titleUz,
                titleRu = dto.titleRu,
                level = dto.level.ifBlank { targetLevel },
                category = dto.category.ifBlank { "AI Yangi" },
                durationMinutes = dto.durationMinutes.coerceIn(1, 5),
                xpReward = dto.xpReward.coerceIn(50, 120),
                content = LessonContent(
                    grammarTipTitle = dto.grammarTipTitle,
                    grammarTipBody = dto.grammarTipBody,
                    dialogue = dto.dialogue,
                    vocabulary = dto.vocabulary,
                    questions = mappedQuestions
                ),
                isAiGenerated = true,
                isCompleted = false,
                bestAccuracy = 0,
                completedAt = null,
                createdAt = System.currentTimeMillis()
            )
        }
    }
}
