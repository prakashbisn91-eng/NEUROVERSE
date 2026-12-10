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
        QItem("What does 'Piece of cake' mean?", "Something very easy to do", listOf("A costly dessert", "A difficult puzzle", "A sudden surprise"), "'Piece of cake' means an effortless task."),
        QItem("What does 'Bite the bullet' mean?", "Face a difficult situation bravely", listOf("Eat very fast", "Avoid hard work", "Argue loudly"), "'Bite the bullet' means accepting a tough task with courage."),
        QItem("What does 'Under the weather' mean?", "Feeling slightly unwell or sick", listOf("Standing in the rain", "Enjoying a picnic", "Traveling abroad"), "'Under the weather' is a polite way to say you feel sick."),
        QItem("What does 'Burn the midnight oil' mean?", "Work or study very late into the night", listOf("Waste electricity", "Cook dinner early", "Sleep before sunset"), "Used for students or professionals working hard late at night."),
        QItem("What does 'Call it a day' mean?", "Stop working for the rest of the day", listOf("Start a morning shift", "Make a phone call", "Celebrate a birthday"), "'Let's call it a day' means 'Let's wrap up work now'.")
    )

    private val translations = listOf(
        QItem("Translate naturally: 'मैं रोज़ अंग्रेज़ी बोलने का अभ्यास करता हूँ।'", "I practice speaking English every day.", listOf("I am practice speak English daily.", "I practicing English every day.", "I did practice speaking English tomorrow."), "Use Simple Present ('practice' + gerund 'speaking') for daily habits."),
        QItem("Translate naturally: 'क्या आप कृपया थोड़ा धीरे बोल सकते हैं?'", "Could you please speak a little more slowly?", listOf("Can you speaking slow?", "You could slow speak please?", "Did you speak slow please?"), "'Could you please + base verb' is the natural polite request form."),
        QItem("Translate naturally: 'वह कल पुस्तकालय गया था।'", "He went to the library yesterday.", listOf("He go to library yesterday.", "He has went to the library yesterday.", "He goes to the library yesterday."), "'Yesterday' signals Simple Past: 'went'."),
        QItem("Translate naturally: 'मैं दो घंटे से आपका इंतज़ार कर रहा हूँ।'", "I have been waiting for you for two hours.", listOf("I am waiting for you since two hours.", "I waited you from two hours.", "I have wait for you two hours."), "Duration continuing until now uses Present Perfect Continuous ('have been waiting ... for two hours')."),
        QItem("Translate naturally: 'अगर बारिश हुई, तो हम घर पर रहेंगे।'", "If it rains, we will stay at home.", listOf("If it will rain, we stay home.", "If it rained, we will stay home.", "If raining, we stayed home."), "First Conditional: 'If + Simple Present, will + base verb'."),
        QItem("Translate naturally: 'मुझे इस बारे में कोई जानकारी नहीं है।'", "I have no idea about this.", listOf("I am not knowing this.", "I haven't no idea of this.", "I no have information this."), "'I have no idea about this' is crisp, natural spoken English.")
    )

    private val sentenceCorrections = listOf(
        QItem("Fix the error: 'She don't likes noisy places.'", "She doesn't like noisy places.", listOf("She don't like noisy places.", "She doesn't likes noisy places.", "She not likes noisy places."), "Third-person singular negative uses 'doesn't' + base verb 'like'."),
        QItem("Fix the error: 'I am agree with your opinion.'", "I agree with your opinion.", listOf("I am agreeing with your opinion.", "I agrees with your opinion.", "I was agree with your opinion."), "'Agree' is a main verb, so do not put 'am' before it."),
        QItem("Fix the error: 'He returned back home early.'", "He returned home early.", listOf("He returned back to home early.", "He return back home early.", "He returning home early."), "'Returned' already means 'came back', so 'back' is redundant."),
        QItem("Fix the error: 'We discussed about the new plan.'", "We discussed the new plan.", listOf("We discussed on the new plan.", "We discussing about the new plan.", "We discuss about new plan."), "'Discuss' never takes 'about' directly after it."),
        QItem("Fix the error: 'She is senior than me by two years.'", "She is senior to me by two years.", listOf("She is more senior than me.", "She is senior from me.", "She senior to me by two years."), "Latin comparatives (senior, junior, superior, prefer) always take 'to', not 'than'."),
        QItem("Fix the error: 'I didn't knew about the meeting.'", "I didn't know about the meeting.", listOf("I didn't known about the meeting.", "I wasn't knew about the meeting.", "I don't knew about the meeting."), "Always use the base verb (V1) after 'did' / 'didn't'.")
    )

    private val spellings = listOf(
        QItem("Select the correctly spelled word:", "Necessary", listOf("Neccessary", "Necesary", "Necassary"), "Remember: one 'c' and two 's's -> Necessary."),
        QItem("Select the correctly spelled word:", "Definitely", listOf("Definately", "Definitly", "Definetely"), "'Definitely' comes from 'finite' -> de-finite-ly."),
        QItem("Select the correctly spelled word:", "Pronunciation", listOf("Pronounciation", "Pronunciasion", "Pronuncation"), "It is 'pronounce' (verb) but 'pronunciation' (noun, without the 'o')."),
        QItem("Select the correctly spelled word:", "Accommodate", listOf("Acommodate", "Accomodate", "Acomodate"), "'Accommodate' has double 'c' and double 'm'."),
        QItem("Select the correctly spelled word:", "Separate", listOf("Seperate", "Seperete", "Saperate"), "Remember: there is 'a rat' inside sep-a-rat-e!"),
        QItem("Select the correctly spelled word:", "Entrepreneur", listOf("Entreprenuer", "Enterpreneur", "Entreprenur"), "'Entrepreneur' ends with '-neur' and starts with 'entre-'."),
        QItem("Select the correctly spelled word:", "Maintenance", listOf("Maintainance", "Maintenence", "Maintanance"), "Even though the verb is 'maintain', the noun is 'maintenance' (ten, not tain).")
    )

    private val storyContinuations = listOf(
        QItem("Aarav opened his notebook before the interview and smiled because...", "he had practiced his introduction aloud three times that morning.", listOf("yesterday the sun was blue and heavy.", "he forgot why notebooks have tables.", "the train ticket ate his dictionary."), "This continuation connects logically to interview preparation and confidence."),
        QItem("The library grew completely silent as soon as...", "the exam proctor announced that the reading timer had started.", listOf("everyone started playing drums loudly.", "the chairs flew through the ceiling.", "books began cooking dinner."), "The announcement naturally explains why a library suddenly becomes silent."),
        QItem("Meera missed the 8:00 AM bus, so she quickly decided to...", "book a cab and message her manager about the 10-minute delay.", listOf("throw her watch into the river.", "start painting the bus stop blue.", "go back to sleep on the pavement."), "A practical, coherent action that solves the missed-bus problem."),
        QItem("After practicing English for 15 minutes daily for 60 days, Rohan noticed that...", "he no longer paused to translate every sentence from Hindi.", listOf("his shoes suddenly became twice as heavy.", "the calendar stopped having Mondays.", "he forgot how to drink water."), "Consistent daily fluency practice eliminates mental translation lag.")
    )

    private val phrasalVerbs = listOf(
        QItem("Complete: 'Never _____ on your dreams, even when progress feels slow.'", "give up", listOf("give off", "give out", "give away"), "'Give up' (हार मान लेना) means to quit trying."),
        QItem("Complete: 'Could you please _____ this issue and let me know?'", "look into", listOf("look after", "look out", "look over"), "'Look into' (जाँच करना) means to investigate or examine."),
        QItem("Complete: 'We had to _____ the outdoor match because of heavy rain.'", "put off", listOf("put on", "put up", "put in"), "'Put off' (टाल देना) means to postpone an event."),
        QItem("Complete: 'I finally _____ how to solve this tricky grammar rule!'", "figured out", listOf("turned down", "ran into", "broke down"), "'Figure out' (समझ लेना / हल निकालना) means to understand or solve."),
        QItem("Complete: 'She politely _____ the job offer because the commute was too long.'", "turned down", listOf("turned up", "turned on", "turned into"), "'Turn down' (ठुकराना) means to politely reject an offer."),
        QItem("Complete: 'We have _____ milk; let's buy some on the way home.'", "run out of", listOf("run into", "run over", "run away"), "'Run out of' (खत्म हो जाना) means to have none left.")
    )

    private val prepositions = listOf(
        QItem("Fill in: 'She has been living in Jaipur _____ 2021.'", "since", listOf("for", "from", "by"), "Use 'since' for a specific starting point in time (2021), and 'for' for a duration (3 years)."),
        QItem("Fill in: 'He is really good _____ explaining complex concepts simply.'", "at", listOf("in", "on", "with"), "Always say 'good at' / 'bad at' a skill, never 'good in'."),
        QItem("Fill in: 'Please listen carefully _____ what the instructor is saying.'", "to", listOf("at", "for", "with"), "'Listen' always takes the preposition 'to' before an object."),
        QItem("Fill in: 'The meeting starts sharply _____ 9:30 AM _____ Monday.'", "at / on", listOf("on / at", "in / on", "at / in"), "Exact clock time takes 'at' (at 9:30 AM); days of the week take 'on' (on Monday)."),
        QItem("Fill in: 'Divide these sweets equally _____ the four children.'", "among", listOf("between", "into", "across"), "Use 'between' for 2 items/people and 'among' for 3 or more."),
        QItem("Fill in: 'She is married _____ a software engineer.'", "to", listOf("with", "by", "from"), "In English, always say 'married to someone', never 'married with'.")
    )

    private val voiceTransformations = listOf(
        QItem("Change to Passive Voice:\n'The team completed the project on time.'", "The project was completed on time by the team.", listOf("The project is completed on time by the team.", "The project has completed on time by the team.", "The project was completing on time by the team."), "Simple Past Active ('completed') becomes 'was/were + V3' ('was completed')."),
        QItem("Change to Passive Voice:\n'She writes a daily journal.'", "A daily journal is written by her.", listOf("A daily journal was written by her.", "A daily journal is wrote by her.", "A daily journal has been written by her."), "Simple Present Active ('writes') becomes 'is/are + V3' ('is written')."),
        QItem("Change to Active Voice:\n'The cake is being baked by Priya.'", "Priya is baking the cake.", listOf("Priya baked the cake.", "Priya has baked the cake.", "Priya will bake the cake."), "Present Continuous Passive ('is being baked') reverses to 'is baking'."),
        QItem("Change to Passive Voice:\n'They will announce the exam results tomorrow.'", "The exam results will be announced tomorrow.", listOf("The exam results will announced tomorrow.", "The exam results are announced tomorrow.", "The exam results would be announce tomorrow."), "Future Simple ('will + V1') becomes 'will be + V3'.")
    )

    private val directIndirectSpeech = listOf(
        QItem("Convert to Indirect Speech:\nHe said, \"I am preparing for my exam.\"", "He said that he was preparing for his exam.", listOf("He said that he is preparing for his exam.", "He said that I was preparing for my exam.", "He told that he prepares for his exam."), "Present Continuous ('am preparing') shifts to Past Continuous ('was preparing') and 'I' -> 'he'."),
        QItem("Convert to Indirect Speech:\nShe said, \"I will call you tomorrow.\"", "She said that she would call me the next day.", listOf("She said that she will call you tomorrow.", "She said that she would called me tomorrow.", "She asked that she will call me."), "'will' shifts to 'would' and 'tomorrow' shifts to 'the next day'."),
        QItem("Convert to Indirect Speech:\nThe teacher asked, \"Have you finished the homework?\"", "The teacher asked if I had finished the homework.", listOf("The teacher asked that have you finished the homework.", "The teacher asked if I have finished the homework.", "The teacher said did I finish the homework."), "Yes/No questions use 'if/whether' and shift Present Perfect ('have finished') to Past Perfect ('had finished')."),
        QItem("Convert to Indirect Speech:\nRiya said, \"I bought a new book yesterday.\"", "Riya said that she had bought a new book the previous day.", listOf("Riya said that she bought a new book yesterday.", "Riya said that she has bought a new book yesterday.", "Riya told she had buy a new book."), "Simple Past shifts to Past Perfect ('had bought') and 'yesterday' -> 'the previous day'.")
    )

    private val conversationResponses = listOf(
        QItem("Interviewer: 'Tell me about your biggest strength.'\nChoose the sharpest professional reply:", "I stay calm under deadlines and break tough problems into clear steps.", listOf("I am very nice and I like sleeping.", "My strength is nothing special.", "I don't know, you tell me."), "Concrete, confident, and specific answers impress interviewers immediately.", "Tell me about your biggest strength."),
        QItem("Colleague: 'Sorry I'm five minutes late to the call!'\nChoose the most natural polite reply:", "No worries at all! Glad you could make it—let's jump right in.", listOf("Why are you always late?", "Yes, you are five minutes late.", "No problem, go away."), "'No worries at all! Glad you could make it' is warm, fluent, and professional.", "Sorry I'm five minutes late to the call!"),
        QItem("Waiter: 'Would you like anything else with your coffee?'\nChoose the most natural reply:", "I'm all set for now, thank you!", listOf("No, I don't want nothing.", "Finish, go.", "I am full of coffee stop."), "'I'm all set, thank you!' is the exact native-speaker phrase used at cafes.", "Would you like anything else with your coffee?"),
        QItem("Friend: 'I didn't clear the test on my first attempt.'\nChoose the best supportive reply:", "Don't lose heart—you learned what to expect, and you'll crush it next time!", listOf("That is very bad, you failed.", "Okay, bye.", "I already knew it."), "Empathetic, encouraging phrasing builds natural emotional fluency.", "I didn't clear the test on my first attempt.")
    )

    private val hinglishToPro = listOf(
        QItem("Upgrade Hinglish → Pro English:\n'Myself Rahul, I am from Rajasthan.'", "Hi, I'm Rahul, and I'm from Rajasthan.", listOf("Myself is Rahul from Rajasthan.", "I myself Rahul belonging to Rajasthan.", "My good name is Rahul from Rajasthan."), "Never start an introduction with 'Myself + Name'—always use 'I'm...' or 'My name is...'."),
        QItem("Upgrade Hinglish → Pro English:\n'Please revert back to my email ASAP.'", "Please reply to my email at your earliest convenience.", listOf("Please revert back again to my mail.", "Please return back my email fast.", "Do the needful revert back."), "'Revert' already means 'go back'—use 'reply' or 'get back to me' in modern business English."),
        QItem("Upgrade Hinglish → Pro English:\n'I am having a small doubt in this chapter.'", "I have a quick question about this chapter.", listOf("I am having one doubt here.", "There is a doubting in my mind.", "I am keeping a doubt in chapter."), "In natural English, use 'have a question' instead of 'am having a doubt'."),
        QItem("Upgrade Hinglish → Pro English:\n'Today morning I passed out from college.'", "This morning I graduated from college.", listOf("Today morning I passed out college.", "In morning today I pass out from college.", "This morning I fainted from college."), "'Pass out' means to faint! Always say 'graduated from college' and 'this morning' (not 'today morning')."),
        QItem("Upgrade Hinglish → Pro English:\n'He is my cousin brother.'", "He is my cousin.", listOf("He is my real cousin brother.", "He is my brother of cousin.", "He is cousin male brother."), "'Cousin' already covers both genders—never add 'brother' or 'sister' after it.")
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
                EnglishGameType.PHRASAL_VERB_PRO -> fromBank(gameType, idx, phrasalVerbs, rng)
                EnglishGameType.PREPOSITION_SNIPER -> fromBank(gameType, idx, prepositions, rng)
                EnglishGameType.VOICE_TRANSFORMATION -> fromBank(gameType, idx, voiceTransformations, rng)
                EnglishGameType.DIRECT_INDIRECT_SPEECH -> fromBank(gameType, idx, directIndirectSpeech, rng)
                EnglishGameType.CONVERSATION_RESPONSE -> fromBank(gameType, idx, conversationResponses, rng)
                EnglishGameType.HINGLISH_TO_PRO_ENGLISH -> fromBank(gameType, idx, hinglishToPro, rng)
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
                        EnglishGameType.PHRASAL_VERB_PRO,
                        EnglishGameType.PREPOSITION_SNIPER,
                        EnglishGameType.HINGLISH_TO_PRO_ENGLISH,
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
