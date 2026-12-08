package com.neuroverse.app.english

import com.neuroverse.app.models.DailyEnglishLesson
import com.neuroverse.app.models.EnglishLevel
import com.neuroverse.app.models.GrammarLesson
import com.neuroverse.app.models.ListeningExercise
import com.neuroverse.app.models.ReadingPassage
import com.neuroverse.app.models.SpeakingActivity
import com.neuroverse.app.models.VocabWord
import com.neuroverse.app.models.WritingPrompt

object EnglishCourseData {

    fun levelForDay(day: Int): EnglishLevel {
        val clamped = day.coerceIn(1, 180)
        return EnglishLevel.entries.firstOrNull { clamped in it.dayRange } ?: EnglishLevel.LEVEL_0
    }

    private val vocabBank: List<VocabWord> = listOf(
        VocabWord("Achieve", "हासिल करना", "To succeed in reaching a goal through effort.", "uh-CHEEV", "She worked steadily to achieve fluency in English.", "achieve a goal / achieve success", "accomplish", "fail"),
        VocabWord("Reliable", "विश्वसनीय", "Consistently good in quality or performance; trustworthy.", "ri-LY-uh-buhl", "A reliable friend keeps their promises.", "reliable source / reliable transport", "dependable", "unreliable"),
        VocabWord("Clarify", "स्पष्ट करना", "To make a statement or situation easier to understand.", "KLAR-ih-fy", "Could you clarify the second rule for me?", "clarify a doubt / clarify instructions", "explain", "confuse"),
        VocabWord("Curious", "जिज्ञासु", "Eager to learn or know more about something.", "KYOOR-ee-uhs", "Curious learners ask thoughtful questions every day.", "curious mind / curious about", "inquisitive", "indifferent"),
        VocabWord("Maintain", "बनाए रखना", "To keep something in good condition or continue at the same level.", "mayn-TAYN", "It is important to maintain a daily reading habit.", "maintain focus / maintain balance", "preserve", "neglect"),
        VocabWord("Practical", "व्यावहारिक", "Useful and suited to real-life situations.", "PRAK-tih-kuhl", "We practiced practical English for job interviews.", "practical advice / practical skill", "useful", "impractical"),
        VocabWord("Improve", "सुधारना", "To make or become better than before.", "im-PROOV", "Listening to short dialogues will improve your pronunciation.", "improve skills / improve daily", "enhance", "worsen"),
        VocabWord("Confident", "आत्मविश्वासी", "Feeling sure about your own abilities or decisions.", "KON-fih-duhnt", "Regular speaking practice makes you more confident.", "feel confident / confident speaker", "self-assured", "hesitant"),
        VocabWord("Observe", "ध्यान से देखना", "To watch or notice something carefully.", "uhb-ZURV", "Observe how native speakers pause between ideas.", "observe closely / observe details", "notice", "ignore"),
        VocabWord("Express", "व्यक्त करना", "To convey a thought or feeling in words or actions.", "ik-SPRES", "Reading helps you express complex thoughts simply.", "express an opinion / express gratitude", "articulate", "suppress"),
        VocabWord("Consistent", "निरंतर / नियमित", "Acting or done in the same steady way over time.", "kuhn-SIS-tuhnt", "Consistent twenty-minute sessions beat rare marathons.", "consistent effort / consistent results", "steady", "erratic"),
        VocabWord("Context", "संदर्भ", "The surrounding words or situation that give meaning.", "KON-tekst", "You can often guess a new word from its context.", "in context / social context", "background", "isolation"),
        VocabWord("Essential", "अत्यावश्यक", "Absolutely necessary and extremely important.", "ih-SEN-shuhl", "Clear listening is essential for smooth conversation.", "essential skill / essential step", "vital", "optional"),
        VocabWord("Respond", "उत्तर देना", "To say or do something in reply to someone.", "ri-SPOND", "Take a calm breath before you respond to a question.", "respond politely / respond quickly", "reply", "ignore"),
        VocabWord("Organize", "व्यवस्थित करना", "To arrange things or ideas into a clear structure.", "OR-guh-nyz", "Organize your points into beginning, middle, and end.", "organize notes / organize thoughts", "arrange", "scatter"),
        VocabWord("Persuade", "राज़ी करना / समझाना", "To convince someone to do or believe something using reasons.", "per-SWAYD", "Use clear evidence to persuade your audience.", "persuade someone / persuasive tone", "convince", "discourage"),
        VocabWord("Accurate", "सटीक / शुद्ध", "Free from errors; exact and correct.", "AK-yuh-rit", "Always check that your facts are accurate before sharing.", "accurate answer / accurate translation", "precise", "inaccurate"),
        VocabWord("Flexible", "लचीला", "Able to adapt easily to new situations or changes.", "FLEK-suh-buhl", "A flexible schedule helps you stay consistent during busy weeks.", "flexible plan / flexible mindset", "adaptable", "rigid"),
        VocabWord("Summarize", "सारांश देना", "To give a brief statement of the main points.", "SUM-uh-ryz", "Summarize the article in three clear sentences.", "summarize a story / summarize findings", "condense", "elaborate"),
        VocabWord("Encourage", "प्रोत्साहित करना", "To give support, confidence, or hope to someone.", "en-KUR-ij", "Good teachers encourage students to learn from mistakes.", "encourage practice / encourage growth", "motivate", "discourage"),
        VocabWord("Analyze", "विश्लेषण करना", "To examine something methodically in detail.", "AN-uh-lyz", "Analyze the sentence structure to see why it sounds natural.", "analyze data / analyze an argument", "examine", "overlook"),
        VocabWord("Polite", "विनम्र", "Showing respectful and considerate behavior toward others.", "puh-LYT", "Using 'Could you please' makes requests more polite.", "polite tone / polite request", "courteous", "rude"),
        VocabWord("Strategy", "रणनीति", "A carefully designed plan to achieve a long-term goal.", "STRAT-uh-jee", "Spaced repetition is a proven memory strategy.", "learning strategy / clear strategy", "approach", "guesswork"),
        VocabWord("Compare", "तुलना करना", "To note similarities and differences between two or more things.", "kuhm-PAIR", "Compare your written draft with the model paragraph.", "compare options / compare results", "contrast", "equate"),
        VocabWord("Solution", "समाधान", "A means of solving a problem or answering a question.", "suh-LOO-shuhn", "Every puzzle in Brain Arena has a verified solution.", "practical solution / find a solution", "answer", "problem"),
        VocabWord("Fluency", "प्रवाह / धाराप्रवाह बोलना", "The ability to speak or write smoothly and effortlessly.", "FLOO-uhn-see", "Fluency grows gradually through daily speaking practice.", "speaking fluency / reading fluency", "smoothness", "stumbling"),
        VocabWord("Collaborate", "सहयोग करना", "To work jointly with others toward a shared goal.", "kuh-LAB-uh-rayt", "Teams collaborate better when everyone listens actively.", "collaborate on a project", "cooperate", "compete"),
        VocabWord("Evaluate", "मूल्यांकन करना", "To judge the quality, value, or accuracy of something.", "ih-VAL-yoo-ayt", "Evaluate your paragraph for both grammar and clarity.", "evaluate evidence / evaluate progress", "assess", "guess"),
        VocabWord("Habit", "आदत", "A regular practice that becomes automatic over time.", "HAB-it", "Reading two pages every night builds a lasting habit.", "daily habit / build a habit", "routine", "exception"),
        VocabWord("Perspective", "दृष्टिकोण", "A particular way of viewing or thinking about something.", "per-SPEK-tiv", "Hearing another perspective sharpens critical thinking.", "fresh perspective / broader perspective", "viewpoint", "blindspot")
    )

