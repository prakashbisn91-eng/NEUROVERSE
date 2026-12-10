package com.neuroverse.app.ui.english

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.ui.theme.EnglishAccent
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SpeechHelper

private enum class FluencyTool(val label: String) {
    SHADOWING("Speak Coach"),
    PHRASEBOOK("Phrasebook"),
    TENSES("12 Tenses"),
    MISTAKES("Mistake Fixer")
}

private data class ShadowingDrill(
    val category: String,
    val english: String,
    val hindi: String,
    val tip: String
)

private data class PhraseItem(
    val category: String,
    val english: String,
    val hindi: String
)

private data class TenseRow(
    val name: String,
    val hindiPehchan: String,
    val formula: String,
    val example: String
)

private data class MistakeFix(
    val wrong: String,
    val right: String,
    val reasonHindi: String
)

private val shadowingDrills = listOf(
    ShadowingDrill("Daily Life", "I am working on improving my English fluency every single day.", "मैं हर दिन अपनी अंग्रेज़ी फ्लुएंसी सुधारने पर काम कर रहा हूँ।", "Stress 'improving' and 'fluency' clearly."),
    ShadowingDrill("Interview", "My biggest strength is that I learn new skills quickly and stay calm under pressure.", "मेरी सबसे बड़ी ताकत यह है कि मैं नई स्किल्स जल्दी सीखता हूँ और दबाव में शांत रहता हूँ।", "Pause briefly after 'quickly'."),
    ShadowingDrill("Polite Request", "Could you please repeat that a little more slowly so I can understand clearly?", "क्या आप कृपया उसे थोड़ा धीरे दोहरा सकते हैं ताकि मैं साफ़ समझ सकूँ?", "Sound warm and polite on 'Could you please'."),
    ShadowingDrill("Office / Team", "I will share the updated report with the team before five o'clock today.", "मैं आज पाँच बजे से पहले टीम के साथ अपडेटेड रिपोर्ट शेयर कर दूँगा।", "Pronounce 'updated' clearly as up-day-tid."),
    ShadowingDrill("Confidence", "Making mistakes is a natural part of learning a new language.", "गलतियाँ करना किसी नई भाषा को सीखने का एक स्वाभाविक हिस्सा है।", "Speak at a steady, relaxed rhythm."),
    ShadowingDrill("Travel", "Excuse me, could you tell me which platform the train to Jaipur leaves from?", "माफ़ कीजिए, क्या आप बता सकते हैं कि जयपुर जाने वाली ट्रेन किस प्लेटफ़ॉर्म से जाएगी?", "Emphasize 'platform' and 'Jaipur'.")
)

private val realLifePhrases = listOf(
    PhraseItem("Daily Talk", "How have you been lately?", "आजकल आप कैसे हैं?"),
    PhraseItem("Daily Talk", "That makes complete sense.", "यह बात बिल्कुल समझ में आती है।"),
    PhraseItem("Daily Talk", "Let me think about it for a moment.", "मुझे एक पल इसके बारे में सोचने दीजिए।"),
    PhraseItem("Daily Talk", "I really appreciate your help.", "मैं आपकी मदद की सच में कद्र करता हूँ।"),
    PhraseItem("Interview", "Thank you for this opportunity.", "इस अवसर के लिए आपका धन्यवाद।"),
    PhraseItem("Interview", "I enjoy solving challenging problems.", "मुझे चुनौतीपूर्ण समस्याएँ सुलझाना पसंद है।"),
    PhraseItem("Interview", "Could you tell me more about the role?", "क्या आप इस भूमिका के बारे में थोड़ा और बता सकते हैं?"),
    PhraseItem("Polite", "Would you mind helping me with this?", "क्या आप इसमें मेरी मदद कर सकते हैं?"),
    PhraseItem("Polite", "I'm sorry to bother you, but...", "आपको परेशान करने के लिए माफ़ी, लेकिन..."),
    PhraseItem("Polite", "No worries at all, take your time.", "कोई बात नहीं, अपना समय लीजिए।"),
    PhraseItem("Shopping", "Do you have this in another size?", "क्या आपके पास यह दूसरे साइज़ में है?"),
    PhraseItem("Shopping", "Could you give me a better price?", "क्या आप थोड़ा सही दाम लगा सकते हैं?"),
    PhraseItem("Confidence", "In my opinion, consistency beats perfection.", "मेरी राय में, निरंतरता परफेक्शन से बेहतर है।"),
    PhraseItem("Confidence", "Let me put it in simple words.", "मैं इसे सरल शब्दों में समझाता हूँ।")
)

