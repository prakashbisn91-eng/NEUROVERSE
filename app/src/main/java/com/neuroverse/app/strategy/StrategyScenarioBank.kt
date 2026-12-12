package com.neuroverse.app.strategy

object StrategyScenarioBank {

    val scenarios: List<StrategyScenario> = listOf(
        // ==================== 1. SECOND-ORDER CONSEQUENCE SIM ====================
        StrategyScenario(
            "so_1", "strat_second_order", "The 2-Hour Cram Trap",
            "Kal subah 9 baje tough exam hai. Abhi raat 11 baje hain aur 2 minor topics bache hain. Best strategic move?",
            listOf(
                "3 baje tak jaag kar dono minor topics rat lo",
                "Abhi 30 min quick summary dekho aur 11:30 so jao taaki kal sharp brain rahe",
                "Saari raat coffee peeke saare chapters revise karo",
                "Phone pe motivation videos dekho 1 ghanta"
            ),
            1,
            "1st-order: extra 3 hours feel productive. 2nd-order: sleep deprivation drops working memory & accuracy by 25–35% across the ENTIRE exam!",
            "Second-Order Thinking"
        ),
        StrategyScenario(
            "so_2", "strat_second_order", "The Discount War",
            "Tumhara chhota study-notes brand hai. Competitor ne price 40% gira diya. Sabse smart 2nd-order move?",
            listOf(
                "Price 50% gira do taaki usse sasta ho jao",
                "Price same rakho, par free worked-example videos & doubt-sheet add karke value 2x kar do",
                "Selling band kar do 1 mahine ke liye",
                "Ads pe saara profit kharch kar do"
            ),
            1,
            "Price war triggers a race to zero margin (2nd-order ruin). Adding high-value low-cost digital bonuses protects margin and builds loyalty.",
            "Second-Order Thinking"
        ),
        StrategyScenario(
            "so_3", "strat_second_order", "The Shortcut Bug",
            "Tum ek app bana rahe ho. Launch kal hai aur ek quick hack se bug chhup sakta hai, par code messy ho jayega. Best move?",
            listOf(
                "Hack daal do aur kabhi clean mat karo",
                "Root cause 20 min mein fix karo aur ek unit test add kar do",
                "Poora app scratch se rewrite karo aaj raat",
                "Feature hi delete kar do"
            ),
            1,
            "Unfixed hacks multiply debugging time 5x on every future update (2nd-order technical debt). A 20-min clean fix + test compounds forever.",
            "Second-Order Thinking"
        ),
        StrategyScenario(
            "so_4", "strat_second_order", "Mock Test Avoidance",
            "Mock test mein pichli baar low score aaya tha. Ab lag raha hai pehle 2 mahine sirf theory padh lete hain, phir mock denge.",
            listOf(
                "Haan, jab 100% syllabus perfect ho tabhi mock do",
                "Har week 1 timed mock do aur sirf galat questions ka error-log banao",
                "Sirf easy chapters ke mock do confidence ke liye",
                "Mock chhod kar sirf notes highlight karo"
            ),
            1,
            "1st-order: avoiding mocks feels comfortable. 2nd-order: illusion of competence + exam-day shock. Weekly error-logs convert weakness into speed.",
            "Second-Order Thinking"
        ),
        StrategyScenario(
            "so_5", "strat_second_order", "The Loud Crowd",
            "Ek naye trending career field mein sab log bina soche jump kar rahe hain, par usmein entry barrier zero hai. 2nd-order reality?",
            listOf(
                "Turant jump karo kyunki sab kar rahe hain",
                "Wait mat karo — high-barrier complementary skill build karo jahan competition kam aur demand zyada ho",
                "Kuch bhi mat sikho",
                "Sirf trend ke memes banao"
            ),
            1,
            "Zero barrier + crowd rush = rapid oversupply and falling pay (2nd-order). Pairing the trend with a hard-to-copy skill creates a moat.",
            "Second-Order Thinking"
        ),

        // ==================== 2. GAME THEORY & NASH LAB ====================
        StrategyScenario(
            "gt_1", "strat_game_theory", "Classic Prisoner's Dilemma",
            "Do players A & B hain. Dono Cooperate karein -> (3, 3). Ek Defect aur doosra Cooperate -> (5, 0). Dono Defect -> (1, 1). Single-round Nash Equilibrium kya hai?",
            listOf(
                "Dono Cooperate (3, 3)",
                "Dono Defect (1, 1)",
                "A Cooperate, B Defect (0, 5)",
                "Koi Nash Equilibrium nahi hai"
            ),
            1,
            "Single-round mein Defect strictly dominates Cooperate for both players (5>3 and 1>0), so (Defect, Defect) = (1, 1) is the unique Nash Equilibrium.",
            "Nash Equilibrium"
        ),
        StrategyScenario(
            "gt_2", "strat_game_theory", "Iterated Trust Game",
            "Agar wahi Prisoner's Dilemma 100 baar repeat ho (unknown end round), kaunsi strategy historically sabse zyada score karti hai?",
            listOf(
                "Always Defect (hamesha dhokha do)",
                "Tit-for-Tat (start nice, phir opponent ka pichla move copy karo)",
                "Random 50-50 moves",
                "Always Cooperate chahe opponent kuch bhi kare"
            ),
            1,
            "Robert Axelrod's tournament proved Tit-for-Tat dominates: it is Nice (starts cooperative), Retaliatory (punishes betrayal), Forgiving, and Clear.",
            "Repeated Games"
        ),
        StrategyScenario(
            "gt_3", "strat_game_theory", "Second-Price Sealed Auction (Vickrey)",
            "Sealed-bid auction mein highest bidder jeetega, par use SECOND-highest bid pay karni hogi. Tumhare liye item ki true value ₹500 hai. Optimal bid?",
            listOf(
                "₹350 (kam bid lagao profit ke liye)",
                "Exact ₹500 (apni true value)",
                "₹700 (overbid karo jeetne ke liye)",
                "₹100"
            ),
            1,
            "In a Vickrey (2nd-price) auction, bidding your EXACT true value is a weakly dominant strategy! Underbidding risks losing a profitable deal; overbidding risks overpaying.",
            "Mechanism Design"
        ),
        StrategyScenario(
            "gt_4", "strat_game_theory", "The Stag Hunt (Coordination)",
            "Do hunters ya toh milkar Stag pakdein (payoff 10, 10) ya akela Hare pakdein (payoff 4, 4). Agar ek Stag try kare aur doosra Hare -> (0, 4). Is game mein kitne pure Nash Equilibria hain?",
            listOf(
                "Sirf 1: (Hare, Hare)",
                "2 pure Nash Equilibria: (Stag, Stag) aur (Hare, Hare)",
                "Sirf 1: (Stag, Stag)",
                "Zero"
            ),
            1,
            "Both (Stag, Stag) and (Hare, Hare) are Nash Equilibria! Trust & credible communication shift teams from safe-low (4,4) to high-reward (10,10).",
            "Coordination Games"
        ),
        StrategyScenario(
            "gt_5", "strat_game_theory", "Pirate Gold Backward Induction",
            "2 pirates (Captain A, Crew B) ko 100 gold coins baantne hain. Captain A proposal dega; agar 50% ya zyada votes (including Captain) milein toh pass, warna Captain out. Captain ko max kitne coins milenge?",
            listOf(
                "50 coins",
                "100 coins (kyunki Captain ka khud ka vote 1/2 = 50% hai!)",
                "51 coins",
                "0 coins"
            ),
            1,
            "Backward Induction & exact rules! With 2 pirates, Captain's own vote is 1 out of 2 = 50%, so (100, 0) passes automatically! Always check exact voting thresholds.",
            "Backward Induction"
        ),

        // ==================== 3. OODA LOOP RAPID TRIAGE ====================
        StrategyScenario(
            "oo_1", "strat_ooda_triage", "Exam Hall Time Crunch",
            "15 minute bache hain, 10 questions baaki hain: 2 super-hard (5 min each) aur 8 medium/easy (1.5 min each). Sabse tez OODA move?",
            listOf(
                "Pehle 2 super-hard solve karo ego ke liye",
                "Turant 8 medium/easy bank karo, bache time mein hard try karo",
                "Har question pe 90 second spend karo order mein",
                "Panic karke random guess maar do sabpe"
            ),
            1,
            "Observe the marks-per-minute ratio! 8 medium/easy = 8x marks in 12 mins vs 2 hard = risky 2x marks in 10 mins.",
            "OODA Triage"
        ),
        StrategyScenario(
            "oo_2", "strat_ooda_triage", "Server Down During Demo",
            "Live presentation ke 5 min pehle internet band ho gaya. OODA loop ka best action?",
            listOf(
                "Router ko 5 min tak ghoorte raho aur panic karo",
                "Turant offline backup / pre-recorded video ya hotspot switch karo aur presentation smooth rakho",
                "Presentation cancel kar do",
                "Audience ko 10 min tak tech excuse do"
            ),
            1,
            "Fast Orient + Act: Never waste time arguing with reality. Switch immediately to the fallback plan and protect the mission outcome.",
            "OODA Triage"
        ),
        StrategyScenario(
            "oo_3", "strat_ooda_triage", "Signal vs Noise Alert",
            "Study session ke beech 4 cheezein aayi: (A) Instagram reel ping, (B) Kal ke exam ka syllabus update, (C) Group chat meme, (D) Battery 5% warning. Correct priority order?",
            listOf(
                "A → C → D → B",
                "D (plug charger 5s) → B (read syllabus update) → Ignore A & C",
                "B → A → C → D",
                "Sabko ek saath check karo"
            ),
            1,
            "Eliminate fatal failure first (5% battery takes 5 seconds), then high-signal info (syllabus update), and drop zero-signal noise completely.",
            "OODA Triage"
        ),
        StrategyScenario(
            "oo_4", "strat_ooda_triage", "Wrong Formula Mid-Calculation",
            "Ek 4-minute math problem mein 2.5 min baad pata chala ki shuru mein sign mistake ho gayi thi. Best OODA call?",
            listOf(
                "Ussi galat calculation ko force karke answer match karo",
                "Check karo kya sirf final sign flip se theek hoga; warna 10 sec mein skip karke next easy question pakdo",
                "5 min aur laga kar dobara scratch se karo",
                "Paper chhod do"
            ),
            1,
            "Quick damage assessment (Orient) beats sunk-cost stubbornness. Salvage if trivial; otherwise cut losses instantly.",
            "OODA Triage"
        ),
        StrategyScenario(
            "oo_5", "strat_ooda_triage", "Conflicting Advice Overload",
            "5 YouTubers 5 alag study timetables bata rahe hain. Tumhara OODA decision?",
            listOf(
                "Roz naya timetable switch karo",
                "1 simple timetable pick karo, 7 din execute karo, phir apne actual score data se adjust karo",
                "10 aur videos dekho perfect plan ke liye",
                "Koi plan mat banao"
            ),
            1,
            "Action generates real feedback; endless planning is paralysis. Run a 7-day experiment and let YOUR data orient the next loop.",
            "OODA Triage"
        ),

        // ==================== 4. INVERSION & FIRST PRINCIPLES ====================
        StrategyScenario(
            "iv_1", "strat_inversion_lab", "The Sunk Cost Cinema",
            "Tumne ₹400 ki boring movie ticket kharidi. 30 min baad pakka lag raha hai ki baaki 2 ghante torture honge. Rational choice?",
            listOf(
                "Baitho kyunki ₹400 waste ho jayenge",
                "Bahar niklo — ₹400 toh dono cases mein gaye, ab apne 2 ghante bachao!",
                "Aur ₹300 ka popcorn kharido mood theek karne ke liye",
                "Doosre show ki ticket le lo"
            ),
            1,
            "Sunk Cost Fallacy! Past money is gone regardless. Strategic decisions only compare FUTURE costs and FUTURE benefits.",
            "Sunk Cost Defense"
        ),
        StrategyScenario(
            "iv_2", "strat_inversion_lab", "Expected Value (EV) Bet",
            "Game A: 100% chance of winning ₹100. Game B: 20% chance of winning ₹1,000, 80% chance of ₹0 (cost ₹0). Agar ye game 50 baar khel sakte ho, kaunsa better hai?",
            listOf(
                "Game A (EV = ₹100)",
                "Game B (EV = 0.20 × ₹1000 = ₹200 per round — double!)",
                "Dono same hain",
                "Koi bhi nahi"
            ),
            1,
            "Over repeated trials, Expected Value rules: EV(B) = ₹200 vs EV(A) = ₹100. Over 50 rounds, Game B yields ~₹10,000 vs ₹5,000!",
            "Expected Value"
        ),
        StrategyScenario(
            "iv_3", "strat_inversion_lab", "Charlie Munger's Inversion",
            "Tum chahte ho ki agle 30 din mein tumhari focus power double ho jaye. Inversion method se sabse pehla step kya hoga?",
            listOf(
                "10 naye productivity apps install karo",
                "List banao 'Mera focus kaise 100% barbaad hota hai?' (phone bedside, notifications, no sleep) aur unhe remove karo",
                "Sirf positive quotes wall pe lagao",
                "4 ghante ka podcast suno focus ke baare mein"
            ),
            1,
            "Inversion beats addition! Removing 3 guaranteed focus killers delivers 3x faster gains than adding fancy hacks on top of bad habits.",
            "Inversion"
        ),
        StrategyScenario(
            "iv_4", "strat_inversion_lab", "Asymmetric Opportunity",
            "Option X: Ek cold email bhejna mentor ko (10 min effort, 90% ignore, 10% life-changing guidance). Option Y: 10 min social media scroll. Strategic verdict?",
            listOf(
                "Option X mat karo kyunki 90% rejection chance hai",
                "Option X HAMESHA lo — downside near-zero (10 min), upside massive (Asymmetric Bet!)",
                "Option Y safe hai kyunki koi rejection nahi",
                "100% guarantee hone par hi email bhejo"
            ),
            1,
            "Strategic winners hunt Asymmetric Bets: tiny capped downside + huge uncapped upside. A 90% rejection rate is irrelevant when 1 yes changes everything.",
            "Asymmetric Bets"
        ),
        StrategyScenario(
            "iv_5", "strat_inversion_lab", "First Principles Study",
            "Sab bol rahe hain 'Maths mushkil hai, bas 500 formulas rat lo'. First Principles se dekhne par sach kya hai?",
            listOf(
                "Sab sahi bol rahe hain, bina samjhe ratna best hai",
                "Maths 15–20 core definitions/axioms se derive hota hai; root logic samajh liya toh 500 variations khud solve ho jaati hain",
                "Maths sirf geniuses ke liye hai",
                "Sirf previous year ke answers yaad kar lo"
            ),
            1,
            "First Principles compresses huge complexity into a few fundamental truths — zero memory overload and total adaptability on unseen problems.",
            "First Principles"
        )
    )

    fun forGame(gameId: String): List<StrategyScenario> =
        scenarios.filter { it.gameId == gameId }
}