    // All 20 requested Grammar topics explained in simple Hindi with English examples
    private val grammarTopics: List<GrammarLesson> = listOf(
        GrammarLesson(
            topic = "Parts of Speech Overview",
            hindiExplanation = "अंग्रेज़ी के हर शब्द का वाक्य में एक विशेष काम होता है—इन्हें Parts of Speech (8 मुख्य प्रकार: Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction, Interjection) कहते हैं।",
            englishRule = "Identify each word by its role in the sentence: naming, describing, acting, or connecting.",
            examples = listOf("Rohan (Noun) reads (Verb) quickly (Adverb)." to "रोहन तेज़ी से पढ़ता है।", "She (Pronoun) bought a blue (Adjective) pen." to "उसने एक नीला पेन खरीदा।"),
            practiceQuestion = "In 'She speaks clearly', what part of speech is 'clearly'?",
            practiceOptions = listOf("Noun", "Adjective", "Adverb", "Preposition"),
            correctIndex = 2,
            practiceExplanation = "'Clearly' describes HOW she speaks (modifying the verb 'speaks'), so it is an Adverb."
        ),
        GrammarLesson(
            topic = "Nouns (संज्ञा)",
            hindiExplanation = "किसी व्यक्ति, स्थान, वस्तु या विचार के नाम को Noun कहते हैं। Proper Noun (Jaipur, Rahul) हमेशा बड़े अक्षर से शुरू होते हैं।",
            englishRule = "Use countable nouns with a/an or plural -s; uncountable nouns (water, advice, information) do not take 'a' or '-s'.",
            examples = listOf("She gave me useful advice." to "उसने मुझे उपयोगी सलाह दी। (advices गलत है)", "Jaipur is famous for its heritage." to "जयपुर अपनी विरासत के लिए प्रसिद्ध है।"),
            practiceQuestion = "Choose the grammatically correct sentence:",
            practiceOptions = listOf("He gave me many informations.", "He gave me useful information.", "He gave me an information.", "He gave me informations."),
            correctIndex = 1,
            practiceExplanation = "'Information' is uncountable in English, so we say 'useful information' (not 'informations' or 'an information')."
        ),
        GrammarLesson(
            topic = "Pronouns (सर्वनाम)",
            hindiExplanation = "Noun को बार-बार दोहराने से बचने के लिए Pronoun (I, you, he, she, it, we, they, him, her) का उपयोग होता है।",
            englishRule = "Use subject pronouns (I, he, she, they) before the verb and object pronouns (me, him, her, them) after verbs or prepositions.",
            examples = listOf("Between you and me, this plan works." to "तुम्हारे और मेरे बीच, यह योजना काम करती है।", "They invited him to the workshop." to "उन्होंने उसे कार्यशाला में बुलाया।"),
            practiceQuestion = "Complete: 'My friend and ___ are practicing English together.'",
            practiceOptions = listOf("me", "I", "myself", "mine"),
            correctIndex = 1,
            practiceExplanation = "Remove 'My friend and': you say 'I am practicing', not 'Me am practicing', so 'I' is correct."
        ),
        GrammarLesson(
            topic = "Verbs (क्रिया)",
            hindiExplanation = "Verb किसी कार्य (run, write, speak) या अवस्था (is, am, are, seem) को बताती है। हर पूर्ण वाक्य में कम से कम एक मुख्य क्रिया होती है।",
            englishRule = "Match verb forms to tense and subject: base (go), past (went), past participle (gone).",
            examples = listOf("She writes in her diary daily." to "वह रोज़ अपनी डायरी में लिखती है।", "They have finished their practice." to "उन्होंने अपना अभ्यास पूरा कर लिया है।"),
            practiceQuestion = "Choose the correct past participle: 'She has ___ three books this month.'",
            practiceOptions = listOf("wrote", "write", "written", "writing"),
            correctIndex = 2,
            practiceExplanation = "After 'has/have', use the past participle (V3): 'written'."
        ),
        GrammarLesson(
            topic = "Adjectives (विशेषण)",
            hindiExplanation = "Adjective किसी Noun या Pronoun की विशेषता (रंग, आकार, गुण) बताता है। तुलना के लिए comparative (-er / more) और superlative (-est / most) लगते हैं।",
            englishRule = "Short adjectives add -er/-est (tall -> taller); longer adjectives use more/most (confident -> more confident). Never combine both.",
            examples = listOf("This explanation is clearer than the old one." to "यह व्याख्या पुरानी वाली से अधिक स्पष्ट है।", "She is more confident today." to "वह आज अधिक आत्मविश्वासी है।"),
            practiceQuestion = "Select the correct sentence:",
            practiceOptions = listOf("This book is more better.", "This book is better than that one.", "This book is most good.", "This book is gooder."),
            correctIndex = 1,
            practiceExplanation = "The comparative of 'good' is 'better' (never 'more better' or 'gooder')."
        ),
        GrammarLesson(
            topic = "Adverbs (क्रिया-विशेषण)",
            hindiExplanation = "Adverb बताता है कि कोई काम कैसे (slowly), कब (today), कहाँ (here) या कितनी बार (always) होता है।",
            englishRule = "Frequency adverbs (always, usually, often, never) normally go BEFORE the main verb, but AFTER 'be' (is/am/are).",
            examples = listOf("I usually practice at 7 AM." to "मैं आमतौर पर सुबह 7 बजे अभ्यास करता हूँ।", "She is always punctual." to "वह हमेशा समय की पाबंद है।"),
            practiceQuestion = "Which word order is most natural?",
            practiceOptions = listOf("He speaks always politely.", "He always speaks politely.", "Always he speaks politely.", "He speaks politely always."),
            correctIndex = 1,
            practiceExplanation = "Place 'always' directly before the main verb 'speaks'."
        ),
        GrammarLesson(
            topic = "Articles (a, an, the)",
            hindiExplanation = "'a' व्यंजन ध्वनि (consonant sound) से पहले, 'an' स्वर ध्वनि (vowel sound) से पहले और 'the' किसी निश्चित या पहले से ज्ञात चीज़ के लिए लगता है।",
            englishRule = "Choose 'a' vs 'an' by SOUND, not just spelling: 'an hour' (silent h), 'a university' (yoo- sound).",
            examples = listOf("It took an hour to finish." to "इसे पूरा करने में एक घंटा लगा।", "She studies at a university in India." to "वह भारत के एक विश्वविद्यालय में पढ़ती है।"),
            practiceQuestion = "Fill in the blank: 'He is ___ honest leader.'",
            practiceOptions = listOf("a", "an", "the", "no article"),
            correctIndex = 1,
            practiceExplanation = "'Honest' starts with a silent 'h' and a vowel sound ('on-est'), so use 'an'."
        ),
        GrammarLesson(
            topic = "Prepositions (संबंधसूचक)",
            hindiExplanation = "Prepositions समय और स्थान का संबंध बताते हैं: 'at' सटीक समय/बिंदु के लिए, 'on' दिन/तारीख़ और सतह के लिए, 'in' महीने/साल और अंदर के लिए।",
            englishRule = "Time rule: AT 6 PM, ON Monday, IN December / IN 2026.",
            examples = listOf("The class starts at 8 AM on Monday." to "कक्षा सोमवार को सुबह 8 बजे शुरू होती है।", "She was born in July." to "उसका जन्म जुलाई में हुआ था।"),
            practiceQuestion = "Choose the right preposition: 'We have a test ___ Friday.'",
            practiceOptions = listOf("in", "at", "on", "by"),
            correctIndex = 2,
            practiceExplanation = "Use 'on' before specific days of the week ('on Friday')."
        ),
        GrammarLesson(
            topic = "Conjunctions (संयोजक)",
            hindiExplanation = "Conjunctions दो शब्दों या वाक्यों को जोड़ते हैं: and (और), but (लेकिन), because (क्योंकि), although (हालाँकि)।",
            englishRule = "Never use both 'Although' and 'but' in the same sentence in English.",
            examples = listOf("Although it rained, we reached on time." to "हालाँकि बारिश हुई, फिर भी हम समय पर पहुँचे।", "I stayed home because I was tired." to "मैं घर पर रुका क्योंकि मैं थका हुआ था।"),
            practiceQuestion = "Choose the correct sentence:",
            practiceOptions = listOf("Although he was busy, but he helped me.", "Although he was busy, he helped me.", "Because he was busy, so he left.", "Although busy, yet but he came."),
            correctIndex = 1,
            practiceExplanation = "In English, 'Although' already shows contrast, so do not add 'but'."
        ),
        GrammarLesson(
            topic = "Interjections (विस्मयादिबोधक)",
            hindiExplanation = "Interjections अचानक खुशी, आश्चर्य या दुख जताते हैं (Wow!, Oh!, Alas!, Bravo!)। इनका प्रयोग अनौपचारिक बातचीत में होता है।",
            englishRule = "Follow strong interjections with an exclamation mark (!) and mild ones with a comma (,).",
            examples = listOf("Wow! Your pronunciation improved so much." to "वाह! तुम्हारा उच्चारण बहुत सुधर गया।", "Well, let's review that rule again." to "ठीक है, आइए उस नियम को फिर देखें।"),
            practiceQuestion = "Which sentence uses an interjection naturally?",
            practiceOptions = listOf("Bravo! You completed the challenge.", "He bravoed the exam.", "The bravo is on the desk.", "She walked bravo."),
            correctIndex = 0,
            practiceExplanation = "'Bravo!' expresses spontaneous praise and stands cleanly with an exclamation mark."
        ),
        GrammarLesson(
            topic = "Present & Past Tenses",
            hindiExplanation = "Simple Present आदतों और तथ्यों के लिए (I read daily), Present Continuous अभी चल रहे काम के लिए (I am reading), और Simple Past बीते समय के लिए (I read yesterday)।",
            englishRule = "With 'did' in past questions or negatives, always return the main verb to base form (Did you go? NOT Did you went?).",
            examples = listOf("Did you attend the morning session?" to "क्या तुम सुबह के सत्र में गए थे?", "She practices speaking every evening." to "वह हर शाम बोलने का अभ्यास करती है।"),
            practiceQuestion = "Select the correct past question:",
            practiceOptions = listOf("Did you went to the library?", "Did you go to the library?", "Do you went to the library?", "Were you go to the library?"),
            correctIndex = 1,
            practiceExplanation = "'Did' already carries the past tense, so the main verb stays in base form ('go')."
        ),
        GrammarLesson(
            topic = "Future & Perfect Tenses",
            hindiExplanation = "Present Perfect (has/have + V3) उन कामों के लिए आता है जिनका असर अभी तक है। Future के लिए 'will' (तुरंत निर्णय) या 'going to' (योजना) लगता है।",
            englishRule = "Use Present Perfect with 'since' (starting point: since 2024) and 'for' (duration: for two hours).",
            examples = listOf("I have studied English for three months." to "मैं तीन महीनों से अंग्रेज़ी पढ़ रहा हूँ।", "She has lived here since 2022." to "वह 2022 से यहाँ रह रही है।"),
            practiceQuestion = "Complete: 'They have known each other ___ five years.'",
            practiceOptions = listOf("since", "for", "from", "at"),
            correctIndex = 1,
            practiceExplanation = "'Five years' is a duration of time, so use 'for'."
        ),
        GrammarLesson(
            topic = "Modals (can, could, should, must)",
            hindiExplanation = "Modals क्षमता (can), विनम्र निवेदन (could/would), सलाह (should) और अनिवार्यता (must) बताते हैं। Modal के बाद हमेशा क्रिया का पहला रूप (V1) आता है।",
            englishRule = "Never add 'to' or '-s' after core modals: 'She can speak' (NOT 'She can to speaks').",
            examples = listOf("Could you speak a little slower, please?" to "क्या आप कृपया थोड़ा धीरे बोल सकते हैं?", "You should review yesterday's vocabulary." to "तुम्हें कल के शब्दों का अभ्यास करना चाहिए।"),
            practiceQuestion = "Which sentence is correct?",
            practiceOptions = listOf("He must to finish today.", "He must finishes today.", "He must finish today.", "He must finishing today."),
            correctIndex = 2,
            practiceExplanation = "Modal verbs like 'must' are always followed directly by the base verb ('finish')."
        ),
        GrammarLesson(
            topic = "Subject-Verb Agreement",
            hindiExplanation = "एकवचन (Singular) कर्ता के साथ एकवचन क्रिया (She plays) और बहुवचन (Plural) कर्ता के साथ बहुवचन क्रिया (They play) लगती है।",
            englishRule = "'Everyone', 'Each', and 'Neither' are grammatically singular and take a singular verb.",
            examples = listOf("Everyone in the room is listening." to "कमरे में हर कोई सुन रहा है।", "The list of topics is ready." to "विषयों की सूची तैयार है।"),
            practiceQuestion = "Choose the right verb: 'Each of the students ___ a workbook.'",
            practiceOptions = listOf("have", "has", "are having", "were having"),
            correctIndex = 1,
            practiceExplanation = "The true subject is 'Each' (singular), so use 'has'."
        ),
        GrammarLesson(
            topic = "Active & Passive Voice",
            hindiExplanation = "Active Voice में कर्ता (doer) पर ज़ोर होता है, जबकि Passive Voice में कार्य या परिणाम (object) पर ज़ोर होता है (be + V3)।",
            englishRule = "Active: 'The team built the app.' -> Passive: 'The app was built by the team.'",
            examples = listOf("The report was submitted on time." to "रिपोर्ट समय पर जमा की गई।", "English is spoken worldwide." to "अंग्रेज़ी दुनिया भर में बोली जाती है।"),
            practiceQuestion = "Convert to Passive: 'Ravi wrote the email.'",
            practiceOptions = listOf("The email is wrote by Ravi.", "The email was written by Ravi.", "The email written by Ravi.", "Ravi was written the email."),
            correctIndex = 1,
            practiceExplanation = "Simple Past Passive uses 'was/were + past participle (written)'."
        ),
        GrammarLesson(
            topic = "Direct & Indirect Speech",
            hindiExplanation = "जब हम किसी के शब्दों को बिना बदले लिखते हैं तो वह Direct Speech है; जब अपने शब्दों में बताते हैं तो Indirect Speech में tense और pronoun बदलते हैं।",
            englishRule = "When the reporting verb is in past ('He said'), present tense inside quotes usually shifts one step back to past.",
            examples = listOf("She said, 'I am ready.' -> She said that she was ready." to "उसने कहा कि वह तैयार थी।"),
            practiceQuestion = "Indirect form of: He said, 'I like chess.'",
            practiceOptions = listOf("He said that he liked chess.", "He said that I like chess.", "He said that he liking chess.", "He told that he likes chess."),
            correctIndex = 0,
            practiceExplanation = "'I' changes to 'he' and 'like' shifts back to 'liked'."
        ),
        GrammarLesson(
            topic = "Clauses & Sentence Structures",
            hindiExplanation = "Independent Clause अकेला पूरा अर्थ देता है, जबकि Dependent Clause (because, when, if से शुरू) को पूरा अर्थ देने के लिए मुख्य वाक्य की ज़रूरत होती है।",
            englishRule = "Place a comma after a dependent clause when it comes at the start of a sentence.",
            examples = listOf("When you practice daily, your confidence grows." to "जब तुम रोज़ अभ्यास करते हो, तुम्हारा आत्मविश्वास बढ़ता है।"),
            practiceQuestion = "Which is a complete, properly punctuated complex sentence?",
            practiceOptions = listOf("Because I studied hard.", "Because I studied hard, I passed easily.", "I passed easily, because.", "Studying hard, easily passed."),
            correctIndex = 1,
            practiceExplanation = "A dependent clause ('Because I studied hard') must connect to an independent clause ('I passed easily')."
        ),
        GrammarLesson(
            topic = "Conditionals (Zero, First, Second, Third)",
            hindiExplanation = "If वाले वाक्य शर्त और परिणाम दिखाते हैं। First Conditional भविष्य की वास्तविक संभावना (If + Present, will + V1) के लिए होता है।",
            englishRule = "First Conditional: 'If you study consistently, you will improve.' (Do NOT put 'will' inside the 'if' clause).",
            examples = listOf("If it rains tomorrow, we will practice indoors." to "अगर कल बारिश हुई, तो हम अंदर अभ्यास करेंगे।", "If I were you, I would read aloud daily." to "अगर मैं तुम्हारी जगह होता, तो रोज़ ज़ोर से पढ़ता।"),
            practiceQuestion = "Complete accurately: 'If she ___ early, she will catch the train.'",
            practiceOptions = listOf("will leave", "leaves", "left", "leaving"),
            correctIndex = 1,
            practiceExplanation = "Use Simple Present ('leaves') in the 'if' clause of a First Conditional."
        ),
        GrammarLesson(
            topic = "Punctuation Mastery",
            hindiExplanation = "सही विराम चिह्न (Comma, Period, Question Mark, Apostrophe) आपके लेखन को स्पष्ट और पेशेवर बनाते हैं।",
            englishRule = "'It's' = 'It is'; 'Its' = possession (no apostrophe!).",
            examples = listOf("It's a bright morning, and the bird is in its nest." to "यह एक उजली सुबह है, और पक्षी अपने घोंसले में है।"),
            practiceQuestion = "Choose the correctly punctuated sentence:",
            practiceOptions = listOf("The dog wagged it's tail.", "The dog wagged its tail.", "The dog wagged its' tail.", "Its a great day."),
            correctIndex = 1,
            practiceExplanation = "Possessive 'its' never takes an apostrophe."
        ),
        GrammarLesson(
            topic = "Advanced Precision & Parallelism",
            hindiExplanation = "उच्च स्तर के लेखन में सूची के सभी हिस्से एक ही व्याकरणिक रूप (Parallel Structure) में होने चाहिए, जिससे वाक्य प्रभावशाली बनता है।",
            englishRule = "Match grammatical forms in lists: 'reading, writing, and speaking' (NOT 'reading, writing, and to speak').",
            examples = listOf("Effective communication requires clarity, patience, and empathy." to "प्रभावी संवाद के लिए स्पष्टता, धैर्य और सहानुभूति आवश्यक हैं।"),
            practiceQuestion = "Select the sentence with clean parallel structure:",
            practiceOptions = listOf("She enjoys reading, jogging, and to paint.", "She enjoys reading, jogging, and painting.", "She enjoys to read, jogging, and paint.", "She enjoys read, jog, and painting."),
            correctIndex = 1,
            practiceExplanation = "All three items use the -ing gerund form: 'reading, jogging, and painting'."
        )
    )

