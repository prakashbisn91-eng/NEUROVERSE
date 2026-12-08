package com.neuroverse.app.games

import com.neuroverse.app.models.BrainGameDefinition
import com.neuroverse.app.models.BrainGameMechanic
import com.neuroverse.app.models.BrainPuzzle
import kotlin.math.abs
import kotlin.random.Random

object BrainPuzzleEngine {

    /**
     * Generates a strictly validated puzzle for any game and any level 1..1000.
     * Uses a deterministic seed when seedOverride is provided (e.g. campaign levels),
     * or randomized seed for independent practice mode.
     */
    fun generatePuzzle(
        game: BrainGameDefinition,
        level: Int,
        roundIndex: Int = 0,
        seedOverride: Long? = null
    ): BrainPuzzle {
        val clampedLevel = level.coerceIn(1, 1000)
        val params = DifficultyScaler.paramsForLevel(clampedLevel)
        val seed = seedOverride ?: ((game.id.hashCode().toLong() * 31L) + clampedLevel * 1009L + roundIndex * 97L)
        val rng = Random(seed)

        val puzzle = when (game.mechanic) {
            BrainGameMechanic.MEMORY_SEQUENCE -> buildMemorySequence(game, params, rng, reverse = false)
            BrainGameMechanic.REVERSE_MEMORY_SEQUENCE -> buildMemorySequence(game, params, rng, reverse = true)
            BrainGameMechanic.VISUAL_GRID_MEMORY -> buildVisualGridMemory(game, params, rng)
            BrainGameMechanic.NUMBER_PATTERN -> buildNumberPattern(game, params, rng)
            BrainGameMechanic.LOGICAL_DEDUCTION -> buildLogicalDeduction(game, params, rng)
            BrainGameMechanic.FACT_VS_OPINION -> buildFactVsOpinion(game, params, rng)
            BrainGameMechanic.FALLACY_DETECTOR -> buildFallacyDetector(game, params, rng)
            BrainGameMechanic.VISUAL_SEARCH_GRID -> buildVisualSearchGrid(game, params, rng)
            BrainGameMechanic.ATTENTION_SWITCH -> buildAttentionSwitch(game, params, rng)
            BrainGameMechanic.RAPID_SYMBOL_MATCH -> buildRapidSymbolMatch(game, params, rng)
            BrainGameMechanic.QUICK_COMPARISON -> buildQuickComparison(game, params, rng)
            BrainGameMechanic.MENTAL_ARITHMETIC -> buildMentalArithmetic(game, params, rng)
            BrainGameMechanic.QUANTITATIVE_ESTIMATION -> buildQuantitativeEstimation(game, params, rng)
            BrainGameMechanic.MENTAL_ROTATION -> buildMentalRotation(game, params, rng)
            BrainGameMechanic.MIRROR_TRANSFORMATION -> buildMirrorTransform(game, params, rng)
            BrainGameMechanic.VERBAL_ANALOGY -> buildVerbalAnalogy(game, params, rng)
            BrainGameMechanic.VERBAL_CLASSIFICATION -> buildVerbalClassification(game, params, rng)
            BrainGameMechanic.REMOTE_ASSOCIATION -> buildRemoteAssociation(game, params, rng)
            BrainGameMechanic.CONSTRAINT_PLANNING -> buildConstraintPlanning(game, params, rng)
            BrainGameMechanic.STROOP_IMPULSE_CONTROL -> buildStroopImpulse(game, params, rng)
        }

        require(puzzle.isValid()) {
            "Generated invalid puzzle for ${game.id} at level $clampedLevel"
        }
        return puzzle
    }

