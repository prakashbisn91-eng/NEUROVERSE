package com.neuroverse.app.models

import kotlinx.serialization.Serializable

@Serializable
enum class EnglishLevel(
    val levelNumber: Int,
    val title: String,
    val cefrReference: String,
    val dayRange: IntRange,
    val summary: String
) {
    LEVEL_0(0, "Foundation", "Pre-A1", 1..20, "Alphabet fluency, everyday survival words, and basic sentence building."),
    LEVEL_1(1, "Beginner", "A1", 21..45, "Simple introductions, daily routines, core nouns, verbs, and basic tenses."),
    LEVEL_2(2, "Elementary", "A1–A2", 46..70, "Everyday conversations, shopping, travel, and clear past/future forms."),
    LEVEL_3(3, "Pre-Intermediate", "A2–B1", 71..95, "Connected paragraphs, modals, prepositions, and expressing opinions."),
    LEVEL_4(4, "Intermediate", "B1", 96..120, "Active/passive voice, conditionals, emails, and smooth discussions."),
    LEVEL_5(5, "Upper-Intermediate", "B2", 121..145, "Nuanced vocabulary, idioms, reports, and structured argumentation."),
    LEVEL_6(6, "Advanced", "C1", 146..165, "Academic writing, persuasive speaking, and subtle grammar mastery."),
    LEVEL_7(7, "Fluent Communication", "C1–C2", 166..180, "Natural idiomatic flow, interviews, public speaking, and precision.")
}

data class VocabWord(
    val word: String,
    val hindiMeaning: String,
    val englishDefinition: String,
    val pronunciation: String,
    val exampleSentence: String,
    val commonUsage: String,
    val synonym: String,
    val antonym: String
)

data class GrammarLesson(
    val topic: String,
    val hindiExplanation: String,
    val englishRule: String,
    val examples: List<Pair<String, String>>,
    val practiceQuestion: String,
    val practiceOptions: List<String>,
    val correctIndex: Int,
    val practiceExplanation: String
)

