package com.chooseapp.app.data.repository

import com.chooseapp.app.data.local.room.DecisionHistoryDao
import com.chooseapp.app.data.mapper.toDomain
import com.chooseapp.app.data.mapper.toEntity
import com.chooseapp.app.domain.model.DecisionHistoryEntry
import com.chooseapp.app.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [HistoryRepository]'nin Room ile yazılmış implementasyonu; bkz. [RoomOptionListRepository] açıklaması, aynı desen. */
class RoomHistoryRepository(
    private val dao: DecisionHistoryDao,
) : HistoryRepository {

    override fun observeRecent(limit: Int): Flow<List<DecisionHistoryEntry>> =
        dao.observeRecent(limit).map { entities -> entities.map { it.toDomain() } }

    override suspend fun record(entry: DecisionHistoryEntry) {
        dao.insert(entry.toEntity())
    }

    override suspend fun clearAll() {
        dao.deleteAll()
    }
}
