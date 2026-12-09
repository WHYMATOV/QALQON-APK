package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Lesson
import com.example.data.model.VocabularyItem
import com.example.ui.components.GameCard
import com.example.ui.components.SpeakButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SkyCyrillic
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class VocabEntry(
    val item: VocabularyItem,
    val lessonTitle: String,
    val isLearned: Boolean
)

@Composable
fun VocabVaultScreen(
    lessons: List<Lesson>,
    onSpeak: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var onlyLearned by remember { mutableStateOf(false) }

    val allEntries = remember(lessons) {
        lessons.flatMap { lesson ->
            lesson.content.vocabulary.map { vocab ->
                VocabEntry(
                    item = vocab,
                    lessonTitle = lesson.titleUz,
                    isLearned = lesson.isCompleted
                )
            }
        }
    }

    val filtered = remember(allEntries, query, onlyLearned) {
        allEntries.filter { entry ->
            val matchesFilter = !onlyLearned || entry.isLearned
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                entry.item.russian.lowercase().contains(q) ||
                entry.item.uzbek.lowercase().contains(q) ||
                entry.item.pronunciation.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Oflayn Lug'at Ombori",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Jami ${allEntries.size} ta so'z internet bo'lmasa ham ovozli ishlaydi",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Ruscha yoki o'zbekcha qidiring...", color = TextSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = SkyCyrillic
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterTabChip(
                    label = "Barchasi (${allEntries.size})",
                    active = !onlyLearned,
                    onClick = { onlyLearned = false }
                )
                FilterTabChip(
                    label = "O'zlashtirilgan (${allEntries.count { it.isLearned }})",
                    active = onlyLearned,
                    onClick = { onlyLearned = true }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                GameCard {
                    Text(
                        text = "So'z topilmadi",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (onlyLearned) "Hali dars yakunlanmagan. Bosh sahifadan 1-darsni boshlang!"
                        else "Boshqa kalit so'z bilan qidirib ko'ring.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filtered, key = { "${it.lessonTitle}_${it.item.russian}" }) { entry ->
                GameCard(
                    borderColor = if (entry.isLearned) EmeraldPrimary.copy(alpha = 0.4f) else BorderSubtle
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.lessonTitle,
                                color = if (entry.isLearned) EmeraldPrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.item.russian,
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "[${entry.item.pronunciation}]",
                                color = SkyCyrillic,
                                fontSize = 13.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SpeakButton(onClick = { onSpeak(entry.item.russian, false) })
                            SpeakButton(
                                onClick = { onSpeak(entry.item.russian, true) },
                                label = "0.7x",
                                tint = AmberGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = entry.item.uzbek,
                        color = EmeraldPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${entry.item.exampleRu} — ${entry.item.exampleUz}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun FilterTabChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) EmeraldPrimary else SurfaceElevated)
            .border(1.dp, if (active) EmeraldPrimary else BorderSubtle, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (active) DarkCanvas else TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
