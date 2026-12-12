package com.neuroverse.app.ui.strategy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.utils.SoundFxHelper
import kotlin.math.abs

// =========================================================================
// VISUAL GAME 1: KNIGHT'S DOMINION (6x6 Interactive Chess Lookahead)
// =========================================================================
@Composable
fun KnightDominionGame(onComplete: (Int) -> Unit) {
    val boardSize = 6
    var round by remember { mutableIntStateOf(1) }
    var knightPos by remember(round) { mutableStateOf(0 to 0) }
    var moves by remember(round) { mutableIntStateOf(0) }
    var captured by remember(round) { mutableStateOf(setOf<Pair<Int, Int>>()) }
    var completedAll by remember { mutableStateOf(false) }

    val targetGems = remember(round) {
        when (round) {
            1 -> setOf(2 to 1, 4 to 2, 3 to 4, 1 to 5)
            2 -> setOf(1 to 2, 3 to 1, 5 to 3, 2 to 4, 4 to 5)
            else -> setOf(2 to 1, 0 to 3, 2 to 5, 4 to 4, 5 to 2, 3 to 0)
        }
    }
    val hazards = remember(round) {
        when (round) {
            1 -> setOf(1 to 1, 2 to 3, 4 to 4)
            2 -> setOf(2 to 2, 3 to 3, 1 to 4, 4 to 1)
            else -> setOf(1 to 1, 2 to 2, 3 to 3, 4 to 2, 1 to 4)
        }
    }

    val remainingGems = targetGems - captured
    val isValidKnightMove: (Pair<Int, Int>) -> Boolean = { (r, c) ->
        val dr = abs(r - knightPos.first)
        val dc = abs(c - knightPos.second)
        ((dr == 2 && dc == 1) || (dr == 1 && dc == 2)) && (r to c) !in hazards
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stage $round / 3 • Moves: $moves", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF6366F1).copy(alpha = 0.2f)) {
                Text(
                    "Gems Left: ${remainingGems.size}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF818CF8),
                    fontSize = 12.sp
                )
            }
        }

        Text(
            "Tap any highlighted L-shape square to jump your Knight (♞). Capture all cyan Gems while avoiding red Hazard tiles!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(1.5.dp, Color(0xFF6366F1).copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until boardSize) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until boardSize) {
                            val cell = r to c
                            val isKnight = cell == knightPos
                            val isGem = cell in remainingGems
                            val isHazard = cell in hazards
                            val canMove = isValidKnightMove(cell)
                            val isDark = (r + c) % 2 == 1

                            val bg = when {
                                isKnight -> Color(0xFF6366F1)
                                isHazard -> Color(0xFF7F1D1D)
                                canMove && isGem -> Color(0xFF059669)
                                canMove -> Color(0xFF312E81)
                                isDark -> Color(0xFF1E293B)
                                else -> Color(0xFF334155)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(
                                        width = if (canMove) 2.dp else 0.5.dp,
                                        color = if (canMove) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable(enabled = canMove && !completedAll) {
                                        knightPos = cell
                                        moves++
                                        if (cell in remainingGems) {
                                            captured = captured + cell
                                            SoundFxHelper.playCorrect()
                                            if ((targetGems - captured).isEmpty()) {
                                                if (round < 3) {
                                                    round++
                                                } else {
                                                    completedAll = true
                                                    onComplete(180)
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isKnight -> Text("♞", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    isGem -> Icon(Icons.Rounded.Diamond, contentDescription = "Gem", tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                                    isHazard -> Icon(Icons.Rounded.Warning, contentDescription = "Hazard", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                                    canMove -> Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF38BDF8))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (completedAll) {
            StrategyVictoryCard(
                title = "Knight's Dominion Cleared!",
                summary = "All 3 tactical boards conquered! +180 Strategic XP awarded.",
                onReplay = {
                    round = 1
                    knightPos = 0 to 0
                    moves = 0
                    captured = emptySet()
                    completedAll = false
                }
            )
        } else {
            OutlinedButton(
                onClick = {
                    knightPos = 0 to 0
                    moves = 0
                    captured = emptySet()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset Current Stage")
            }
        }
    }
}

// =========================================================================
// VISUAL GAME 2: TERRITORY CONQUEST AI (5x5 Board vs Greedy AI)
// =========================================================================
@Composable
fun TerritoryConquestGame(onComplete: (Int) -> Unit) {
    // 0 = empty, 1 = player (indigo), 2 = AI (rose)
    var board by remember {
        mutableStateOf(
            List(25) { idx ->
                when (idx) {
                    0 -> 1
                    24 -> 2
                    else -> 0
                }
            }
        )
    }
    var gameOver by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Tap any empty square to claim it & flip adjacent enemy tiles!") }

    val playerCount = board.count { it == 1 }
    val aiCount = board.count { it == 2 }

    fun neighbors(idx: Int): List<Int> {
        val r = idx / 5
        val c = idx % 5
        val res = mutableListOf<Int>()
        if (r > 0) res.add((r - 1) * 5 + c)
        if (r < 4) res.add((r + 1) * 5 + c)
        if (c > 0) res.add(r * 5 + (c - 1))
        if (c < 4) res.add(r * 5 + (c + 1))
        return res
    }

    fun applyMove(current: List<Int>, idx: Int, owner: Int): List<Int> {
        val next = current.toMutableList()
        next[idx] = owner
        val enemy = if (owner == 1) 2 else 1
        for (n in neighbors(idx)) {
            if (next[n] == enemy) next[n] = owner
        }
        return next
    }

    fun playTurn(playerIdx: Int) {
        if (gameOver || board[playerIdx] != 0) return
        var updated = applyMove(board, playerIdx, 1)
        SoundFxHelper.playCorrect()

        val emptyLeft = updated.indices.filter { updated[it] == 0 }
        if (emptyLeft.isEmpty()) {
            board = updated
            gameOver = true
            val won = updated.count { it == 1 } >= updated.count { it == 2 }
            statusText = if (won) "Victory! You dominated the territory!" else "AI took the majority — try a stronger corner/center lock!"
            if (won) onComplete(160)
            return
        }

        // Greedy Strategic AI: picks cell that flips maximum player tiles + prefers center
        val bestAiMove = emptyLeft.maxByOrNull { cell ->
            val flips = neighbors(cell).count { updated[it] == 1 }
            val centerBonus = if (cell in listOf(12, 7, 11, 13, 17)) 1 else 0
            flips * 3 + centerBonus
        } ?: emptyLeft.first()

        updated = applyMove(updated, bestAiMove, 2)
        board = updated

        if (updated.none { it == 0 }) {
            gameOver = true
            val won = updated.count { it == 1 } >= updated.count { it == 2 }
            statusText = if (won) "Victory! You outsmarted the AI!" else "AI edged you out! Rematch and control the center cross!"
            if (won) onComplete(160)
        } else {
            statusText = "AI claimed (${bestAiMove / 5 + 1}, ${bestAiMove % 5 + 1}). Your move!"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF6366F1).copy(alpha = 0.2f)) {
                Text("YOU: $playerCount", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.ExtraBold, color = Color(0xFF818CF8))
            }
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFEC4899).copy(alpha = 0.2f)) {
                Text("AI: $aiCount", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.ExtraBold, color = Color(0xFFF472B6))
            }
        }

        Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(1.5.dp, Color(0xFFEC4899).copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until 5) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until 5) {
                            val idx = r * 5 + c
                            val owner = board[idx]
                            val bg = when (owner) {
                                1 -> Color(0xFF6366F1)
                                2 -> Color(0xFFEC4899)
                                else -> Color(0xFF1E293B)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                    .clickable(enabled = owner == 0 && !gameOver) { playTurn(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (owner) {
                                        1 -> "★"
                                        2 -> "▲"
                                        else -> ""
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (gameOver) {
            StrategyVictoryCard(
                title = if (playerCount >= aiCount) "Territory Dominated ($playerCount vs $aiCount)!" else "Match Complete ($playerCount vs $aiCount)",
                summary = if (playerCount >= aiCount) "Strategic flip control won the board! +160 XP." else "Tip: Leave traps where AI cannot double-flip your cluster.",
                onReplay = {
                    board = List(25) { if (it == 0) 1 else if (it == 24) 2 else 0 }
                    gameOver = false
                    statusText = "New match! Tap any empty tile."
                }
            )
        } else {
            OutlinedButton(
                onClick = {
                    board = List(25) { if (it == 0) 1 else if (it == 24) 2 else 0 }
                    gameOver = false
                    statusText = "Board reset. Your turn!"
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Restart Conquest")
            }
        }
    }
}

// =========================================================================
// VISUAL GAME 3: LASER MIRROR RELAY (5x5 Live Canvas Beam Optics)
// =========================================================================
@Composable
fun LaserMirrorRelayGame(onComplete: (Int) -> Unit) {
    // Cell types: 0=empty, 1='/', 2='\', 3=wall
    val initialMirrors = remember {
        mutableMapOf(
            (0 to 3) to 1, // should be '\' (2)
            (3 to 3) to 2, // should be '/' (1)
            (3 to 1) to 1, // should be '\' (2)
            (4 to 1) to 2  // target at (4,4) -> should be '\' (2) -> right!
        )
    }
    var mirrors by remember { mutableStateOf(initialMirrors.toMap()) }
    val walls = remember { setOf(1 to 1, 2 to 2, 1 to 4, 2 to 0) }
    val source = 0 to 0 // shoots RIGHT
    val target = 4 to 4
    var solved by remember { mutableStateOf(false) }

    // Trace laser path: direction 0=R, 1=D, 2=L, 3=U
    val laserResult = remember(mirrors) {
        val path = mutableListOf<Pair<Int, Int>>()
        var r = source.first
        var c = source.second
        var dir = 0 // Right
        var hitTarget = false
        val visited = mutableSetOf<Triple<Int, Int, Int>>()

        while (r in 0..4 && c in 0..4) {
            val state = Triple(r, c, dir)
            if (state in visited) break
            visited.add(state)
            path.add(r to c)
            if (r to c == target) {
                hitTarget = true
                break
            }
            if (r to c in walls) break
            when (mirrors[r to c]) {
                1 -> { // '/' mirror: R->U(3), D->L(2), L->D(1), U->R(0)
                    dir = when (dir) { 0 -> 3; 1 -> 2; 2 -> 1; else -> 0 }
                }
                2 -> { // '\' mirror: R->D(1), D->R(0), L->U(3), U->L(2)
                    dir = when (dir) { 0 -> 1; 1 -> 0; 2 -> 3; else -> 2 }
                }
            }
            when (dir) {
                0 -> c++
                1 -> r++
                2 -> c--
                3 -> r--
            }
        }
        path to hitTarget
    }

    val beamPath = laserResult.first
    val hitTarget = laserResult.second

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Tap any mirror tile (/ or \\) — or tap an empty tile to place/rotate a mirror — to route the cyan laser from S (top-left) to CORE (bottom-right)!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF020617)),
            border = BorderStroke(1.5.dp, if (hitTarget) Color(0xFF34D399) else Color(0xFF06B6D4).copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(10.dp)
            ) {
                // Grid cells
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until 5) {
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (c in 0 until 5) {
                                val cell = r to c
                                val isSrc = cell == source
                                val isTgt = cell == target
                                val isWall = cell in walls
                                val mType = mirrors[cell] ?: 0
                                val bg = when {
                                    isSrc -> Color(0xFF0284C7)
                                    isTgt -> if (hitTarget) Color(0xFF10B981) else Color(0xFF0F766E)
                                    isWall -> Color(0xFF334155)
                                    else -> Color(0xFF0F172A)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isSrc && !isTgt && !isWall && !solved) {
                                            val nextType = (mType + 1) % 3
                                            val mutable = mirrors.toMutableMap()
                                            if (nextType == 0) mutable.remove(cell) else mutable[cell] = nextType
                                            mirrors = mutable
                                            SoundFxHelper.playCorrect()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        isSrc -> Text("S →", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                        isTgt -> Text("CORE", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                        isWall -> Text("■", color = Color(0xFF94A3B8), fontSize = 16.sp)
                                        mType == 1 -> Text("／", color = Color(0xFFFBBF24), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                                        mType == 2 -> Text("＼", color = Color(0xFFFBBF24), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Live glowing laser overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (beamPath.size >= 2) {
                        val cellW = size.width / 5f
                        val cellH = size.height / 5f
                        for (i in 0 until beamPath.size - 1) {
                            val (r1, c1) = beamPath[i]
                            val (r2, c2) = beamPath[i + 1]
                            val p1 = Offset((c1 + 0.5f) * cellW, (r1 + 0.5f) * cellH)
                            val p2 = Offset((c2 + 0.5f) * cellW, (r2 + 0.5f) * cellH)
                            drawLine(
                                color = if (hitTarget) Color(0xFF34D399) else Color(0xFF38BDF8),
                                start = p1,
                                end = p2,
                                strokeWidth = 8f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        if (hitTarget && !solved) {
            Button(
                onClick = {
                    solved = true
                    onComplete(170)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Lock Beam & Claim +170 XP!", fontWeight = FontWeight.ExtraBold)
            }
        }

        if (solved) {
            StrategyVictoryCard(
                title = "Reactor Core Powered!",
                summary = "Optics causal chain solved cleanly! +170 Strategic XP awarded.",
                onReplay = {
                    mirrors = initialMirrors.toMap()
                    solved = false
                }
            )
        } else {
            OutlinedButton(
                onClick = { mirrors = initialMirrors.toMap() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset Mirrors")
            }
        }
    }
}

// =========================================================================
// VISUAL GAME 4: SUPPLY NETWORK COMMAND (Resource Allocation Simulator)
// =========================================================================
@Composable
fun ResourceNetworkGame(onComplete: (Int) -> Unit) {
    var wave by remember { mutableIntStateOf(1) }
    var hull by remember { mutableIntStateOf(100) }
    var totalOutput by remember { mutableIntStateOf(0) }
    var shieldAlloc by remember { mutableIntStateOf(4) }
    var reactorAlloc by remember { mutableIntStateOf(4) }
    var intelAlloc by remember { mutableIntStateOf(2) }
    var logText by remember { mutableStateOf("Wave 1 incoming! Allocate your 10 Energy Tokens wisely.") }
    var finished by remember { mutableStateOf(false) }

    val waveAttacks = listOf(3, 5, 4, 6, 7)
    val targetOutput = 65
    val budget = 10
    val used = shieldAlloc + reactorAlloc + intelAlloc
    val remaining = budget - used

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Wave $wave / 5", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Text("Hull: $hull% • Output: $totalOutput / $targetOutput", fontWeight = FontWeight.Bold, color = Color(0xFF10B981), fontSize = 13.sp)
        }

        LinearProgressIndicator(
            progress = { (totalOutput.toFloat() / targetOutput).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = Color(0xFF10B981)
        )

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Intel Forecast: Next wave attack strength ≈ ${if (wave <= 5) waveAttacks[wave - 1] else 0} units",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF59E0B),
                    fontSize = 13.sp
                )
                Text(logText, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Unallocated Energy: $remaining / $budget tokens",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        ResourceNodeSlider(
            name = "Shield Defense",
            desc = "Blocks incoming wave damage (1 token blocks 1 attack)",
            value = shieldAlloc,
            accent = Color(0xFF38BDF8),
            canAdd = remaining > 0,
            onDelta = { shieldAlloc = (shieldAlloc + it).coerceIn(0, 10) }
        )
        ResourceNodeSlider(
            name = "Reactor Output",
            desc = "Produces 3x Output per token (boosted by Intel)",
            value = reactorAlloc,
            accent = Color(0xFF10B981),
            canAdd = remaining > 0,
            onDelta = { reactorAlloc = (reactorAlloc + it).coerceIn(0, 10) }
        )
        ResourceNodeSlider(
            name = "Intel Multiplier",
            desc = "Adds +2 bonus output per Intel token & repairs +5% hull",
            value = intelAlloc,
            accent = Color(0xFFA855F7),
            canAdd = remaining > 0,
            onDelta = { intelAlloc = (intelAlloc + it).coerceIn(0, 10) }
        )

        if (!finished) {
            Button(
                onClick = {
                    val atk = waveAttacks[wave - 1]
                    val breach = (atk - shieldAlloc).coerceAtLeast(0)
                    val dmg = breach * 15
                    val repair = intelAlloc * 5
                    hull = (hull - dmg + repair).coerceIn(0, 100)
                    val gained = reactorAlloc * 3 + intelAlloc * 2
                    totalOutput += gained
                    SoundFxHelper.playCorrect()
                    logText = "Wave $wave survived! Gained +$gained Output, took -$dmg% damage, repaired +$repair%."
                    if (hull <= 0 || wave >= 5) {
                        finished = true
                        if (hull > 0 && totalOutput >= targetOutput) {
                            onComplete(175)
                        }
                    } else {
                        wave++
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Execute Wave $wave Allocation", fontWeight = FontWeight.ExtraBold)
            }
        } else {
            val won = hull > 0 && totalOutput >= targetOutput
            StrategyVictoryCard(
                title = if (won) "Supply Network Victory!" else "Mission Fell Short",
                summary = if (won) "Output $totalOutput/$targetOutput with $hull% hull intact! +175 XP." else "Final Output: $totalOutput/$targetOutput, Hull: $hull%. Balance Shield to exact attack size and push Reactor!",
                onReplay = {
                    wave = 1; hull = 100; totalOutput = 0
                    shieldAlloc = 4; reactorAlloc = 4; intelAlloc = 2
                    finished = false
                    logText = "New campaign! Match Shields to wave strength and maximize Reactor."
                }
            )
        }
    }
}

@Composable
private fun ResourceNodeSlider(
    name: String,
    desc: String,
    value: Int,
    accent: Color,
    canAdd: Boolean,
    onDelta: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, color = accent)
                Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (value > 0) onDelta(-1) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                }
                Text("$value", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.width(26.dp), textAlign = TextAlign.Center)
                IconButton(onClick = { if (canAdd) onDelta(1) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase")
                }
            }
        }
    }
}

@Composable
fun StrategyVictoryCard(title: String, summary: String, onReplay: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.16f)),
        border = BorderStroke(1.5.dp, Color(0xFF10B981))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(36.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text(summary, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Button(onClick = onReplay, shape = RoundedCornerShape(12.dp)) {
                Text("Play Again", fontWeight = FontWeight.Bold)
            }
        }
    }
}
