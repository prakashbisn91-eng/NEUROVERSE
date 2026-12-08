package com.neuroverse.app.ai

import com.neuroverse.app.english.EnglishCourseData
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class NeuroAiResponse(
    val text: String,
    val isDemoMode: Boolean,
    val errorNote: String? = null
)

@Serializable
private data class BackendRequestPayload(
    val prompt: String,
    val mode: String,
    val context: String
)

@Serializable
private data class BackendResponsePayload(
    val reply: String = "",
    val error: String = ""
)

object NeuroAiService {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ask(
        userPrompt: String,
        mode: AiAssistanceMode,
        screenContext: ActiveScreenContext,
        backendUrl: String,
        authToken: String = ""
    ): NeuroAiResponse {
        val cleaned = userPrompt.trim()
        if (cleaned.isBlank()) {
            return NeuroAiResponse(
                text = "Type a question, ask for a hint, or ask me to explain a grammar rule or game strategy.",
                isDemoMode = backendUrl.isBlank()
            )
        }

        // Strict Challenge Mode guard: never assist during an active challenge
        if (mode == AiAssistanceMode.CHALLENGE && screenContext.isChallengeRunning) {
            return NeuroAiResponse(
                text = "Challenge Mode is active. Neuro AI assistance is paused during live challenges so your score reflects pure skill. Switch to Hint Mode or Learning Mode in Settings or after the round.",
                isDemoMode = backendUrl.isBlank()
            )
        }

        // Strict Hint Mode guard: if user asks for a hint during a puzzle, give only the strategic hint
        if (mode == AiAssistanceMode.HINT && screenContext.isChallengeRunning) {
            val explicitlyAskedSolution = cleaned.contains("reveal solution", ignoreCase = true) ||
                cleaned.contains("show answer", ignoreCase = true)
            if (!explicitlyAskedSolution && !screenContext.activePuzzleHint.isNullOrBlank()) {
                return NeuroAiResponse(
                    text = "Hint Mode (no answer spoiler): ${screenContext.activePuzzleHint}\n\nTry applying that step first! (If you truly want the full solution, type 'reveal solution'.)",
                    isDemoMode = backendUrl.isBlank()
                )
            }
        }

        // If a secure HTTPS backend endpoint is configured, call it with timeout + 1 retry
        val trimmedUrl = backendUrl.trim()
        if (trimmedUrl.startsWith("https://")) {
            val remote = callSecureBackend(trimmedUrl, authToken.trim(), cleaned, mode, screenContext)
            if (remote != null) return remote
            // Graceful fallback with honest error notice
            val fallback = generateDemoModeReply(cleaned, mode, screenContext)
            return NeuroAiResponse(
                text = "[Demo Fallback — Backend unreachable]\n$fallback",
                isDemoMode = true,
                errorNote = "Could not reach your configured backend endpoint. Switched to offline Demo Tutor Mode."
            )
        }

        return NeuroAiResponse(
            text = generateDemoModeReply(cleaned, mode, screenContext),
            isDemoMode = true
        )
    }

