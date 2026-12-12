package com.neuroverse.app.strategy

enum class StrategyGameType(val label: String) {
    VISUAL("Visual Board"),
    NON_VISUAL("Pure Mind / Tactical")
}

data class StrategyGameInfo(
    val id: String,
    val title: String,
    val tag: String,
    val subtitle: String,
    val type: StrategyGameType,
    val skills: String,
    val accentHex: Long
)

data class StrategyFramework(
    val title: String,
    val tag: String,
    val summary: String,
    val howToUse: String,
    val example: String
)

data class StrategyScenario(
    val id: String,
    val gameId: String,
    val title: String,
    val situation: String,
    val options: List<String>,
    val bestIndex: Int,
    val grandmasterInsight: String,
    val frameworkTag: String
)

object StrategyCatalog {

    val allGames: List<StrategyGameInfo> = listOf(
        // 4 VISUAL STRATEGY GAMES
        StrategyGameInfo(
            id = "strat_knight_dominion",
            title = "Knight's Dominion",
            tag = "CHESS LOOKAHEAD",
            subtitle = "6×6 interactive board: route your Knight to capture all glowing gems in minimal moves while dodging hazard tiles.",
            type = StrategyGameType.VISUAL,
            skills = "Lookahead • Branching • Spatial Planning",
            accentHex = 0xFF6366F1
        ),
        StrategyGameInfo(
            id = "strat_territory_conquest",
            title = "Territory Conquest AI",
            tag = "BOARD VS AI",
            subtitle = "5×5 tactical conquest against a greedy AI: claim tiles, flip adjacent enemy sectors, and dominate the board.",
            type = StrategyGameType.VISUAL,
            skills = "Area Control • Opponent Modeling • Tempo",
            accentHex = 0xFFEC4899
        ),
        StrategyGameInfo(
            id = "strat_laser_relay",
            title = "Laser Mirror Relay",
            tag = "SYSTEMS OPTICS",
            subtitle = "5×5 neon optics grid: rotate / and \\ mirrors to guide the live laser beam around walls into the Reactor Core.",
            type = StrategyGameType.VISUAL,
            skills = "Causal Chains • Systems Thinking • Debugging",
            accentHex = 0xFF06B6D4
        ),
        StrategyGameInfo(
            id = "strat_resource_network",
            title = "Supply Network Command",
            tag = "RESOURCE ALLOC",
            subtitle = "Allocate limited energy across Shield, Reactor, Reserve & Intel nodes across 5 escalating crisis waves.",
            type = StrategyGameType.VISUAL,
            skills = "Trade-offs • Bottlenecks • Risk Buffering",
            accentHex = 0xFF10B981
        ),

        // 4 NON-VISUAL TACTICAL / MIND STRATEGY GAMES
        StrategyGameInfo(
            id = "strat_second_order",
            title = "2nd-Order Consequence Sim",
            tag = "CHESS IN LIFE",
            subtitle = "Every action has an immediate effect and a hidden ripple. Pick the move with the highest 2nd & 3rd-order payoff.",
            type = StrategyGameType.NON_VISUAL,
            skills = "Long-Termism • Ripple Effects • Foresight",
            accentHex = 0xFF8B5CF6
        ),
        StrategyGameInfo(
            id = "strat_game_theory",
            title = "Game Theory & Nash Lab",
            tag = "NASH EQUILIBRIUM",
            subtitle = "Decode Prisoner's Dilemma, Auctions, Stag Hunt & Zero-Sum payoff matrices to find dominant strategies.",
            type = StrategyGameType.NON_VISUAL,
            skills = "Incentives • Nash Equilibrium • Payoff Math",
            accentHex = 0xFFF59E0B
        ),
        StrategyGameInfo(
            id = "strat_ooda_triage",
            title = "OODA Loop Rapid Triage",
            tag = "15s CRISIS DRILL",
            subtitle = "Observe → Orient → Decide → Act under a ticking 15-second timer. Separate signal from noise fast.",
            type = StrategyGameType.NON_VISUAL,
            skills = "Speed Decisions • Prioritization • Calm Under Fire",
            accentHex = 0xFFEF4444
        ),
        StrategyGameInfo(
            id = "strat_inversion_lab",
            title = "Inversion & First Principles",
            tag = "MENTAL MODELS",
            subtitle = "Master Charlie Munger's Inversion, Expected Value (EV), Sunk Cost Elimination & Asymmetric Bets.",
            type = StrategyGameType.NON_VISUAL,
            skills = "First Principles • Expected Value • Bias Defense",
            accentHex = 0xFF14B8A6
        )
    )

