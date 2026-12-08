package com.neuroverse.app.ui.english

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.english.ConversationEngine
import com.neuroverse.app.english.ConversationFeedbackReport
import com.neuroverse.app.models.ConversationMode
import com.neuroverse.app.models.ConversationScenario
import com.neuroverse.app.models.ConversationTurn
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.utils.SpeechHelper

@Composable
fun ConversationAiScreen(
    speechHelper: SpeechHelper,
    onBack: () -> Unit
) {
    var scenarioName by rememberSaveable { mutableStateOf(ConversationScenario.FRIEND.name) }
    var modeName by rememberSaveable { mutableStateOf(ConversationMode.HINDI_ENGLISH.name) }
    val scenario = ConversationScenario.entries.first { it.name == scenarioName }
    val mode = ConversationMode.entries.first { it.name == modeName }

    var turns by remember(scenario) {
        mutableStateOf(
            listOf(
                ConversationTurn(
                    id = "open_${scenario.name}",
                    isUser = false,
                    text = scenario.openingLine,
                    hindiSupport = if (mode.bilingual) "हिन्दी सहायता: स्वाभाविक रूप से 1–2 वाक्यों में जवाब दें।" else ""
                )
            )
        )
    }
    var inputText by rememberSaveable { mutableStateOf("") }
    var feedbackReport by remember(scenario) { mutableStateOf<ConversationFeedbackReport?>(null) }

    Scaffold(
        topBar = {
            NeuroTopBar(
                title = "English Conversation Partner",
                subtitle = "${scenario.title} • ${mode.label}",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            // Scenario selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ConversationScenario.entries) { sc ->
                    FilterChip(
                        selected = scenarioName == sc.name,
                        onClick = { scenarioName = sc.name },
                        label = { Text(sc.title) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }

            // Mode selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ConversationMode.entries) { m ->
                    FilterChip(
                        selected = modeName == m.name,
                        onClick = { modeName = m.name },
                        label = { Text(m.label) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }

            // Chat transcript
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(turns, key = { it.id }) { turn ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (turn.isUser) {
                                EnglishPrimary.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (turn.isUser) "You" else scenario.roleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EnglishPrimary
                                )
                                if (!turn.isUser) {
                                    IconButton(
                                        onClick = { speechHelper.speak(turn.text, mode.speechRate) },
                                        modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Speak reply")
                                    }
                                }
                            }
                            Text(turn.text, style = MaterialTheme.typography.bodyLarge)
                            if (turn.hindiSupport.isNotBlank() && mode.bilingual) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = turn.hindiSupport,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                feedbackReport?.let { rep ->
                    item {
                        InfoBannerCard(
                            title = "Post-Conversation Feedback (${rep.turnsCompleted} turns, ${rep.totalWordsSpoken} words)",
                            body = "${rep.encouragement}\n\nGentle Notes:\n• ${rep.gentleCorrections.joinToString("\n• ")}\n\nNext Step: ${rep.nextTip}",
                            accentColor = SuccessGreen
                        )
                    }
                }
            }

            // Input bar & Finish Conversation button
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Reply in English...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    IconButton(
                        onClick = {
                            val msg = inputText.trim()
                            if (msg.isNotBlank()) {
                                val userTurn = ConversationTurn("u_${System.currentTimeMillis()}", true, msg)
                                val partnerReply = ConversationEngine.generatePartnerReply(
                                    scenario = scenario,
                                    mode = mode,
                                    userMessage = msg,
                                    turnIndex = turns.count { it.isUser }
                                )
                                turns = turns + userTurn + partnerReply
                                inputText = ""
                                speechHelper.speak(partnerReply.text, mode.speechRate)
                            }
                        },
                        modifier = Modifier.defaultMinSize(48.dp, 48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send reply", tint = EnglishPrimary)
                    }
                }
                OutlinedButton(
                    onClick = { feedbackReport = ConversationEngine.buildPostConversationFeedback(turns) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("End Conversation & Get Gentle Feedback")
                }
            }
        }
    }
}
