package com.chooseapp.app.ui.selection

import com.chooseapp.app.ui.selection.dice.fullTurnTargets
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Zarın her zaman düz durduğunu, yani dönüşün tam turla bittiğini doğrular. */
class FullTurnTargetsTest {

    @Test
    fun `son aci her zaman tam turdur`() {
        for (steps in listOf(4, 6, 14)) {
            repeat(200) { seed ->
                val targets = fullTurnTargets(steps, Random(seed))
                assertEquals(steps, targets.size)
                assertEquals(0f, targets.last() % 360f, 0f)
                assertTrue(targets.last() > 0f)
            }
        }
    }

    @Test
    fun `aci hic geri donmez`() {
        repeat(200) { seed ->
            val targets = fullTurnTargets(14, Random(seed))
            assertTrue(targets.zipWithNext().all { (a, b) -> b > a })
        }
    }
}