    val visualGames: List<StrategyGameInfo> = allGames.filter { it.type == StrategyGameType.VISUAL }
    val nonVisualGames: List<StrategyGameInfo> = allGames.filter { it.type == StrategyGameType.NON_VISUAL }

    fun getGame(id: String): StrategyGameInfo = allGames.firstOrNull { it.id == id } ?: allGames.first()

    val frameworks: List<StrategyFramework> = listOf(
        StrategyFramework(
            title = "Second-Order Thinking",
            tag = "FORESIGHT",
            summary = "First-order thinkers ask 'What happens next?'. Strategic thinkers ask 'And then what?'.",
            howToUse = "Before any major decision, map 1st-order (10 minutes), 2nd-order (10 months), and 3rd-order (10 years) effects.",
            example = "Cramming all night boosts tomorrow's quiz (1st order) but wrecks sleep and retention for the final exam (2nd order)."
        ),
        StrategyFramework(
            title = "Inversion (Charlie Munger)",
            tag = "RISK REMOVAL",
            summary = "Instead of only asking 'How do I win?', ask 'What guarantees failure?' and ruthlessly eliminate those traps.",
            howToUse = "List top 5 ways a plan or exam prep could fail, then design automatic guardrails against each one.",
            example = "To crack a tough exam: guarantee you NEVER skip weak topics, NEVER study passively without tests, and NEVER break sleep."
        ),
        StrategyFramework(
            title = "OODA Loop (John Boyd)",
            tag = "SPEED & AGILITY",
            summary = "Observe → Orient → Decide → Act. Whoever cycles this loop faster controls any dynamic situation.",
            howToUse = "Gather raw facts (Observe), strip biases (Orient), commit to one clear move (Decide), execute & feed results back (Act).",
            example = "In a timed test, spot a 5-minute trap question in 20 seconds (Observe/Orient), skip immediately (Decide/Act), bank 3 easy questions."
        ),
        StrategyFramework(
            title = "Game Theory & Incentives",
            tag = "OPPONENT MODELING",
            summary = "Never judge people only by what they say — model their payoffs and incentives to predict their next move.",
            howToUse = "Write out both players' options and payoffs. Look for Dominant Strategies and Nash Equilibria.",
            example = "In a price war, cutting prices hurts both shops (Prisoner's Dilemma); differentiating quality creates a higher-payoff equilibrium."
        ),
        StrategyFramework(
            title = "First Principles Thinking",
            tag = "DEEP CLARITY",
            summary = "Boil any complex problem down to undeniable fundamental truths and reason upward instead of copying the crowd.",
            howToUse = "Ask 'What do we know for 100% sure is true?' and 'Which rules are just inherited assumptions?'.",
            example = "Instead of memorizing 50 math shortcuts blindly, derive them from 5 core axioms so you can solve unseen Olympiad problems."
        ),
        StrategyFramework(
            title = "Expected Value (EV) & Asymmetric Bets",
            tag = "PROBABILITY",
            summary = "Judge decisions by EV = Σ(Probability × Payoff), not by a single lucky or unlucky outcome.",
            howToUse = "Seek asymmetric bets: small capped downside, huge uncapped upside. Avoid small-gain / catastrophic-loss traps.",
            example = "Spending 2 hours learning a high-leverage skill has tiny downside (2 hours) and massive multi-year compounding upside."
        ),
        StrategyFramework(
            title = "Opportunity Cost & Bottlenecks",
            tag = "ALLOCATION",
            summary = "Saying YES to one low-value task secretly says NO to your highest-impact move.",
            howToUse = "Identify the single bottleneck limiting your score or output today and direct 80% of energy there.",
            example = "Polishing an already 95% strong chapter gives +1% gain; fixing a 30% weak core chapter gives +15% gain."
        ),
        StrategyFramework(
            title = "Pre-Mortem Analysis",
            tag = "EXECUTION",
            summary = "Imagine it is 30 days in the future and your plan completely failed. Write the story of why it failed TODAY.",
            howToUse = "Run a 5-minute pre-mortem before launching any project or study sprint to catch hidden blind spots early.",
            example = "Before starting a 60-day schedule, pre-mortem reveals 'burnout in week 2' → add a built-in Sunday recovery buffer."
        )
    )
}
