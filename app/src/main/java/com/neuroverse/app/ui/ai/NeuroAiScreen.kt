package com.neuroverse.app.ui.ai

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.AiChatMessage
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.XpAmber
import kotlinx.coroutines.launch

@Composable
fun NeuroAiChatPanel(
    assistanceMode: AiAssistanceMode,
    screenContext: ActiveScreenContext,
    backendUrl: String,
    authToken: String,
    messages: List<AiChatMessage>,
    onAppendMessages: (List<AiChatMessage>) -> Unit,
    onChangeMode: (AiAssistanceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var inputText by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val isBackendConnected = backendUrl.trim().startsWith("https://")

    fun sendPrompt(textToSend: String) {
        val clean = textToSend.trim()
        if (clean.isBlank() || isLoading) return
        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = clean
        )
        onAppendMessages(listOf(userMsg))
        inputText = ""
        isLoading = true

        scope.launch {
            val response = NeuroAiService.ask(
                userPrompt = clean,
                mode = assistanceMode,
                screenContext = screenContext,
                backendUrl = backendUrl,
                authToken = authToken
            )
            val botMsg = AiChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = response.text,
                isDemoFallback = response.isDemoMode
            )
            onAppendMessages(listOf(botMsg))
            isLoading = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Status Badge (Honest Cloud vs Offline Demo disclosure)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isBackendConnected) EnglishPrimary.copy(alpha = 0.14f) else XpAmber.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isBackendConnected) {
                    "NEURO AI • Connected to Secure Backend Proxy"
                } else {
                    "NEURO AI • Offline Demo Tutor Mode (Configure backend URL in Settings for Cloud Gemini)"
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3 Game Assistance Modes
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AiAssistanceMode.entries) { m ->
                FilterChip(
                    selected = assistanceMode == m,
                    onClick = { onChangeMode(m) },
                    label = { Text(m.label) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }

        // Quick Action Prompts
        val quickPrompts = listOf(
            "Give me a hint",
            "Explain game rules",
            "Explain Tenses in Hindi",
            "Suggest a daily study plan"
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            items(quickPrompts) { qp ->
                Surface(
                    onClick = { sendPrompt(qp) },
                    shape = RoundedCornerShape(20.dp),
                    color = BrainPrimary.copy(alpha = 0.10f),
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Text(
                        text = qp,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrainPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Message List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.isUser) {
                            BrainPrimary.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (msg.isUser) "You" else if (msg.isDemoFallback) "NEURO AI (Demo Tutor)" else "NEURO AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.isUser) BrainPrimary else EnglishPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = msg.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        // Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask Neuro AI anything...") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(
                onClick = { sendPrompt(inputText) },
                enabled = !isLoading,
                modifier = Modifier.defaultMinSize(48.dp, 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Neuro AI", tint = BrainPrimary)
            }
        }
    }
}

@Composable
fun NeuroAiScreen(
    assistanceMode: AiAssistanceMode,
    screenContext: ActiveScreenContext,
    backendUrl: String,
    authToken: String,
    messages: List<AiChatMessage>,
    onAppendMessages: (List<AiChatMessage>) -> Unit,
    onChangeMode: (AiAssistanceMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "NEURO AI Assistant",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
        )
        NeuroAiChatPanel(
            assistanceMode = assistanceMode,
            screenContext = screenContext,
            backendUrl = backendUrl,
            authToken = authToken,
            messages = messages,
            onAppendMessages = onAppendMessages,
            onChangeMode = onChangeMode,
            modifier = Modifier.weight(1f)
        )
    }
}
