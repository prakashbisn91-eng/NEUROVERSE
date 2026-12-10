package com.neuroverse.app.ui.english

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.english.ConversationEngine
import com.neuroverse.app.english.ConversationFeedbackReport
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.ConversationMode
import com.neuroverse.app.models.ConversationScenario
import com.neuroverse.app.models.ConversationTurn
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper
import kotlinx.coroutines.launch

@Composable
fun ConversationAiScreen(
    speechHelper: SpeechHelper,
    onBack: () -> Unit,
    backendUrl: String = "",
    authToken: String = ""
) {
    val scope = rememberCoroutineScope()
    var scenario by rememberSaveable { mutableStateOf(ConversationScenario.FRIEND) }
    var mode by rememberSaveable { mutableStateOf(ConversationMode.HINDI_ENGLISH) }
    var inputText by rememberSaveable { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var feedbackReport by remember { mutableStateOf<ConversationFeedbackReport?>(null) }

    val isCloudAiLive = NeuroAiService.sanitizeBackendUrl(backendUrl).startsWith("https://")

    var turns by remember(scenario) {
        mutableStateOf(
            listOf(
                ConversationTurn(
                    id = "opening_${scenario.name}",
                    isUser = false,
                    text = scenario.openingLine,
                    hindiSupport = if (mode.bilingual) {
                        "हिन्दी सहायता: छोटे और प्राकृतिक वाक्य से शुरुआत करें।"
                    } else {
                        ""
                    }
                )
            )
        )
    }

    val listState = rememberLazyListState()

    LaunchedEffect(turns.size, isThinking, feedbackReport != null) {
        val targetIndex = (turns.size - 1).coerceAtLeast(0)
        listState.animateScrollToItem(targetIndex)
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val heard = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (heard.isNotBlank()) {
                inputText = heard
            }
        }
    }

    val sendUserMessage: (String) -> Unit = { rawText ->
        val clean = rawText.trim()
        if (clean.isNotBlank() && !isThinking) {
            SoundFxHelper.playClick()
            val userTurn = ConversationTurn(
                id = "u_${System.currentTimeMillis()}",
                isUser = true,
                text = clean
            )
            turns = turns + userTurn
            inputText = ""
            feedbackReport = null

            if (isCloudAiLive) {
                isThinking = true
                scope.launch {
                    val roleplayPrompt = "You are playing the role of '${scenario.roleLabel}' in an English practice roleplay (${scenario.title}). " +
                        "The learner just said: \"$clean\". Reply naturally in 1-2 short friendly English sentences and ask one easy follow-up question."
                    val aiResp = NeuroAiService.ask(
                        userPrompt = roleplayPrompt,
                        mode = AiAssistanceMode.LEARNING,
                        screenContext = ActiveScreenContext(screenName = "English Conversation Partner"),
                        backendUrl = backendUrl,
                        authToken = authToken
                    )
                    val replyTurn = if (!aiResp.isDemoMode && aiResp.text.isNotBlank()) {
                        ConversationTurn(
                            id = "ai_cloud_${System.currentTimeMillis()}",
                            isUser = false,
                            text = aiResp.text.trim(),
                            hindiSupport = if (mode.bilingual) "Cloud Gemini AI Roleplay • बोलकर या टाइप करके आगे जवाब दें।" else ""
                        )
                    } else {
                        ConversationEngine.generatePartnerReply(scenario, mode, clean, turns.count { it.isUser })
                    }
                    turns = turns + replyTurn
                    isThinking = false
                    speechHelper.speak(replyTurn.text, mode.speechRate)
                }
            } else {
                val reply = ConversationEngine.generatePartnerReply(
                    scenario = scenario,
                    mode = mode,
                    userMessage = clean,
                    turnIndex = turns.count { it.isUser }
                )
                turns = turns + reply
                speechHelper.speak(reply.text, mode.speechRate)
            }
        }
    }

    val quickReplies = remember(scenario) { quickRepliesForScenario(scenario) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        NeuroTopBar(
            title = "AI Conversation Partner",
            subtitle = "${scenario.title} • ${if (isCloudAiLive) "Cloud Gemini Live" else mode.label}",
            onBack = onBack
        )

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ConversationScenario.entries) { sc ->
                        FilterChip(
                            selected = scenario == sc,
                            onClick = {
                                scenario = sc
                                feedbackReport = null
                            },
                            label = { Text(sc.title, fontWeight = if (scenario == sc) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnglishPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ConversationMode.entries) { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeuroIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(turns, key = { it.id }) { turn ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!turn.isUser) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(EnglishPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = EnglishPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Surface(
                        modifier = Modifier.widthIn(max = 290.dp),
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (turn.isUser) 18.dp else 4.dp,
                            bottomEnd = if (turn.isUser) 4.dp else 18.dp
                        ),
                        color = if (turn.isUser) EnglishPrimary else MaterialTheme.colorScheme.surface,
                        border = if (turn.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (turn.isUser) "You" else scenario.roleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (turn.isUser) Color.White.copy(alpha = 0.85f) else EnglishPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!turn.isUser) {
                                    Icon(
                                        imageVector = Icons.Filled.VolumeUp,
                                        contentDescription = "Listen",
                                        tint = EnglishPrimary,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { speechHelper.speak(turn.text, mode.speechRate) }
                                    )
                                }
                            }

                            Text(
                                text = turn.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (turn.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                            )

                            if (!turn.isUser && mode.bilingual && turn.hindiSupport.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = XpAmber.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = turn.hindiSupport,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EnglishAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 42.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = EnglishPrimary)
                        Text("${scenario.roleLabel} is replying...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            feedbackReport?.let { report ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.10f)),
                        border = BorderStroke(1.5.dp, SuccessGreen.copy(alpha = 0.40f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SuccessGreen)
                                Text(
                                    text = "Conversation Feedback (${report.turnsCompleted} turns • ${report.totalWordsSpoken} words)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(text = report.encouragement, style = MaterialTheme.typography.bodyMedium)
                            report.gentleCorrections.forEach { tip ->
                                Text(text = "• $tip", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = "Next Goal: ${report.nextTip}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EnglishPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickReplies) { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = EnglishPrimary.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.28f)),
                            modifier = Modifier.clickable { sendUserMessage(suggestion) }
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelMedium,
                                color = EnglishPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your reply in English")
                            }
                            runCatching { voiceLauncher.launch(intent) }
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NeuroIndigo.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = "Speak reply", tint = NeuroIndigo)
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type or tap mic to reply...") },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp)
                    )

                    IconButton(
                        onClick = { sendUserMessage(inputText) },
                        enabled = inputText.isNotBlank() && !isThinking,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && !isThinking) EnglishPrimary else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (inputText.isNotBlank() && !isThinking) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            SoundFxHelper.playVictory()
                            feedbackReport = ConversationEngine.buildPostConversationFeedback(turns)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = EnglishPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Finish & Get Feedback", color = EnglishPrimary, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            turns = listOf(
                                ConversationTurn(
                                    id = "opening_${scenario.name}_${System.currentTimeMillis()}",
                                    isUser = false,
                                    text = scenario.openingLine,
                                    hindiSupport = if (mode.bilingual) "हिन्दी सहायता: छोटे और प्राकृतिक वाक्य से शुरुआत करें।" else ""
                                )
                            )
                            feedbackReport = null
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Restart", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private fun quickRepliesForScenario(scenario: ConversationScenario): List<String> = when (scenario) {
    ConversationScenario.FRIEND -> listOf(
        "My week has been great, thanks!",
        "I have been studying English every day.",
        "How about you? What's new?"
    )
    ConversationScenario.JOB_INTERVIEW -> listOf(
        "Hello! Thank you for having me today.",
        "I am a quick learner and enjoy solving problems.",
        "I focus on clear communication and teamwork."
    )
    ConversationScenario.SHOPPING -> listOf(
        "I am looking for a good quality jacket.",
        "Could you show me something in my budget?",
        "Yes, I would like to compare two options."
    )
    ConversationScenario.TRAVELLING -> listOf(
        "Here is my ticket. I am travelling to Jaipur.",
        "I am travelling with my family today.",
        "Could you tell me the boarding gate?"
    )
    ConversationScenario.DIRECTIONS -> listOf(
        "Could you help me find the nearest station?",
        "Thank you! Is it walking distance from here?",
        "Yes, please repeat that slowly."
    )
    else -> listOf(
        "I think this is a very interesting topic.",
        "For example, practicing daily builds confidence.",
        "Could you please explain that a bit more?"
    )
}