    private val readingTemplates = listOf(
        ReadingPassage(
            title = "The Power of Twenty Quiet Minutes",
            genre = "Educational Passage",
            text = "Many learners believe fluency arrives through rare, exhausting five-hour study marathons. In reality, cognitive science shows that twenty focused minutes every day builds far stronger neural pathways. Short daily sessions keep frustration low, allow sleep to consolidate new vocabulary, and turn practice into a steady habit.",
            keyVocabulary = listOf("fluency", "pathways", "consolidate", "steady"),
            question = "According to the passage, why are twenty-minute daily sessions effective?",
            options = listOf(
                "They allow sleep to consolidate vocabulary and build a steady habit",
                "They eliminate the need to learn grammar",
                "They guarantee complete fluency in one week",
                "They replace listening and speaking"
            ),
            correctIndex = 0,
            explanation = "The passage explicitly states that short daily sessions allow sleep to consolidate vocabulary and build a steady habit."
        ),
        ReadingPassage(
            title = "A Calm Conversation at the Station",
            genre = "Everyday Conversation",
            text = "Meera reached Jaipur Junction ten minutes before departure. Instead of panicking when she couldn't spot her platform, she walked calmly to the help desk and asked, 'Excuse me, could you tell me which platform the Ajmer Express departs from?' The clerk smiled and guided her immediately to Platform 3.",
            keyVocabulary = listOf("departure", "panicking", "politely", "immediately"),
            question = "How did Meera resolve her confusion at the station?",
            options = listOf(
                "She guessed a platform and ran",
                "She asked politely at the help desk",
                "She cancelled her ticket",
                "She waited until the train left"
            ),
            correctIndex = 1,
            explanation = "Meera stayed calm and asked politely at the help desk using 'Excuse me, could you tell me...'."
        ),
        ReadingPassage(
            title = "Why Listening Shapes Clear Speaking",
            genre = "Short Article",
            text = "Before children ever read a grammar textbook, they absorb rhythm, tone, and sentence patterns simply by listening. Adult learners benefit from the same principle: spending ten minutes hearing clear spoken English trains the ear to notice natural stress and phrasing, which directly improves speaking confidence.",
            keyVocabulary = listOf("absorb", "rhythm", "principle", "phrasing"),
            question = "What direct benefit of daily listening is highlighted in the article?",
            options = listOf(
                "It trains the ear for natural stress and improves speaking confidence",
                "It makes writing unnecessary",
                "It teaches only rare academic words",
                "It slows down reading speed"
            ),
            correctIndex = 0,
            explanation = "The article notes that listening trains the ear for natural stress and phrasing, improving speaking confidence."
        )
    )