    private fun buildMemorySequence(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random,
        reverse: Boolean
    ): BrainPuzzle {
        val len = params.sequenceLength.coerceIn(3, 9)
        val useLetters = params.stageIndex >= 4
        val pool = if (useLetters) {
            listOf("2", "3", "4", "5", "6", "7", "8", "9", "A", "C", "E", "H", "K", "M", "P", "R")
        } else {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9")
        }
        val seq = List(len) { pool[rng.nextInt(pool.size)] }
        val targetSeq = if (reverse) seq.reversed() else seq
        val correctStr = targetSeq.joinToString(" - ")

        val distractors = mutableSetOf<String>()
        var guard = 0
        while (distractors.size < 3 && guard < 40) {
            guard++
            val mut = targetSeq.toMutableList()
            when (guard % 3) {
                0 -> {
                    val idx = rng.nextInt(mut.size - 1)
                    val tmp = mut[idx]
                    mut[idx] = mut[idx + 1]
                    mut[idx + 1] = tmp
                }
                1 -> {
                    val idx = rng.nextInt(mut.size)
                    mut[idx] = pool[rng.nextInt(pool.size)]
                }
                else -> {
                    mut.reverse()
                    if (mut == targetSeq && mut.size >= 2) {
                        val tmp = mut[0]; mut[0] = mut[mut.lastIndex]; mut[mut.lastIndex] = tmp
                    }
                }
            }
            val candidate = mut.joinToString(" - ")
            if (candidate != correctStr) distractors.add(candidate)
        }
        while (distractors.size < 3) {
            distractors.add(List(len) { pool[rng.nextInt(pool.size)] }.joinToString(" - "))
        }

        val options = (distractors.take(3) + correctStr).shuffled(rng)
        val correctIdx = options.indexOf(correctStr)
        val actionWord = if (reverse) "REVERSED (right-to-left)" else "EXACT forward"

        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = game.mechanic,
            prompt = "Select the $actionWord sequence you just saw:",
            subPrompt = if (reverse) "Memorize, then reverse it mentally." else "Memorize the exact order.",
            memorySequence = seq,
            memoryDisplayMillis = params.displayTimeMs,
            options = options,
            correctOptionIndex = correctIdx,
            correctAnswerText = correctStr,
            hintText = if (reverse) {
                "Focus on the last item you saw—it becomes the first item in the reversed answer."
            } else {
                "Recall the first two items you chunked together to filter out distractors."
            },
            explanation = "Original sequence was ${seq.joinToString(" - ")}. The required $actionWord sequence is $correctStr.",
            basePoints = params.basePoints
        )
    }

    private fun buildVisualGridMemory(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val totalCells = params.gridSize * params.gridSize
        val cells = (0 until totalCells).shuffled(rng).take(params.gridTargets).toSet()
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.VISUAL_GRID_MEMORY,
            prompt = "Tap the ${cells.size} tiles that lit up on the ${params.gridSize}×${params.gridSize} grid.",
            subPrompt = "Study the glowing shape before it fades.",
            memoryDisplayMillis = params.displayTimeMs,
            gridSize = params.gridSize,
            gridHighlightedCells = cells,
            correctAnswerText = "${cells.size} highlighted tiles",
            hintText = "Picture the glowing tiles as a single shape or count how many appeared in the top row.",
            explanation = "The pattern had ${cells.size} tiles on a ${params.gridSize}×${params.gridSize} grid.",
            basePoints = params.basePoints
        )
    }

    private fun buildNumberPattern(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val patternKind = when {
            params.stageIndex <= 1 -> rng.nextInt(2) // arithmetic or simple alternating
            params.stageIndex <= 3 -> rng.nextInt(4) // + second-order or geometric
            else -> rng.nextInt(5)                   // + squares/fib-like
        }

        val terms: List<Int>
        val answer: Int
        val ruleText: String

        when (patternKind) {
            0 -> {
                val start = rng.nextInt(2, 20 + params.stageIndex * 10)
                val step = rng.nextInt(3, 9 + params.stageIndex * 4)
                terms = List(5) { start + it * step }
                answer = start + 5 * step
                ruleText = "Add $step at every step."
            }
            1 -> {
                val start = rng.nextInt(4, 25)
                val stepA = rng.nextInt(2, 8 + params.stageIndex * 2)
                val stepB = rng.nextInt(1, stepA)
                val list = mutableListOf(start)
                for (i in 0 until 5) {
                    val next = if (i % 2 == 0) list.last() + stepA else list.last() - stepB
                    list.add(next)
                }
                terms = list.take(5)
                answer = list[5]
                ruleText = "Alternate +$stepA and -$stepB."
            }
            2 -> {
                val start = rng.nextInt(2, 15)
                val baseDiff = rng.nextInt(2, 6)
                val accel = rng.nextInt(2, 5)
                val list = mutableListOf(start)
                for (i in 0 until 5) {
                    list.add(list.last() + baseDiff + i * accel)
                }
                terms = list.take(5)
                answer = list[5]
                ruleText = "Differences increase by +$accel each step (+$baseDiff, +${baseDiff + accel}, ...)."
            }
            3 -> {
                val start = rng.nextInt(2, 6)
                val mult = 2
                val add = rng.nextInt(1, 5)
                val list = mutableListOf(start)
                for (i in 0 until 5) {
                    list.add(list.last() * mult + add)
                }
                terms = list.take(5)
                answer = list[5]
                ruleText = "Multiply previous term by $mult and add $add."
            }
            else -> {
                val offset = rng.nextInt(1, 12)
                val base = rng.nextInt(2, 6)
                terms = List(5) { (base + it) * (base + it) + offset }
                answer = (base + 5) * (base + 5) + offset
                ruleText = "Consecutive squares plus $offset: n² + $offset."
            }
        }

        val options = buildNumericOptions(answer, rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.NUMBER_PATTERN,
            prompt = "${terms.joinToString(", ")}, ?",
            subPrompt = "Find the next number in the sequence.",
            options = options.map { it.toString() },
            correctOptionIndex = options.indexOf(answer),
            correctAnswerText = answer.toString(),
            hintText = "Write down the gap between consecutive numbers first—check whether the gap is steady or growing.",
            explanation = "Rule: $ruleText Next term = $answer.",
            basePoints = params.basePoints
        )
    }

    private fun buildLogicalDeduction(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val names = listOf("Aarav", "Diya", "Kabir", "Meera", "Rohan", "Ananya", "Vikram", "Tara")
            .shuffled(rng)
        val n1 = names[0]; val n2 = names[1]; val n3 = names[2]; val n4 = names[3]

        return if (params.stageIndex < 2) {
            val prompt = "$n1 scored higher than $n2. $n2 scored higher than $n3. Who scored the lowest?"
            val opts = listOf(n1, n2, n3, "Cannot be determined").shuffled(rng)
            BrainPuzzle(
                id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
                gameId = game.id,
                level = params.level,
                stage = params.stage,
                mechanic = BrainGameMechanic.LOGICAL_DEDUCTION,
                prompt = prompt,
                subPrompt = "Use transitive ordering.",
                options = opts,
                correctOptionIndex = opts.indexOf(n3),
                correctAnswerText = n3,
                hintText = "Line the three people up from highest score to lowest score.",
                explanation = "Order is $n1 > $n2 > $n3, so $n3 scored the lowest.",
                basePoints = params.basePoints
            )
        } else {
            val prompt = "$n1 arrived before $n2. $n3 arrived after $n2. $n4 arrived before $n1. Who arrived second?"
            val opts = listOf(n1, n2, n3, n4).shuffled(rng)
            BrainPuzzle(
                id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
                gameId = game.id,
                level = params.level,
                stage = params.stage,
                mechanic = BrainGameMechanic.LOGICAL_DEDUCTION,
                prompt = prompt,
                subPrompt = "Trace the exact 4-person arrival sequence.",
                options = opts,
                correctOptionIndex = opts.indexOf(n1),
                correctAnswerText = n1,
                hintText = "Place $n4 relative to $n1 first, then attach $n2 and $n3 after $n1.",
                explanation = "Exact order: 1st $n4, 2nd $n1, 3rd $n2, 4th $n3. So $n1 arrived second.",
                basePoints = params.basePoints
            )
        }
    }

    private data class CriticalItem(val statement: String, val answer: String, val explanation: String)

    private val factOpinionBank = listOf(
        CriticalItem("The Earth completes one orbit around the Sun in about 365.25 days.", "Verifiable Fact", "Orbital period is scientifically measurable."),
        CriticalItem("Classical music is far more relaxing than modern pop music.", "Personal Opinion", "Relaxation preference varies by listener and cannot be proven objectively."),
        CriticalItem("Since the shop was closed at 9 AM, the owner must be on vacation.", "Unverified Assumption", "Closure at 9 AM could have many other causes besides vacation."),
        CriticalItem("India has 28 states and 8 union territories.", "Verifiable Fact", "Administrative divisions are documented in official records."),
        CriticalItem("Reading printed books is always better than reading on a screen.", "Personal Opinion", "'Always better' expresses a value judgment rather than a measurable universal law."),
        CriticalItem("He didn't reply to my message within ten minutes, so he is angry with me.", "Unverified Assumption", "A delayed reply could simply mean he was busy or away from his phone."),
        CriticalItem("A triangle's interior angles sum to 180 degrees in Euclidean geometry.", "Verifiable Fact", "This is a proven mathematical theorem."),
        CriticalItem("Morning study sessions are the smartest way for every student to learn.", "Personal Opinion", "Optimal study time depends on individual chronotype and routine."),
        CriticalItem("Because the app has a sleek logo, its security must be top-notch.", "Unverified Assumption", "Visual branding does not prove technical security.")
    )

    private fun buildFactVsOpinion(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val item = factOpinionBank[(params.level + rng.nextInt(factOpinionBank.size)) % factOpinionBank.size]
        val opts = listOf("Verifiable Fact", "Personal Opinion", "Unverified Assumption", "Direct Command")
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.FACT_VS_OPINION,
            prompt = "\"${item.statement}\"",
            subPrompt = "Classify this statement accurately.",
            options = opts,
            correctOptionIndex = opts.indexOf(item.answer),
            correctAnswerText = item.answer,
            hintText = "Ask whether independent evidence can verify the claim, or whether it jumps to an unproven conclusion.",
            explanation = item.explanation,
            basePoints = params.basePoints
        )
    }

    private val fallacyBank = listOf(
        CriticalItem("'Don't listen to Kiran's math proof—he failed a driving test last month.'", "Ad Hominem", "Attacking personal unrelated traits instead of the proof is Ad Hominem."),
        CriticalItem("'Everyone in my neighborhood uses this brand, so it must be the most reliable.'", "Bandwagon Fallacy", "Popularity alone does not prove superior quality or reliability."),
        CriticalItem("'Either you study 12 hours a day or you will fail at everything in life.'", "False Dilemma", "Presenting only two extreme options ignores many realistic middle paths."),
        CriticalItem("'If we allow one late assignment, soon nobody will ever attend school again.'", "Slippery Slope", "Assuming a small step will inevitably trigger an extreme chain reaction."),
        CriticalItem("'This book is trustworthy because the author says every word inside is true.'", "Circular Reasoning", "Using the conclusion itself as its own proof provides no independent evidence."),
        CriticalItem("'You said we should spend less on snacks, so you want everyone to starve!'", "Straw Man", "Distorting someone's moderate argument into an extreme version to attack it easily.")
    )

    private fun buildFallacyDetector(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val item = fallacyBank[(params.level + rng.nextInt(fallacyBank.size)) % fallacyBank.size]
        val allNames = fallacyBank.map { it.answer }.distinct()
        val distractors = allNames.filter { it != item.answer }.shuffled(rng).take(3)
        val opts = (distractors + item.answer).shuffled(rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.FALLACY_DETECTOR,
            prompt = item.statement,
            subPrompt = "Which logical fallacy is present here?",
            options = opts,
            correctOptionIndex = opts.indexOf(item.answer),
            correctAnswerText = item.answer,
            hintText = "Identify what the speaker uses instead of real evidence (person, crowd, extremes, or distortion).",
            explanation = item.explanation,
            basePoints = params.basePoints
        )
    }

    private fun buildVisualSearchGrid(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val pairs = listOf(
            "★" to "☆", "◆" to "◇", "▲" to "△", "●" to "○",
            "■" to "□", "♣" to "♠", "⊕" to "⊗", "⊞" to "⊟"
        )
        val (target, distractor) = pairs[(params.level + rng.nextInt(pairs.size)) % pairs.size]
        val size = params.gridSize.coerceIn(3, 6)
        val total = size * size
        val targetPos = rng.nextInt(total)
        val grid = MutableList(total) { distractor }
        grid[targetPos] = target

        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.VISUAL_SEARCH_GRID,
            prompt = "Tap the exact target symbol:  $target",
            subPrompt = "Scan the ${size}×${size} grid cleanly.",
            gridSize = size,
            gridSymbols = grid,
            gridTargetSymbol = target,
            correctOptionIndex = targetPos,
            correctAnswerText = target,
            hintText = "Scan row by row from top-left to bottom-right instead of jumping randomly.",
            explanation = "Target $target was located at row ${(targetPos / size) + 1}, column ${(targetPos % size) + 1}.",
            basePoints = params.basePoints
        )
    }

    private fun buildAttentionSwitch(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val ruleType = rng.nextInt(3)
        val number = rng.nextInt(10, 99)
        val letter = listOf('A', 'B', 'E', 'G', 'I', 'K', 'O', 'R', 'U', 'T')[rng.nextInt(10)]
        val vowels = setOf('A', 'E', 'I', 'O', 'U')

        return when (ruleType) {
            0 -> {
                val isEven = number % 2 == 0
                val opts = listOf("EVEN", "ODD")
                BrainPuzzle(
                    id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
                    gameId = game.id,
                    level = params.level,
                    stage = params.stage,
                    mechanic = BrainGameMechanic.ATTENTION_SWITCH,
                    prompt = "ACTIVE RULE: NUMBER PARITY\nStimulus: $letter — $number",
                    subPrompt = "Ignore the letter. Is the number EVEN or ODD?",
                    options = opts,
                    correctOptionIndex = if (isEven) 0 else 1,
                    correctAnswerText = if (isEven) "EVEN" else "ODD",
                    hintText = "Look only at the last digit of $number.",
                    explanation = "$number ends in ${number % 10}, so it is ${if (isEven) "EVEN" else "ODD"}.",
                    basePoints = params.basePoints
                )
            }
            1 -> {
                val isVowel = letter in vowels
                val opts = listOf("VOWEL", "CONSONANT")
                BrainPuzzle(
                    id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
                    gameId = game.id,
                    level = params.level,
                    stage = params.stage,
                    mechanic = BrainGameMechanic.ATTENTION_SWITCH,
                    prompt = "ACTIVE RULE: LETTER TYPE\nStimulus: $letter — $number",
                    subPrompt = "Ignore the number. Is the letter a VOWEL or CONSONANT?",
                    options = opts,
                    correctOptionIndex = if (isVowel) 0 else 1,
                    correctAnswerText = if (isVowel) "VOWEL" else "CONSONANT",
                    hintText = "Check whether '$letter' is one of A, E, I, O, U.",
                    explanation = "'$letter' is a ${if (isVowel) "VOWEL" else "CONSONANT"}.",
                    basePoints = params.basePoints
                )
            }
            else -> {
                val over50 = number > 50
                val opts = listOf("OVER 50", "50 OR LESS")
                BrainPuzzle(
                    id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
                    gameId = game.id,
                    level = params.level,
                    stage = params.stage,
                    mechanic = BrainGameMechanic.ATTENTION_SWITCH,
                    prompt = "ACTIVE RULE: MAGNITUDE CHECK\nStimulus: $letter — $number",
                    subPrompt = "Ignore the letter. Is the number strictly OVER 50?",
                    options = opts,
                    correctOptionIndex = if (over50) 0 else 1,
                    correctAnswerText = if (over50) "OVER 50" else "50 OR LESS",
                    hintText = "Compare the tens digit of $number against 5.",
                    explanation = "$number is ${if (over50) "greater than 50" else "50 or less"}.",
                    basePoints = params.basePoints
                )
            }
        }
    }

    private fun buildRapidSymbolMatch(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val length = (4 + params.stageIndex / 2).coerceIn(4, 7)
        val code = buildString {
            repeat(length) {
                if (it == length / 2) append('-')
                append(chars[rng.nextInt(chars.length)])
            }
        }
        val distractors = mutableSetOf<String>()
        var attempts = 0
        while (distractors.size < 3 && attempts < 40) {
            attempts++
            val arr = code.toCharArray()
            val idx = arr.indices.filter { arr[it] != '-' }.random(rng)
            val replacement = chars[rng.nextInt(chars.length)]
            if (replacement != arr[idx]) {
                arr[idx] = replacement
                distractors.add(String(arr))
            }
        }
        val opts = (distractors.take(3) + code).shuffled(rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.RAPID_SYMBOL_MATCH,
            prompt = "Target Code:  $code",
            subPrompt = "Tap the 100% identical match.",
            options = opts,
            correctOptionIndex = opts.indexOf(code),
            correctAnswerText = code,
            hintText = "Compare the last two characters first, then confirm the opening characters.",
            explanation = "Only '$code' matches every character in exact position.",
            basePoints = params.basePoints
        )
    }

    private fun buildQuickComparison(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val max = (params.maxNumber / 2).coerceIn(12, 200)
        val a1 = rng.nextInt(5, max)
        val a2 = rng.nextInt(4, max)
        val valA = a1 + a2

        val delta = listOf(-4, -2, 0, 2, 4)[rng.nextInt(5)]
        val valB = (valA + delta).coerceAtLeast(6)
        val b1 = rng.nextInt(2, valB - 2)
        val b2 = valB - b1

        val opts = listOf("A > B", "A = B", "A < B")
        val correctIdx = when {
            valA > valB -> 0
            valA == valB -> 1
            else -> 2
        }
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.QUICK_COMPARISON,
            prompt = "A = $a1 + $a2\nB = $b1 + $b2",
            subPrompt = "Which side is larger?",
            options = opts,
            correctOptionIndex = correctIdx,
            correctAnswerText = opts[correctIdx],
            hintText = "Compare the tens places first, then check the ones digits.",
            explanation = "A = $valA and B = $valB, so ${opts[correctIdx]}.",
            basePoints = params.basePoints
        )
    }

    private fun buildMentalArithmetic(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val expr: String
        val answer: Int
        when (params.stageIndex) {
            0 -> {
                val a = rng.nextInt(6, 25); val b = rng.nextInt(4, 20)
                if (rng.nextBoolean()) { expr = "$a + $b"; answer = a + b }
                else { val hi = maxOf(a, b); val lo = minOf(a, b); expr = "$hi - $lo"; answer = hi - lo }
            }
            1, 2 -> {
                val a = rng.nextInt(4, 15); val b = rng.nextInt(3, 12); val c = rng.nextInt(5, 25)
                expr = "$a × $b + $c"; answer = a * b + c
            }
            3, 4 -> {
                val a = rng.nextInt(8, 22); val b = rng.nextInt(4, 14); val c = rng.nextInt(10, 40)
                expr = "$a × $b - $c"; answer = a * b - c
            }
            else -> {
                val a = rng.nextInt(12, 35); val b = rng.nextInt(6, 18); val c = rng.nextInt(15, 65)
                expr = "($a + $b) × 4 - $c"; answer = (a + b) * 4 - c
            }
        }
        val options = buildNumericOptions(answer, rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.MENTAL_ARITHMETIC,
            prompt = "$expr = ?",
            subPrompt = "Compute accurately without a calculator.",
            options = options.map { it.toString() },
            correctOptionIndex = options.indexOf(answer),
            correctAnswerText = answer.toString(),
            hintText = "Evaluate multiplication or parentheses first, then finish the addition/subtraction.",
            explanation = "$expr = $answer.",
            basePoints = params.basePoints
        )
    }

    private fun buildQuantitativeEstimation(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val percents = listOf(10, 15, 20, 25, 30, 40, 50, 75)
        val pct = percents[rng.nextInt(percents.size)]
        val base = rng.nextInt(2, 12 + params.stageIndex * 4) * 20
        val answer = (base * pct) / 100
        val options = buildNumericOptions(answer, rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.QUANTITATIVE_ESTIMATION,
            prompt = "What is $pct% of $base?",
            subPrompt = "Use benchmark percentage mental math.",
            options = options.map { it.toString() },
            correctOptionIndex = options.indexOf(answer),
            correctAnswerText = answer.toString(),
            hintText = "Find 10% of $base first (${base / 10}), then scale up to $pct%.",
            explanation = "$pct% of $base = ($pct × $base) / 100 = $answer.",
            basePoints = params.basePoints
        )
    }

    private fun buildMentalRotation(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val dirs = listOf("↑ North", "→ East", "↓ South", "← West")
        val startIdx = rng.nextInt(4)
        val steps = if (params.stageIndex <= 2) 1 else 2
        var cur = startIdx
        val moveDesc = mutableListOf<String>()
        repeat(steps) {
            val cw = rng.nextBoolean()
            val quarterTurns = if (rng.nextBoolean()) 1 else 2
            val deg = quarterTurns * 90
            cur = if (cw) (cur + quarterTurns) % 4 else (cur - quarterTurns + 4) % 4
            moveDesc.add("${deg}° ${if (cw) "Clockwise" else "Counter-Clockwise"}")
        }
        val answer = dirs[cur]
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.MENTAL_ROTATION,
            prompt = "Start facing ${dirs[startIdx]}.\nApply: ${moveDesc.joinToString(" then ")}.",
            subPrompt = "Which direction do you face now?",
            options = dirs,
            correctOptionIndex = cur,
            correctAnswerText = answer,
            hintText = "Picture a clock face: North=12, East=3, South=6, West=9.",
            explanation = "Starting at ${dirs[startIdx]} and applying ${moveDesc.joinToString(", ")} ends at $answer.",
            basePoints = params.basePoints
        )
    }

    private fun buildMirrorTransform(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val symbols = listOf("▲", "●", "■", "◆", "★", "✚")
        val len = (3 + params.stageIndex / 3).coerceIn(3, 5)
        val seq = List(len) { symbols[rng.nextInt(symbols.size)] }
        val reflected = seq.reversed().joinToString(" ")
        val distractors = mutableSetOf<String>()
        var guard = 0
        while (distractors.size < 3 && guard < 30) {
            guard++
            val candidate = seq.shuffled(rng).joinToString(" ")
            if (candidate != reflected) distractors.add(candidate)
        }
        while (distractors.size < 3) {
            distractors.add(List(len) { symbols[rng.nextInt(symbols.size)] }.joinToString(" "))
        }
        val opts = (distractors.take(3) + reflected).shuffled(rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.MIRROR_TRANSFORMATION,
            prompt = "Pattern:  ${seq.joinToString(" ")}\nMirror: Vertical (Left ↔ Right)",
            subPrompt = "Choose the exact vertical mirror reflection.",
            options = opts,
            correctOptionIndex = opts.indexOf(reflected),
            correctAnswerText = reflected,
            hintText = "The rightmost symbol becomes the leftmost symbol in a vertical mirror.",
            explanation = "Reflecting '${seq.joinToString(" ")}' left-to-right yields '$reflected'.",
            basePoints = params.basePoints
        )
    }

    private data class AnalogyItem(val prompt: String, val answer: String, val distractors: List<String>, val explanation: String)

    private val analogyBank = listOf(
        AnalogyItem("Painter : Brush :: Writer : ?", "Pen", listOf("Paper", "Library", "Chapter"), "A painter creates using a brush; a writer creates using a pen."),
        AnalogyItem("Seed : Tree :: Spark : ?", "Fire", listOf("Ash", "Water", "Smoke"), "A seed grows into a tree; a spark grows into a fire."),
        AnalogyItem("Compass : Direction :: Thermometer : ?", "Temperature", listOf("Weather", "Mercury", "Winter"), "A compass measures direction; a thermometer measures temperature."),
        AnalogyItem("Drought : Rain :: Famine : ?", "Food", listOf("Desert", "Harvest", "Soil"), "Drought is a severe lack of rain; famine is a severe lack of food."),
        AnalogyItem("Orchestra : Conductor :: Ship : ?", "Captain", listOf("Anchor", "Ocean", "Harbor"), "A conductor directs an orchestra; a captain directs a ship."),
        AnalogyItem("Opaque : Transparent :: Rigid : ?", "Flexible", listOf("Heavy", "Solid", "Fragile"), "Opaque and transparent are antonyms; rigid and flexible are antonyms.")
    )

    private fun buildVerbalAnalogy(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val item = analogyBank[(params.level + rng.nextInt(analogyBank.size)) % analogyBank.size]
        val opts = (item.distractors + item.answer).shuffled(rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.VERBAL_ANALOGY,
            prompt = item.prompt,
            subPrompt = "Match the exact semantic relationship.",
            options = opts,
            correctOptionIndex = opts.indexOf(item.answer),
            correctAnswerText = item.answer,
            hintText = "State the link between the first two words as a short sentence.",
            explanation = item.explanation,
            basePoints = params.basePoints
        )
    }

    private val classificationBank = listOf(
        AnalogyItem("Select the conceptual outlier:", "Whale", listOf("Salmon", "Tuna", "Shark"), "Salmon, Tuna, and Shark are fish; a Whale is a mammal."),
        AnalogyItem("Select the conceptual outlier:", "Kilogram", listOf("Meter", "Kilometer", "Centimeter"), "Meter, Kilometer, and Centimeter measure length; Kilogram measures mass."),
        AnalogyItem("Select the conceptual outlier:", "Brass", listOf("Iron", "Copper", "Silver"), "Iron, Copper, and Silver are pure elements; Brass is an alloy."),
        AnalogyItem("Select the conceptual outlier:", "Square", listOf("Cube", "Sphere", "Cylinder"), "Cube, Sphere, and Cylinder are 3D solids; Square is a 2D shape."),
        AnalogyItem("Select the conceptual outlier:", "Whisper", listOf("Sprint", "Jog", "Stroll"), "Sprint, Jog, and Stroll are ways of moving on foot; Whisper is vocal.")
    )

    private fun buildVerbalClassification(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val item = classificationBank[(params.level + rng.nextInt(classificationBank.size)) % classificationBank.size]
        val opts = (item.distractors + item.answer).shuffled(rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.VERBAL_CLASSIFICATION,
            prompt = item.prompt,
            subPrompt = "Find the one item that does not share the category.",
            options = opts,
            correctOptionIndex = opts.indexOf(item.answer),
            correctAnswerText = item.answer,
            hintText = "Look for the shared scientific or structural group linking three of the words.",
            explanation = item.explanation,
            basePoints = params.basePoints
        )
    }

    private val remoteAssocBank = listOf(
        AnalogyItem("Clues:  Light — House — Work", "Day", listOf("Night", "Wind", "Stone"), "Daylight, Dayhouse/Day-work, and Workday connect cleanly with 'Day'."),
        AnalogyItem("Clues:  Cottage — Swiss — Cake", "Cheese", listOf("Sugar", "Butter", "Cream"), "Cottage cheese, Swiss cheese, and Cheesecake."),
        AnalogyItem("Clues:  Fountain — Baking — Pop", "Soda", listOf("Water", "Salt", "Juice"), "Soda fountain, Baking soda, and Soda pop."),
        AnalogyItem("Clues:  River — Note — Account", "Bank", listOf("Paper", "Money", "Flow"), "Riverbank, Banknote, and Bank account."),
        AnalogyItem("Clues:  Rain — Tie — Arrow", "Bow", listOf("Cloud", "Knot", "Wind"), "Rainbow, Bowtie, and Bow and arrow.")
    )

    private fun buildRemoteAssociation(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val item = remoteAssocBank[(params.level + rng.nextInt(remoteAssocBank.size)) % remoteAssocBank.size]
        val opts = (item.distractors + item.answer).shuffled(rng)
        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.REMOTE_ASSOCIATION,
            prompt = item.prompt,
            subPrompt = "Pick the single bridge word that pairs with all three clues.",
            options = opts,
            correctOptionIndex = opts.indexOf(item.answer),
            correctAnswerText = item.answer,
            hintText = "Try placing each option either right before or right after the first clue.",
            explanation = item.explanation,
            basePoints = params.basePoints
        )
    }

    private fun buildConstraintPlanning(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val budget = 60 + params.stageIndex * 10
        val t1 = budget / 2
        val t2 = budget - t1
        val v1 = 35 + rng.nextInt(10, 25)
        val v2 = 30 + rng.nextInt(10, 25)
        val bestTotal = v1 + v2
        val singleVal = bestTotal - rng.nextInt(5, 14)
        val overTime = budget + 15
        val overVal = bestTotal + 30

        val correctOption = "Task A (${t1}m, ${v1}pts) + Task B (${t2}m, ${v2}pts)"
        val opts = listOf(
            correctOption,
            "Task C (${overTime}m, ${overVal}pts) [Over limit]",
            "Task D (${budget - 5}m, ${singleVal}pts)",
            "Task A only (${t1}m, ${v1}pts)"
        ).shuffled(rng)

        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.CONSTRAINT_PLANNING,
            prompt = "Hard Time Limit: $budget minutes.\nChoose the highest-value plan that stays within $budget minutes.",
            subPrompt = "Eliminate over-budget options first.",
            options = opts,
            correctOptionIndex = opts.indexOf(correctOption),
            correctAnswerText = correctOption,
            hintText = "Reject any plan whose total duration exceeds $budget minutes, then compare total points.",
            explanation = "Task A + Task B takes exactly ${t1 + t2}m (within $budget m) and earns $bestTotal pts, beating Task D ($singleVal pts), while Task C violates the time limit.",
            basePoints = params.basePoints
        )
    }

    private fun buildStroopImpulse(
        game: BrainGameDefinition,
        params: ScaledDifficultyParams,
        rng: Random
    ): BrainPuzzle {
        val colors = listOf("RED", "BLUE", "GREEN", "ORANGE")
        val word = colors[rng.nextInt(colors.size)]
        val ink = colors.filter { it != word }[rng.nextInt(colors.size - 1)]
        val askInk = params.stageIndex < 3 || rng.nextBoolean()
        val correct = if (askInk) ink else word
        val ruleLabel = if (askInk) "Tap the INK COLOR (ignore the word!)" else "Tap the WRITTEN WORD (ignore the ink!)"

        return BrainPuzzle(
            id = "${game.id}_${params.level}_${rng.nextInt(10000)}",
            gameId = game.id,
            level = params.level,
            stage = params.stage,
            mechanic = BrainGameMechanic.STROOP_IMPULSE_CONTROL,
            prompt = ruleLabel,
            subPrompt = "Resist automatic interference.",
            stroopWord = word,
            stroopInkColorName = ink,
            options = colors,
            correctOptionIndex = colors.indexOf(correct),
            correctAnswerText = correct,
            hintText = if (askInk) "Look at the color of the letters, not what the word spells." else "Read the letters carefully and ignore their color.",
            explanation = "The word '$word' was printed in $ink ink. Following the rule gives $correct.",
            basePoints = params.basePoints
        )
    }

    private fun buildNumericOptions(answer: Int, rng: Random): List<Int> {
        val set = mutableSetOf(answer)
        val offsets = listOf(-12, -9, -6, -4, -3, -2, -1, 1, 2, 3, 4, 6, 9, 12).shuffled(rng)
        for (off in offsets) {
            if (set.size >= 4) break
            val candidate = answer + off
            if (candidate >= 0 || answer < 0) {
                set.add(candidate)
            }
        }
        var fallback = 1
        while (set.size < 4) {
            set.add(abs(answer) + fallback * 5)
            fallback++
        }
        return set.toList().shuffled(rng)
    }
}
