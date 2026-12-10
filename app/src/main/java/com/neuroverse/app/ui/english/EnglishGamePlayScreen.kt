package com.neuroverse.app.ui.english

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.neuroverse.app.english.EnglishGameEngine
import com.neuroverse.app.models.EnglishGameType
import com.neuroverse.app.models.MistakeRecord
import com.neuroverse.app.ui.components.EnglishGameThumbnail
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper

@Composable
fun EnglishGamePlayScreen(
    gameId: String,
    speechHelper: SpeechHelper,
    onGameCompleted: (gameId: String, score: Int, correct: Int, total: Int) -> Unit,
    onSaveMistake: (MistakeRecord) -> Unit = {},
    onBack: () -> Unit
) {
    val gameType = remember(gameId) {
        EnglishGameType.entries.firstOrNull { it.id == gameId } ?: EnglishGameType.VOCABULARY_CHALLENGE
    }
    var roundSeed by remember(gameId) { mutableLongStateOf(System.currentTimeMillis()) }
    val questions = remember(gameId, roundSeed) {
        EnglishGameEngine.generateQuestions(gameType = gameType, count = 6, seed = roundSeed)
    }

    var currentIndex by remember(gameId, roundSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(gameId, roundSeed) { mutableIntStateOf(-1) }
    var score by remember(gameId, roundSeed) { mutableIntStateOf(0) }
    var correctCount by remember(gameId, roundSeed) { mutableIntStateOf(0) }
    var streak by remember(gameId, roundSeed) { mutableIntStateOf(0) }
    var bestStreak by remember(gameId, roundSeed) { mutableIntStateOf(0) }
    var hearts by remember(gameId, roundSeed) { mutableIntStateOf(3) }
    var finished by remember(gameId, roundSeed) { mutableStateOf(false) }

    val currentQuestion = questions.getOrNull(currentIndex)

    LaunchedEffect(currentIndex, finished, roundSeed) {
        if (!finished && currentQuestion != null && currentQuestion.spokenAudioText.isNotBlank()) {
            speechHelper.speak(currentQuestion.spokenAudioText, 0.92f)
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = if (finished) 1f else (currentIndex.toFloat() / questions.size.coerceAtLeast(1)),
        animationSpec = tween(350),
        label = "gameProgress"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = gameType.title,
            subtitle = gameType.subtitle,
            onBack = onBack
        )

        // Duolingo Game HUD: Progress Bar + Hearts + Streak Fire + Score
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = SuccessGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishGameThumbnail(gameType = gameType, size = 34.dp)
                        // 3 Hearts
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { idx ->
                            Icon(
                                imageVector = if (idx < hearts) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (idx < hearts) ErrorRed else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    }

                    // Streak Badge
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (streak >= 2) XpAmber.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (streak >= 2) EnglishAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "x$streak",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (streak >= 2) EnglishAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Score & Counter
                    Text(
                        text = "$score pts • ${(currentIndex + 1).coerceAtMost(questions.size)}/${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EnglishPrimary
                    )
                }
            }
        }

        if (finished || currentQuestion == null) {
            val accuracy = ((correctCount * 100.0) / questions.size.coerceAtLeast(1)).toInt()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF047857), EnglishPrimary, Color(0xFF0D9488))
                                    )
                                )
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f),
                                    modifier = Modifier.size(76.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = Color(0xFFFDE047),
                                            modifier = Modifier.size(42.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (accuracy >= 70) "Lesson Crushed!" else "Great Practice!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "$correctCount of ${questions.size} correct • $accuracy% accuracy",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.92f),
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ResultPill(label = "Score", value = "$score pts", modifier = Modifier.weight(1f))
                                    ResultPill(label = "Best Streak", value = "🔥 $bestStreak", modifier = Modifier.weight(1f))
                                    ResultPill(label = "Hearts", value = "❤️ $hearts", modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item {
                    SafeActionButton(
                        text = "Play Another Round",
                        onClick = { roundSeed = System.currentTimeMillis() },
                        containerColor = EnglishPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Back to English Mastery", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val letters = listOf("A", "B", "C", "D")
            val answered = selectedOption != -1

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AnimatedContent(
                        targetState = currentQuestion,
                        transitionSpec = {
                            (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 2 } + fadeOut())
                        },
                        label = "englishGameQuestionSlide"
                    ) { q ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = q.prompt,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (q.spokenAudioText.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { speechHelper.speak(q.spokenAudioText, 0.92f) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                                        ) {
                                            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Play Audio", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { speechHelper.speak(q.spokenAudioText, 0.72f) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Slow", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                currentQuestion.options.forEachIndexed { idx, opt ->
                    item(key = "${currentQuestion.id}_opt_$idx") {
                        val isSelected = selectedOption == idx
                        val isCorrect = idx == currentQuestion.correctIndex
                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 0.98f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f),
                            label = "gameOptionScale"
                        )
                        val borderColor = when {
                            answered && isCorrect -> SuccessGreen
                            answered && isSelected && !isCorrect -> ErrorRed
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val bgColor = when {
                            answered && isCorrect -> SuccessGreen.copy(alpha = 0.14f)
                            answered && isSelected && !isCorrect -> ErrorRed.copy(alpha = 0.12f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(scale)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !answered) {
                                    selectedOption = idx
                                    if (idx == currentQuestion.correctIndex) {
                                        correctCount++
                                        streak++
                                        if (streak > bestStreak) bestStreak = streak
                                        score += 100 + (streak * 15)
                                        SoundFxHelper.playCorrect()
                                    } else {
                                        streak = 0
                                        if (hearts > 0) hearts--
                                        SoundFxHelper.playWrong()
                                        onSaveMistake(
                                            MistakeRecord(
                                                id = "${gameType.id}_${System.currentTimeMillis()}",
                                                prompt = currentQuestion.prompt,
                                                correctAnswer = currentQuestion.options.getOrNull(currentQuestion.correctIndex).orEmpty(),
                                                explanation = currentQuestion.explanation,
                                                topic = gameType.title
                                            )
                                        )
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = bgColor,
                            border = BorderStroke(
                                width = if (answered && (isCorrect || isSelected)) 2.dp else 1.2.dp,
                                color = borderColor
                            ),
                            shadowElevation = if (answered) 0.dp else 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                answered && isCorrect -> SuccessGreen
                                                answered && isSelected && !isCorrect -> ErrorRed
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letters.getOrElse(idx) { "${idx + 1}" },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (answered && (isCorrect || isSelected)) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answered && isCorrect) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                } else if (answered && isSelected && !isCorrect) {
                                    Icon(Icons.Filled.Cancel, contentDescription = null, tint = ErrorRed)
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = answered) {
                        val isRight = selectedOption == currentQuestion.correctIndex
                        val bannerAccent = if (isRight) SuccessGreen else ErrorRed
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = bannerAccent.copy(alpha = 0.12f),
                                border = BorderStroke(1.2.dp, bannerAccent.copy(alpha = 0.40f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isRight) "Awesome! +${100 + (streak * 15)} pts" else "Not quite! Keep going:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = bannerAccent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = currentQuestion.explanation,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            SafeActionButton(
                                text = if (currentIndex + 1 < questions.size) "CONTINUE" else "FINISH ROUND",
                                onClick = {
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex++
                                        selectedOption = -1
                                    } else {
                                        finished = true
                                        SoundFxHelper.playVictory()
                                        onGameCompleted(gameType.id, score, correctCount, questions.size)
                                    }
                                },
                                containerColor = if (isRight) SuccessGreen else NeuroIndigo,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.18f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}
