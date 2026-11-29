package com.leximemo.dict.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.leximemo.dict.domain.SpacedRepetitionEngine
import com.leximemo.dict.model.ReviewItem
import com.leximemo.dict.model.ReviewMode
import com.leximemo.dict.model.ReviewRating
import com.leximemo.dict.model.VoiceAccent
import com.leximemo.dict.ui.components.WordIllustrationCard

@Composable
fun ReviewScreen(
    queue: List<ReviewItem>,
    onRateCard: (ReviewItem, ReviewRating) -> Unit,
    onPracticeAllSaved: () -> Unit,
    onSpeak: (String, VoiceAccent, Boolean) -> Unit
) {
    var mode by remember { mutableStateOf(ReviewMode.FLASHCARD) }
    var revealed by remember(queue.firstOrNull()?.word?.id, mode) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Ôn tập nhớ lâu (FSRS)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Hệ thống tự tính thời điểm bạn sắp quên để nhắc ôn lại đúng lúc",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReviewMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = {
                        mode = m
                        revealed = false
                    },
                    label = { Text(m.titleVi, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        val current = queue.firstOrNull()
        if (current == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Bạn đã ôn xong các từ đến hạn!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Hãy tra thêm từ mới và bấm biểu tượng Lưu để đưa vào Sổ ôn tập, hoặc ôn luyện thêm các từ đã lưu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    FilledTonalButton(onClick = onPracticeAllSaved) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" Ôn lại tất cả từ đã lưu")
                    }
                }
            }
            return
        }

        val word = current.word
        val firstSense = word.senses.firstOrNull()
        val firstExample = firstSense?.examples?.firstOrNull()

        Text(
            text = "Còn ${queue.size} thẻ trong phiên ôn này",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WordIllustrationCard(
                    word = word.word,
                    topic = word.topic,
                    illustrationKey = word.illustrationKey,
                    customImageUri = word.customImageUri
                )

                Spacer(Modifier.height(16.dp))

                when (mode) {
                    ReviewMode.FLASHCARD -> {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${word.ipaUs}  •  ${word.partsOfSpeech.joinToString(", ")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { onSpeak(word.word, VoiceAccent.US, false) }) {
                            Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(" Nghe phát âm")
                        }
                    }

                    ReviewMode.CLOZE -> {
                        val maskedSentence = firstExample?.en?.replace(
                            Regex("(?i)\b${Regex.escape(word.word)}\w*"),
                            "________"
                        ) ?: "Từ này có nghĩa là: ${word.primaryMeaning}"
                        Text(
                            text = "Điền từ còn thiếu vào ngữ cảnh:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = maskedSentence,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        if (firstExample != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = firstExample.vi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    ReviewMode.AUDIO -> {
                        Text(
                            text = "Nghe âm thanh và nhớ lại từ + nghĩa",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onSpeak(word.word, VoiceAccent.US, false) }) {
                                Icon(Icons.Outlined.VolumeUp, contentDescription = null)
                                Text(" Nghe từ")
                            }
                            if (firstExample != null) {
                                FilledTonalButton(onClick = { onSpeak(firstExample.en, VoiceAccent.US, false) }) {
                                    Text("Nghe câu ví dụ")
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                if (!revealed) {
                    Button(
                        onClick = { revealed = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Hiện đáp án & Ngữ cảnh")
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${word.word}  ${word.ipaUs}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            word.senses.take(3).forEachIndexed { idx, s ->
                                Text(
                                    text = "${idx + 1}. (${s.pos}) ${s.vietnameseMeaning}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (firstExample != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "“${firstExample.en}”",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic
                                )
                                Text(
                                    text = firstExample.vi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (word.collocations.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                val col = word.collocations.first()
                                Text(
                                    text = "Cụm từ: ${col.phrase} — ${col.meaning}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "Mức độ ghi nhớ của bạn?",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val ratingColors = mapOf(
                            ReviewRating.AGAIN to Color(0xFFC62828),
                            ReviewRating.HARD to Color(0xFFD98218),
                            ReviewRating.GOOD to Color(0xFF0F5C5C),
                            ReviewRating.EASY to Color(0xFF2E7D32)
                        )
                        ReviewRating.entries.forEach { rating ->
                            val preview = SpacedRepetitionEngine.previewIntervalLabel(current.card, rating)
                            Button(
                                onClick = {
                                    revealed = false
                                    onRateCard(current, rating)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ratingColors[rating] ?: MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(rating.labelVi, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                    Text(preview, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
