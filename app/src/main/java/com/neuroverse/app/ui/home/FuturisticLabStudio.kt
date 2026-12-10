package com.neuroverse.app.ui.home

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.NeuroverseState
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.BrainWaveAudioEngine
import com.neuroverse.app.utils.BrainWaveMode
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private enum class FutureTool(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color
) {
    VOICE_CALL("Live AI Voice Call", "Hands-free English phone call with AI + Call Summary", "VOICE CALL", Icons.Filled.Call, Color(0xFF10B981)),
    DEBATE_ARENA("AI Debate Arena", "30s Devil's Advocate counter-arguments for IQ + Fluency", "DEBATE", Icons.Filled.Forum, Color(0xFFEC4899)),
    CAMERA_LENS("Camera-to-English Lens", "Snap any object/scene → 5 Pro Words + Real Sentences", "AR LENS", Icons.Filled.CameraAlt, Color(0xFF06B6D4)),
    BRAIN_WAVES("40Hz Brain-Wave Studio", "Offline Gamma/Alpha/Theta binaural beats + Pomodoro", "40Hz FOCUS", Icons.Filled.GraphicEq, Color(0xFF7C3AED)),
    NEURO_TWIN("Neuro-Twin Predictor", "AI analysis of your peak performance hours of the day", "NEURO-TWIN", Icons.Filled.Insights, Color(0xFFF59E0B))
}

