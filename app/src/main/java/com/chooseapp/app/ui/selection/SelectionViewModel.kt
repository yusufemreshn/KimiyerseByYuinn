package com.chooseapp.app.ui.selection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooseapp.app.domain.model.DecisionHistoryEntry
import com.chooseapp.app.domain.model.DecisionMode
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.repository.HistoryRepository
import com.chooseapp.app.domain.usecase.GenerateEliminationSequenceUseCase
import com.chooseapp.app.domain.usecase.PickInstantWinnerUseCase
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Seçim ekranının (Mod A / Mod B) durumunu ve iş mantığını yöneten ViewModel.
 *
 * `ViewModel` ve `viewModelScope`: Android'in Jetpack kütüphanesinden gelir.
 * `ViewModel`, Activity/ekran döndürülse bile yaşamaya devam eder (Android
 * bunu bizim için, ekran arkasında bir `ViewModelStore` ile yönetir). C#'ta
 * bunun doğrudan bir karşılığı yoktur, en yakın benzetme "Activity'nin
 * kendisinden daha uzun ömürlü, ama uygulama genelinde Singleton da olmayan"
 * bir kapsam. `viewModelScope`, bu ViewModel yok edildiğinde (ekran
 * tamamen kapatıldığında) içinde başlatılan tüm coroutine'leri otomatik
 * iptal eden bir coroutine kapsamıdır; elle "iptal et" çağırmamıza gerek yok.
 *
 * Bu sınıf, Faz 3'te tanımladığımız [com.chooseapp.app.di.ViewModelFactory]
 * ile, `AppContainer`'daki use-case/repository örnekleri constructor'a
 * enjekte edilerek oluşturulacak (Faz 5, Navigasyon/Ekranlar).
 */
