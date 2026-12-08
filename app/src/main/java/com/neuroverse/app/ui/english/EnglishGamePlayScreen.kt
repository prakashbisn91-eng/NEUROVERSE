package com.neuroverse.app.ui.english

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.english.EnglishGameEngine
import com.neuroverse.app.models.EnglishGameType
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.utils.SpeechHelper
import com.neuroverse.app.utils.rememberDebouncedClick

@Composable
fun EnglishGamePlayScreen(
    gameId: String,
    speechHelper: SpeechHelper,
    onGameCompleted: (gameId: String, score: Int, correct: Int, total: Int) -> Unit,
    onBack: () -> Unit
) {
    val gameType = remember(gameId) {
        EnglishGameType.entries.firstOrNull { it.id == gameId } ?: EnglishGameType.VOCABULARY_CHALLENGE
    }
    var roundSeed by remember { mutableStateOf(System.currentTimeMillis()) }
    val questions = remember(gameType, roundSeed) {
        EnglishGameEngine.generateQuestions(gameType, count = 5, seed = roundSeed)
    }

    var currentIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(roundSeed, currentIndex) { mutableIntStateOf(-1) }
    var score by remember(roundSeed) { mutableIntStateOf(0) }
    var correctCount by remember(roundSeed) { mutableIntStateOf(0) }
    var isFinished by remember(roundSeed) { mutableStateOf(false) }
    var recorded by remember(roundSeed) { mutableStateOf(false) }

    LaunchedEffect(isFinished) {
        if (isFinished && !recorded) {
            recorded = true
            onGameCompleted(gameType.id, score, correctCount, questions.size)
        }
    }

    Scaffold(
        topBar = {
            NeuroTopBar(
                title = gameType.title,
                subtitle = gameType.subtitle,
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LinearProgressIndicator(
                progress = { ((currentIndex + if (selectedOption >= 0) 1 else 0).toFloat() / questions.size.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = EnglishPrimary
            )

            if (isFinished) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Game Complete!", style = MaterialTheme.typography.headlineSmall, color = EnglishPrimary)
                        Text("Score: $score pts • Accuracy: $correctCount/${questions.size}", style = MaterialTheme.typography.titleMedium)
                        SafeActionButton(
                            text = "Play Fresh Round",
                            onClick = { roundSeed = System.currentTimeMillis() },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = EnglishPrimary
                        )
                        OutlinedButton(
                            onClick = rememberDebouncedClick(onClick = onBack),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Back to English Games") }
                    }
                }
            } else {
                val q = questions[currentIndex]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Question ${currentIndex + 1} of ${questions.size}  •  Score: $score",
                            style = MaterialTheme.typography.labelLarge,
                            color = EnglishPrimary
                        )
                        Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                        if (q.spokenAudioText.isNotBlank()) {
                            SafeActionButton(
                                text = "Play Audio",
                                onClick = { speechHelper.speak(q.spokenAudioText, 0.9f) },
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = EnglishPrimary
                            )
                        }

                        q.options.forEachIndexed { idx, opt ->
                            val isCorrect = idx == q.correctIndex
                            val bg = when {
                                selectedOption < 0 -> MaterialTheme.colorScheme.surfaceVariant
                                isCorrect -> SuccessGreen.copy(alpha = 0.2f)
                                idx == selectedOption -> ErrorRed.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            }
                            Surface(
                                onClick = rememberDebouncedClick {
                                    if (selectedOption < 0) {
                                        selectedOption = idx
                                        if (isCorrect) {
                                            correctCount += 1
                                            score += 100
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedOption >= 0 && isCorrect) SuccessGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            ) {
                                Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.CenterStart) {
                                    Text(opt, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }

                if (selectedOption >= 0) {
                    val wasRight = selectedOption == q.correctIndex
                    InfoBannerCard(
                        title = if (wasRight) "Correct (+100 pts)" else "Explanation",
                        body = q.explanation,
                        accentColor = if (wasRight) SuccessGreen else ErrorRed
                    )
                    SafeActionButton(
                        text = if (currentIndex + 1 >= questions.size) "View Results" else "Next Question",
                        onClick = {
                            if (currentIndex + 1 >= questions.size) {
                                isFinished = true
                            } else {
                                currentIndex += 1
                                selectedOption = -1
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = EnglishPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }
}
