package com.neuroverse.app.ui.strategy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.strategy.StrategyCatalog
import com.neuroverse.app.strategy.StrategyScenarioBank
import com.neuroverse.app.utils.SoundFxHelper
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyPlayScreen(
    gameId: String,
    onBack: () -> Unit,
    onAwardXp: (Int) -> Unit
) {
    val game = StrategyCatalog.getGame(gameId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(game.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text(
                            "${game.type.label} • ${game.tag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
        ) {
            when (gameId) {
                "strat_knight_dominion" -> KnightDominionGame(onComplete = onAwardXp)
                "strat_territory_conquest" -> TerritoryConquestGame(onComplete = onAwardXp)
                "strat_laser_relay" -> LaserMirrorRelayGame(onComplete = onAwardXp)
                "strat_resource_network" -> ResourceNetworkGame(onComplete = onAwardXp)
                else -> TacticalScenarioGame(
                    gameId = gameId,
                    isTimedOoda = gameId == "strat_ooda_triage",
                    onComplete = onAwardXp
                )
            }
        }
    }
}

@Composable
private fun TacticalScenarioGame(
    gameId: String,
    isTimedOoda: Boolean,
    onComplete: (Int) -> Unit
) {
    val scenarios = remember(gameId) { StrategyScenarioBank.forGame(gameId) }
    var idx by remember(gameId) { mutableIntStateOf(0) }
    var selected by remember(gameId, idx) { mutableStateOf<Int?>(null) }
    var correctCount by remember(gameId) { mutableIntStateOf(0) }
    var timeLeft by remember(gameId, idx) { mutableIntStateOf(15) }
    var finished by remember(gameId) { mutableStateOf(false) }

    if (isTimedOoda && !finished && selected == null) {
        LaunchedEffect(idx) {
            while (timeLeft > 0 && selected == null) {
                delay(1000)
                timeLeft--
            }
            if (timeLeft == 0 && selected == null) {
                selected = -1
                SoundFxHelper.playWrong()
            }
        }
    }

    if (finished || idx >= scenarios.size) {
        val xp = 80 + correctCount * 25
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            StrategyVictoryCard(
                title = "Tactical Drill Complete ($correctCount / ${scenarios.size})",
                summary = "Strategic accuracy: ${(correctCount * 100) / scenarios.size.coerceAtLeast(1)}%. Earned +$xp Strategic XP!",
                onReplay = {
                    idx = 0
                    selected = null
                    correctCount = 0
                    timeLeft = 15
                    finished = false
                }
            )
        }
        return
    }

    val sc = scenarios[idx]
    val answered = selected != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Scenario ${idx + 1} / ${scenarios.size}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            if (isTimedOoda) {
                Text(
                    "⏱ ${timeLeft}s",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (timeLeft <= 5) Color(0xFFEF4444) else Color(0xFFF59E0B),
                    fontSize = 15.sp
                )
            } else {
                Text("Score: $correctCount", fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
            }
        }

        LinearProgressIndicator(
            progress = { (idx + 1).toFloat() / scenarios.size.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp))
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)) {
                    Text(
                        sc.frameworkTag,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(sc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(sc.situation, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
            }
        }

        sc.options.forEachIndexed { optIdx, text ->
            val isCorrect = optIdx == sc.bestIndex
            val isPicked = selected == optIdx
            val border = when {
                !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                isCorrect -> Color(0xFF10B981)
                isPicked -> Color(0xFFEF4444)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            }
            val bg = when {
                !answered -> MaterialTheme.colorScheme.surface
                isCorrect -> Color(0xFF10B981).copy(alpha = 0.16f)
                isPicked -> Color(0xFFEF4444).copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.surface
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !answered) {
                        selected = optIdx
                        if (optIdx == sc.bestIndex) {
                            correctCount++
                            SoundFxHelper.playCorrect()
                        } else {
                            SoundFxHelper.playWrong()
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = bg),
                border = BorderStroke(if (answered && (isCorrect || isPicked)) 2.dp else 1.dp, border)
            ) {
                Text(
                    text = "${'A' + optIdx}.  $text",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (answered && isCorrect) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        if (answered) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (selected == sc.bestIndex) "Grandmaster Move ✓" else if (selected == -1) "Time Up! Optimal Move:" else "Better Strategic Move:",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected == sc.bestIndex) Color(0xFF10B981) else Color(0xFFF59E0B)
                    )
                    Text(sc.grandmasterInsight, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
                }
            }

            Button(
                onClick = {
                    if (idx + 1 < scenarios.size) {
                        idx++
                        selected = null
                        timeLeft = 15
                    } else {
                        finished = true
                        onComplete(80 + correctCount * 25)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (idx + 1 < scenarios.size) "Next Scenario →" else "Finish & Claim XP", fontWeight = FontWeight.Bold)
            }
        }
    }
}