private val twelveTenses = listOf(
    TenseRow("Present Simple", "ता है / ती है / ते हैं", "Subject + V1(s/es)", "I practice English every morning."),
    TenseRow("Present Continuous", "रहा है / रही है / रहे हैं", "is / am / are + V-ing", "I am learning new words right now."),
    TenseRow("Present Perfect", "चुका है / लिया है", "has / have + V3", "I have completed five lessons."),
    TenseRow("Present Perfect Cont.", "से रहा है (समय के साथ)", "has/have been + V-ing", "I have been studying since 8 AM."),
    TenseRow("Past Simple", "आ / ई / ए / था", "Subject + V2", "I spoke with my friend yesterday."),
    TenseRow("Past Continuous", "रहा था / रही थी", "was / were + V-ing", "She was reading an English book."),
    TenseRow("Past Perfect", "चुका था / लिया था", "had + V3", "They had finished before the bell rang."),
    TenseRow("Past Perfect Cont.", "से रहा था", "had been + V-ing", "He had been practicing for two hours."),
    TenseRow("Future Simple", "गा / गी / गे", "will + V1", "I will speak English fluently soon."),
    TenseRow("Future Continuous", "रहा होगा / रही होगी", "will be + V-ing", "We will be attending the meeting at 10."),
    TenseRow("Future Perfect", "चुका होगा", "will have + V3", "I will have mastered 500 words by June."),
    TenseRow("Future Perfect Cont.", "से रहा होगा", "will have been + V-ing", "She will have been working here for a year.")
)

