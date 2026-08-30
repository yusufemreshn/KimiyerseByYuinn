package com.chooseapp.app.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * `ViewModel.viewModelScope`, arka planda `Dispatchers.Main` kullanır, ama
 * bu JVM birim testlerinde (gerçek bir Android cihazı olmadığı için)
 * mevcut değildir ve testler "Module with the Main dispatcher had failed
 * to initialize" hatasıyla çöker. Bu JUnit "Rule"u (test kuralı), her test
 * başlamadan önce `Dispatchers.Main`i sahte (test) bir dispatcher ile
 * değiştirir, test bitince eski haline döndürür.
 *
 * `@get:Rule` ile bir test sınıfında kullanılır (bkz. `SelectionViewModelTest`).
 * C#'ta doğrudan bir karşılığı yoktur; en yakın benzetme, testlerde
 * `SynchronizationContext.Current`'ı sahte bir context ile değiştirmeye
 * benzer bir fikir.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
