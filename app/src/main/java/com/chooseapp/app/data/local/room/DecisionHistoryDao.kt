package com.chooseapp.app.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DecisionHistoryDao {

    /** En güncel [limit] adet karar kaydını, en yeniden en eskiye sıralı getirir. */
    @Query("SELECT * FROM decision_history ORDER BY occurredAtEpochMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<DecisionHistoryEntity>>

    @Insert
    suspend fun insert(entry: DecisionHistoryEntity)

    /** Tablodaki TÜM kayıtları siler. */
    @Query("DELETE FROM decision_history")
    suspend fun deleteAll()
}
