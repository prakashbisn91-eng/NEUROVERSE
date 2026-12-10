package com.neuroverse.app.ui.english

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.ui.components.EnglishTopicThumbnail
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.SoundFxHelper
import com.neuroverse.app.utils.SpeechHelper

private data class StoryVocabTip(val word: String, val hindi: String, val meaning: String)

private data class GradedStory(
    val id: String,
    val title: String,
    val levelBadge: String,
    val readTime: String,
    val summaryHindi: String,
    val paragraphs: List<String>,
    val glossary: List<StoryVocabTip>,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctIndex: Int,
    val quizExplanation: String
)

private val gradedStories = listOf(
    GradedStory(
        id = "story_jaipur_rain",
        title = "A Rainy Evening in Jaipur",
        levelBadge = "A1–A2 • Beginner",
        readTime = "2 min read",
        summaryHindi = "जयपुर की एक बारिश भरी शाम और एक अनजान दोस्त से अंग्रेज़ी में बातचीत।",
        paragraphs = listOf(
            "Dark monsoon clouds gathered quickly over Jaipur while Kabir waited outside a small bookshop. Suddenly, heavy rain began to pour, and everyone rushed under the narrow roof.",
            "Standing beside him was a traveler holding a soaked city map. Kabir hesitated for a second, then smiled and asked politely, 'Are you trying to find the metro station?'",
            "The traveler looked relieved and replied, 'Yes! My phone battery just died.' Kabir walked him to the station under his umbrella, chatting comfortably in English the entire way."
        ),
        glossary = listOf(
            StoryVocabTip("gathered", "इकट्ठा होना", "Came together in one place"),
            StoryVocabTip("soaked", "पूरी तरह भीगा हुआ", "Extremely wet"),
            StoryVocabTip("hesitated", "हिचकिचाया", "Paused briefly before speaking or acting"),
            StoryVocabTip("relieved", "राहत महसूस करना", "No longer worried or anxious"),
            StoryVocabTip("comfortably", "आराम से / सहजता से", "In a relaxed, natural way")
        ),
        quizQuestion = "Why was the traveler worried outside the bookshop?",
        quizOptions = listOf(
            "He lost his umbrella in the metro",
            "His map was soaked and his phone battery had died",
            "The bookshop was closed for a holiday",
            "He forgot Kabir's name"
        ),
        correctIndex = 1,
        quizExplanation = "The story mentions his map was soaked and his phone battery just died."
    ),
    GradedStory(
        id = "story_interview_twist",
        title = "The Job Interview Twist",
        levelBadge = "B1 • Intermediate",
        readTime = "3 min read",
        summaryHindi = "एक जॉब इंटरव्यू जहाँ रटे हुए जवाब नहीं, बल्कि ईमानदारी और स्पष्ट अंग्रेज़ी ने जीत दिलाई।",
        paragraphs = listOf(
            "Ananya had memorized twenty complicated answers before her first tech interview. When she entered the conference room, her palms felt cold and her mind went blank.",
            "Instead of asking a textbook question, the hiring manager leaned forward and said, 'Tell me about a mistake you made recently and what you learned from it.'",
            "Ananya took a deep breath, dropped the memorized script, and spoke honestly in simple, clear sentences. Ten minutes later, the manager smiled and said, 'Clarity always beats fancy vocabulary.'"
        ),
        glossary = listOf(
            StoryVocabTip("memorized", "रट लिया था", "Learned word-for-word by heart"),
            StoryVocabTip("complicated", "जटिल / कठिन", "Difficult to understand"),
            StoryVocabTip("blank", "खाली हो जाना", "Unable to remember anything suddenly"),
            StoryVocabTip("clarity", "स्पष्टता", "Being clear and easy to understand"),
            StoryVocabTip("fancy", "दिखावटी / भारी-भरकम", "Overly decorative or complex")
        ),
        quizQuestion = "What lesson did the hiring manager emphasize?",
        quizOptions = listOf(
            "Always memorize twenty answers",
            "Clarity is better than fancy vocabulary",
            "Never admit your mistakes",
            "Interviews should last ten minutes"
        ),
        correctIndex = 1,
        quizExplanation = "The manager explicitly said: 'Clarity always beats fancy vocabulary.'"
    ),
    GradedStory(
        id = "story_stage_fear",
        title = "Speaking on Stage Without Fear",
        levelBadge = "B2 • Upper-Intermediate",
        readTime = "3 min read",
        summaryHindi = "पब्लिक स्पीकिंग के डर को हराने का 3-सेकंड का प्रैक्टिकल फॉर्मूला।",
        paragraphs = listOf(
            "For years, Dev avoided every classroom presentation because he feared mispronouncing a single word. Whenever his turn arrived, he spoke too fast just to escape the podium.",
            "One afternoon, his mentor shared a surprising secret: 'An audience never expects perfection—they only want connection. Pause for two seconds, make eye contact, and speak as if you are helping one friend.'",
            "At the annual seminar, Dev slowed down his pace and emphasized key ideas. By the end of his talk, the room erupted into genuine applause—not because his accent was flawless, but because his message was unforgettable."
        ),
        glossary = listOf(
            StoryVocabTip("avoided", "टालता था / बचता था", "Kept away from doing something"),
            StoryVocabTip("podium", "मंच / स्टैंड", "A small platform where a speaker stands"),
            StoryVocabTip("emphasized", "ज़ोर दिया", "Gave special importance to a point"),
            StoryVocabTip("erupted", "गूँज उठा", "Suddenly burst out loudly"),
            StoryVocabTip("flawless", "बिल्कुल त्रुटिहीन", "Without any mistakes at all")
        ),
        quizQuestion = "Why did the audience applaud Dev's seminar talk?",
        quizOptions = listOf(
            "He spoke as fast as possible",
            "He read directly from a paper",
            "He slowed down and delivered a clear, connecting message",
            "He had a native foreign accent"
        ),
        correctIndex = 2,
        quizExplanation = "Dev slowed his pace, focused on connection, and made his message clear and unforgettable."
    ),
    GradedStory(
        id = "story_startup_day",
        title = "First Day at the Startup",
        levelBadge = "B1–B2 • Workplace",
        readTime = "2 min read",
        summaryHindi = "ऑफिस की पहली मीटिंग में स्मार्ट सवाल पूछकर सबका भरोसा जीतना।",
        paragraphs = listOf(
            "On his first morning at a fast-growing Bengaluru startup, Vikram joined a quick stand-up meeting. Everyone spoke briskly using phrases like 'deadline', 'sync up', and 'action items'.",
            "Rather than pretending to understand everything, Vikram jotted down two brief notes and asked, 'Could we clarify the top priority for this afternoon?'",
            "His team lead appreciated the initiative immediately. Asking concise, thoughtful questions turned out to be the quickest way to earn respect at work."
        ),
        glossary = listOf(
            StoryVocabTip("briskly", "तेज़ी और फुर्ती से", "In an active, quick, and energetic way"),
            StoryVocabTip("pretending", "दिखावा करना", "Acting as if something is true when it isn't"),
            StoryVocabTip("jotted down", "जल्दी से लिख लिया", "Wrote something down quickly"),
            StoryVocabTip("initiative", "पहल करना", "Taking the first smart step independently"),
            StoryVocabTip("concise", "संक्षिप्त और सटीक", "Short, clear, and to the point")
        ),
        quizQuestion = "How did Vikram earn respect on his first day?",
        quizOptions = listOf(
            "By pretending to know everything",
            "By staying completely silent",
            "By asking a concise, thoughtful question about priorities",
            "By leaving the meeting early"
        ),
        correctIndex = 2,
        quizExplanation = "Vikram asked to clarify the top priority instead of pretending, which his team lead appreciated."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnglishStoryStudio(
    speechHelper: SpeechHelper?,
    onEarnXp: (Int) -> Unit = {}
) {
    var activeStory by remember { mutableStateOf<GradedStory?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (activeStory == null) {
            // Header Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF0D9488))))
                        .padding(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishTopicThumbnail(topicKey = "stories", size = 54.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Interactive English Stories",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Read graded stories, tap any key word for instant Hindi meaning + pronunciation, and take a quick quiz!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            gradedStories.forEach { story ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            SoundFxHelper.playClick()
                            activeStory = story
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EnglishTopicThumbnail(topicKey = "reading", size = 52.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = EnglishPrimary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = story.levelBadge,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EnglishPrimary
                                    )
                                }
                                Text(
                                    text = story.readTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(story.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = story.summaryHindi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val story = activeStory!!
            var selectedWord by remember(story.id) { mutableStateOf<StoryVocabTip?>(null) }
            var selectedOption by remember(story.id) { mutableIntStateOf(-1) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EnglishPrimary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(story.levelBadge, style = MaterialTheme.typography.labelSmall, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                            Text(story.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                        IconButton(onClick = { activeStory = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Story")
                        }
                    }

                    // Audio Listen Bar (Normal + Slow)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                speechHelper?.speak(story.paragraphs.joinToString(" "), 0.95f)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Listen Normal", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                speechHelper?.speak(story.paragraphs.joinToString(" "), 0.72f)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Slow 0.7x")
                        }
                    }

                    // Story Paragraphs
                    story.paragraphs.forEach { para ->
                        Text(
                            text = para,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                        )
                    }

                    // Tap-to-Translate Key Words
                    Text(
                        text = "Tap any Key Word for Instant Hindi Meaning & Audio:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeuroIndigo
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        story.glossary.forEach { tip ->
                            val isSelected = selectedWord?.word == tip.word
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) NeuroIndigo else NeuroIndigo.copy(alpha = 0.12f),
                                modifier = Modifier.clickable {
                                    selectedWord = tip
                                    SoundFxHelper.playClick()
                                    speechHelper?.speak(tip.word, 0.9f)
                                }
                            ) {
                                Text(
                                    text = tip.word,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else NeuroIndigo
                                )
                            }
                        }
                    }

                    selectedWord?.let { tip ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = XpAmber.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, XpAmber.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${tip.word}  →  ${tip.hindi}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                                    Text(tip.meaning, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { speechHelper?.speak(tip.word, 0.85f) }) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = "Pronounce", tint = EnglishPrimary)
                                }
                            }
                        }
                    }

                    // Comprehension Quiz
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Quick Comprehension Check", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = EnglishPrimary)
                            Text(story.quizQuestion, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            story.quizOptions.forEachIndexed { idx, opt ->
                                val answered = selectedOption >= 0
                                val isChosen = selectedOption == idx
                                val isRight = idx == story.correctIndex
                                val bg = when {
                                    !answered -> MaterialTheme.colorScheme.surface
                                    isRight -> SuccessGreen.copy(alpha = 0.18f)
                                    isChosen -> ErrorRed.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !answered) {
                                            selectedOption = idx
                                            if (idx == story.correctIndex) {
                                                SoundFxHelper.playVictory()
                                                onEarnXp(20)
                                            } else {
                                                SoundFxHelper.playWrong()
                                            }
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (answered && isRight) SuccessGreen else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(opt, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        if (answered && isRight) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            if (selectedOption >= 0) {
                                Text(
                                    text = story.quizExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selectedOption == story.correctIndex) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
