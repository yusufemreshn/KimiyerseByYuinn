package com.chooseapp.app.domain.repository

import com.chooseapp.app.domain.model.DecisionHistoryEntry
import kotlinx.coroutines.flow.Flow

/**
 * Geçmişte alınmış kararların kaydına erişimi soyutlayan arayüz.
 * Gerekçe için bkz. [OptionListRepository] üzerindeki açıklama, aynı desen.
 */
interface HistoryRepository {

    /** En güncel [limit] adet karar kaydını, en yeniden en eskiye sıralı olarak verir. */
    fun observeRecent(limit: Int): Flow<List<DecisionHistoryEntry>>

    /** Yeni alınan bir kararı geçmişe kaydeder. */
    suspend fun record(entry: DecisionHistoryEntry)

    /** Geçmişteki tüm kayıtları siler. */
    suspend fun clearAll()
}