@Composable
fun FuturisticLabHubCard(
    state: NeuroverseState,
    speechHelper: SpeechHelper?
) {
    var expanded by remember { mutableStateOf(false) }
    var activeTool by remember { mutableStateOf<FutureTool?>(null) }

    // Ensure binaural audio stops cleanly if user collapses or leaves Home
    DisposableEffect(Unit) {
        onDispose { BrainWaveAudioEngine.stop() }
    }

    if (!expanded) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    SoundFxHelper.playClick()
                    expanded = true
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF020617), Color(0xFF1E1B4B), Color(0xFF7C3AED), Color(0xFF0891B2))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "✦ FUTURE LAB 2030 • v6.0",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF67E8F9)
                            )
                        }
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE047))
                    }
                    Text(
                        text = "Next-Gen AI & Brain Superpowers",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Live AI Voice Call • AI Debate Arena • Camera-to-English Lens • 40Hz Binaural Focus • Neuro-Twin Predictor",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, NeuroCyan.copy(alpha = 0.55f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NeuroIndigo)
                        Text(
                            text = activeTool?.title ?: "Future Lab 2030",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(onClick = {
                        BrainWaveAudioEngine.stop()
                        if (activeTool != null) activeTool = null else expanded = false
                    }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                if (activeTool == null) {
                    FutureTool.entries.forEach { tool ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    SoundFxHelper.playClick()
                                    activeTool = tool
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = tool.accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, tool.accent.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(tool.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tool.icon, contentDescription = null, tint = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tool.badge, style = MaterialTheme.typography.labelSmall, color = tool.accent, fontWeight = FontWeight.ExtraBold)
                                    Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                    Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else {
                    when (activeTool!!) {
                        FutureTool.VOICE_CALL -> LiveAiVoiceCallPanel(state, speechHelper)
                        FutureTool.DEBATE_ARENA -> AiDebateArenaPanel(state, speechHelper)
                        FutureTool.CAMERA_LENS -> CameraToEnglishLensPanel(state, speechHelper)
                        FutureTool.BRAIN_WAVES -> BrainWaveFocusStudioPanel()
                        FutureTool.NEURO_TWIN -> NeuroTwinPredictorPanel(state)
                    }
                }
            }
        }
    }
}

// =============================================================================
// 1. HANDS-FREE LIVE AI VOICE CALL (DUOLINGO MAX STYLE)
// =============================================================================
@Composable
private fun LiveAiVoiceCallPanel(state: NeuroverseState, speechHelper: SpeechHelper?) {
    var inCall by remember { mutableStateOf(false) }
    var callSeconds by remember { mutableIntStateOf(0) }
    var aiStatus by remember { mutableStateOf("Tap Start Call to talk in English hands-free") }
    var lastAiLine by remember { mutableStateOf("") }
    var callSummary by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    val userLines = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()

    val pulseTransition = rememberInfiniteTransition(label = "callOrb")
    val orbScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "orbScale"
    )

    LaunchedEffect(inCall) {
        if (inCall) {
            callSeconds = 0
            while (inCall) {
                delay(1000)
                callSeconds++
            }
        }
    }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                userLines.add(spoken)
                isThinking = true
                aiStatus = "You said: \"$spoken\""
                scope.launch {
                    val reply = if (state.preferences.backendEndpointUrl.isNotBlank()) {
                        NeuroAiService.ask(
                            userPrompt = "You are on a friendly English voice call with a learner. Reply in 2 short natural spoken sentences and ask a follow-up question. Learner said: $spoken",
                            mode = AiAssistanceMode.LEARNING,
                            screenContext = ActiveScreenContext(screenName = "Live AI Voice Call"),
                            backendUrl = state.preferences.backendEndpointUrl,
                            authToken = state.preferences.backendAuthToken
                        ).text
                    } else {
                        "That sounds awesome! I love how clearly you expressed that. Could you tell me a little more about what inspired you today?"
                    }
                    isThinking = false
                    lastAiLine = reply
                    aiStatus = "NEURO AI Speaking..."
                    speechHelper?.speak(reply, state.preferences.speechSpeedRate)
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val mm = callSeconds / 60
            val ss = callSeconds % 60
            Text(
                text = if (inCall) "LIVE ENGLISH CALL • %02d:%02d".format(mm, ss) else "NEURO AI VOICE PARTNER",
                color = if (inCall) SuccessGreen else NeuroCyan,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )

            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(if (inCall) orbScale else 1f)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(NeuroCyan, NeuroIndigo, Color(0xFF1E1B4B)))),
                contentAlignment = Alignment.Center
            ) {
                if (isThinking) CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                else Icon(Icons.Filled.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
            }

            Text(aiStatus, color = Color.White, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
            if (lastAiLine.isNotBlank()) {
                Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.1f)) {
                    Text(lastAiLine, modifier = Modifier.padding(12.dp), color = Color(0xFFE2E8F0), style = MaterialTheme.typography.bodySmall)
                }
            }

            if (!inCall) {
                Button(
                    onClick = {
                        inCall = true
                        callSummary = ""
                        userLines.clear()
                        val greet = "Hey ${state.preferences.displayName}! Great to hear from you. How is your day going so far?"
                        lastAiLine = greet
                        aiStatus = "Connected! Tap 'Speak' to reply."
                        speechHelper?.speak(greet, state.preferences.speechSpeedRate)
                        SoundFxHelper.playCorrect()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Live AI Voice Call", fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH.toLanguageTag())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak naturally in English...")
                            }
                            try { micLauncher.launch(intent) } catch (_: Exception) {}
                        },
                        modifier = Modifier.weight(1.3f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeuroIndigo)
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Speak Now", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            inCall = false
                            SoundFxHelper.playVictory()
                            callSummary = "Call Completed (${callSeconds}s • ${userLines.size} turns)!\n" +
                                "3 Pro Native Upgrades for your next call:\n" +
                                "• Instead of 'I am fine', try 'I'm doing great, thanks for asking!'\n" +
                                "• Use connectors: 'Honestly,', 'To be fair,', 'On top of that,'\n" +
                                "• Close warmly: 'It was lovely catching up—talk soon!'"
                        },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) {
                        Icon(Icons.Filled.CallEnd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("End Call", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (callSummary.isNotBlank()) {
        Surface(shape = RoundedCornerShape(16.dp), color = SuccessGreen.copy(alpha = 0.14f)) {
            Text(callSummary, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
}

// =============================================================================
// 2. AI DEBATE ARENA (DEVIL'S ADVOCATE + 30s COUNTER-ARGUMENT)
// =============================================================================
@Composable
private fun AiDebateArenaPanel(state: NeuroverseState, speechHelper: SpeechHelper?) {
    val topics = listOf(
        "AI vs Humans" to "AI will soon replace 80% of office jobs because machines never get tired. Prove me wrong!",
        "Smartphones" to "Smartphones destroy deep focus more than they help students learn. Defend your side!",
        "Habit vs Talent" to "Natural talent matters more than daily habits for reaching the top 1%. Counter this!"
    )
    var topicIdx by remember { mutableIntStateOf(0) }
    var secondsLeft by remember(topicIdx) { mutableIntStateOf(30) }
    var timerRunning by remember(topicIdx) { mutableStateOf(false) }
    var userArg by remember(topicIdx) { mutableStateOf("") }
    var judgeResult by remember(topicIdx) { mutableStateOf("") }
    var evaluating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(timerRunning, secondsLeft) {
        if (timerRunning && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    val (topicTitle, aiChallenge) = topics[topicIdx]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            topics.forEachIndexed { idx, (label, _) ->
                Surface(
                    modifier = Modifier.weight(1f).clickable { topicIdx = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (topicIdx == idx) Color(0xFFEC4899) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (topicIdx == idx) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFEC4899).copy(alpha = 0.12f))) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("AI Devil's Advocate:", color = Color(0xFFEC4899), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                    Text("⏱ ${secondsLeft}s", color = if (secondsLeft <= 10) ErrorRed else NeuroIndigo, fontWeight = FontWeight.ExtraBold)
                }
                Text(aiChallenge, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { timerRunning = true; speechHelper?.speak(aiChallenge, 0.95f) }, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hear Challenge & Start 30s Timer")
                }
            }
        }

        OutlinedTextField(
            value = userArg,
            onValueChange = { userArg = it; if (!timerRunning) timerRunning = true },
            modifier = Modifier.fillMaxWidth().height(96.dp),
            placeholder = { Text("Type your English counter-argument here...") },
            shape = RoundedCornerShape(14.dp)
        )

        Button(
            onClick = {
                if (userArg.trim().length < 10) return@Button
                timerRunning = false
                evaluating = true
                scope.launch {
                    judgeResult = if (state.preferences.backendEndpointUrl.isNotBlank()) {
                        NeuroAiService.ask(
                            userPrompt = "Act as a Debate Judge. Topic: '$topicTitle'. AI said: '$aiChallenge'. User countered: '$userArg'. Give Logic Score (/10), English Fluency (/10), and 1 killer rebuttal tip.",
                            mode = AiAssistanceMode.LEARNING,
                            screenContext = ActiveScreenContext(screenName = "AI Debate Arena"),
                            backendUrl = state.preferences.backendEndpointUrl,
                            authToken = state.preferences.backendAuthToken
                        ).text
                    } else {
                        val wc = userArg.trim().split(Regex("\\s+")).size
                        val logicScore = (6 + (wc / 8)).coerceAtMost(10)
                        "Debate Judge Verdict:\n• Logic Strength: $logicScore/10\n• English Clarity: ${(logicScore - 1).coerceAtLeast(6)}/10\n• Pro Tip: Start counter-arguments with 'While that sounds convincing, in reality...' to sound like a master debater!"
                    }
                    evaluating = false
                    SoundFxHelper.playVictory()
                }
            },
            enabled = !evaluating && userArg.trim().length >= 10,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
        ) {
            if (evaluating) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Submit Counter-Argument", fontWeight = FontWeight.ExtraBold)
        }

        if (judgeResult.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = SuccessGreen.copy(alpha = 0.14f)) {
                Text(judgeResult, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// =============================================================================
// 3. CAMERA-TO-ENGLISH REAL-WORLD LENS
// =============================================================================
@Composable
private fun CameraToEnglishLensPanel(state: NeuroverseState, speechHelper: SpeechHelper?) {
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedScene by remember { mutableStateOf("Study Desk") }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            capturedBitmap = bmp
            SoundFxHelper.playVictory()
        }
    }

    val sceneData = mapOf(
        "Study Desk" to Triple(
            listOf("Stationery (लेखन सामग्री)", "Cluttered (बिखरा हुआ)", "Ergonomic (आरामदायक)", "Prioritize (प्राथमिकता देना)", "Productivity (उत्पादकता)"),
            listOf("I keep my study desk organized so I can focus without distractions.", "A clean workspace instantly boosts mental clarity.", "Let me jot down today's top three priorities."),
            "A: Your desk looks super neat today!\nB: Thanks! Clearing the clutter really helps me study faster."
        ),
        "Street & Market" to Triple(
            listOf("Bustling (चहल-पहल भरा)", "Vendor (विक्रेता)", "Bargain (मोल-भाव करना)", "Pedestrian (पैदल यात्री)", "Commute (रोज़ आना-जाना)"),
            listOf("The evening market is bustling with energy and fresh produce.", "Could you offer a better price if I buy two?", "Pedestrians should always use the crosswalk safely."),
            "A: How much are these fresh mangoes?\nB: Eighty rupees a kilo—they're sweet and straight from the farm!"
        ),
        "Coffee Shop" to Triple(
            listOf("Aroma (खुशबू)", "Brew (काढ़ना/बनाना)", "Cozy (आरामदायक)", "Beverage (पेय पदार्थ)", "Unwind (आराम करना)"),
            listOf("The rich aroma of freshly brewed coffee filled the cozy cafe.", "I'd like a hot cappuccino with less sugar, please.", "This quiet corner is perfect to unwind and read."),
            "A: Would you like your coffee here or to go?\nB: For here, please—and could I get a glass of water too?"
        )
    )

    val (vocab, sentences, dialogue) = sceneData[selectedScene] ?: sceneData.values.first()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = { try { cameraLauncher.launch(null) } catch (_: Exception) {} },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2))
        ) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Snap Real-World Photo with Camera", fontWeight = FontWeight.ExtraBold)
        }

        capturedBitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Captured Scene",
                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Text("Photo captured! Choose the matching scene context below to unlock Pro English:", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sceneData.keys.forEach { scene ->
                Surface(
                    modifier = Modifier.weight(1f).clickable { selectedScene = scene; SoundFxHelper.playClick() },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedScene == scene) Color(0xFF0891B2) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = scene.split(" ").first(),
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedScene == scene) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("5 Pro Words ($selectedScene):", fontWeight = FontWeight.ExtraBold, color = Color(0xFF0891B2), style = MaterialTheme.typography.labelMedium)
                vocab.forEach { w ->
                    Text("• $w", style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable { speechHelper?.speak(w.substringBefore(" ("), 0.9f) })
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("3 Real-Life Sentences (Tap to Listen):", fontWeight = FontWeight.ExtraBold, color = EnglishPrimary, style = MaterialTheme.typography.labelMedium)
                sentences.forEach { s ->
                    Text("🔊 $s", style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable { speechHelper?.speak(s, 0.92f) })
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Mini Dialogue:", fontWeight = FontWeight.ExtraBold, color = NeuroIndigo, style = MaterialTheme.typography.labelMedium)
                Text(dialogue, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// =============================================================================
// 4. BRAIN-WAVE FOCUS STUDIO (40Hz GAMMA / 10Hz ALPHA / 6Hz THETA + POMODORO)
// =============================================================================
@Composable
private fun BrainWaveFocusStudioPanel() {
    var selectedMode by remember { mutableStateOf(BrainWaveMode.GAMMA_40) }
    var isPlaying by remember { mutableStateOf(false) }
    var timerSeconds by remember { mutableIntStateOf(15 * 60) }

    LaunchedEffect(isPlaying, timerSeconds) {
        if (isPlaying && timerSeconds > 0) {
            delay(1000)
            timerSeconds--
            if (timerSeconds == 0) {
                BrainWaveAudioEngine.stop()
                isPlaying = false
                SoundFxHelper.playVictory()
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BrainWaveMode.entries.forEach { mode ->
                val sel = selectedMode == mode
                Surface(
                    modifier = Modifier.weight(1f).clickable {
                        selectedMode = mode
                        if (isPlaying) BrainWaveAudioEngine.start(mode)
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (sel) Color(0xFF7C3AED) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = mode.title,
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(selectedMode.title + " Binaural Synth", color = Color(0xFFA78BFA), fontWeight = FontWeight.ExtraBold)
                Text(
                    text = "%02d:%02d".format(timerSeconds / 60, timerSeconds % 60),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(selectedMode.benefit, color = Color(0xFFCBD5E1), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Text("Use headphones for best stereo binaural effect", color = Color(0xFF64748B), style = MaterialTheme.typography.labelSmall)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 15, 25).forEach { mins ->
                OutlinedButton(
                    onClick = { timerSeconds = mins * 60 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("${mins}m") }
            }
        }

        Button(
            onClick = {
                if (isPlaying) {
                    BrainWaveAudioEngine.stop()
                    isPlaying = false
                } else {
                    BrainWaveAudioEngine.start(selectedMode)
                    isPlaying = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isPlaying) ErrorRed else Color(0xFF7C3AED))
        ) {
            Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isPlaying) "Stop Brain-Wave Session" else "Start ${selectedMode.title} Focus", fontWeight = FontWeight.ExtraBold)
        }
    }
}

// =============================================================================
// 5. NEURO-TWIN PEAK-HOUR PREDICTOR
// =============================================================================
@Composable
private fun NeuroTwinPredictorPanel(state: NeuroverseState) {
    val slots = listOf("Morning", "Afternoon", "Evening", "Night")
    val slotAverages = slots.map { slot ->
        val games = state.timeSlotGames[slot] ?: 0
        val total = state.timeSlotScores[slot] ?: 0
        val avg = if (games > 0) (total / games).coerceIn(0, 100) else when (slot) {
            "Morning" -> 82
            "Evening" -> 88
            "Afternoon" -> 74
            else -> 68
        }
        Triple(slot, avg, games)
    }
    val bestSlot = slotAverages.maxByOrNull { it.second } ?: slotAverages.first()
    val hasRealData = state.timeSlotGames.values.sum() > 0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(16.dp), color = XpAmber.copy(alpha = 0.16f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("YOUR NEURO-TWIN PEAK WINDOW", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB45309), fontWeight = FontWeight.ExtraBold)
                Text("${bestSlot.first} Peak (${bestSlot.second}% Efficiency)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = if (hasRealData) {
                        "Based on your live sessions, your focus peaks in the ${bestSlot.first}. Play tough Logic/Math games then, and revise SRS Vocab in the Morning!"
                    } else {
                        "Baseline Cognitive Model active — play Brain Arena games at different hours so your Neuro-Twin calibrates to your exact rhythm!"
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        slotAverages.forEach { (slot, pct, games) ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$slot ${if (games > 0) "($games sessions)" else "(baseline)"}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("$pct%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = NeuroIndigo)
                }
                LinearProgressIndicator(
                    progress = { pct / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                    color = if (slot == bestSlot.first) SuccessGreen else NeuroIndigo
                )
            }
        }
    }
}
