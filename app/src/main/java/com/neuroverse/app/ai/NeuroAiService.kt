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

    /**
     * Auto-cleans pasted URLs (including accidental markdown links like [url](https://...) or missing https://).
     */
    fun sanitizeBackendUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        // Extract first https:// URL if pasted inside markdown or extra text
        val regex = Regex("https://[^\\s)\\]\"'<>]+", RegexOption.IGNORE_CASE)
        val matched = regex.find(trimmed)?.value
        if (matched != null) {
            return matched.trimEnd('/')
        }
        // If user typed domain like neuroverse.onrender.com without https://
        if (!trimmed.contains(" ") && trimmed.contains(".") && !trimmed.startsWith("http://")) {
            return "https://${trimmed.trimEnd('/')}"
        }
        return trimmed.trimEnd('/')
    }

    /**
     * Pings /health on the configured backend server to verify live online connectivity.
     */
    suspend fun testBackendConnection(rawUrl: String, authToken: String = ""): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val clean = sanitizeBackendUrl(rawUrl)
            if (!clean.startsWith("https://")) {
                return@withContext false to "Please enter a valid HTTPS URL (e.g., https://neuroverse-xyz.onrender.com)"
            }
            val base = clean.removeSuffix("/api/neuro-ai").trimEnd('/')
            val healthUrl = "$base/health"
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(healthUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 15_000
                    if (authToken.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer ${authToken.trim()}")
                    }
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    true to "Connected Online! Cloud Gemini AI is ready."
                } else {
                    false to "Server responded with HTTP $code. Check your Render deployment."
                }
            } catch (e: Exception) {
                false to "Could not reach server (${e.javaClass.simpleName}). If Render free tier was sleeping, wait 15s and tap Test again."
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun ask(
        userPrompt: String,
        mode: AiAssistanceMode,
        screenContext: ActiveScreenContext,
        backendUrl: String,
        authToken: String = ""
    ): NeuroAiResponse {
        val cleaned = userPrompt.trim()
        val cleanUrl = sanitizeBackendUrl(backendUrl)
        if (cleaned.isBlank()) {
            return NeuroAiResponse(
                text = "Type a question, ask for a hint, or ask me to explain a grammar rule or game strategy.",
                isDemoMode = !cleanUrl.startsWith("https://")
            )
        }

        // Strict Challenge Mode guard: never assist during an active challenge
        if (mode == AiAssistanceMode.CHALLENGE && screenContext.isChallengeRunning) {
            return NeuroAiResponse(
                text = "Challenge Mode is active. Neuro AI assistance is paused during live challenges so your score reflects pure skill. Switch to Hint Mode or Learning Mode in Settings or after the round.",
                isDemoMode = !cleanUrl.startsWith("https://")
            )
        }

        // Strict Hint Mode guard: if user asks for a hint during a puzzle, give only the strategic hint
        if (mode == AiAssistanceMode.HINT && screenContext.isChallengeRunning) {
            val explicitlyAskedSolution = cleaned.contains("reveal solution", ignoreCase = true) ||
                cleaned.contains("show answer", ignoreCase = true)
            if (!explicitlyAskedSolution && !screenContext.activePuzzleHint.isNullOrBlank()) {
                return NeuroAiResponse(
                    text = "Hint Mode (no answer spoiler): ${screenContext.activePuzzleHint}\n\nTry applying that step first! (If you truly want the full solution, type 'reveal solution'.)",
                    isDemoMode = !cleanUrl.startsWith("https://")
                )
            }
        }

        // If a secure HTTPS backend endpoint is configured, call it with generous cold-start timeout + 1 retry
        if (cleanUrl.startsWith("https://")) {
            val remote = callSecureBackend(cleanUrl, authToken.trim(), cleaned, mode, screenContext)
            if (remote != null) return remote
            val fallback = generateDemoModeReply(cleaned, mode, screenContext)
            return NeuroAiResponse(
                text = "[Offline Fallback — Cloud server waking up or unreachable]\n\n$fallback",
                isDemoMode = true,
                errorNote = "Could not reach your configured backend endpoint. Switched to local Smart Tutor."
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
                    connectTimeout = 12_000
                    readTimeout = 25_000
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
                // Retry once on transient network / cold-start errors
            } finally {
                conn?.disconnect()
            }
        }
        null
    }

    /**
     * Smart local offline tutor when Cloud Gemini backend is not yet connected.
     */
    internal fun generateDemoModeReply(
        prompt: String,
        mode: AiAssistanceMode,
        ctx: ActiveScreenContext
    ): String {
        val lower = prompt.lowercase()

        if (lower in setOf("hi", "hello", "hey", "namaste", "hii", "hlo")) {
            return "Hello! Welcome to NEURO AI. Main aapki English speaking, grammar, vocabulary, writing check, aur Brain Arena hints mein madad kar sakta hoon.\n\nTry asking:\n• \"Explain Tenses in Hindi\"\n• \"Correct: She don't likes coffee\"\n• \"Suggest a daily study plan\"\n\n(Full Cloud Gemini AI ke liye Settings mein apna Render HTTPS URL save karein.)"
        }

        if (lower.contains("hint") || lower.contains("stuck") || lower.contains("help")) {
            val hint = ctx.activePuzzleHint
            if (!hint.isNullOrBlank()) {
                return "Strategic Hint (${ctx.activeGameTitle ?: "Current Activity"}): $hint"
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

        // Quick local sentence correction helper
        if (lower.contains("correct") || lower.contains("fix")) {
            return buildString {
                append("Quick English Correction Tips:\n")
                append("• 'I am agree' ❌ → 'I agree' ✅\n")
                append("• 'She don't like' ❌ → 'She doesn't like' ✅\n")
                append("• 'Did you went?' ❌ → 'Did you go?' ✅\n")
                append("• 'Return back' ❌ → 'Return' ✅\n\n")
                append("Tip: English Mastery → Fluency Lab → Mistakes tab mein aur bhi rules aur practice milti hai!")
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

        if (lower.contains("tense")) {
            return buildString {
                append("English Tenses Quick Guide (हिन्दी में):\n")
                append("1. Present Simple (ता है / ती है): Subject + V1(s/es) → I learn English daily.\n")
                append("2. Present Continuous (रहा है): is/am/are + V-ing → I am practicing now.\n")
                append("3. Past Simple (आ / था): Subject + V2 → I completed Day 1 yesterday.\n")
                append("4. Future Simple (गा / गी): will + V1 → I will speak fluently soon.\n\n")
                append("Full 12 Tenses chart ke liye English → Fluency Lab kholein!")
            }
        }

        if (lower.contains("plan") || lower.contains("study")) {
            return "Daily 20-Min Pro Study Plan:\n1. 5 min — Brain Arena (1 Memory + 1 Speed game)\n2. 8 min — English Mastery Daily Lesson (3D Flashcards + Grammar)\n3. 7 min — Fluency Lab Shadowing Coach + Writing Drill\n\nRoz sirf 20 minute practice se 30 din mein bada farq dikhega!"
        }

        return buildString {
            append("NEURO AI (Local Smart Tutor):\n")
            append("Main abhi offline local mode mein chal raha hoon kyunki Settings mein Cloud Gemini backend URL set nahi hai.\n\n")
            append("Abhi bhi aap mujhse pooch sakte hain:\n")
            append("• Game hints ya rules ('Give me a hint', 'Explain game rules')\n")
            append("• English Grammar & Tenses ('Explain Tenses in Hindi', 'Correct my English')\n")
            append("• Koi bhi vocabulary word ya Daily Study Plan\n\n")
            append("Online Cloud Gemini AI chalu karne ke liye Settings → Online Cloud AI mein apna Render URL paste karke Save karein.")
        }
    }
}
