package com.chooseapp.app.data.mapper

import com.chooseapp.app.data.local.room.DecisionHistoryEntity
import com.chooseapp.app.domain.model.DecisionHistoryEntry
import com.chooseapp.app.domain.model.DecisionMode
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class DecisionHistoryMappersTest {

    @Test
    fun `entity to domain ve geri donusum bilgi kaybetmez (round-trip)`() {
        val original = DecisionHistoryEntry(
            id = "hist-1",
            sourceListId = "list-1",
            mode = DecisionMode.Elimination,
            winnerLabel = "Pizza",
            occurredAt = Instant.ofEpochMilli(5_000L),
        )

        val roundTripped = original.toEntity().toDomain()

        assertEquals(original, roundTripped)
    }

    @Test
    fun `instant mod dogru metne cevrilir`() {
        val entry = DecisionHistoryEntry(
            id = "hist-2",
            sourceListId = null,
            mode = DecisionMode.Instant,
            winnerLabel = "Burger",
            occurredAt = Instant.ofEpochMilli(6_000L),
        )

        val entity: DecisionHistoryEntity = entry.toEntity()

        assertEquals("INSTANT", entity.mode)
        assertEquals(null, entity.sourceListId)
    }
}
