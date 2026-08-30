package com.chooseapp.app.fakes

import com.chooseapp.app.domain.model.DecisionHistoryEntry
import com.chooseapp.app.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * [HistoryRepository]'nin bellek-içi sahte (fake) implementasyonu; sadece
 * testlerde kullanılır. Gerçek bir Room veritabanı açmadan, ViewModel'lerin
 * repository'yi nasıl kullandığını test edebilmemizi sağlar.
 *
 * Bu, Faz 1'de "neden repository arayüzleri domain'de tanımlı" sorusunun
 * somut karşılığıdır: [com.chooseapp.app.ui.selection.SelectionViewModel],
 * `HistoryRepository`'nin gerçekten Room mu yoksa bu sahte sınıf mı
 * olduğunu hiç bilmez; constructor'dan hangisi verilirse onunla çalışır.
 */
class FakeHistoryRepository : HistoryRepository {

    private val entriesFlow = MutableStateFlow<List<DecisionHistoryEntry>>(emptyList())

    /** Testlerin, "kaç kayıt eklendi / hangi kayıtlar eklendi" diye doğrulaması için. */
    val recordedEntries: List<DecisionHistoryEntry> get() = entriesFlow.value

    override fun observeRecent(limit: Int): Flow<List<DecisionHistoryEntry>> =
        entriesFlow.map { it.take(limit) }

    override suspend fun record(entry: DecisionHistoryEntry) {
        entriesFlow.update { it + entry }
    }

    override suspend fun clearAll() {
        entriesFlow.update { emptyList() }
    }
}
