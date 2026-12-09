package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Lesson
import com.example.data.model.QuestionType
import com.example.data.model.QuizQuestion
import com.example.ui.components.GameCard
import com.example.ui.components.SpeakButton
import com.example.ui.components.TactileGameButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralRed
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.SkyCyrillic
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class LessonStage {
    READING,
    VOCABULARY,
    QUIZ,
    VICTORY
}

@Composable
fun LessonPlayerScreen(
    lesson: Lesson,
    isGatekeeperMode: Boolean,
    blockedAppName: String,
    strictMode: Boolean,
    graceMinutes: Int,
    onSpeak: (String, Boolean) -> Unit,
    onLessonFinished: (accuracy: Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var stage by remember(lesson.id) { mutableStateOf(LessonStage.READING) }
    var vocabIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var questionIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }
    var totalAttempts by remember(lesson.id) { mutableIntStateOf(0) }
    var combo by remember(lesson.id) { mutableIntStateOf(0) }

    val totalSteps = 2 + lesson.content.questions.size
    val currentStep = when (stage) {
        LessonStage.READING -> 1
        LessonStage.VOCABULARY -> 2
        LessonStage.QUIZ -> 2 + questionIndex + 1
        LessonStage.VICTORY -> totalSteps
    }
    val progress by animateFloatAsState(
        targetValue = (currentStep.toFloat() / totalSteps.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(250),
        label = "lessonProgress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isGatekeeperMode && stage != LessonStage.VICTORY) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CoralRed.copy(alpha = 0.14f))
                    .border(1.dp, CoralRed.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = CoralRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$blockedAppName to'xtatildi · Ochish uchun darsni yakunlang",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Top bar with progress and optional close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isGatekeeperMode || !strictMode || stage == LessonStage.VICTORY) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yopish",
                        tint = TextSecondary
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = EmeraldPrimary,
                trackColor = SurfaceElevated
            )

            Spacer(modifier = Modifier.width(12.dp))

            if (combo >= 2 && stage == LessonStage.QUIZ) {
                Text(
                    text = "x$combo 🔥",
                    color = AmberGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            } else {
                Text(
                    text = "${lesson.level} · +${lesson.xpReward} XP",
                    color = EmeraldPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedContent(
            targetState = stage,
            modifier = Modifier.weight(1f),
            label = "stageTransition"
        ) { activeStage ->
            when (activeStage) {
                LessonStage.READING -> {
                    ReadingStageContent(
                        lesson = lesson,
                        onSpeak = onSpeak,
                        onContinue = {
                            if (lesson.content.vocabulary.isNotEmpty()) {
                                stage = LessonStage.VOCABULARY
                            } else if (lesson.content.questions.isNotEmpty()) {
                                stage = LessonStage.QUIZ
                            } else {
                                onLessonFinished(100)
                                stage = LessonStage.VICTORY
                            }
                        }
                    )
                }

                LessonStage.VOCABULARY -> {
                    val vocabList = lesson.content.vocabulary
                    val item = vocabList[vocabIndex.coerceIn(0, vocabList.lastIndex)]
                    VocabularyStageContent(
                        item = item,
                        index = vocabIndex,
                        total = vocabList.size,
                        onSpeak = onSpeak,
                        onNext = {
                            if (vocabIndex < vocabList.lastIndex) {
                                vocabIndex++
                            } else if (lesson.content.questions.isNotEmpty()) {
                                stage = LessonStage.QUIZ
                            } else {
                                onLessonFinished(100)
                                stage = LessonStage.VICTORY
                            }
                        },
                        onSkipToQuiz = {
                            if (lesson.content.questions.isNotEmpty()) {
                                stage = LessonStage.QUIZ
                            } else {
                                onLessonFinished(100)
                                stage = LessonStage.VICTORY
                            }
                        }
                    )
                }

                LessonStage.QUIZ -> {
                    val questions = lesson.content.questions
                    val q = questions[questionIndex]
                    QuizStageContent(
                        question = q,
                        questionNumber = questionIndex + 1,
                        totalQuestions = questions.size,
                        onSpeak = onSpeak,
                        onAnswered = { wasCleanSuccess ->
                            totalAttempts++
                            if (wasCleanSuccess) {
                                correctCount++
                                combo++
                            } else {
                                combo = 0
                            }
                            if (questionIndex < questions.lastIndex) {
                                questionIndex++
                            } else {
                                val accuracy = if (totalAttempts == 0) 100
                                else ((correctCount * 100f) / totalAttempts).toInt().coerceIn(50, 100)
                                onLessonFinished(accuracy)
                                stage = LessonStage.VICTORY
                            }
                        }
                    )
                }

                LessonStage.VICTORY -> {
                    val finalAccuracy = if (totalAttempts == 0) 100
                    else ((correctCount * 100f) / totalAttempts).toInt().coerceIn(50, 100)
                    VictoryStageContent(
                        lesson = lesson,
                        accuracy = finalAccuracy,
                        isGatekeeperMode = isGatekeeperMode,
                        blockedAppName = blockedAppName,
                        graceMinutes = graceMinutes,
                        onDone = onExit
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingStageContent(
    lesson: Lesson,
    onSpeak: (String, Boolean) -> Unit,
    onContinue: () -> Unit
) {
    var showUzbek by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "1-BOSQICH · QOIDA VA JONLI MATN",
                color = SkyCyrillic,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = lesson.titleUz,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = lesson.titleRu,
                color = SkyCyrillic,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(14.dp))

            GameCard(
                containerColor = EmeraldSoft.copy(alpha = 0.35f),
                borderColor = EmeraldPrimary.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lesson.content.grammarTipTitle,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lesson.content.grammarTipBody,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jonli suhbat (Matn)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = if (showUzbek) "Tarjimani yashirish" else "Tarjimani ko'rsatish",
                    color = AmberGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showUzbek = !showUzbek }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            lesson.content.dialogue.forEach { line ->
                GameCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    containerColor = SurfaceCard
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = line.speaker,
                            color = AmberGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SpeakButton(
                                onClick = { onSpeak(line.russian, false) },
                                label = "Eshitish"
                            )
                            IconButton(
                                onClick = { onSpeak(line.russian, true) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceElevated)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SlowMotionVideo,
                                    contentDescription = "Sekin eshitish",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = line.russian,
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp
                    )
                    Text(
                        text = "[${line.pronunciation}]",
                        color = SkyCyrillic,
                        fontSize = 13.sp
                    )
                    if (showUzbek) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = line.uzbek,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        TactileGameButton(
            text = "So'zlarni yodlash ->",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun VocabularyStageContent(
    item: com.example.data.model.VocabularyItem,
    index: Int,
    total: Int,
    onSpeak: (String, Boolean) -> Unit,
    onNext: () -> Unit,
    onSkipToQuiz: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2-BOSQICH · LUG'AT (${index + 1}/$total)",
                    color = AmberGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Testga o'tish",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSkipToQuiz)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            GameCard(
                containerColor = SurfaceCard,
                borderColor = SkyCyrillic.copy(alpha = 0.4f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.russian,
                        color = TextPrimary,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "[${item.pronunciation}]",
                        color = SkyCyrillic,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SpeakButton(
                            onClick = { onSpeak(item.russian, false) },
                            label = "Talaffuz"
                        )
                        SpeakButton(
                            onClick = { onSpeak(item.russian, true) },
                            label = "Sekin",
                            tint = AmberGold
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderSubtle)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = item.uzbek,
                        color = EmeraldPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            GameCard(containerColor = SurfaceElevated) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jonli misol",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    SpeakButton(
                        onClick = { onSpeak(item.exampleRu, false) },
                        label = "Eshitish"
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.exampleRu,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.exampleUz,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        TactileGameButton(
            text = if (index < total - 1) "Keyingi so'z ->" else "Testlarni boshlash ->",
            onClick = onNext,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizStageContent(
    question: QuizQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    onSpeak: (String, Boolean) -> Unit,
    onAnswered: (wasCleanSuccess: Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "3-BOSQICH · INTERAKTIV TEST ($questionNumber/$totalQuestions)",
                color = EmeraldPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = question.promptUz,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            if (question.promptRu.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SpeakButton(
                        onClick = { onSpeak(question.promptRu, false) },
                        label = "Ruscha ovozni eshitish"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            when (question.type) {
                QuestionType.MULTIPLE_CHOICE -> {
                    var selectedIdx by remember(question) { mutableIntStateOf(-1) }
                    var checked by remember(question) { mutableStateOf(false) }

                    question.options.forEachIndexed { idx, option ->
                        val isSelected = selectedIdx == idx
                        val isCorrect = idx == question.correctIndex
                        val borderColor = when {
                            !checked && isSelected -> SkyCyrillic
                            checked && isCorrect -> EmeraldPrimary
                            checked && isSelected && !isCorrect -> CoralRed
                            else -> BorderSubtle
                        }
                        val bgColor = when {
                            checked && isCorrect -> EmeraldSoft.copy(alpha = 0.45f)
                            checked && isSelected && !isCorrect -> CoralRed.copy(alpha = 0.2f)
                            isSelected -> SkyCyrillic.copy(alpha = 0.14f)
                            else -> SurfaceCard
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !checked) {
                                    selectedIdx = idx
                                    onSpeak(option, false)
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(1.5.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option,
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (checked && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (checked) {
                        FeedbackBanner(
                            isSuccess = selectedIdx == question.correctIndex,
                            explanation = question.explanationUz
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    if (!checked) {
                        TactileGameButton(
                            text = "Tekshirish",
                            enabled = selectedIdx != -1,
                            onClick = {
                                checked = true
                                haptic.performHapticFeedback(
                                    if (selectedIdx == question.correctIndex) HapticFeedbackType.LongPress
                                    else HapticFeedbackType.TextHandleMove
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        TactileGameButton(
                            text = "Davom etish ->",
                            containerColor = if (selectedIdx == question.correctIndex) EmeraldPrimary else AmberGold,
                            lipColor = if (selectedIdx == question.correctIndex) EmeraldDeep else Color(0xFFB45309),
                            onClick = { onAnswered(selectedIdx == question.correctIndex) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                QuestionType.WORD_BUILDER -> {
                    val pool = remember(question) {
                        (question.targetWords + question.distractorWords).shuffled()
                    }
                    val chosenIndices = remember(question) { mutableStateListOf<Int>() }
                    var checked by remember(question) { mutableStateOf(false) }

                    val builtSentence = chosenIndices.map { pool[it] }
                    val isRight = builtSentence == question.targetWords

                    // Answer slot
                    GameCard(
                        containerColor = SurfaceElevated,
                        borderColor = when {
                            checked && isRight -> EmeraldPrimary
                            checked && !isRight -> CoralRed
                            else -> BorderSubtle
                        }
                    ) {
                        if (chosenIndices.isEmpty()) {
                            Text(
                                text = "Pastdagi so'zlarni tartib bilan bosing...",
                                color = TextSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 14.dp)
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chosenIndices.forEachIndexed { pos, poolIdx ->
                                    WordTileChip(
                                        text = pool[poolIdx],
                                        selected = true,
                                        enabled = !checked,
                                        onClick = { chosenIndices.removeAt(pos) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pool.forEachIndexed { idx, word ->
                            val alreadyUsed = chosenIndices.contains(idx)
                            WordTileChip(
                                text = word,
                                selected = false,
                                enabled = !alreadyUsed && !checked,
                                dimmed = alreadyUsed,
                                onClick = {
                                    chosenIndices.add(idx)
                                    onSpeak(word, false)
                                }
                            )
                        }
                    }

                    if (checked) {
                        Spacer(modifier = Modifier.height(14.dp))
                        val correctText = question.targetWords.joinToString(" ")
                        FeedbackBanner(
                            isSuccess = isRight,
                            explanation = if (isRight) question.explanationUz else "To'g'ri javob: $correctText. ${question.explanationUz}"
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    if (!checked) {
                        TactileGameButton(
                            text = "Tekshirish",
                            enabled = chosenIndices.isNotEmpty(),
                            onClick = {
                                checked = true
                                onSpeak(question.targetWords.joinToString(" "), false)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        TactileGameButton(
                            text = "Davom etish ->",
                            containerColor = if (isRight) EmeraldPrimary else AmberGold,
                            lipColor = if (isRight) EmeraldDeep else Color(0xFFB45309),
                            onClick = { onAnswered(isRight) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                QuestionType.MATCH_PAIRS -> {
                    val leftItems = remember(question) { question.pairs.map { it.russian }.shuffled() }
                    val rightItems = remember(question) { question.pairs.map { it.uzbek }.shuffled() }
                    val matchedPairs = remember(question) { mutableStateListOf<String>() }
                    var selectedRu by remember(question) { mutableStateOf<String?>(null) }
                    var selectedUz by remember(question) { mutableStateOf<String?>(null) }
                    var hadMistake by remember(question) { mutableStateOf(false) }

                    fun tryEvaluateMatch(ru: String?, uz: String?) {
                        if (ru == null || uz == null) return
                        val match = question.pairs.any { it.russian == ru && it.uzbek == uz }
                        if (match) {
                            matchedPairs.add(ru)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else {
                            hadMistake = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        selectedRu = null
                        selectedUz = null
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            leftItems.forEach { ru ->
                                val isMatched = matchedPairs.contains(ru)
                                val isPicked = selectedRu == ru
                                MatchTile(
                                    text = ru,
                                    isMatched = isMatched,
                                    isSelected = isPicked,
                                    onClick = {
                                        onSpeak(ru, false)
                                        selectedRu = if (isPicked) null else ru
                                        tryEvaluateMatch(selectedRu, selectedUz)
                                    }
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rightItems.forEach { uz ->
                                val matchingRu = question.pairs.firstOrNull { it.uzbek == uz }?.russian
                                val isMatched = matchingRu != null && matchedPairs.contains(matchingRu)
                                val isPicked = selectedUz == uz
                                MatchTile(
                                    text = uz,
                                    isMatched = isMatched,
                                    isSelected = isPicked,
                                    onClick = {
                                        selectedUz = if (isPicked) null else uz
                                        tryEvaluateMatch(selectedRu, selectedUz)
                                    }
                                )
                            }
                        }
                    }

                    val allDone = matchedPairs.size >= question.pairs.size
                    if (allDone) {
                        Spacer(modifier = Modifier.height(14.dp))
                        FeedbackBanner(
                            isSuccess = !hadMistake,
                            explanation = question.explanationUz.ifBlank { "Barcha juftliklar topildi!" }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TactileGameButton(
                            text = "Davom etish ->",
                            onClick = { onAnswered(!hadMistake) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WordTileChip(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    dimmed: Boolean = false,
    onClick: () -> Unit
) {
    val bg = when {
        dimmed -> SurfaceCard.copy(alpha = 0.4f)
        selected -> SkyCyrillic.copy(alpha = 0.2f)
        else -> SurfaceElevated
    }
    val border = when {
        dimmed -> BorderSubtle.copy(alpha = 0.4f)
        selected -> SkyCyrillic
        else -> BorderSubtle
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.2.dp, border, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = if (dimmed) TextSecondary.copy(alpha = 0.35f) else TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MatchTile(
    text: String,
    isMatched: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        isMatched -> EmeraldSoft.copy(alpha = 0.4f)
        isSelected -> SkyCyrillic.copy(alpha = 0.2f)
        else -> SurfaceCard
    }
    val border = when {
        isMatched -> EmeraldPrimary
        isSelected -> SkyCyrillic
        else -> BorderSubtle
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(14.dp))
            .clickable(enabled = !isMatched, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isMatched) EmeraldPrimary else TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun FeedbackBanner(
    isSuccess: Boolean,
    explanation: String
) {
    val color = if (isSuccess) EmeraldPrimary else CoralRed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = if (isSuccess) "To'g'ri! Barakalla!" else "Yana e'tibor bering",
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            if (explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = explanation,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun VictoryStageContent(
    lesson: Lesson,
    accuracy: Int,
    isGatekeeperMode: Boolean,
    blockedAppName: String,
    graceMinutes: Int,
    onDone: () -> Unit
) {
    val bonus = if (accuracy >= 90) 15 else 0
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary.copy(alpha = 0.18f))
                    .border(2.dp, EmeraldPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isGatekeeperMode) Icons.Rounded.LockOpen else Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = if (isGatekeeperMode) EmeraldPrimary else AmberGold,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isGatekeeperMode) "$blockedAppName ochildi!" else "Dars muvaffaqiyatli tugadi!",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isGatekeeperMode) {
                    "Siz dangasalikni yengdingiz! $graceMinutes daqiqa bo'sh vaqt berildi."
                } else {
                    "\"${lesson.titleUz}\" bo'yicha bilimlaringiz mustahkamlandi."
                },
                color = TextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VictoryStatBox(
                    title = "Yig'ilgan XP",
                    value = "+${lesson.xpReward + bonus}",
                    color = AmberGold,
                    modifier = Modifier.weight(1f)
                )
                VictoryStatBox(
                    title = "Aniqlik",
                    value = "$accuracy%",
                    color = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                VictoryStatBox(
                    title = "Yangi so'z",
                    value = "+${lesson.content.vocabulary.size}",
                    color = SkyCyrillic,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TactileGameButton(
            text = if (isGatekeeperMode) "$blockedAppName ga o'tish" else "Xaritaga qaytish",
            onClick = onDone,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun VictoryStatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    GameCard(
        modifier = modifier,
        containerColor = SurfaceCard,
        borderColor = color.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = color,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}
