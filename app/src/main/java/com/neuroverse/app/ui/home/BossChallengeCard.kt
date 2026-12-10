package com.neuroverse.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper

private data class BossStage(
    val badge: String,
    val prompt: String,
    val options: List<String>,
    val correctIdx: Int,
    val explanation: String
)

private val bossStages = listOf(
    BossStage(
        badge = "STAGE 1/4 • BRAIN MATH",
        prompt = "Mental Speed Check: What is (18 × 5) + 27?",
        options = listOf("107", "117", "127", "112"),
        correctIdx = 1,
        explanation = "18 × 5 = 90, and 90 + 27 = 117!"
    ),
    BossStage(
        badge = "STAGE 2/4 • IQ LOGIC",
        prompt = "Find the next number in the pattern:\n3, 6, 12, 24, ?",
        options = listOf("36", "42", "48", "54"),
        correctIdx = 2,
        explanation = "Each number doubles: 24 × 2 = 48."
    ),
    BossStage(
        badge = "STAGE 3/4 • PRO ENGLISH",
        prompt = "Upgrade Hinglish → Pro English:\n'Please revert back to my email.'",
        options = listOf(
            "Please revert back again to my mail.",
            "Please reply to my email at your earliest convenience.",
            "Please return back my email fast.",
            "Revert back email soon."
        ),
        correctIdx = 1,
        explanation = "'Revert' already means go back—use 'reply' for crisp professional English."
    ),
    BossStage(
        badge = "STAGE 4/4 • MINI STORY QUIZ",
        prompt = "Riya paused for two seconds before speaking on stage so her voice stayed steady. Why did she pause?",
        options = listOf(
            "She forgot the entire speech",
            "To calm her pace and speak with steady clarity",
            "The microphone was broken",
            "She wanted to end early"
        ),
        correctIdx = 1,
        explanation = "A 2-second pause calms nerves and boosts speaking clarity!"
    )
)

@Composable
fun DailyBossChallengeCard(
    completedToday: Boolean,
    onBossCompleted: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var stageIdx by remember { mutableIntStateOf(0) }
    var selected by remember(stageIdx) { mutableIntStateOf(-1) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (!expanded) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    SoundFxHelper.playClick()
                    expanded = true
                },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            if (completedToday) listOf(Color(0xFF047857), Color(0xFF10B981))
                            else listOf(Color(0xFFB45309), Color(0xFFEA580C), Color(0xFFDC2626))
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (completedToday) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (completedToday) "BOSS DEFEATED TODAY!" else "DAILY BOSS CHALLENGE • 2X XP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFDE047)
                            )
                        }
                        Text(
                            text = "Brain + English 4-Stage Sprint",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = if (completedToday) "Master Badge unlocked! Tap to replay anytime." else "2 Brain Challenges + Pro English + Story Quiz → +150 XP & Master Badge",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp).size(26.dp)
                        )
                    }
                }
            }
        }
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, XpAmber)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Boss Sprint", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFEA580C))
                    IconButton(onClick = { expanded = false }) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }

                LinearProgressIndicator(
                    progress = { if (finished) 1f else (stageIdx.toFloat() / bossStages.size) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                    color = XpAmber
                )

                if (finished) {
                    Surface(shape = RoundedCornerShape(16.dp), color = SuccessGreen.copy(alpha = 0.14f)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("BOSS CHALLENGE CLEARED! 🏆", fontWeight = FontWeight.ExtraBold, color = SuccessGreen, style = MaterialTheme.typography.titleMedium)
                            Text("Score: $correctCount / ${bossStages.size} • +150 Double XP & 'Daily Boss Slayer' Trophy unlocked!", style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { expanded = false; stageIdx = 0; correctCount = 0; finished = false },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) { Text("Done", fontWeight = FontWeight.Bold) }
                        }
                    }
                } else {
                    val stage = bossStages[stageIdx]
                    Text(stage.badge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = NeuroIndigo)
                    Text(stage.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    stage.options.forEachIndexed { idx, opt ->
                        val answered = selected >= 0
                        val isRight = idx == stage.correctIdx
                        val bg = when {
                            !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            isRight -> SuccessGreen.copy(alpha = 0.2f)
                            selected == idx -> ErrorRed.copy(alpha = 0.18f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !answered) {
                                    selected = idx
                                    if (isRight) {
                                        correctCount++
                                        SoundFxHelper.playCorrect()
                                    } else {
                                        SoundFxHelper.playWrong()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = bg
                        ) {
                            Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (selected >= 0) {
                        Text(stage.explanation, style = MaterialTheme.typography.bodySmall, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = {
                                if (stageIdx + 1 >= bossStages.size) {
                                    finished = true
                                    SoundFxHelper.playVictory()
                                    onBossCompleted()
                                } else {
                                    stageIdx++
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (stageIdx + 1 >= bossStages.size) "Claim 2x XP & Master Badge" else "Next Stage →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
