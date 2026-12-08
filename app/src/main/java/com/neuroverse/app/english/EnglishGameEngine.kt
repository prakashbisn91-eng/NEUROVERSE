package com.neuroverse.app.english

import com.neuroverse.app.models.EnglishGameQuestion
import com.neuroverse.app.models.EnglishGameType
import kotlin.random.Random

object EnglishGameEngine {

    /**
     * Normalizes user text answers so harmless capitalization or punctuation differences
     * never unfairly mark a correct English answer wrong.
     */
    fun normalizeAnswer(text: String): String {
        return text.trim()
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
    }

    fun isEquivalentAnswer(userInput: String, expected: String): Boolean {
        return normalizeAnswer(userInput) == normalizeAnswer(expected)
    }

    private data class QItem(
        val prompt: String,
        val correct: String,
        val distractors: List<String>,
        val explanation: String,
        val audio: String = ""
    )

    private val idioms = listOf(
        QItem("What does 'Break the ice' mean?", "Start a friendly conversation in an awkward situation", listOf("Drop something cold", "Cancel a meeting", "End a friendship"), "'Break the ice' means easing social tension by starting conversation."),
        QItem("What does 'Hit the nail on the head' mean?", "Describe or solve something with exact accuracy", listOf("Make a loud noise", "Repeat a mistake", "Postpone work"), "It means pinpointing the exact truth or cause."),
        QItem("What does 'Once in a blue moon' mean?", "Very rarely", listOf("Every single night", "During summer only", "With great speed"), "It describes an event that happens very seldom."),
        QItem("What does 'Piece of cake' mean?", "Something very easy to do", listOf("A costly dessert", "A difficult puzzle", "A sudden surprise"), "'Piece of cake' means an effortless task.")
    )

    private val translations = listOf(
        QItem("Translate naturally: 'मैं रोज़ अंग्रेज़ी बोलने का अभ्यास करता हूँ।'", "I practice speaking English every day.", listOf("I am practice speak English daily.", "I practicing English every day.", "I did practice speaking English tomorrow."), "Use Simple Present ('practice' + gerund 'speaking') for daily habits."),
        QItem("Translate naturally: 'क्या आप कृपया थोड़ा धीरे बोल सकते हैं?'", "Could you please speak a little more slowly?", listOf("Can you speaking slow?", "You could slow speak please?", "Did you speak slow please?"), "'Could you please + base verb' is the natural polite request form."),
        QItem("Translate naturally: 'वह कल पुस्तकालय गया था।'", "He went to the library yesterday.", listOf("He go to library yesterday.", "He has went to the library yesterday.", "He goes to the library yesterday."), "'Yesterday' signals Simple Past: 'went'.")
    )

    private val sentenceCorrections = listOf(
        QItem("Fix the error: 'She don't likes noisy places.'", "She doesn't like noisy places.", listOf("She don't like noisy places.", "She doesn't likes noisy places.", "She not likes noisy places."), "Third-person singular negative uses 'doesn't' + base verb 'like'."),
        QItem("Fix the error: 'I am agree with your opinion.'", "I agree with your opinion.", listOf("I am agreeing with your opinion.", "I agrees with your opinion.", "I was agree with your opinion."), "'Agree' is a main verb, so do not put 'am' before it."),
        QItem("Fix the error: 'He returned back home early.'", "He returned home early.", listOf("He returned back to home early.", "He return back home early.", "He returning home early."), "'Returned' already means 'came back', so 'back' is redundant.")
    )

