package com.neuroverse.app.games

import com.neuroverse.app.models.BrainGameDefinition
import com.neuroverse.app.models.BrainGameMechanic
import com.neuroverse.app.models.CognitiveCategory
import com.neuroverse.app.models.GameTutorial

object GameCatalog {

    val allGames: List<BrainGameDefinition> = listOf(
        // A. Working Memory
        BrainGameDefinition(
            id = "wm_number_seq",
            title = "Number Sequence Memory",
            subtitle = "Hold and recall expanding digit sequences",
            category = CognitiveCategory.WORKING_MEMORY,
            mechanic = BrainGameMechanic.MEMORY_SEQUENCE,
            tutorial = GameTutorial(
                introduction = "Number Sequence Memory strengthens your short-term working memory span.",
                objective = "Observe the sequence shown on screen, hold it in mind after it hides, and select the exact matching sequence.",
                rules = listOf(
                    "The sequence stays visible for a short memorization window.",
                    "Once hidden, choose the exact sequence in the same forward order.",
                    "Higher levels increase sequence length and distractor similarity."
                ),
                howToPlay = listOf(
                    "Read the numbers aloud mentally in chunks of 2 or 3.",
                    "Wait for the choices to appear.",
                    "Tap the exact matching sequence."
                ),
                controls = "Tap one of the four answer buttons. Each button responds to a single clear tap.",
                demonstrationPrompt = "Displayed sequence: 4 - 9 - 2",
                demonstrationAnswer = "4 - 9 - 2",
                demonstrationExplanation = "Chunking '49-2' preserves the exact order and prevents digit swaps.",
                guidedPracticePrompt = "If the screen flashes 7 - 1 - 5, which choice is correct?",
                guidedPracticeOptions = listOf("7 - 5 - 1", "7 - 1 - 5", "1 - 7 - 5", "5 - 1 - 7"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "A common mistake is swapping the middle and last digits. Group digits in pairs to lock their order.",
                tipsAndStrategies = listOf(
                    "Group long sequences into rhythmic pairs (e.g., 48-31-92).",
                    "Avoid re-reading distractors before recalling your mental image."
                )
            )
        ),
        BrainGameDefinition(
            id = "wm_reverse_seq",
            title = "Reverse Sequence Memory",
            subtitle = "Memorize symbols and recall them backward",
            category = CognitiveCategory.WORKING_MEMORY,
            mechanic = BrainGameMechanic.REVERSE_MEMORY_SEQUENCE,
            tutorial = GameTutorial(
                introduction = "Reverse Sequence Memory trains active mental manipulation inside working memory.",
                objective = "Memorize the displayed sequence and pick its exact reversed order.",
                rules = listOf(
                    "Items appear left-to-right during the memorize phase.",
                    "You must mentally reverse them right-to-left.",
                    "Higher levels add longer strings and closer distractors."
                ),
                howToPlay = listOf(
                    "Note the last item first as soon as the sequence finishes.",
                    "Walk backward from the last item to the first.",
                    "Select the matching reversed choice."
                ),
                controls = "Tap your chosen reversed option once.",
                demonstrationPrompt = "Displayed sequence: 3 - 8 - 1",
                demonstrationAnswer = "1 - 8 - 3",
                demonstrationExplanation = "Reading right-to-left transforms 3-8-1 into 1-8-3.",
                guidedPracticePrompt = "What is the reverse of 6 - 2 - 9?",
                guidedPracticeOptions = listOf("9 - 2 - 6", "6 - 9 - 2", "2 - 9 - 6", "9 - 6 - 2"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Reversing only the first two items is a frequent trap. Always check both the first and last positions.",
                tipsAndStrategies = listOf(
                    "Anchor the final digit immediately—it becomes the first digit of your answer.",
                    "Verify the first original digit appears at the very end."
                )
            )
        ),
        BrainGameDefinition(
            id = "wm_visual_grid",
            title = "Visual Grid Memory",
            subtitle = "Reconstruct glowing tile patterns on a spatial grid",
            category = CognitiveCategory.WORKING_MEMORY,
            mechanic = BrainGameMechanic.VISUAL_GRID_MEMORY,
            tutorial = GameTutorial(
                introduction = "Visual Grid Memory exercises your visuospatial sketchpad.",
                objective = "Study the highlighted tiles before they fade, then tap the exact same tiles.",
                rules = listOf(
                    "Highlighted tiles glow briefly and then turn blank.",
                    "Tap the exact number of target tiles and submit your pattern.",
                    "Grid size scales from 3x3 up to 6x6 as levels advance."
                ),
                howToPlay = listOf(
                    "See the glowing tiles as a single shape (like an L, T, or diagonal).",
                    "Tap each remembered tile on the blank grid.",
                    "Tap Submit Pattern when ready."
                ),
                controls = "Tap tiles to toggle selection, then tap Submit Pattern.",
                demonstrationPrompt = "3x3 Grid: Top-left, Center, and Bottom-right glow.",
                demonstrationAnswer = "Main diagonal (3 tiles)",
                demonstrationExplanation = "Treating the 3 tiles as one diagonal line uses far less memory than 3 separate coordinates.",
                guidedPracticePrompt = "Which mental strategy works best for a 4x4 grid?",
                guidedPracticeOptions = listOf(
                    "Remember tiles as connected shapes or rows",
                    "Guess tiles randomly",
                    "Focus only on one corner",
                    "Tap every tile on the grid"
                ),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Tracking individual coordinates breaks down on 5x5 grids; combine tiles into visual clusters instead.",
                tipsAndStrategies = listOf(
                    "Look for symmetry, corners, and straight lines.",
                    "Count how many tiles glowed so you never under-select."
                )
            )
        ),

        // B. Logical Thinking
        BrainGameDefinition(
            id = "lt_number_pattern",
            title = "Number Pattern Puzzles",
            subtitle = "Uncover arithmetic, geometric, and layered rules",
            category = CognitiveCategory.LOGICAL_THINKING,
            mechanic = BrainGameMechanic.NUMBER_PATTERN,
            tutorial = GameTutorial(
                introduction = "Number Pattern Puzzles develop inductive rule discovery.",
                objective = "Identify the mathematical rule connecting the sequence and predict the next number.",
                rules = listOf(
                    "Every sequence follows one exact deterministic rule.",
                    "Early levels use constant steps; advanced levels use second-order differences, alternating steps, or squares.",
                    "Select the single logically valid next term."
                ),
                howToPlay = listOf(
                    "Compute the difference between consecutive terms first.",
                    "If differences change, check the difference of differences or multiplication.",
                    "Apply the verified rule to the final term."
                ),
                controls = "Tap the option that completes the sequence.",
                demonstrationPrompt = "2, 5, 10, 17, ?",
                demonstrationAnswer = "26",
                demonstrationExplanation = "Differences are +3, +5, +7, so the next difference is +9 (17 + 9 = 26).",
                guidedPracticePrompt = "What comes next in 4, 8, 12, 16, ?",
                guidedPracticeOptions = listOf("18", "20", "22", "24"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Always check at least three transitions before assuming a rule.",
                tipsAndStrategies = listOf(
                    "Check differences first, ratios second, alternating sub-sequences third.",
                    "Test your candidate rule on every given number before tapping."
                )
            )
        ),
        BrainGameDefinition(
            id = "lt_deduction",
            title = "Logical Deduction",
            subtitle = "Derive guaranteed conclusions from strict premises",
            category = CognitiveCategory.LOGICAL_THINKING,
            mechanic = BrainGameMechanic.LOGICAL_DEDUCTION,
            tutorial = GameTutorial(
                introduction = "Logical Deduction trains formal syllogistic and relational reasoning.",
                objective = "Read the premises carefully and select the conclusion that must be true.",
                rules = listOf(
                    "Assume every stated premise is 100% true.",
                    "Do not rely on outside assumptions not stated in the premises.",
                    "Choose the single conclusion guaranteed by the rules."
                ),
                howToPlay = listOf(
                    "Trace the chain (e.g., A > B > C or All X are Y).",
                    "Eliminate conclusions that reverse the direction improperly.",
                    "Tap the guaranteed conclusion."
                ),
                controls = "Tap the logically valid statement.",
                demonstrationPrompt = "All Oaks are Trees. All Trees need water.",
                demonstrationAnswer = "All Oaks need water.",
                demonstrationExplanation = "Because Oaks are inside Trees and all Trees need water, Oaks must need water.",
                guidedPracticePrompt = "Maya is taller than Aarav. Aarav is taller than Kabir. Who is shortest?",
                guidedPracticeOptions = listOf("Maya", "Aarav", "Kabir", "Cannot be determined"),
                guidedPracticeCorrectIndex = 2,
                mistakeExplanation = "Be careful not to confuse 'All A are B' with 'All B are A'.",
                tipsAndStrategies = listOf(
                    "Mentally arrange ordered entities from highest to lowest.",
                    "Watch closely for quantifiers like 'All', 'Some', and 'None'."
                )
            )
        ),

        // C. Critical Thinking
        BrainGameDefinition(
            id = "ct_fact_opinion",
            title = "Fact vs Opinion",
            subtitle = "Distinguish verifiable evidence from value judgments",
            category = CognitiveCategory.CRITICAL_THINKING,
            mechanic = BrainGameMechanic.FACT_VS_OPINION,
            tutorial = GameTutorial(
                introduction = "Fact vs Opinion sharpens media literacy and analytical judgment.",
                objective = "Classify each statement accurately as an Objective Fact, Personal Opinion, or Unverified Assumption.",
                rules = listOf(
                    "Facts can be verified through measurement, records, or observation.",
                    "Opinions express preferences, feelings, or value judgments.",
                    "Assumptions treat an unproven claim as already settled."
                ),
                howToPlay = listOf(
                    "Ask: 'Could independent evidence prove this true or false?'",
                    "Watch for value words like 'best', 'boring', or 'should'.",
                    "Tap the matching classification."
                ),
                controls = "Tap the exact classification option.",
                demonstrationPrompt = "'Water boils at 100°C at standard sea-level pressure.'",
                demonstrationAnswer = "Verifiable Fact",
                demonstrationExplanation = "Boiling point at standard atmospheric pressure is objectively measurable.",
                guidedPracticePrompt = "'Winter mornings are the most enjoyable time of the year.'",
                guidedPracticeOptions = listOf("Verifiable Fact", "Personal Opinion", "Mathematical Law", "Statistical Data"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "A popular opinion is still an opinion, not a verifiable fact.",
                tipsAndStrategies = listOf(
                    "Ignore whether you agree with the statement; evaluate whether it is testable.",
                    "Look out for hidden assumptions disguised inside confident wording."
                )
            )
        ),
        BrainGameDefinition(
            id = "ct_fallacy",
            title = "Find Logical Fallacies",
            subtitle = "Spot flawed reasoning traps in real-world arguments",
            category = CognitiveCategory.CRITICAL_THINKING,
            mechanic = BrainGameMechanic.FALLACY_DETECTOR,
            tutorial = GameTutorial(
                introduction = "Find Logical Fallacies trains you to spot weak arguments immediately.",
                objective = "Read the short argument and identify the specific logical fallacy it commits.",
                rules = listOf(
                    "Focus on the structure of the reasoning, not the topic.",
                    "Each scenario demonstrates one classic fallacy.",
                    "Read the explanation after every answer to reinforce pattern recognition."
                ),
                howToPlay = listOf(
                    "Identify the speaker's conclusion and their stated reason.",
                    "Ask why the reason fails to genuinely support the conclusion.",
                    "Select the matching fallacy name."
                ),
                controls = "Tap the fallacy name that matches the argument.",
                demonstrationPrompt = "'You shouldn't trust Ravi's budget plan because he wears messy shoes.'",
                demonstrationAnswer = "Ad Hominem",
                demonstrationExplanation = "Attacking personal appearance instead of the budget plan itself is an Ad Hominem fallacy.",
                guidedPracticePrompt = "'Millions of people bought this gadget, so it must be the highest quality.'",
                guidedPracticeOptions = listOf("Bandwagon Fallacy", "Straw Man", "Circular Reasoning", "False Dilemma"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Don't confuse False Dilemma (forcing only 2 options) with Slippery Slope (claiming an extreme chain reaction).",
                tipsAndStrategies = listOf(
                    "Summarize the flaw in 4 words before looking at the options.",
                    "Check if the argument attacks the person, popularity, fear, or a distorted version of an idea."
                )
            )
        ),

        // D. Attention & Concentration
        BrainGameDefinition(
            id = "ac_visual_search",
            title = "Visual Search Target",
            subtitle = "Locate the exact target symbol amid dense distractors",
            category = CognitiveCategory.ATTENTION_CONCENTRATION,
            mechanic = BrainGameMechanic.VISUAL_SEARCH_GRID,
            tutorial = GameTutorial(
                introduction = "Visual Search trains selective attention and rapid distractor filtering.",
                objective = "Scan the symbol grid and tap the exact target symbol shown at the top.",
                rules = listOf(
                    "Only one target symbol matches the exact prompt.",
                    "Distractors become visually closer and grids grow larger at higher levels.",
                    "Tap the exact matching cell."
                ),
                howToPlay = listOf(
                    "Lock onto the target symbol shape first.",
                    "Scan row by row smoothly without rushing wildly.",
                    "Tap the matching symbol cell directly."
                ),
                controls = "Tap the matching tile on the symbol grid.",
                demonstrationPrompt = "Target: ★ inside a 3x3 grid of ☆ symbols.",
                demonstrationAnswer = "Tap the filled star ★",
                demonstrationExplanation = "Filtering by fill contrast lets your eye isolate ★ rapidly.",
                guidedPracticePrompt = "What helps avoid missing a target in a 5x5 grid?",
                guidedPracticeOptions = listOf(
                    "Systematic row-by-row scanning",
                    "Staring only at the center cell",
                    "Tapping quickly without checking",
                    "Closing one eye"
                ),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Random eye jumps often skip corners; sweep systematically across rows.",
                tipsAndStrategies = listOf(
                    "Notice the single feature that differs between target and distractors.",
                    "Maintain steady rhythm—calm focus beats frantic tapping."
                )
            )
        ),
        BrainGameDefinition(
            id = "ac_switch",
            title = "Attention Switching",
            subtitle = "Shift rapidly between changing classification rules",
            category = CognitiveCategory.ATTENTION_CONCENTRATION,
            mechanic = BrainGameMechanic.ATTENTION_SWITCH,
            tutorial = GameTutorial(
                introduction = "Attention Switching strengthens cognitive flexibility and task-set shifting.",
                objective = "Check the active rule badge on every round and classify the stimulus accordingly.",
                rules = listOf(
                    "The active rule changes unpredictably between rounds (e.g., Parity vs Magnitude vs Vowel/Consonant).",
                    "Always read the rule banner BEFORE answering.",
                    "Higher levels introduce compound two-condition rules."
                ),
                howToPlay = listOf(
                    "Read the highlighted RULE header first.",
                    "Inspect the stimulus pair.",
                    "Tap the answer that satisfies the current rule."
                ),
                controls = "Tap the correct classification option.",
                demonstrationPrompt = "RULE: EVEN or ODD? Stimulus: 48",
                demonstrationAnswer = "EVEN",
                demonstrationExplanation = "48 ends in 8, so it is even under the active Parity rule.",
                guidedPracticePrompt = "RULE: GREATER THAN 50? Stimulus: 37",
                guidedPracticeOptions = listOf("YES (Greater than 50)", "NO (50 or less)"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Most errors happen by applying the previous round's rule. Pause 0.2s to confirm the new rule.",
                tipsAndStrategies = listOf(
                    "Say the active rule keyword silently before reading the stimulus.",
                    "Treat every round as a fresh rule check."
                )
            )
        ),

        // E. Processing Speed
        BrainGameDefinition(
            id = "ps_symbol_match",
            title = "Rapid Symbol Matching",
            subtitle = "Verify exact multi-character codes at high speed",
            category = CognitiveCategory.PROCESSING_SPEED,
            mechanic = BrainGameMechanic.RAPID_SYMBOL_MATCH,
            tutorial = GameTutorial(
                introduction = "Rapid Symbol Matching improves perceptual speed and visual encoding accuracy.",
                objective = "Find the exact character-for-character match to the reference code.",
                rules = listOf(
                    "Codes contain letters, numbers, and symbols.",
                    "Distractors differ by a single subtle swap or character.",
                    "Select the 100% identical match."
                ),
                howToPlay = listOf(
                    "Check the first and last characters to eliminate wrong choices quickly.",
                    "Verify the middle characters before tapping.",
                    "Tap the exact match."
                ),
                controls = "Tap the matching code button.",
                demonstrationPrompt = "Reference: K7M-9P",
                demonstrationAnswer = "K7M-9P",
                demonstrationExplanation = "Checking prefix K7 and suffix 9P eliminates K7N-9P and K7M-6P immediately.",
                guidedPracticePrompt = "Which matches A4X-2B exactly?",
                guidedPracticeOptions = listOf("A4X-28", "A4K-2B", "A4X-2B", "4AX-2B"),
                guidedPracticeCorrectIndex = 2,
                mistakeExplanation = "Look closely at look-alike pairs like 8/B, 0/O, and M/N.",
                tipsAndStrategies = listOf(
                    "Eliminate wrong choices by scanning the final 2 characters first.",
                    "Build accuracy first—speed naturally follows."
                )
            )
        ),
        BrainGameDefinition(
            id = "ps_quick_compare",
            title = "Quick Comparison",
            subtitle = "Compare two expressions rapidly without full expansion",
            category = CognitiveCategory.PROCESSING_SPEED,
            mechanic = BrainGameMechanic.QUICK_COMPARISON,
            tutorial = GameTutorial(
                introduction = "Quick Comparison builds rapid numerical and relational evaluation.",
                objective = "Decide whether Expression A is Greater, Less, or Equal to Expression B.",
                rules = listOf(
                    "Compare left (A) against right (B).",
                    "Higher levels use multiplication, percentages, and multi-term sums.",
                    "Choose A > B, A < B, or A = B."
                ),
                howToPlay = listOf(
                    "Estimate magnitude first if the values are far apart.",
                    "Compute exact values when the two sides look close.",
                    "Tap the correct comparison symbol."
                ),
                controls = "Tap A > B, A = B, or A < B.",
                demonstrationPrompt = "A = 14 + 19  vs  B = 15 + 17",
                demonstrationAnswer = "A > B",
                demonstrationExplanation = "A = 33 and B = 32, so A is strictly greater than B.",
                guidedPracticePrompt = "Compare A = 6 × 4 and B = 30 - 6",
                guidedPracticeOptions = listOf("A > B", "A = B", "A < B"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Check signs carefully (+ vs -) before comparing.",
                tipsAndStrategies = listOf(
                    "Cancel matching parts on both sides mentally (e.g., 40+18 vs 40+15 -> compare 18 vs 15).",
                    "Use rounding only when the gap is large."
                )
            )
        ),

        // F. Mathematical Reasoning
        BrainGameDefinition(
            id = "mr_arithmetic",
            title = "Mental Arithmetic",
            subtitle = "Solve escalating multi-step calculations mentally",
            category = CognitiveCategory.MATHEMATICAL_REASONING,
            mechanic = BrainGameMechanic.MENTAL_ARITHMETIC,
            tutorial = GameTutorial(
                introduction = "Mental Arithmetic strengthens numerical fluency and working memory under load.",
                objective = "Compute the exact result of the arithmetic expression.",
                rules = listOf(
                    "Follow standard order of operations (multiplication before addition/subtraction).",
                    "Levels progress from two-term sums to multi-step expressions.",
                    "Select the exact numerical answer."
                ),
                howToPlay = listOf(
                    "Break large numbers into tens and ones.",
                    "Compute multiplication/parentheses first.",
                    "Tap the exact result."
                ),
                controls = "Tap the correct numerical option.",
                demonstrationPrompt = "27 + 18",
                demonstrationAnswer = "45",
                demonstrationExplanation = "27 + 20 = 47, then subtract 2 to get 45.",
                guidedPracticePrompt = "What is 12 × 3 + 4?",
                guidedPracticeOptions = listOf("36", "40", "48", "84"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Always evaluate multiplication before addition unless parentheses change the order.",
                tipsAndStrategies = listOf(
                    "Use friendly multiples of 10 to simplify additions.",
                    "Double-check the last digit (units digit) to verify your choice."
                )
            )
        ),
        BrainGameDefinition(
            id = "mr_estimation",
            title = "Quantitative Estimation",
            subtitle = "Gauge percentages, ratios, and realistic approximations",
            category = CognitiveCategory.MATHEMATICAL_REASONING,
            mechanic = BrainGameMechanic.QUANTITATIVE_ESTIMATION,
            tutorial = GameTutorial(
                introduction = "Quantitative Estimation builds practical number sense for real-world math.",
                objective = "Find the closest accurate value for percentages, proportions, and products.",
                rules = listOf(
                    "Each question has one exact or clearly closest target value.",
                    "Higher levels combine discounts, ratios, and compound percentages.",
                    "Select the closest accurate option."
                ),
                howToPlay = listOf(
                    "Use benchmark anchors like 10%, 25%, and 50%.",
                    "Round inputs slightly to check magnitude.",
                    "Tap the closest value."
                ),
                controls = "Tap the best matching estimate.",
                demonstrationPrompt = "What is 25% of 160?",
                demonstrationAnswer = "40",
                demonstrationExplanation = "25% is one-quarter; 160 divided by 4 is 40.",
                guidedPracticePrompt = "Closest estimate for 10% of 490?",
                guidedPracticeOptions = listOf("25", "49", "98", "149"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "To find 10%, move the decimal one place left (490 -> 49).",
                tipsAndStrategies = listOf(
                    "Build any percentage from 10% and 5% building blocks.",
                    "Sanity-check whether the answer should be smaller or larger than half."
                )
            )
        ),

        // G. Visual-Spatial Intelligence
        BrainGameDefinition(
            id = "vs_rotation",
            title = "Mental Rotation",
            subtitle = "Track compass headings and 90°–270° shape rotations",
            category = CognitiveCategory.VISUAL_SPATIAL,
            mechanic = BrainGameMechanic.MENTAL_ROTATION,
            tutorial = GameTutorial(
                introduction = "Mental Rotation exercises spatial visualization and directional tracking.",
                objective = "Determine the final orientation of an arrow or coordinate vector after one or more rotations.",
                rules = listOf(
                    "Clockwise turns follow the clock (N -> E -> S -> W).",
                    "Counter-clockwise turns move opposite (N -> W -> S -> E).",
                    "Higher levels chain multiple sequential turns."
                ),
                howToPlay = listOf(
                    "Picture the compass: North (Up), East (Right), South (Down), West (Left).",
                    "Apply each 90° turn one step at a time.",
                    "Select the final direction."
                ),
                controls = "Tap the resulting direction.",
                demonstrationPrompt = "Start facing ↑ (North). Rotate 90° Clockwise.",
                demonstrationAnswer = "→ (East)",
                demonstrationExplanation = "One 90° clockwise turn from North points East.",
                guidedPracticePrompt = "Start facing → (East). Rotate 180°.",
                guidedPracticeOptions = listOf("↑ (North)", "← (West)", "↓ (South)", "→ (East)"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Remember that a 180° turn always points directly opposite, regardless of clockwise or counter-clockwise.",
                tipsAndStrategies = listOf(
                    "Cancel opposite turns (e.g., 90° CW + 90° CCW = 0° net turn).",
                    "Four 90° turns (360°) return to the starting orientation."
                )
            )
        ),
        BrainGameDefinition(
            id = "vs_mirror",
            title = "Mirror & Shape Transform",
            subtitle = "Predict horizontal and vertical mirror reflections",
            category = CognitiveCategory.VISUAL_SPATIAL,
            mechanic = BrainGameMechanic.MIRROR_TRANSFORMATION,
            tutorial = GameTutorial(
                introduction = "Mirror & Shape Transform develops spatial symmetry and coordinate reflection.",
                objective = "Predict the exact reflection of a symbol pattern or grid coordinate across a mirror axis.",
                rules = listOf(
                    "A vertical mirror flips Left <-> Right while keeping Top/Bottom unchanged.",
                    "A horizontal mirror flips Top <-> Bottom while keeping Left/Right unchanged.",
                    "Higher levels combine mirror flips with shifts."
                ),
                howToPlay = listOf(
                    "Identify whether the mirror axis is Vertical or Horizontal.",
                    "Flip only the affected axis.",
                    "Select the exact reflected result."
                ),
                controls = "Tap the correctly reflected option.",
                demonstrationPrompt = "Reflect '▲ ● ■' across a Vertical Mirror (Left <-> Right).",
                demonstrationAnswer = "■ ● ▲",
                demonstrationExplanation = "Left and right swap places while the center symbol stays in the middle.",
                guidedPracticePrompt = "Vertical mirror reflection of '1 - 2 - 3'?",
                guidedPracticeOptions = listOf("1 - 2 - 3", "3 - 2 - 1", "2 - 1 - 3", "3 - 1 - 2"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Don't flip both axes unless the prompt asks for a double reflection.",
                tipsAndStrategies = listOf(
                    "Track the leftmost element—it always lands on the far right in a vertical mirror.",
                    "Check the middle element first; in odd-length rows it stays fixed."
                )
            )
        ),

        // H. Verbal Intelligence
        BrainGameDefinition(
            id = "vi_analogy",
            title = "Verbal Analogies",
            subtitle = "Map precise semantic relationships between word pairs",
            category = CognitiveCategory.VERBAL_INTELLIGENCE,
            mechanic = BrainGameMechanic.VERBAL_ANALOGY,
            tutorial = GameTutorial(
                introduction = "Verbal Analogies strengthen relational reasoning and conceptual vocabulary.",
                objective = "Identify the relationship in the first pair (A : B) and complete the second pair (C : ?).",
                rules = listOf(
                    "Direction matters: Part:Whole is not the same as Whole:Part.",
                    "Common links include Tool:User, Cause:Effect, Synonym, Antonym, and Degree.",
                    "Choose the single best-fitting word."
                ),
                howToPlay = listOf(
                    "Build a bridging sentence: 'A is used by B'.",
                    "Plug C into the exact same sentence.",
                    "Tap the word that fits cleanly."
                ),
                controls = "Tap the word that completes the analogy.",
                demonstrationPrompt = "Doctor : Hospital :: Teacher : ?",
                demonstrationAnswer = "School",
                demonstrationExplanation = "A Doctor works in a Hospital just as a Teacher works in a School.",
                guidedPracticePrompt = "Hot : Cold :: Bright : ?",
                guidedPracticeOptions = listOf("Sunny", "Dim", "Lamp", "Warm"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Avoid words that are merely associated with the topic; match the exact relationship type.",
                tipsAndStrategies = listOf(
                    "State the relationship in one short sentence.",
                    "Verify the part of speech (noun, verb, adjective) matches."
                )
            )
        ),
        BrainGameDefinition(
            id = "vi_classification",
            title = "Verbal Classification",
            subtitle = "Spot the conceptual outlier among four related terms",
            category = CognitiveCategory.VERBAL_INTELLIGENCE,
            mechanic = BrainGameMechanic.VERBAL_CLASSIFICATION,
            tutorial = GameTutorial(
                introduction = "Verbal Classification sharpens category precision and semantic grouping.",
                objective = "Find the one word that does NOT belong to the shared category of the other three.",
                rules = listOf(
                    "Three words share a clear functional or conceptual trait.",
                    "One word breaks that shared rule.",
                    "Select the odd one out."
                ),
                howToPlay = listOf(
                    "Name the exact category linking three of the four options.",
                    "Confirm the fourth option falls outside that category.",
                    "Tap the outlier."
                ),
                controls = "Tap the word that does not belong.",
                demonstrationPrompt = "Mercury, Venus, Mars, Orion",
                demonstrationAnswer = "Orion",
                demonstrationExplanation = "Mercury, Venus, and Mars are planets; Orion is a constellation.",
                guidedPracticePrompt = "Which word does not belong: Violin, Guitar, Flute, Cello?",
                guidedPracticeOptions = listOf("Violin", "Guitar", "Flute", "Cello"),
                guidedPracticeCorrectIndex = 2,
                mistakeExplanation = "Check for deeper structural categories (string vs wind instrument), not surface word length.",
                tipsAndStrategies = listOf(
                    "Always articulate what the other 3 have in common.",
                    "Beware of subtle sub-categories in higher levels."
                )
            )
        ),

        // I. Creativity
        BrainGameDefinition(
            id = "cr_remote_assoc",
            title = "Creative Association",
            subtitle = "Find the single bridge word linking three unrelated clues",
            category = CognitiveCategory.CREATIVITY,
            mechanic = BrainGameMechanic.REMOTE_ASSOCIATION,
            tutorial = GameTutorial(
                introduction = "Creative Association trains convergent-divergent insight (inspired by Remote Associates tasks).",
                objective = "Discover the single bridge word that pairs naturally with all three given words.",
                rules = listOf(
                    "The bridge word forms a common phrase or compound with each of the 3 clues.",
                    "It may appear before or after each clue word.",
                    "Select the single valid bridge word."
                ),
                howToPlay = listOf(
                    "Test each candidate option with Clue 1, then Clue 2, then Clue 3.",
                    "A valid answer must work with ALL three clues.",
                    "Tap the winning bridge word."
                ),
                controls = "Tap the bridge word option.",
                demonstrationPrompt = "Clues: Falling — Actor — Dust",
                demonstrationAnswer = "Star",
                demonstrationExplanation = "Falling Star, Star Actor, and Stardust all form natural expressions.",
                guidedPracticePrompt = "Bridge word for: Cream — Skate — Water",
                guidedPracticeOptions = listOf("Ice", "Sun", "Paper", "Glass"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Don't stop when a word fits only two clues—verify all three.",
                tipsAndStrategies = listOf(
                    "Try placing the candidate both before and after each clue.",
                    "Start from the most specific clue word first."
                )
            )
        ),

        // J. Planning & Executive Functions
        BrainGameDefinition(
            id = "pe_constraint_plan",
            title = "Strategic Constraint Planner",
            subtitle = "Choose the optimal action under strict time and resource limits",
            category = CognitiveCategory.PLANNING_EXECUTIVE,
            mechanic = BrainGameMechanic.CONSTRAINT_PLANNING,
            tutorial = GameTutorial(
                introduction = "Strategic Constraint Planner exercises executive prioritization and trade-off analysis.",
                objective = "Evaluate time, budget, and dependency constraints to choose the single optimal plan.",
                rules = listOf(
                    "Every scenario defines a hard limit (time, energy, or budget).",
                    "Invalid options exceed the limit or miss a required dependency.",
                    "Pick the plan that maximizes value without breaking constraints."
                ),
                howToPlay = listOf(
                    "Check the hard constraint first to eliminate infeasible choices.",
                    "Compare total value among the remaining valid plans.",
                    "Tap the optimal strategy."
                ),
                controls = "Tap the optimal strategic choice.",
                demonstrationPrompt = "Budget: 60 min. Task A (30m, 50pts), B (30m, 45pts), C (50m, 80pts).",
                demonstrationAnswer = "Do Task A + Task B (95 pts in 60m)",
                demonstrationExplanation = "A + B fits within 60 minutes and yields 95 points, beating C's 80 points.",
                guidedPracticePrompt = "You have 40 minutes. Pick the highest-value feasible option.",
                guidedPracticeOptions = listOf(
                    "Task X (45m, 100pts)",
                    "Task Y (20m, 40pts) + Task Z (20m, 35pts)",
                    "Task Y only (20m, 40pts)",
                    "Skip all tasks (0pts)"
                ),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Always reject options that exceed the constraint even if their points look higher.",
                tipsAndStrategies = listOf(
                    "Filter out over-budget options first.",
                    "Look at value per minute (efficiency) when comparing tight plans."
                )
            )
        ),
        BrainGameDefinition(
            id = "pe_stroop",
            title = "Impulse Control (Stroop)",
            subtitle = "Override automatic reading to report ink color accurately",
            category = CognitiveCategory.PLANNING_EXECUTIVE,
            mechanic = BrainGameMechanic.STROOP_IMPULSE_CONTROL,
            tutorial = GameTutorial(
                introduction = "Impulse Control trains inhibitory control—resisting automatic impulses under conflict.",
                objective = "Ignore the written word and tap the INK COLOR in which the word is displayed.",
                rules = listOf(
                    "A color word (e.g., RED) is printed in a conflicting ink color (e.g., BLUE).",
                    "Always select the INK COLOR, not the text meaning.",
                    "Higher levels mix reverse-rule traps where you must check the active instruction."
                ),
                howToPlay = listOf(
                    "Check whether the prompt asks for INK COLOR or WRITTEN WORD.",
                    "Squint slightly or focus on the color tone rather than reading.",
                    "Tap the matching color button."
                ),
                controls = "Tap the correct color button.",
                demonstrationPrompt = "Word 'GREEN' printed in RED ink. Prompt: Tap INK COLOR.",
                demonstrationAnswer = "RED",
                demonstrationExplanation = "Even though the text says GREEN, the visual ink color is RED.",
                guidedPracticePrompt = "If the word 'BLUE' is shown in YELLOW ink and the rule says INK COLOR, what do you tap?",
                guidedPracticeOptions = listOf("BLUE", "YELLOW", "GREEN", "RED"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Reading is automatic for the brain; pause a split second to let visual color recognition lead.",
                tipsAndStrategies = listOf(
                    "Focus on the first letter's color stroke instead of reading the whole word.",
                    "Keep a calm, deliberate cadence."
                )
            )
        ),
        // K. Extra Lumosity-Style Animated Arcade Games
        BrainGameDefinition(
            id = "arcade_train_switch",
            title = "Train Switch Express",
            subtitle = "60fps animated tracks: flip switches to route colored trains",
            category = CognitiveCategory.ATTENTION_CONCENTRATION,
            mechanic = BrainGameMechanic.ATTENTION_SWITCH,
            tutorial = GameTutorial(
                introduction = "Train Switch Express is a real-time animated multitasking game inspired by classic track-switching brain trainers.",
                objective = "Guide every colored train into its matching colored station by flipping track junctions in real time.",
                rules = listOf(
                    "Trains enter from the left tunnel and follow the lit cyan track.",
                    "Tap any glowing junction on the track or use the MAIN / UPPER / LOWER switch buttons.",
                    "Higher levels spawn faster trains and test split-second switching."
                ),
                howToPlay = listOf(
                    "Watch the incoming train's color as it leaves the tunnel.",
                    "Flip the MAIN switch (Top vs Low) before the train reaches the first junction.",
                    "Flip UPPER (Red/Blue) or LOWER (Green/Gold) before the second junction."
                ),
                controls = "Tap glowing track junctions directly or tap the MAIN, UPPER, and LOWER buttons.",
                demonstrationPrompt = "A BLUE train leaves the tunnel.",
                demonstrationAnswer = "Set MAIN = TOP, UPPER = BLUE",
                demonstrationExplanation = "Top branch leads to Red/Blue; setting UPPER down routes the train cleanly into the Blue station.",
                guidedPracticePrompt = "Where should MAIN and LOWER be set for a GOLD train?",
                guidedPracticeOptions = listOf("MAIN = LOW, LOWER = GOLD", "MAIN = TOP, UPPER = RED", "MAIN = LOW, LOWER = GREEN", "MAIN = TOP, UPPER = BLUE"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Always flip the junction BEFORE the train passes the glowing node.",
                tipsAndStrategies = listOf(
                    "Look ahead at the next train while the current train finishes its final segment.",
                    "Use the thumb buttons at the bottom for ultra-fast switching."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_speed_cards",
            title = "Speed Card Match",
            subtitle = "3D animated card-flip reflex game with fire combo streaks",
            category = CognitiveCategory.PROCESSING_SPEED,
            mechanic = BrainGameMechanic.RAPID_SYMBOL_MATCH,
            tutorial = GameTutorial(
                introduction = "Speed Card Match trains rapid visual processing and short-term symbol recall.",
                objective = "Decide as fast as possible whether the current 3D card matches the card shown immediately before it.",
                rules = listOf(
                    "Memorize the very first card shown on screen.",
                    "For every new card that flips in, tap MATCH if identical or NO MATCH if different.",
                    "Consecutive correct hits build a fire combo multiplier."
                ),
                howToPlay = listOf(
                    "Lock onto the symbol and color of the first card.",
                    "As soon as the next card flips, compare it to the previous card.",
                    "Tap MATCH or NO MATCH quickly."
                ),
                controls = "Tap the green MATCH button or red NO MATCH button.",
                demonstrationPrompt = "Previous card: ★ STAR -> New card: ★ STAR",
                demonstrationAnswer = "MATCH",
                demonstrationExplanation = "Both cards show the exact same ★ STAR symbol.",
                guidedPracticePrompt = "Previous card: ◆ DIAMOND -> New card: ▲ PRISM",
                guidedPracticeOptions = listOf("MATCH", "NO MATCH"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Always compare against the immediately preceding card, not two cards ago.",
                tipsAndStrategies = listOf(
                    "Say the card's shape name silently ('Star', 'Orb', 'Hex') to lock it in.",
                    "Keep a smooth rhythm to maintain your combo streak."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_bubble_math",
            title = "Bubble Math Rush",
            subtitle = "Pop falling neon math orbs before they splash into the water",
            category = CognitiveCategory.MATHEMATICAL_REASONING,
            mechanic = BrainGameMechanic.MENTAL_ARITHMETIC,
            tutorial = GameTutorial(
                introduction = "Bubble Math Rush combines mental arithmetic with live arcade reflex pressure.",
                objective = "Solve the equation inside the falling neon orb and tap the matching answer bubble before it hits the water.",
                rules = listOf(
                    "Each wave drops a glowing equation orb toward the water line.",
                    "Faster pops award higher speed bonuses and grow your streak.",
                    "Higher levels introduce multiplication and faster drop speeds."
                ),
                howToPlay = listOf(
                    "Read the equation as soon as the orb appears at the top.",
                    "Compute the result mentally.",
                    "Tap the matching answer bubble below."
                ),
                controls = "Tap one of the four neon answer bubbles.",
                demonstrationPrompt = "Falling orb: 14 + 9",
                demonstrationAnswer = "23",
                demonstrationExplanation = "14 + 9 = 23; tapping 23 pops the orb immediately.",
                guidedPracticePrompt = "Falling orb: 7 × 6",
                guidedPracticeOptions = listOf("36", "42", "48", "54"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Double-check the operator (+, −, ×) before tapping.",
                tipsAndStrategies = listOf(
                    "Check the last digit (units digit) to spot the right bubble fast.",
                    "Stay calm—speed bonus rewards accuracy plus steady pace."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_card_pairs",
            title = "Flip Pair Memory",
            subtitle = "3D card-flip concentration grid: uncover matching cosmic pairs",
            category = CognitiveCategory.WORKING_MEMORY,
            mechanic = BrainGameMechanic.VISUAL_GRID_MEMORY,
            tutorial = GameTutorial(
                introduction = "Flip Pair Memory trains visual-spatial working memory through 3D card matching.",
                objective = "Flip two cosmic cards at a time and match every symbol pair in as few moves as possible.",
                rules = listOf(
                    "Tap any face-down card to flip it in 3D.",
                    "If two flipped cards match, they lock face-up and extend your streak.",
                    "Higher levels expand the board from 12 cards to 16 cards."
                ),
                howToPlay = listOf(
                    "Start by exploring adjacent rows to map symbols.",
                    "Remember the position of every symbol you uncover.",
                    "Chain consecutive matches for bonus streak points."
                ),
                controls = "Tap any cosmic card tile to flip it.",
                demonstrationPrompt = "Top-left shows ★ and bottom-right shows ★.",
                demonstrationAnswer = "Tap both to lock the ★ pair!",
                demonstrationExplanation = "Matching symbols lock face-up with a green glow and boost your streak.",
                guidedPracticePrompt = "What happens when two flipped cards do NOT match?",
                guidedPracticeOptions = listOf("They flip back face-down", "Game ends immediately", "Board resets completely", "Cards disappear"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Mismatched cards flip back face-down after a brief pause so you can memorize their positions.",
                tipsAndStrategies = listOf(
                    "Say the symbol and position mentally (e.g., 'Star top-left').",
                    "Clear corners first to keep the remaining grid easy to track."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_lost_migration",
            title = "Sky Flock Focus",
            subtitle = "Animated flying birds: track only the golden center bird's direction",
            category = CognitiveCategory.ATTENTION_CONCENTRATION,
            mechanic = BrainGameMechanic.ATTENTION_SWITCH,
            tutorial = GameTutorial(
                introduction = "Sky Flock Focus trains selective attention against visual distractors (inspired by Lost in Migration).",
                objective = "Ignore the outer blue birds and tap the arrow matching the GOLDEN center bird.",
                rules = listOf(
                    "Five animated birds appear in a cross formation.",
                    "Outer blue birds often point in a conflicting direction to trick your eye.",
                    "Only the golden center bird determines the correct arrow."
                ),
                howToPlay = listOf(
                    "Lock your eyes onto the golden bird in the center of the flock.",
                    "Tap UP, DOWN, LEFT, or RIGHT on the directional pad.",
                    "Keep consecutive hits going for fire streak bonuses."
                ),
                controls = "Tap the ▲, ▼, ◀, or ▶ directional pad buttons.",
                demonstrationPrompt = "Outer birds point LEFT, golden center bird points UP.",
                demonstrationAnswer = "Tap ▲ (UP)",
                demonstrationExplanation = "Always follow the golden center bird and ignore the surrounding flock.",
                guidedPracticePrompt = "Which bird's direction matters in Sky Flock Focus?",
                guidedPracticeOptions = listOf("The golden center bird", "The top blue bird", "The leftmost bird", "Any bird"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Peripheral motion pulls your eyes toward the outer birds; focus strictly on the golden glow.",
                tipsAndStrategies = listOf(
                    "Soften your focus slightly so the golden color stands out instantly.",
                    "Maintain a steady tapping rhythm rather than rushing blindly."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_color_match",
            title = "Color Surge Reflex",
            subtitle = "Dual-card Stroop arcade: match left word meaning with right ink color",
            category = CognitiveCategory.PLANNING_EXECUTIVE,
            mechanic = BrainGameMechanic.STROOP_IMPULSE_CONTROL,
            tutorial = GameTutorial(
                introduction = "Color Surge Reflex sharpens inhibitory control under rapid visual conflict.",
                objective = "Check if the MEANING on the left card matches the INK COLOR on the right card.",
                rules = listOf(
                    "Read the word on the LEFT card (Meaning).",
                    "Look ONLY at the ink color (not the text) on the RIGHT card.",
                    "Tap MATCH if they are the same color, or NO MATCH if different."
                ),
                howToPlay = listOf(
                    "Read left card first (e.g., BLUE).",
                    "Check right card's color tone (e.g., word 'RED' printed in BLUE ink).",
                    "Tap MATCH because BLUE meaning == BLUE ink!"
                ),
                controls = "Tap green MATCH or red NO MATCH.",
                demonstrationPrompt = "Left: 'GREEN' | Right: 'RED' in GREEN ink",
                demonstrationAnswer = "MATCH",
                demonstrationExplanation = "Left meaning is GREEN and right ink color is GREEN, so they match.",
                guidedPracticePrompt = "Left: 'RED' | Right: 'RED' printed in BLUE ink. Match or No Match?",
                guidedPracticeOptions = listOf("MATCH", "NO MATCH"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Don't read the word on the right card—check only its visual ink color!",
                tipsAndStrategies = listOf(
                    "Glance at the right card's color glow without reading its letters.",
                    "Pause a split second if both cards show the same word in different ink."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_number_orbit",
            title = "Orbit Number Tap",
            subtitle = "Floating neon orbs: tap numbers in ascending order 1 → 2 → 3 fast",
            category = CognitiveCategory.PROCESSING_SPEED,
            mechanic = BrainGameMechanic.VISUAL_SEARCH_GRID,
            tutorial = GameTutorial(
                introduction = "Orbit Number Tap boosts visual scanning speed and sequential tracking.",
                objective = "Tap the gently floating neon orbs in exact ascending order from 1 up to the final number.",
                rules = listOf(
                    "Orbs float smoothly across the starry space canvas.",
                    "You must tap 1, then 2, then 3, and so on without skipping.",
                    "Higher levels spawn more floating orbs across the screen."
                ),
                howToPlay = listOf(
                    "Locate 1 and 2 together before your first tap.",
                    "While tapping the current orb, scan ahead for the next number.",
                    "Pop every orb cleanly to maximize your score."
                ),
                controls = "Tap directly on the floating numbered orbs.",
                demonstrationPrompt = "Orbs visible: 3, 1, 4, 2",
                demonstrationAnswer = "Tap 1 → 2 → 3 → 4",
                demonstrationExplanation = "Ascending order pops each orb cleanly with full points.",
                guidedPracticePrompt = "After popping orb 4, which orb must you tap next?",
                guidedPracticeOptions = listOf("3", "5", "6", "1"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Tapping out of order deducts points; check the NEXT badge at the top if you lose track.",
                tipsAndStrategies = listOf(
                    "Use peripheral vision to spot the next 2 numbers ahead.",
                    "Keep your eyes near the center of the board to reduce eye travel."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_simon_pulse",
            title = "Simon Neon Pulse",
            subtitle = "Glowing 4-pad memory arcade: watch neon pulses and repeat the exact sequence",
            category = CognitiveCategory.WORKING_MEMORY,
            mechanic = BrainGameMechanic.MEMORY_SEQUENCE,
            tutorial = GameTutorial(
                introduction = "Simon Neon Pulse trains auditory-visual working memory through glowing color sequences.",
                objective = "Watch the illuminated neon pads carefully and tap them back in exact order.",
                rules = listOf(
                    "Each round adds one more pulse to the glowing neon sequence.",
                    "Wait until the banner says 'Your turn!' before tapping.",
                    "Higher levels start with longer sequences."
                ),
                howToPlay = listOf(
                    "Focus on both pad color and position as each pad lights up.",
                    "Repeat the sequence mentally in chunks of 2–3 pads.",
                    "Tap each pad cleanly to build bonus points."
                ),
                controls = "Tap the 4 glowing neon pads in sequence.",
                demonstrationPrompt = "Sequence flashed: Blue → Emerald → Amber",
                demonstrationAnswer = "Tap Blue, then Emerald, then Amber",
                demonstrationExplanation = "Matching the exact order completes the round with full score.",
                guidedPracticePrompt = "If the pads flash Magenta → Blue → Magenta, which pad do you tap second?",
                guidedPracticeOptions = listOf("Magenta", "Blue", "Amber", "Emerald"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Tapping out of order ends the current round; group pulses into pairs to remember easily.",
                tipsAndStrategies = listOf(
                    "Say the colors silently in rhythm as they light up.",
                    "Track spatial corners (Top-Left, Top-Right, Bottom-Left, Bottom-Right)."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_equation_blitz",
            title = "Equation Blitz",
            subtitle = "Turbo mental math arcade with 2x/3x streak flame multipliers",
            category = CognitiveCategory.MATHEMATICAL_REASONING,
            mechanic = BrainGameMechanic.MENTAL_ARITHMETIC,
            tutorial = GameTutorial(
                introduction = "Equation Blitz sharpens rapid mental calculation and numerical agility under speed.",
                objective = "Solve 12 rapid-fire equations in a row while keeping your streak multiplier alive.",
                rules = listOf(
                    "Tap the correct answer out of 4 choices as fast as you can.",
                    "3+ correct in a row activates 2x points; 6+ activates 3x points.",
                    "Higher levels introduce larger numbers and tougher multiplication."
                ),
                howToPlay = listOf(
                    "Check the operator (+, −, ×) first before computing.",
                    "Use quick mental rounding for fast addition/subtraction.",
                    "Protect your streak to triple your score."
                ),
                controls = "Tap one of the 4 large answer pads.",
                demonstrationPrompt = "14 × 6 = ?",
                demonstrationAnswer = "84",
                demonstrationExplanation = "10×6 = 60 and 4×6 = 24; 60 + 24 = 84.",
                guidedPracticePrompt = "What is 28 + 17?",
                guidedPracticeOptions = listOf("43", "45", "47", "35"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Add tens first (20+10=30), then ones (8+7=15), then combine (45).",
                tipsAndStrategies = listOf(
                    "Check the last digit first to eliminate wrong choices instantly.",
                    "Stay steady—accuracy keeps your 3x streak multiplier active."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_nback_pro",
            title = "Dual N-Back Pro",
            subtitle = "Scientific IQ trainer: match 3x3 grid position and letter N steps back",
            category = CognitiveCategory.ATTENTION_CONCENTRATION,
            mechanic = BrainGameMechanic.ATTENTION_SWITCH,
            tutorial = GameTutorial(
                introduction = "Dual N-Back is one of the most researched cognitive tasks for boosting fluid intelligence and focus.",
                objective = "Track both the glowing 3x3 tile position AND the displayed letter from N steps earlier.",
                rules = listOf(
                    "Tap POSITION MATCH if the current glowing square is the same as N steps ago.",
                    "Tap LETTER MATCH if the current letter matches the letter from N steps ago.",
                    "If both match, tap both buttons before the next tile appears!"
                ),
                howToPlay = listOf(
                    "Memorize the first step(s) carefully.",
                    "Compare each new tile/letter with the one from N turns earlier.",
                    "Avoid tapping if neither position nor letter matches."
                ),
                controls = "Tap POSITION MATCH and/or LETTER MATCH.",
                demonstrationPrompt = "1-Back: Step 1 = Top-Left 'K' → Step 2 = Top-Left 'R'",
                demonstrationAnswer = "Tap POSITION MATCH",
                demonstrationExplanation = "The square stayed Top-Left, while the letter changed from K to R.",
                guidedPracticePrompt = "In 1-Back, Step 1 is Center 'M' and Step 2 is Bottom-Right 'M'. Which button should you tap?",
                guidedPracticeOptions = listOf("POSITION MATCH", "LETTER MATCH", "Neither", "Pause"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "Only the letter 'M' repeated; the grid position moved from Center to Bottom-Right.",
                tipsAndStrategies = listOf(
                    "Rehearse the last position and letter silently as a pair (e.g., 'Top-Left K').",
                    "Stay relaxed and let your working memory refresh smoothly on each beat."
                )
            )
        ),
        BrainGameDefinition(
            id = "arcade_knight_path",
            title = "Chess Knight Path",
            subtitle = "5x5 interactive chessboard: route ♞ in L-shapes to capture ♛",
            category = CognitiveCategory.VISUAL_SPATIAL,
            mechanic = BrainGameMechanic.MENTAL_ROTATION,
            tutorial = GameTutorial(
                introduction = "Chess Knight Path trains spatial foresight and multi-step path planning.",
                objective = "Move the Knight (♞) in legal chess L-shapes to land on the Golden Crown (♛).",
                rules = listOf("Knights move 2 squares in one direction + 1 square perpendicular.", "Green dots highlight your legal moves.", "Beat par moves for maximum bonus score."),
                howToPlay = listOf("Spot the crown location first.", "Visualize 2 moves ahead.", "Tap any green highlighted square to jump."),
                controls = "Tap highlighted legal squares on the 5x5 board.",
                demonstrationPrompt = "Knight at (0,0), Crown at (2,1)",
                demonstrationAnswer = "Jump straight to (2,1) in 1 move",
                demonstrationExplanation = "2 down + 1 right is a classic Knight L-move.",
                guidedPracticePrompt = "How many total squares does a Knight step in an L-move (2+1)?",
                guidedPracticeOptions = listOf("2", "3", "4", "5"),
                guidedPracticeCorrectIndex = 1,
                mistakeExplanation = "A Knight moves 2 squares along one axis and 1 square perpendicular.",
                tipsAndStrategies = listOf("Avoid corner traps where a knight has only 2 moves.", "Work backward from the crown to spot the winning hop.")
            )
        ),
        BrainGameDefinition(
            id = "arcade_memory_palace",
            title = "Memory Palace: Face-Name",
            subtitle = "Real-life associative memory: link names, professions & cities",
            category = CognitiveCategory.WORKING_MEMORY,
            mechanic = BrainGameMechanic.MEMORY_SEQUENCE,
            tutorial = GameTutorial(
                introduction = "Memory Palace trains real-world name and detail recall using vivid associations.",
                objective = "Memorize 4 people's Name, Profession, and City in 8 seconds, then answer recall prompts.",
                rules = listOf("Study all 4 persona cards before the timer ends.", "Recall exact professions and cities accurately.", "Every right recall earns +90 pts."),
                howToPlay = listOf("Picture each person doing their job in their city.", "Tap 'I'm Ready!' early if you memorized fast.", "Pick the exact matching answer."),
                controls = "Tap the matching recall choice.",
                demonstrationPrompt = "Meera — Surgeon — Pune",
                demonstrationAnswer = "Recall: Meera is a Surgeon from Pune",
                demonstrationExplanation = "Visual stories stick 3x longer than plain repetition.",
                guidedPracticePrompt = "What is the best technique for Face-Name recall?",
                guidedPracticeOptions = listOf("Create a vivid mental image linking name & job", "Stare blankly", "Skip reading cities", "Guess randomly"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "Linking a vivid visual cue to each name drastically improves recall.",
                tipsAndStrategies = listOf("Group people by distinct colors shown on their avatars.", "Say 'Name-Job-City' as a quick 3-word rhythm.")
            )
        ),
        BrainGameDefinition(
            id = "arcade_raven_matrix",
            title = "Raven IQ Pattern Matrix",
            subtitle = "Pure fluid intelligence: solve 3x3 visual progression matrices",
            category = CognitiveCategory.LOGICAL_THINKING,
            mechanic = BrainGameMechanic.LOGICAL_DEDUCTION,
            tutorial = GameTutorial(
                introduction = "Raven's Progressive Matrices are the gold standard for testing pure fluid intelligence.",
                objective = "Discover the hidden visual rule across rows & columns and pick the missing 9th tile.",
                rules = listOf("Scan Row 1 and Row 2 to identify the progression rule.", "Verify the rule vertically across columns too.", "Select the exact tile that completes '?'. "),
                howToPlay = listOf("Check counts, rotations, or Latin-square uniqueness.", "Eliminate options that break either row or column rules.", "Tap the winning tile."),
                controls = "Tap 1 of 4 visual tiles below the 3x3 grid.",
                demonstrationPrompt = "Row 1: ●, ●●, ●●● | Row 3: ■, ■■, ?",
                demonstrationAnswer = "■■■",
                demonstrationExplanation = "Each row adds one matching shape per column.",
                guidedPracticePrompt = "If arrows rotate 90° clockwise (↑ → ↓), what comes after ↓?",
                guidedPracticeOptions = listOf("↑", "→", "←", "↓"),
                guidedPracticeCorrectIndex = 2,
                mistakeExplanation = "Always verify rotation direction across the first two rows.",
                tipsAndStrategies = listOf("Check count first, then shape, then rotation.", "Confirm both horizontal and vertical consistency.")
            )
        ),
        BrainGameDefinition(
            id = "arcade_multitask_dash",
            title = "Split-Screen Multitask Dash",
            subtitle = "Executive control switcher: track Number Even/Odd & Letter Vowel rules",
            category = CognitiveCategory.PLANNING_EXECUTIVE,
            mechanic = BrainGameMechanic.ATTENTION_SWITCH,
            tutorial = GameTutorial(
                introduction = "Split-Screen Multitask Dash strengthens cognitive flexibility and rapid task switching.",
                objective = "Switch instantly between the TOP Number rule (Even?) and BOTTOM Letter rule (Vowel?).",
                rules = listOf("Only the highlighted panel is active on each turn.", "TOP panel active: Tap YES if the number is EVEN.", "BOTTOM panel active: Tap YES if the letter is a VOWEL (A,E,I,O,U)."),
                howToPlay = listOf("Spot which panel glows first.", "Apply ONLY that panel's rule.", "Tap YES or NO cleanly."),
                controls = "Tap green YES or red NO.",
                demonstrationPrompt = "TOP Active: 46 → Even? YES | BOTTOM Active: K → Vowel? NO",
                demonstrationAnswer = "YES then NO",
                demonstrationExplanation = "46 is even (YES); K is a consonant (NO).",
                guidedPracticePrompt = "When the BOTTOM panel lights up with 'E', what do you tap?",
                guidedPracticeOptions = listOf("YES", "NO", "Wait", "Pause"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "'E' is a vowel (A, E, I, O, U), so the correct answer is YES.",
                tipsAndStrategies = listOf("Glance at the glowing border color: Blue = Even, Green = Vowel.", "Stay calm when panels flip back-to-back.")
            )
        ),
        BrainGameDefinition(
            id = "arcade_speed_reader",
            title = "Speed Reading Pacer (RSVP)",
            subtitle = "Train 200 → 500 WPM reading speed with single-word focus flash",
            category = CognitiveCategory.PROCESSING_SPEED,
            mechanic = BrainGameMechanic.RAPID_SYMBOL_MATCH,
            tutorial = GameTutorial(
                introduction = "Rapid Serial Visual Presentation (RSVP) eliminates eye-jump lag so your brain absorbs text faster.",
                objective = "Choose your target WPM (200–500), read the flashing passage smoothly, and pass the comprehension check.",
                rules = listOf("Set your WPM slider before tapping Start.", "Keep your eyes locked on the center focus box.", "Answer the final comprehension question accurately."),
                howToPlay = listOf("Start around 260 WPM, then push to 400+ WPM.", "Avoid whispering words silently—absorb meaning visually.", "Pass the quiz to score your full WPM points!"),
                controls = "Adjust slider, tap Start, then tap the right answer.",
                demonstrationPrompt = "300 WPM flash → Comprehension check passed",
                demonstrationAnswer = "+300 pts",
                demonstrationExplanation = "Higher WPM with accurate comprehension yields higher scores.",
                guidedPracticePrompt = "What slows down normal reading speed the most?",
                guidedPracticeOptions = listOf("Eye jumps & silent subvocalization", "Looking at the center", "Good lighting", "High focus"),
                guidedPracticeCorrectIndex = 0,
                mistakeExplanation = "RSVP eliminates eye movement so you can read much faster with clarity.",
                tipsAndStrategies = listOf("Relax your jaw to reduce inner voice subvocalization.", "Increase speed by +40 WPM each session.")
            )
        )
    )

    fun getById(id: String): BrainGameDefinition? = allGames.find { it.id == id }

    fun getByCategory(category: CognitiveCategory): List<BrainGameDefinition> =
        allGames.filter { it.category == category }
}
