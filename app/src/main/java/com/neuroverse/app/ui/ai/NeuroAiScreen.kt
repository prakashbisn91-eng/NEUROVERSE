package com.neuroverse.app.ui.ai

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.AiChatMessage
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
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
    modifier: Modifier = Modifier,
    onOpenSettings: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var inputText by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val isBackendConnected = NeuroAiService.sanitizeBackendUrl(backendUrl).startsWith("https://")
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isLoading) {
        val lastIdx = (messages.size - 1).coerceAtLeast(0)
        listState.animateScrollToItem(lastIdx)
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
    ) {
        // Pro Status Bar + Mode Switcher
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Live Online / Offline Banner with 1-tap Settings shortcut
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isBackendConnected) SuccessGreen.copy(alpha = 0.12f) else XpAmber.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (isBackendConnected) SuccessGreen.copy(alpha = 0.35f) else XpAmber.copy(alpha = 0.40f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isBackendConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = if (isBackendConnected) SuccessGreen else Color(0xFFB45309),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isBackendConnected) {
                                    "Cloud Gemini AI • Online & Ready"
                                } else {
                                    "Local Smart Tutor • Tap Setup for Cloud Gemini"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isBackendConnected) SuccessGreen else Color(0xFF92400E)
                            )
                        }
                        if (!isBackendConnected && onOpenSettings != null) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NeuroIndigo,
                                modifier = Modifier.clickable(onClick = onOpenSettings)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Setup",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Sleek Segmented Mode Bar (Learning | Hint | Challenge)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AiAssistanceMode.entries.forEach { m ->
                            val selected = assistanceMode == m
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { onChangeMode(m) },
                                shape = RoundedCornerShape(11.dp),
                                color = if (selected) NeuroIndigo else Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = m.label.replace(" Mode", ""),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // Modern Left/Right Chat Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!msg.isUser) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(NeuroIndigo, NeuroCyan))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Surface(
                        modifier = Modifier.widthIn(max = 295.dp),
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (msg.isUser) 20.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 20.dp
                        ),
                        color = if (msg.isUser) NeuroIndigo else MaterialTheme.colorScheme.surface,
                        border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.5.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (msg.isUser) {
                                    "You"
                                } else if (msg.isDemoFallback) {
                                    "NEURO AI • Local Tutor"
                                } else {
                                    "NEURO AI • Cloud Gemini"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) Color.White.copy(alpha = 0.80f) else EnglishPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(start = 42.dp, top = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.2.dp,
                            color = NeuroIndigo
                        )
                        Text(
                            text = "NEURO AI is thinking...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Bottom Dock: Quick Prompt Chips + Zero-Gap Flush Input Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickPrompts = listOf(
                    "Explain Tenses in Hindi",
                    "Correct my English",
                    "Suggest a daily study plan",
                    "Give me a hint",
                    "Explain game rules"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { qp ->
                        Surface(
                            onClick = { sendPrompt(qp) },
                            shape = RoundedCornerShape(999.dp),
                            color = BrainPrimary.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, BrainPrimary.copy(alpha = 0.22f))
                        ) {
                            Text(
                                text = qp,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrainPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask NEURO AI anything")
                            }
                            runCatching { voiceLauncher.launch(intent) }
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NeuroIndigo.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = "Voice input", tint = NeuroIndigo)
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask NEURO AI anything...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeuroIndigo,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    IconButton(
                        onClick = { sendPrompt(inputText) },
                        enabled = !isLoading && inputText.isNotBlank(),
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (!isLoading && inputText.isNotBlank()) NeuroIndigo else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send to Neuro AI",
                            tint = if (!isLoading && inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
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
    onChangeMode: (AiAssistanceMode) -> Unit,
    onOpenSettings: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "NEURO AI",
            subtitle = "Personal English & Brain Coach"
        )
        NeuroAiChatPanel(
            assistanceMode = assistanceMode,
            screenContext = screenContext,
            backendUrl = backendUrl,
            authToken = authToken,
            messages = messages,
            onAppendMessages = onAppendMessages,
            onChangeMode = onChangeMode,
            modifier = Modifier.weight(1f),
            onOpenSettings = onOpenSettings
        )
    }
}