    private suspend fun callSecureBackend(
        endpoint: String,
        authToken: String,
        prompt: String,
        mode: AiAssistanceMode,
        screenContext: ActiveScreenContext
    ): NeuroAiResponse? = withContext(Dispatchers.IO) {
        val fullUrl = if (endpoint.endsWith("/api/neuro-ai")) endpoint else "${endpoint.trimEnd('/')}/api/neuro-ai"
        val contextSummary = buildString {
            append("Screen=${screenContext.screenName}")
            if (!screenContext.activeGameTitle.isNullOrBlank()) append("; Game=${screenContext.activeGameTitle}")
            if (screenContext.isChallengeRunning) append("; ActiveChallenge=true")
        }
        val payload = json.encodeToString(
            BackendRequestPayload(prompt = prompt, mode = mode.name, context = contextSummary)
        )

        repeat(2) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    if (authToken.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer $authToken")
                    }
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val raw = stream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } }.orEmpty()
                if (status in 200..299 && raw.isNotBlank()) {
                    val parsed = json.decodeFromString<BackendResponsePayload>(raw)
                    if (parsed.reply.isNotBlank()) {
                        return@withContext NeuroAiResponse(text = parsed.reply, isDemoMode = false)
                    }
                }
            } catch (_: Exception) {
                // Retry once on transient network errors
            } finally {
                conn?.disconnect()
            }
        }
        null
    }

    /**
     * Honest, clearly labeled offline Demo Tutor Mode for when no backend server is connected.
     */
    internal fun generateDemoModeReply(
        prompt: String,
        mode: AiAssistanceMode,
        ctx: ActiveScreenContext
    ): String {
        val lower = prompt.lowercase()

        if (lower.contains("hint") || lower.contains("stuck") || lower.contains("help")) {
            val hint = ctx.activePuzzleHint
            if (!hint.isNullOrBlank()) {
                return "Demo Tutor Hint (${ctx.activeGameTitle ?: "Current Activity"}): $hint"
            }
        }

        if (lower.contains("rule") || lower.contains("how to play")) {
            val rules = ctx.activePuzzleRuleSummary
            if (!rules.isNullOrBlank()) {
                return "Game Rules (${ctx.activeGameTitle ?: "Brain Arena"}): $rules"
            }
        }

        if (lower.contains("reveal solution") || lower.contains("show answer")) {
            if (mode == AiAssistanceMode.CHALLENGE && ctx.isChallengeRunning) {
                return "Solutions are locked in Challenge Mode."
            }
            val exp = ctx.activePuzzleExplanation
            if (!exp.isNullOrBlank()) {
                return "Solution Explanation: $exp"
            }
        }

        // Check vocabulary lookup in local English course bank
        val vocabMatch = EnglishCourseData.getAllVocab().firstOrNull { lower.contains(it.word.lowercase()) }
        if (vocabMatch != null) {
            return buildString {
                append("${vocabMatch.word} (${vocabMatch.pronunciation})\n")
                append("Hindi: ${vocabMatch.hindiMeaning}\n")
                append("Meaning: ${vocabMatch.englishDefinition}\n")
                append("Example: ${vocabMatch.exampleSentence}\n")
                append("Synonym: ${vocabMatch.synonym} | Antonym: ${vocabMatch.antonym}")
            }
        }

        // Check grammar topic lookup
        val grammarMatch = EnglishCourseData.getAllGrammar().firstOrNull { g ->
            g.topic.lowercase().split(" ").any { token -> token.length >= 4 && lower.contains(token) }
        }
        if (grammarMatch != null) {
            return buildString {
                append("${grammarMatch.topic}\n")
                append("${grammarMatch.hindiExplanation}\n\n")
                append("Rule: ${grammarMatch.englishRule}\n")
                grammarMatch.examples.firstOrNull()?.let { (en, hi) ->
                    append("Example: $en ($hi)")
                }
            }
        }

        if (lower.contains("plan") || lower.contains("study")) {
            return "Personalized Study Tip (Demo Mode): Start with 10 minutes in Brain Arena (1 Working Memory + 1 Logical Thinking session), then spend 10–15 minutes completing your current day in English Mastery (Vocabulary + Speaking aloud)."
        }

        return buildString {
            append("NEURO AI (Offline Demo Mode): I'm running locally because no Gemini backend URL is configured in Settings yet.\n\n")
            append("Right now I can still:\n")
            append("• Give strategic hints or rules for your active Brain Arena game\n")
            append("• Explain any English vocabulary word or grammar topic (try asking about 'tenses', 'articles', 'modals', or 'reliable')\n")
            append("• Suggest a balanced daily study plan\n\n")
            append("To enable full cloud Gemini AI conversations, deploy the included `backend/server.js` proxy and paste its HTTPS URL in Settings.")
        }
    }
}
