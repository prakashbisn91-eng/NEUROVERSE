package com.neuroverse.app

import com.neuroverse.app.strategy.StrategyCatalog
import com.neuroverse.app.strategy.StrategyGameType
import com.neuroverse.app.strategy.StrategyScenarioBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StrategyCatalogTest {

    @Test
    fun catalogHas4VisualAnd4NonVisualGamesAnd8Frameworks() {
        assertEquals(8, StrategyCatalog.allGames.size)
        assertEquals(4, StrategyCatalog.visualGames.size)
        assertEquals(4, StrategyCatalog.nonVisualGames.size)
        assertEquals(8, StrategyCatalog.frameworks.size)
        assertTrue(StrategyCatalog.visualGames.all { it.type == StrategyGameType.VISUAL })
        assertTrue(StrategyCatalog.nonVisualGames.all { it.type == StrategyGameType.NON_VISUAL })
    }

    @Test
    fun everyNonVisualGameHasValidScenarios() {
        for (g in StrategyCatalog.nonVisualGames) {
            val list = StrategyScenarioBank.forGame(g.id)
            assertTrue("Game ${g.id} should have scenarios", list.size >= 5)
            for (sc in list) {
                assertEquals(4, sc.options.size)
                assertTrue(sc.bestIndex in 0..3)
                assertTrue(sc.grandmasterInsight.isNotBlank())
            }
        }
    }
}
