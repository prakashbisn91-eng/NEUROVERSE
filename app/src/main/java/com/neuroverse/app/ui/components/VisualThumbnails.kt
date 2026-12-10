package com.neuroverse.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.EnglishGameType

/**
 * Rich, custom-drawn visual artwork thumbnail badge shown in front of every game,
 * lesson topic, story, and fluency tool so the learner immediately recognizes its type.
 */
@Composable
fun VisualArtworkBadge(
    icon: ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    badgeEmoji: String? = null
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 3.dp,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = this.size.width * 0.44f,
                    center = Offset(this.size.width * 0.88f, this.size.height * 0.14f)
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.12f),
                    radius = this.size.width * 0.36f,
                    center = Offset(this.size.width * 0.12f, this.size.height * 0.92f)
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.50f)
            )
            if (!badgeEmoji.isNullOrBlank()) {
                Text(
                    text = badgeEmoji,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun BrainGameThumbnail(
    gameId: String,
    category: CognitiveCategory,
    size: Dp = 56.dp
) {
    val (icon, gradient) = when (gameId) {
        "arcade_train_switch" -> Icons.Rounded.Train to listOf(Color(0xFF1E3A8A), Color(0xFF06B6D4))
        "arcade_speed_cards" -> Icons.Rounded.Style to listOf(Color(0xFF6D28D9), Color(0xFFF97316))
        "arcade_bubble_math" -> Icons.Rounded.BubbleChart to listOf(Color(0xFF0284C7), Color(0xFF10B981))
        "arcade_card_pairs" -> Icons.Rounded.Style to listOf(Color(0xFF4338CA), Color(0xFFEC4899))
        "arcade_lost_migration" -> Icons.Rounded.Bolt to listOf(Color(0xFF0F172A), Color(0xFF38BDF8))
        "arcade_color_match" -> Icons.Rounded.Palette to listOf(Color(0xFFDC2626), Color(0xFFF59E0B))
        "arcade_number_orbit" -> Icons.Rounded.BubbleChart to listOf(Color(0xFF047857), Color(0xFF4F46E5))
        "arcade_simon_pulse" -> Icons.Rounded.TouchApp to listOf(Color(0xFF7C3AED), Color(0xFFEC4899))
        "arcade_equation_blitz" -> Icons.Rounded.Calculate to listOf(Color(0xFFEA580C), Color(0xFFF59E0B))
        "arcade_nback_pro" -> Icons.Rounded.Psychology to listOf(Color(0xFF0F766E), Color(0xFF06B6D4))
        "arcade_knight_path" -> Icons.Rounded.GridView to listOf(Color(0xFF312E81), Color(0xFFF59E0B))
        "arcade_memory_palace" -> Icons.Rounded.Psychology to listOf(Color(0xFF059669), Color(0xFF0284C7))
        "arcade_raven_matrix" -> Icons.Rounded.Extension to listOf(Color(0xFF4338CA), Color(0xFFEC4899))
        "arcade_multitask_dash" -> Icons.Rounded.SwapHoriz to listOf(Color(0xFF1D4ED8), Color(0xFF10B981))
        "arcade_speed_reader" -> Icons.Rounded.Speed to listOf(Color(0xFFEA580C), Color(0xFFDC2626))
        "wm_visual_grid" -> Icons.Rounded.GridView to listOf(Color(0xFF0F766E), Color(0xFF6366F1))
        else -> when (category) {
            CognitiveCategory.WORKING_MEMORY -> Icons.Rounded.GridView to listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
            CognitiveCategory.LOGICAL_THINKING -> Icons.Rounded.Extension to listOf(Color(0xFF2563EB), Color(0xFF06B6D4))
            CognitiveCategory.CRITICAL_THINKING -> Icons.Rounded.Lightbulb to listOf(Color(0xFF4338CA), Color(0xFF0EA5E9))
            CognitiveCategory.ATTENTION_CONCENTRATION -> Icons.Rounded.Visibility to listOf(Color(0xFF059669), Color(0xFF14B8A6))
            CognitiveCategory.PROCESSING_SPEED -> Icons.Rounded.Speed to listOf(Color(0xFFD97706), Color(0xFFEF4444))
            CognitiveCategory.MATHEMATICAL_REASONING -> Icons.Rounded.Calculate to listOf(Color(0xFF0284C7), Color(0xFF4338CA))
            CognitiveCategory.VISUAL_SPATIAL -> Icons.Rounded.Psychology to listOf(Color(0xFF7C3AED), Color(0xFFDB2777))
            CognitiveCategory.VERBAL_INTELLIGENCE -> Icons.Rounded.MenuBook to listOf(Color(0xFF047857), Color(0xFF10B981))
            CognitiveCategory.CREATIVITY -> Icons.Rounded.AutoAwesome to listOf(Color(0xFF0D9488), Color(0xFF2563EB))
            CognitiveCategory.PLANNING_EXECUTIVE -> Icons.Rounded.SwapHoriz to listOf(Color(0xFFEA580C), Color(0xFFF59E0B))
        }
    }
    VisualArtworkBadge(icon = icon, gradient = gradient, size = size)
}

@Composable
fun EnglishGameThumbnail(
    gameType: EnglishGameType,
    size: Dp = 54.dp
) {
    val (icon, gradient) = when (gameType) {
        EnglishGameType.VOCABULARY_CHALLENGE -> Icons.Rounded.Style to listOf(Color(0xFF047857), Color(0xFF10B981))
        EnglishGameType.WORD_MATCHING -> Icons.Rounded.SwapHoriz to listOf(Color(0xFF0284C7), Color(0xFF06B6D4))
        EnglishGameType.MISSING_WORD -> Icons.Rounded.Create to listOf(Color(0xFF4338CA), Color(0xFF7C3AED))
        EnglishGameType.SENTENCE_FORMATION -> Icons.Rounded.Extension to listOf(Color(0xFF0D9488), Color(0xFF2563EB))
        EnglishGameType.GRAMMAR_BATTLE -> Icons.Rounded.School to listOf(Color(0xFF6D28D9), Color(0xFFEC4899))
        EnglishGameType.LISTENING_CHALLENGE -> Icons.Rounded.Headphones to listOf(Color(0xFF0369A1), Color(0xFF38BDF8))
        EnglishGameType.PRONUNCIATION_PRACTICE -> Icons.Rounded.Mic to listOf(Color(0xFFBE185D), Color(0xFFF43F5E))
        EnglishGameType.SPELL_MASTER -> Icons.Rounded.Spellcheck to listOf(Color(0xFFD97706), Color(0xFFF59E0B))
        EnglishGameType.READING_SPEED -> Icons.Rounded.MenuBook to listOf(Color(0xFF047857), Color(0xFF0D9488))
        EnglishGameType.SENTENCE_CORRECTION -> Icons.Rounded.AutoAwesome to listOf(Color(0xFFEA580C), Color(0xFFEF4444))
        EnglishGameType.SYNONYM_ANTONYM -> Icons.Rounded.Translate to listOf(Color(0xFF4F46E5), Color(0xFF06B6D4))
        EnglishGameType.IDIOM_EXPLORER -> Icons.Rounded.Lightbulb to listOf(Color(0xFFB45309), Color(0xFFFBBF24))
        EnglishGameType.STORY_COMPLETION -> Icons.Rounded.AutoStories to listOf(Color(0xFF7C3AED), Color(0xFF4F46E5))
        EnglishGameType.TRANSLATION_CHALLENGE -> Icons.Rounded.Translate to listOf(Color(0xFF059669), Color(0xFF0284C7))
        EnglishGameType.WORD_ASSOCIATION -> Icons.Rounded.Psychology to listOf(Color(0xFF2563EB), Color(0xFF7C3AED))
        EnglishGameType.CONTEXT_VOCAB -> Icons.Rounded.Visibility to listOf(Color(0xFF0F766E), Color(0xFF10B981))
        EnglishGameType.ENGLISH_QUIZ_ARENA -> Icons.Rounded.EmojiEvents to listOf(Color(0xFFDC2626), Color(0xFFF59E0B))
        EnglishGameType.PHRASAL_VERB_PRO -> Icons.Rounded.Bolt to listOf(Color(0xFF7C3AED), Color(0xFF06B6D4))
        EnglishGameType.PREPOSITION_SNIPER -> Icons.Rounded.TouchApp to listOf(Color(0xFFDC2626), Color(0xFFEC4899))
        EnglishGameType.VOICE_TRANSFORMATION -> Icons.Rounded.SwapHoriz to listOf(Color(0xFF1D4ED8), Color(0xFF38BDF8))
        EnglishGameType.DIRECT_INDIRECT_SPEECH -> Icons.Rounded.Forum to listOf(Color(0xFF0F766E), Color(0xFF14B8A6))
        EnglishGameType.CONVERSATION_RESPONSE -> Icons.Rounded.RecordVoiceOver to listOf(Color(0xFF059669), Color(0xFF10B981))
        EnglishGameType.HINGLISH_TO_PRO_ENGLISH -> Icons.Rounded.AutoAwesome to listOf(Color(0xFFD97706), Color(0xFFEA580C))
    }
    VisualArtworkBadge(icon = icon, gradient = gradient, size = size)
}

@Composable
fun EnglishTopicThumbnail(
    topicKey: String,
    size: Dp = 48.dp
) {
    val (icon, gradient) = when (topicKey) {
        "vocab" -> Icons.Rounded.Style to listOf(Color(0xFF047857), Color(0xFF10B981))
        "grammar" -> Icons.Rounded.School to listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
        "reading", "stories" -> Icons.Rounded.AutoStories to listOf(Color(0xFF0284C7), Color(0xFF06B6D4))
        "writing" -> Icons.Rounded.Create to listOf(Color(0xFFD97706), Color(0xFFF59E0B))
        "listening" -> Icons.Rounded.Headphones to listOf(Color(0xFF0369A1), Color(0xFF38BDF8))
        "speaking" -> Icons.Rounded.RecordVoiceOver to listOf(Color(0xFFBE185D), Color(0xFFF43F5E))
        "speed_think" -> Icons.Rounded.Timer to listOf(Color(0xFFEA580C), Color(0xFFF97316))
        "tenses" -> Icons.Rounded.Schedule to listOf(Color(0xFF4338CA), Color(0xFF06B6D4))
        "mistakes" -> Icons.Rounded.Spellcheck to listOf(Color(0xFFDC2626), Color(0xFFF59E0B))
        "wordle" -> Icons.Rounded.GridView to listOf(Color(0xFF059669), Color(0xFF10B981))
        "scramble" -> Icons.Rounded.Extension to listOf(Color(0xFF6D28D9), Color(0xFFEC4899))
        "match_madness" -> Icons.Rounded.Bolt to listOf(Color(0xFFEA580C), Color(0xFFF59E0B))
        else -> Icons.Rounded.Translate to listOf(Color(0xFF059669), Color(0xFF0D9488))
    }
    VisualArtworkBadge(icon = icon, gradient = gradient, size = size)
}
