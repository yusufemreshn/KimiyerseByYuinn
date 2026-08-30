package com.chooseapp.app.ui.options

import com.chooseapp.app.domain.model.ValidationError
import com.chooseapp.app.domain.usecase.ValidateOptionsUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Bu ViewModel coroutine kullanmadığı için [com.chooseapp.app.util.MainDispatcherRule]'a
 * ihtiyaç yoktur; tüm metodlar senkron çalışır, testler de düz JUnit ile yazılır.
 */
class OptionsViewModelTest {

    private fun createViewModel() = OptionsViewModel(ValidateOptionsUseCase())

    /** Testlerde `updateField`/`removeOptionField`'ın id-tabanlı API'sini pozisyona göre çağırmak için küçük bir yardımcı. */
    private fun OptionsViewModel.updateFieldAt(index: Int, value: String) {
        updateField(uiState.value.fields[index].id, value)
    }

    @Test
    fun `baslangic durumunda iki bos alan bulunur`() {
        val viewModel = createViewModel()

        assertEquals(listOf("", ""), viewModel.uiState.value.fields.map { it.text })
    }

    @Test
    fun `baslangictaki iki alanin id si farklidir`() {
        val viewModel = createViewModel()

        val ids = viewModel.uiState.value.fields.map { it.id }

        assertEquals(2, ids.toSet().size)
    }

    @Test
    fun `updateField dogru id li alani gunceller`() {
        val viewModel = createViewModel()

        viewModel.updateFieldAt(0, "Pizza")

        assertEquals("Pizza", viewModel.uiState.value.fields[0].text)
        assertEquals("", viewModel.uiState.value.fields[1].text)
    }

    @Test
    fun `addOptionField yeni bos bir alan ekler`() {
        val viewModel = createViewModel()

        viewModel.addOptionField()

        assertEquals(3, viewModel.uiState.value.fields.size)
    }

    @Test
    fun `removeOptionField belirtilen alani id sine gore kaldirir, index kaymasindan etkilenmez`() {
        val viewModel = createViewModel()
        viewModel.updateFieldAt(0, "Pizza")
        viewModel.updateFieldAt(1, "Burger")
        val pizzaId = viewModel.uiState.value.fields[0].id

        viewModel.removeOptionField(pizzaId)

        assertEquals(listOf("Burger"), viewModel.uiState.value.fields.map { it.text })
    }

    @Test
    fun `gecerli secenekler ile devam edilince Option listesi doner ve hata olmaz`() {
        val viewModel = createViewModel()
        viewModel.updateFieldAt(0, "Pizza")
        viewModel.updateFieldAt(1, "Burger")

        val result = viewModel.validateAndContinue()

        assertEquals(listOf("Pizza", "Burger"), result?.map { it.label })
        assertNull(viewModel.uiState.value.validationError)
    }

    @Test
    fun `gecersiz secenekler ile devam edilince null doner ve hata state e yazilir`() {
        val viewModel = createViewModel()
        viewModel.updateFieldAt(0, "Pizza")
        viewModel.updateFieldAt(1, "Pizza")

        val result = viewModel.validateAndContinue()

        assertNull(result)
        assertTrue(viewModel.uiState.value.validationError is ValidationError.DuplicateText)
    }

    @Test
    fun `bir alani duzenlemek onceki validasyon hatasini temizler`() {
        val viewModel = createViewModel()
        viewModel.updateFieldAt(0, "Pizza")
        viewModel.updateFieldAt(1, "Pizza")
        viewModel.validateAndContinue()
        assertTrue(viewModel.uiState.value.validationError != null)

        viewModel.updateFieldAt(1, "Burger")

        assertNull(viewModel.uiState.value.validationError)
    }
}