private val commonMistakes = listOf(
    MistakeFix("I am agree with you.", "I agree with you.", "'Agree' खुद एक verb है, इसके पहले 'am' नहीं लगाते।"),
    MistakeFix("He returned back home.", "He returned home.", "'Return' का मतलब ही वापस आना है, इसलिए 'back' फालतू है।"),
    MistakeFix("She don't like coffee.", "She doesn't like coffee.", "He/She/It के साथ 'doesn't' का इस्तेमाल होता है।"),
    MistakeFix("Did you went there?", "Did you go there?", "'Did' के बाद हमेशा verb का पहला रूप (V1) आता है।"),
    MistakeFix("He is my cousin brother.", "He is my cousin.", "'Cousin' के साथ brother या sister नहीं जोड़ते।"),
    MistakeFix("Please revert back soon.", "Please reply soon.", "'Revert' का मतलब वापस लौटना है; ईमेल में 'reply' लिखें।"),
    MistakeFix("I am having two phones.", "I have two phones.", "मालिकाना हक (possession) के लिए 'have' बोलते हैं, 'having' नहीं।"),
    MistakeFix("Myself Prakash.", "I am Prakash. / My name is Prakash.", "परिचय देते समय 'Myself' से वाक्य शुरू नहीं करते।")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnglishFluencyLabSection(
    speechHelper: SpeechHelper?
) {
    var activeTool by rememberSaveable { mutableStateOf(FluencyTool.SHADOWING) }
    var drillIndex by rememberSaveable { mutableIntStateOf(0) }
    var spokenText by rememberSaveable(drillIndex) { mutableStateOf("") }
    var selectedPhraseCat by rememberSaveable { mutableStateOf("All") }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val heard = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (heard.isNotBlank()) {
                spokenText = heard
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Sub-tool Selector Pills (ELSA Speak + Babbel + Grammarly best features!)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FluencyTool.entries) { tool ->
                val selected = activeTool == tool
                FilterChip(
                    selected = selected,
                    onClick = { activeTool = tool },
                    label = {
                        Text(
                            text = tool.label,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EnglishPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        when (activeTool) {
            // 1. ELSA-STYLE SHADOWING & PRONUNCIATION COACH
            FluencyTool.SHADOWING -> {
                val drill = shadowingDrills[drillIndex % shadowingDrills.size]
                val targetWords = remember(drill.english) {
                    drill.english.split(Regex("\\s+")).filter { it.isNotBlank() }
                }
                val spokenNormalized = remember(spokenText) {
                    spokenText.lowercase().replace(Regex("[^a-z0-9\\s]"), "").split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()
                }
                val matchedCount = targetWords.count { w ->
                    val clean = w.lowercase().replace(Regex("[^a-z0-9]"), "")
                    clean.isNotBlank() && clean in spokenNormalized
                }
                val matchPercent = if (spokenText.isBlank()) 0 else ((matchedCount * 100) / targetWords.size.coerceAtLeast(1))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EnglishPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "SPEAK COACH • ${drill.category.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EnglishPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${(drillIndex % shadowingDrills.size) + 1}/${shadowingDrills.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "\"${drill.english}\"",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = drill.hindi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = XpAmber.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Pronunciation Tip: ${drill.tip}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EnglishAccent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { speechHelper?.speak(drill.english, 0.72f) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen Slow", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { speechHelper?.speak(drill.english, 0.98f) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Natural", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Repeat the sentence aloud")
                                }
                                runCatching { voiceLauncher.launch(intent) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeuroIndigo)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tap Mic & Repeat Aloud", fontWeight = FontWeight.ExtraBold)
                        }

                        OutlinedTextField(
                            value = spokenText,
                            onValueChange = { spokenText = it },
                            label = { Text("What you spoke (or type to test match)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Live Word-by-Word Match Visualization (ELSA Speak style!)
                        if (spokenText.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Pronunciation Word Match",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$matchPercent% ($matchedCount/${targetWords.size} words)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (matchPercent >= 75) SuccessGreen else EnglishAccent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (matchPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (matchPercent >= 75) SuccessGreen else XpAmber,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    targetWords.forEach { w ->
                                        val clean = w.lowercase().replace(Regex("[^a-z0-9]"), "")
                                        val hit = clean.isNotBlank() && clean in spokenNormalized
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (hit) SuccessGreen.copy(alpha = 0.16f) else ErrorRed.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = w,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (hit) SuccessGreen else ErrorRed,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    drillIndex = if (drillIndex == 0) shadowingDrills.lastIndex else drillIndex - 1
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) { Text("Previous", fontWeight = FontWeight.Bold) }
                            Button(
                                onClick = { drillIndex = (drillIndex + 1) % shadowingDrills.size },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                            ) { Text("Next Sentence", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            // 2. BABBEL-STYLE REAL-LIFE PHRASEBOOK
            FluencyTool.PHRASEBOOK -> {
                val categories = listOf("All", "Daily Talk", "Interview", "Polite", "Shopping", "Confidence")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedPhraseCat == cat,
                            onClick = { selectedPhraseCat = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                val filtered = if (selectedPhraseCat == "All") realLifePhrases else realLifePhrases.filter { it.category == selectedPhraseCat }
                filtered.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { speechHelper?.speak(item.english, 0.92f) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = item.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EnglishPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = item.english,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = item.hindi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { speechHelper?.speak(item.english, 0.92f) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen", tint = EnglishPrimary)
                            }
                        }
                    }
                }
            }

            // 3. COMPLETE 12 TENSES MASTER CHART (Hindi Pehchan + Formula + Audio)
            FluencyTool.TENSES -> {
                twelveTenses.forEach { t ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { speechHelper?.speak(t.example, 0.92f) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, NeuroIndigo.copy(alpha = 0.22f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NeuroIndigo,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = XpAmber.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = t.hindiPehchan,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EnglishAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Formula: ${t.formula}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = EnglishPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "\"${t.example}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = EnglishPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. GRAMMARLY-STYLE COMMON INDIAN-ENGLISH MISTAKES FIXER
            FluencyTool.MISTAKES -> {
                commonMistakes.forEach { fix ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { speechHelper?.speak(fix.right, 0.92f) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                Text(
                                    text = fix.wrong,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text(
                                    text = fix.right,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen", tint = EnglishPrimary, modifier = Modifier.size(18.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = fix.reasonHindi,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