    private val spellings = listOf(
        QItem("Select the correctly spelled word:", "Necessary", listOf("Neccessary", "Necesary", "Necassary"), "Remember: one 'c' and two 's's -> Necessary."),
        QItem("Select the correctly spelled word:", "Definitely", listOf("Definately", "Definitly", "Definetely"), "'Definitely' comes from 'finite' -> de-finite-ly."),
        QItem("Select the correctly spelled word:", "Pronunciation", listOf("Pronounciation", "Pronunciasion", "Pronuncation"), "It is 'pronounce' (verb) but 'pronunciation' (noun, without the 'o')."),
        QItem("Select the correctly spelled word:", "Accommodate", listOf("Acommodate", "Accomodate", "Acomodate"), "'Accommodate' has double 'c' and double 'm'.")
    )

    private val storyContinuations = listOf(
        QItem("Aarav opened his notebook before the interview and smiled because...", "he had practiced his introduction aloud three times that morning.", listOf("yesterday the sun was blue and heavy.", "he forgot why notebooks have tables.", "the train ticket ate his dictionary."), "This continuation connects logically to interview preparation and confidence."),
        QItem("The library grew completely silent as soon as...", "the exam proctor announced that the reading timer had started.", listOf("everyone started playing drums loudly.", "the chairs flew through the ceiling.", "books began cooking dinner."), "The announcement naturally explains why a library suddenly becomes silent.")
    )

