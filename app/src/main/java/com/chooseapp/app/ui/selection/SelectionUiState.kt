package com.chooseapp.app.ui.selection

import com.chooseapp.app.domain.model.Option

/**
 * Seçim ekranının UI durumu. Dikkat: bu, domain'deki [com.chooseapp.app.domain.model.DecisionResult]
 * ile aynı şey değildir. `DecisionResult` "sonucun kendisi"dir (statik, tek
 * bir andaki veri); `SelectionUiState` ise ekranın o anki görsel durumunu
 * (animasyon sürüyor mu, hangi seçenekler hâlâ "hayatta", en son hangisi
 * elendi) temsil eder. Bu, `ui/` katmanına ait bir kavramdır ve `domain/`
 * içine koyulmaz (domain, animasyonun var olduğunu bile bilmez).
 *
 * `Eliminating` durumu, `GenerateEliminationSequenceUseCase`'in tek seferde
 * ürettiği tam sırayı, [SelectionViewModel] tarafından `delay()` ile adım
 * adım "oynatılırken" anlık görüntüsünü tutar.
 */
sealed interface SelectionUiState {
    /** Henüz hiçbir seçim başlatılmadı (kullanıcı mod seçim ekranında). */
    data object Idle : SelectionUiState

    /** Mod A (Anında Kazanım) tamamlandı; tek adımda doğrudan kazanan belli oldu. */
    data class InstantResult(val winner: Option) : SelectionUiState

    /**
     * Mod B (Eleme Sistemi) sürüyor.
     * @property remaining Şu ana kadar elenmemiş, hâlâ "yarışan" seçenekler.
     * @property lastEliminated En son elenen seçenek (UI'de "az önce X elendi"
     *   gibi bir animasyon/vurgu tetiklemek için); henüz hiç eleme
     *   yapılmadıysa `null`.
     * @property isRunning Eleme animasyonu aktif mi (kullanıcı bu sırada
     *   "iptal et" gibi bir aksiyon göremeyecek/gösteremeyecek şekilde UI'yi
     *   kilitlemek için kullanılabilir).
     */
    data class Eliminating(
        val remaining: List<Option>,
        val lastEliminated: Option?,
        val isRunning: Boolean,
    ) : SelectionUiState

    /** Mod B tamamlandı; tüm eleme adımları oynatıldı, tek kazanan kaldı. */
    data class Finished(val winner: Option) : SelectionUiState
}
