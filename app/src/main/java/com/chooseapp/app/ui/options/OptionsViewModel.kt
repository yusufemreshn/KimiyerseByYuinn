package com.chooseapp.app.ui.options

import androidx.lifecycle.ViewModel
import com.chooseapp.app.domain.model.DomainResult
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.usecase.ValidateOptionsUseCase
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Kullanıcının N adet metin seçeneği girdiği ekranın ViewModel'i.
 *
 * Bu ViewModel bilerek `viewModelScope`/coroutine kullanmıyor, çünkü
 * yaptığı hiçbir işlem (metin güncelleme, doğrulama) asenkron değil, hepsi
 * anında (senkron) tamamlanan saf hesaplamalar. Her ViewModel'in coroutine
 * kullanması gerekmez; sadece gerçekten zaman alabilecek işler (disk/ağ/
 * gecikme) için coroutine gerekir (karşılaştırın: [com.chooseapp.app.ui.selection.SelectionViewModel]).
 */
class OptionsViewModel(
    private val validateOptionsUseCase: ValidateOptionsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OptionsUiState())
    val uiState: StateFlow<OptionsUiState> = _uiState.asStateFlow()

    /** [id]'si eşleşen metin kutusunun değerini günceller; bkz. [OptionField] üzerindeki "neden id, neden index değil" notu. */
    fun updateField(id: String, value: String) {
        // `update { }`: `MutableStateFlow`'un güvenli güncelleme fonksiyonu.
        // "Eski değeri oku, yeni bir değer hesapla, ata" işlemini atomik
        // yapar (birden fazla coroutine aynı anda güncelleme yapmaya
        // çalışsa bile bir güncelleme kaybolmaz). `_uiState.value = ...`
        // yazmak yerine bunu tercih etmemizin sebebi budur.
        _uiState.update { state ->
            val updatedFields = state.fields.map { field ->
                if (field.id == id) field.copy(text = value) else field
            }
            // Kullanıcı bir alanı düzenlediğinde, önceki doğrulama sonucu
            // artık geçersizdir; temizliyoruz ki eski bir hata mesajı
            // ekranda yanlışlıkla asılı kalmasın.
            state.copy(fields = updatedFields, validationError = null, validatedOptions = null)
        }
    }

    /** Yeni, boş bir metin kutusu ekler (kullanıcı "+ Seçenek Ekle" dediğinde). */
    fun addOptionField() {
        _uiState.update { state ->
            val newField = OptionField(id = UUID.randomUUID().toString(), text = "")
            state.copy(fields = state.fields + newField, validatedOptions = null)
        }
    }

    /** [id]'si eşleşen metin kutusunu kaldırır (en az 2 kutu kalacak şekilde, UI bunu zorunlu kılar). */
    fun removeOptionField(id: String) {
        _uiState.update { state ->
            state.copy(fields = state.fields.filterNot { it.id == id }, validatedOptions = null)
        }
    }

    /**
     * Kullanıcı "Devam Et" dediğinde çağrılır. Girilen metinleri doğrular;
     * başarılıysa doğrulanmış [com.chooseapp.app.domain.model.Option] listesini
     * döndürür (ekran bunu bir sonraki adıma, mod seçimine, geçmek için
     * kullanır), başarısızsa `null` döner ve hata [uiState] üzerinden ekrana yansır.
     */
    fun validateAndContinue(): List<Option>? {
        return when (val result = validateOptionsUseCase(_uiState.value.fields.map { it.text })) {
            is DomainResult.Success -> {
                _uiState.update { it.copy(validationError = null, validatedOptions = result.value) }
                result.value
            }
            is DomainResult.Failure -> {
                _uiState.update { it.copy(validationError = result.error, validatedOptions = null) }
                null
            }
        }
    }
}
