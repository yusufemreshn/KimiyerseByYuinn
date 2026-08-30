package com.chooseapp.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooseapp.app.domain.model.DecisionHistoryEntry
import com.chooseapp.app.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Geçmişte alınmış kararları listeleyen ekranın ViewModel'i. */
class HistoryViewModel(
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    /**
     * `stateIn`: bir `Flow`'u, ViewModel yaşadığı sürece "sıcak" (hot) bir
     * `StateFlow`'a çevirir. Yani `historyRepository.observeRecent(...)`
     * sadece bir kez abone olunur ve sonucu tüm abonelerle (ör. Compose
     * ekranı) paylaşılır; her Composable kendi ayrı veritabanı sorgusu açmaz.
     *
     * `SharingStarted.WhileSubscribed(5000)`: en az bir abone (ekran)
     * varken veriyi canlı tutar; son abone kaybolduktan 5 saniye sonra
     * (ör. kullanıcı ekranı hızlıca terk edip geri dönerse yeniden
     * sorgulamaya gerek kalmasın diye kısa bir "gecikmeli kapatma" ile)
     * aboneliği durdurur. Pil/kaynak tasarrufu ile "geri dönüşte anlık veri"
     * arasında yaygın kullanılan bir denge noktasıdır.
     */
    val historyState: StateFlow<List<DecisionHistoryEntry>> =
        historyRepository.observeRecent(limit = MAX_HISTORY_ITEMS)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    /** Geçmişteki tüm kayıtları siler; kullanıcı Geçmiş ekranından "Temizle"ye bastığında çağrılır. */
    fun clearHistory() {
        viewModelScope.launch { historyRepository.clearAll() }
    }

    private companion object {
        const val MAX_HISTORY_ITEMS = 50
    }
}