    fun generateQuestions(
        gameType: EnglishGameType,
        count: Int = 5,
        seed: Long = System.currentTimeMillis()
    ): List<EnglishGameQuestion> {
        val rng = Random(seed)
        val vocab = EnglishCourseData.getAllVocab()
        val grammar = EnglishCourseData.getAllGrammar()

        return List(count) { idx ->
            when (gameType) {
                EnglishGameType.VOCABULARY_CHALLENGE -> {
                    val target = vocab[(idx + rng.nextInt(vocab.size)) % vocab.size]
                    val distractors = vocab.filter { it.word != target.word }.shuffled(rng).take(3).map { it.englishDefinition }
                    val opts = (distractors + target.englishDefinition).shuffled(rng)
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = "Choose the accurate definition of '${target.word}':",
                        options = opts,
                        correctIndex = opts.indexOf(target.englishDefinition),
                        explanation = "${target.word} (${target.hindiMeaning}): ${target.englishDefinition}"
                    )
                }
                EnglishGameType.WORD_MATCHING -> {
                    val target = vocab[(idx + rng.nextInt(vocab.size)) % vocab.size]
                    val distractors = vocab.filter { it.word != target.word }.shuffled(rng).take(3).map { it.hindiMeaning }
                    val opts = (distractors + target.hindiMeaning).shuffled(rng)
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = "Match '${target.word}' with its Hindi meaning:",
                        options = opts,
                        correctIndex = opts.indexOf(target.hindiMeaning),
                        explanation = "'${target.word}' means '${target.hindiMeaning}'. Example: ${target.exampleSentence}"
                    )
                }
                EnglishGameType.MISSING_WORD, EnglishGameType.CONTEXT_VOCAB -> {
                    val target = vocab[(idx + rng.nextInt(vocab.size)) % vocab.size]
                    val blanked = target.exampleSentence.replace(target.word, "_____", ignoreCase = true)
                    val distractors = vocab.filter { it.word != target.word }.shuffled(rng).take(3).map { it.word }
                    val opts = (distractors + target.word).shuffled(rng)
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = "Fill in the blank:\n\"$blanked\"",
                        options = opts,
                        correctIndex = opts.indexOf(target.word),
                        explanation = "'${target.word}' (${target.hindiMeaning}) fits the sentence context naturally."
                    )
                }
                EnglishGameType.GRAMMAR_BATTLE, EnglishGameType.SENTENCE_FORMATION -> {
                    val g = grammar[(idx + rng.nextInt(grammar.size)) % grammar.size]
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = "[${g.topic}]\n${g.practiceQuestion}",
                        options = g.practiceOptions,
                        correctIndex = g.correctIndex,
                        explanation = g.practiceExplanation
                    )
                }
                EnglishGameType.LISTENING_CHALLENGE, EnglishGameType.PRONUNCIATION_PRACTICE -> {
                    val target = vocab[(idx + rng.nextInt(vocab.size)) % vocab.size]
                    val distractors = vocab.filter { it.word != target.word }.shuffled(rng).take(3).map { it.word }
                    val opts = (distractors + target.word).shuffled(rng)
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = if (gameType == EnglishGameType.LISTENING_CHALLENGE) {
                            "Tap 'Play Audio' and choose the exact word spoken:"
                        } else {
                            "Listen to the pronunciation (${target.pronunciation}) and select the matching word:"
                        },
                        spokenAudioText = "${target.word}. ${target.exampleSentence}",
                        options = opts,
                        correctIndex = opts.indexOf(target.word),
                        explanation = "Spoken word: '${target.word}' (${target.pronunciation}) — ${target.hindiMeaning}."
                    )
                }
                EnglishGameType.SPELL_MASTER -> fromBank(gameType, idx, spellings, rng)
                EnglishGameType.SENTENCE_CORRECTION -> fromBank(gameType, idx, sentenceCorrections, rng)
                EnglishGameType.IDIOM_EXPLORER -> fromBank(gameType, idx, idioms, rng)
                EnglishGameType.TRANSLATION_CHALLENGE -> fromBank(gameType, idx, translations, rng)
                EnglishGameType.STORY_COMPLETION -> fromBank(gameType, idx, storyContinuations, rng)
                EnglishGameType.SYNONYM_ANTONYM, EnglishGameType.WORD_ASSOCIATION -> {
                    val target = vocab[(idx + rng.nextInt(vocab.size)) % vocab.size]
                    val askSyn = idx % 2 == 0
                    val ans = if (askSyn) target.synonym else target.antonym
                    val pool = vocab.filter { it.word != target.word }.shuffled(rng).take(3).map { if (askSyn) it.synonym else it.antonym }
                    val opts = (pool + ans).distinct().shuffled(rng)
                    val label = if (askSyn) "synonym (similar meaning)" else "antonym (opposite meaning)"
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = "Choose the $label of '${target.word}':",
                        options = opts,
                        correctIndex = opts.indexOf(ans),
                        explanation = "'$ans' is a $label of '${target.word}' (${target.hindiMeaning})."
                    )
                }
                EnglishGameType.READING_SPEED -> {
                    val lesson = EnglishCourseData.getLessonForDay((idx * 17 + 1) % 180 + 1)
                    val r = lesson.reading
                    EnglishGameQuestion(
                        id = "${gameType.id}_$idx",
                        gameType = gameType,
                        prompt = "${r.text}\n\nQuestion: ${r.question}",
                        options = r.options,
                        correctIndex = r.correctIndex,
                        explanation = r.explanation
                    )
                }
                EnglishGameType.ENGLISH_QUIZ_ARENA -> {
                    val mixedTypes = listOf(
                        EnglishGameType.VOCABULARY_CHALLENGE,
                        EnglishGameType.GRAMMAR_BATTLE,
                        EnglishGameType.IDIOM_EXPLORER,
                        EnglishGameType.SENTENCE_CORRECTION,
                        EnglishGameType.TRANSLATION_CHALLENGE
                    )
                    generateQuestions(mixedTypes[idx % mixedTypes.size], count = 1, seed = seed + idx * 31L).first()
                }
            }
        }
    }

    private fun fromBank(
        gameType: EnglishGameType,
        idx: Int,
        bank: List<QItem>,
        rng: Random
    ): EnglishGameQuestion {
        val item = bank[(idx + rng.nextInt(bank.size)) % bank.size]
        val opts = (item.distractors + item.correct).shuffled(rng)
        return EnglishGameQuestion(
            id = "${gameType.id}_$idx",
            gameType = gameType,
            prompt = item.prompt,
            spokenAudioText = item.audio,
            options = opts,
            correctIndex = opts.indexOf(item.correct),
            explanation = item.explanation
        )
    }
}