class SelectionViewModel(
    private val pickInstantWinnerUseCase: PickInstantWinnerUseCase,
    private val generateEliminationSequenceUseCase: GenerateEliminationSequenceUseCase,
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    // `MutableStateFlow` sadece bu sınıfın içinde değiştirilebilir (private);
    // dışarıya sadece salt-okunur `StateFlow` görünümü (`asStateFlow()`)
    // sunulur. Bu, C#'taki "backing field + salt-okunur property" (`private
    // set`) deseniyle aynı amaca hizmet eder: dışarıdaki kod state'i
    // kazara değiştiremesin.
    private val _uiState = MutableStateFlow<SelectionUiState>(SelectionUiState.Idle)
    val uiState: StateFlow<SelectionUiState> = _uiState.asStateFlow()

    /**
     * Mod A (Anında Kazanım) başlatır. Ön koşul: [options] zaten
     * [com.chooseapp.app.domain.usecase.ValidateOptionsUseCase] ile doğrulanmış olmalı
     * (bu doğrulama [com.chooseapp.app.ui.options.OptionsViewModel] tarafında yapılır).
     */
    fun startInstant(options: List<Option>) {
        // `viewModelScope.launch`: yeni bir coroutine başlatır ve hemen geri
        // döner (fonksiyon `suspend` değildir). C#'taki `Task.Run(async () => ...)`
        // ile "ateşle ve unut" (fire-and-forget) tarzına benzer, ama
        // yapılandırılmış eşzamanlılık sayesinde ViewModel yok olunca bu
        // coroutine de otomatik iptal olur.
        viewModelScope.launch {
            val winner = pickInstantWinnerUseCase(options)
            _uiState.value = SelectionUiState.InstantResult(winner)
            recordHistory(DecisionMode.Instant, winner)
        }
    }

    // Eleme Sistemi'nin sırayla adım adım oynatılması için domain'in tek
    // seferde ürettiği tam sırayı burada tutuyoruz; bkz. `startElimination`/
    // `advanceElimination` çifti.
    private var eliminationOrder: List<Option> = emptyList()
    private var eliminationWinner: Option? = null
    private var eliminationCursor: Int = 0
    private var eliminationRemaining: List<Option> = emptyList()

    /**
     * Mod B (Eleme Sistemi) başlatır. Domain'in tek seferde ürettiği tam
     * eleme sırasını burada saklıyoruz ve ilk anlık görüntüyü (henüz kimse
     * elenmemiş) yayınlıyoruz; bir sonraki adıma ne zaman geçileceğine
     * artık bu fonksiyon karar vermiyor (eskiden `delay()` ile sabit bir
     * süre sonra otomatik ilerlerdi).
     *
     * Sıralama geçmişi: eskiden adımlar arası gecikme burada, tek bir
     * `stepDelayMillis` ile sabit sürede ilerletiliyordu (bkz.
     * CODE_EXPLANATION.md bölüm 4.4). Ama Çarkıfelek/Zar Atma gibi görsel
     * modların kendi animasyon süresi (dönüş/yuvarlanma ve "kimin elendiği"
     * açığa çıktıktan sonraki bekleme) bu sabit süreyle uyumsuz kalabiliyordu;
     * animasyon henüz bitmeden ViewModel bir sonraki adıma geçip elenen
     * kişiyi anında ele veriyordu (bkz. görev notu: "çark daha dönmeden
     * elenen belli oluyor"). Bu yüzden ilerleme artık buradan değil,
     * [advanceElimination]'ı çağıran taraftan (`SelectionScreen`'deki ilgili
     * görsel mod Composable'ı) "pull" modeliyle tetikleniyor: her mod, kendi
     * animasyonu/bekleme süresi bittiğinde `advanceElimination()`'ı çağırır.
     */
    fun startElimination(options: List<Option>) {
        viewModelScope.launch {
            val result = generateEliminationSequenceUseCase(options)
            eliminationOrder = result.eliminationOrder
            eliminationWinner = result.winner
            eliminationCursor = 0
            eliminationRemaining = options

            // Animasyonun başlangıcı: henüz kimse elenmedi, hepsi "hayatta".
            _uiState.value = SelectionUiState.Eliminating(
                remaining = eliminationRemaining,
                lastEliminated = null,
                isRunning = true,
            )
        }
    }

    /**
     * Eleme Sistemi'nde bir sonraki adıma geçer (ya da hiç adım kalmadıysa
     * `Finished`e). UI, göstermekte olduğu adımın animasyonunu/bekleme
     * süresini tamamen bitirdiğinde bunu çağırır; bkz. [startElimination]
     * üzerindeki "sıralama geçmişi" notu.
     *
     * `eliminationOrder`'ın son elemanı kazanandır (bkz. DecisionResult.kt
     * üzerindeki açıklama), bu yüzden `size - 1`. indekse kadar sadece
     * gerçekten elenecek olanlar bir "eleme" adımı olarak işlenir, o
     * indeksten sonraki çağrı doğrudan `Finished`e geçer.
     */
    fun advanceElimination() {
        val order = eliminationOrder
        if (order.isEmpty()) return

        if (eliminationCursor < order.size - 1) {
            val eliminatedOption = order[eliminationCursor]
            eliminationCursor++
            eliminationRemaining = eliminationRemaining.filterNot { it.id == eliminatedOption.id }
            _uiState.value = SelectionUiState.Eliminating(
                remaining = eliminationRemaining,
                lastEliminated = eliminatedOption,
                isRunning = true,
            )
        } else {
            val winner = eliminationWinner ?: return
            _uiState.value = SelectionUiState.Finished(winner)
            viewModelScope.launch { recordHistory(DecisionMode.Elimination, winner) }
        }
    }

    /** Ekran, kullanıcı "tekrar dene"/"yeni karar" dediğinde durumu sıfırlamak için çağırır. */
    fun reset() {
        _uiState.value = SelectionUiState.Idle
    }

    /** Alınan kararı geçmişe kaydeder; hem Anında hem Eleme modundan ortak çağrılır. */
    private suspend fun recordHistory(mode: DecisionMode, winner: Option) {
        historyRepository.record(
            DecisionHistoryEntry(
                id = UUID.randomUUID().toString(),
                sourceListId = null,
                mode = mode,
                winnerLabel = winner.label,
                occurredAt = Instant.now(),
            ),
        )
    }
}
