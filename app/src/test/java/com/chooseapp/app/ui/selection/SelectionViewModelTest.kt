package com.chooseapp.app.ui.selection

import com.chooseapp.app.domain.model.DecisionMode
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import com.chooseapp.app.domain.usecase.GenerateEliminationSequenceUseCase
import com.chooseapp.app.domain.usecase.PickInstantWinnerUseCase
import com.chooseapp.app.fakes.FakeHistoryRepository
import com.chooseapp.app.util.MainDispatcherRule
import kotlin.random.Random
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// `runTest`/`advanceTimeBy` gibi kotlinx-coroutines-test API'leri hâlâ
// "Experimental" işaretli (kütüphane olgunlaşsa da geri uyumluluk sözü
// vermek istemiyorlar). Bu, Kotlin'in C#'ta doğrudan karşılığı olmayan
// bir "bu API'yi bilerek, riskini kabul ederek kullanıyorum" işaretidir.
@OptIn(ExperimentalCoroutinesApi::class)
class SelectionViewModelTest {

    // Bkz. MainDispatcherRule.kt; viewModelScope'un test ortamında çalışabilmesi için gerekli.
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun option(label: String) = Option(id = OptionId(label), label = label)

    @Test
    fun `aninda kazanim InstantResult state ine gecer ve gecmise kaydedilir`() = runTest {
        val options = listOf(option("A"), option("B"), option("C"))
        val fakeHistory = FakeHistoryRepository()
        val viewModel = SelectionViewModel(
            pickInstantWinnerUseCase = PickInstantWinnerUseCase(random = Random(seed = 1)),
            generateEliminationSequenceUseCase = GenerateEliminationSequenceUseCase(random = Random(seed = 1)),
            historyRepository = fakeHistory,
        )

        viewModel.startInstant(options)
        // `advanceUntilIdle()`: TestDispatcher'ın sanal zamanını, bekleyen
        // tüm coroutine işleri bitene kadar "ileri sarar". Gerçek bir
        // `delay()` varsa bile testin gerçekten o kadar süre beklemesine
        // gerek kalmaz (testler saniyeler değil, milisaniyeler sürer).
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is SelectionUiState.InstantResult)
        assertEquals(1, fakeHistory.recordedEntries.size)
        assertEquals(DecisionMode.Instant, fakeHistory.recordedEntries.first().mode)
    }

    @Test
    fun `eleme modu tum adimlari oynatip Finished ile biter`() = runTest {
        val options = (1..4).map { option("Secenek $it") }
        val fakeHistory = FakeHistoryRepository()
        val viewModel = SelectionViewModel(
            pickInstantWinnerUseCase = PickInstantWinnerUseCase(),
            generateEliminationSequenceUseCase = GenerateEliminationSequenceUseCase(random = Random(seed = 7)),
            historyRepository = fakeHistory,
        )

        // İlerleme artık ViewModel'in kendi zamanlayıcısıyla değil, çağıranın
        // (gerçek uygulamada: görsel modun animasyonu bitince) tetiklediği
        // `advanceElimination()` ile oluyor; bkz. SelectionViewModel.kt'deki
        // `startElimination`/`advanceElimination` notu. `options.size` kadar
        // çağrı, tüm elemeleri (`options.size - 1`) ve son `Finished` geçişini kapsar.
        viewModel.startElimination(options)
        advanceUntilIdle()
        repeat(options.size) { viewModel.advanceElimination() }
        // Son adımdaki `recordHistory` çağrısı ayrı bir coroutine'de (bkz.
        // `advanceElimination`in `Finished` dalı); geçmişe kaydın
        // tamamlandığından emin olmak için tekrar ileri sarıyoruz.
        advanceUntilIdle()

        val finalState = viewModel.uiState.value
        assertTrue(finalState is SelectionUiState.Finished)
        assertEquals(1, fakeHistory.recordedEntries.size)
        assertEquals(DecisionMode.Elimination, fakeHistory.recordedEntries.first().mode)
    }

    @Test
    fun `eleme modu ara adimlarda kalan secenek sayisini azaltir`() = runTest {
        val options = (1..5).map { option("Secenek $it") }
        val viewModel = SelectionViewModel(
            pickInstantWinnerUseCase = PickInstantWinnerUseCase(),
            generateEliminationSequenceUseCase = GenerateEliminationSequenceUseCase(random = Random(seed = 3)),
            historyRepository = FakeHistoryRepository(),
        )
        val observedRemainingSizes = mutableListOf<Int>()

        viewModel.startElimination(options)
        advanceUntilIdle()
        // Tek bir `advanceElimination()` çağrısı, tek bir eleme adımını
        // (gerçek uygulamada: çark/zar durup açığa çıktıktan sonra) oynatır.
        viewModel.advanceElimination()
        (viewModel.uiState.value as? SelectionUiState.Eliminating)?.let {
            observedRemainingSizes += it.remaining.size
        }

        assertEquals(listOf(4), observedRemainingSizes)
    }

    @Test
    fun `reset durumu Idle a dondurur`() = runTest {
        val viewModel = SelectionViewModel(
            PickInstantWinnerUseCase(),
            GenerateEliminationSequenceUseCase(),
            FakeHistoryRepository(),
        )
        viewModel.startInstant(listOf(option("A"), option("B")))
        advanceUntilIdle()

        viewModel.reset()

        assertEquals(SelectionUiState.Idle, viewModel.uiState.value)
    }
}