data class ReadingPassage(
    val title: String,
    val genre: String,
    val text: String,
    val keyVocabulary: List<String>,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class WritingPrompt(
    val category: String,
    val title: String,
    val instructions: String,
    val minWords: Int,
    val sampleStarter: String,
    val targetKeywords: List<String>
)

data class ListeningExercise(
    val title: String,
    val spokenScript: String,
    val promptQuestion: String,
    val options: List<String>,
    val correctIndex: Int,
    val dictationSentence: String
)

data class SpeakingActivity(
    val category: String,
    val title: String,
    val prompt: String,
    val modelSentence: String,
    val keyPhrases: List<String>,
    val encouragementTip: String
)

data class DailyEnglishLesson(
    val dayNumber: Int,
    val level: EnglishLevel,
    val theme: String,
    val vocabulary: List<VocabWord>,
    val revisionWords: List<VocabWord>,
    val grammar: GrammarLesson,
    val reading: ReadingPassage,
    val writing: WritingPrompt,
    val listening: ListeningExercise,
    val speaking: SpeakingActivity
)

@Serializable
enum class EnglishGameType(
    val id: String,
    val title: String,
    val subtitle: String
) {
    VOCABULARY_CHALLENGE("eng_vocab", "Vocabulary Challenge", "Match English words to exact meanings"),
    WORD_MATCHING("eng_match", "Word Matching", "Pair English words with Hindi meanings"),
    MISSING_WORD("eng_missing", "Missing Word", "Complete natural sentences accurately"),
    SENTENCE_FORMATION("eng_sentence", "Sentence Formation", "Choose grammatically sound word order"),
    GRAMMAR_BATTLE("eng_grammar", "Grammar Battle", "Test tenses, prepositions, and agreement"),
    LISTENING_CHALLENGE("eng_listening", "Listening Challenge", "Hear spoken English and pick what was said"),
    PRONUNCIATION_PRACTICE("eng_pronounce", "Pronunciation Practice", "Master phonetic stress and spoken clarity"),
    SPELL_MASTER("eng_spell", "Spell Master", "Spot the accurately spelled English word"),
    READING_SPEED("eng_reading", "Reading Speed Challenge", "Read fast and extract the key detail"),
    SENTENCE_CORRECTION("eng_correction", "Sentence Correction", "Identify and fix common grammar errors"),
    SYNONYM_ANTONYM("eng_syn_ant", "Synonym & Antonym", "Expand word range and nuance"),
    IDIOM_EXPLORER("eng_idiom", "Idiom Explorer", "Decode practical everyday idioms"),
    STORY_COMPLETION("eng_story", "Story Completion", "Pick the most coherent continuation"),
    TRANSLATION_CHALLENGE("eng_translate", "Translation Challenge", "Translate everyday Hindi into natural English"),
    WORD_ASSOCIATION("eng_assoc", "Word Association", "Connect related English concepts"),
    CONTEXT_VOCAB("eng_context", "Context Vocabulary", "Infer meaning from real-life sentences"),
    ENGLISH_QUIZ_ARENA("eng_quiz", "English Quiz Arena", "Mixed rapid-fire challenge across all skills"),
    PHRASAL_VERB_PRO("eng_phrasal", "Phrasal Verb Pro", "Master real spoken phrasal verbs like native speakers"),
    PREPOSITION_SNIPER("eng_preposition", "Preposition Sniper", "Eliminate in/on/at/since/for preposition traps"),
    VOICE_TRANSFORMATION("eng_voice", "Active ↔ Passive Master", "Transform active and passive sentences accurately"),
    DIRECT_INDIRECT_SPEECH("eng_speech", "Direct ↔ Indirect Speech", "Master reported speech tense & pronoun shifts"),
    CONVERSATION_RESPONSE("eng_reply", "Smart Reply Arena", "Pick the most natural fluent reply in real life"),
    HINGLISH_TO_PRO_ENGLISH("eng_pro_upgrade", "Basic → Pro English", "Upgrade common Hinglish into crisp natural English")
}

data class EnglishGameQuestion(
    val id: String,
    val gameType: EnglishGameType,
    val prompt: String,
    val spokenAudioText: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class WritingEvaluationResult(
    val wordCount: Int,
    val sentenceCount: Int,
    val overallScore: Int,
    val grammarScore: Int,
    val clarityScore: Int,
    val vocabularyScore: Int,
    val grammarIssues: List<String>,
    val styleSuggestions: List<String>,
    val strengths: List<String>
)

@Serializable
enum class ConversationScenario(val title: String, val openingLine: String, val roleLabel: String) {
    FRIEND("Talking to a Friend", "Hey! It's great to catch up. How has your week been going so far?", "Friend"),
    SCHOOL("School Conversations", "Good morning! Did you finish preparing your notes for today's class?", "Classmate"),
    SHOPPING("Shopping", "Welcome to our store! Are you looking for anything specific today?", "Store Assistant"),
    TRAVELLING("Travelling", "Hello! Could I see your ticket and ask where you are travelling today?", "Travel Desk"),
    DIRECTIONS("Asking for Directions", "Hi there! You look like you're searching for a place. Where do you need to go?", "Local Guide"),
    JOB_INTERVIEW("Job Interview", "Thank you for coming in today. Could you start by introducing yourself?", "Interviewer"),
    CLASSROOM("Classroom Discussion", "Today we're discussing how technology changes learning. What is your view?", "Teacher"),
    PROFESSIONAL("Professional Communication", "Good afternoon. Could you give me a quick update on your current project?", "Team Lead"),
    PUBLIC_SPEAKING("Public Speaking", "Welcome to the stage! Share your opening thought on a topic you care about.", "Coach"),
    EVERYDAY("Everyday Situations", "Good evening! What was the most interesting part of your day?", "Partner")
}

@Serializable
enum class ConversationMode(val label: String, val speechRate: Float, val bilingual: Boolean) {
    ENGLISH_ONLY("English-Only", 1.0f, false),
    HINDI_ENGLISH("Hindi + English", 0.95f, true),
    SLOW_ENGLISH("Slow English", 0.72f, false),
    NATURAL_SPEED("Natural Speed", 1.05f, false),
    BEGINNER_FRIENDLY("Beginner-Friendly", 0.8f, true)
}

data class ConversationTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val hindiSupport: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)