    private val writingCategories = listOf(
        "Sentence Formation", "Daily Diary", "Short Message", "Formal Email",
        "Application Writing", "Informal Letter", "Opinion Paragraph", "Summary Writing",
        "Mini Report", "Structured Essay"
    )

    private val speakingCategories = listOf(
        "Self-Introduction", "Daily Conversation", "Asking Polite Questions",
        "Storytelling", "Explaining an Opinion", "Describing an Object",
        "Talking About Experiences", "Interview Practice", "Public Speaking"
    )

    /**
     * Generates the complete structured lesson for any day from Day 1 to Day 180.
     * Every day includes Sections A through F: Vocabulary (15 words + revision),
     * Grammar (Hindi + English), Reading, Writing, Listening, and Speaking.
     */
    fun getLessonForDay(dayNumber: Int): DailyEnglishLesson {
        val day = dayNumber.coerceIn(1, 180)
        val level = levelForDay(day)

        // 15 daily words rotated cleanly across the bank
        val startIdx = ((day - 1) * 5) % vocabBank.size
        val dailyVocab = List(15) { offset -> vocabBank[(startIdx + offset) % vocabBank.size] }
        val revisionVocab = if (day > 1) {
            val prevIdx = ((day - 2) * 5) % vocabBank.size
            List(5) { offset -> vocabBank[(prevIdx + offset) % vocabBank.size] }
        } else {
            emptyList()
        }

        val grammar = grammarTopics[(day - 1) % grammarTopics.size]
        val reading = readingTemplates[(day - 1) % readingTemplates.size]
        val wCat = writingCategories[(day - 1) % writingCategories.size]
        val sCat = speakingCategories[(day - 1) % speakingCategories.size]

        val writing = WritingPrompt(
            category = wCat,
            title = "Day $day $wCat Practice",
            instructions = "Write at least ${25 + level.levelNumber * 8} words in clear English on today's theme (${grammar.topic}). Try using at least two vocabulary words from Section A.",
            minWords = 25 + level.levelNumber * 8,
            sampleStarter = "Today I practiced ${dailyVocab.first().word.lowercase()} by...",
            targetKeywords = dailyVocab.take(4).map { it.word }
        )

        val listening = ListeningExercise(
            title = "Day $day Audio Comprehension",
            spokenScript = "Hello! Welcome to Day $day of NEUROVERSE English Mastery. Today we focus on ${grammar.topic}. Remember: ${dailyVocab[0].exampleSentence} Keep practicing with calm focus.",
            promptQuestion = "What is the main focus announced in today's audio clip?",
            options = listOf(
                grammar.topic,
                "Ancient History Dates",
                "Weather Forecast",
                "Sports Scoreboard"
            ),
            correctIndex = 0,
            dictationSentence = dailyVocab[0].exampleSentence
        )

        val speaking = SpeakingActivity(
            category = sCat,
            title = "Day $day $sCat",
            prompt = "Speak aloud for 20–30 seconds practicing $sCat. Include the word '${dailyVocab[0].word}' and '${dailyVocab[1].word}'.",
            modelSentence = "${dailyVocab[0].exampleSentence} ${dailyVocab[1].exampleSentence}",
            keyPhrases = listOf(dailyVocab[0].word, dailyVocab[1].word, dailyVocab[2].word),
            encouragementTip = "Speak slowly and clearly. Mistakes are a natural sign that your brain is actively building fluency!"
        )

        return DailyEnglishLesson(
            dayNumber = day,
            level = level,
            theme = "${level.title} • ${grammar.topic}",
            vocabulary = dailyVocab,
            revisionWords = revisionVocab,
            grammar = grammar,
            reading = reading,
            writing = writing,
            listening = listening,
            speaking = speaking
        )
    }

    fun getAllVocab(): List<VocabWord> = vocabBank
    fun getAllGrammar(): List<GrammarLesson> = grammarTopics
}
