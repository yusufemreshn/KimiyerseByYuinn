package com.chooseapp.app.ui.options

import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.ValidationError
import java.util.UUID

/**
 * Ekrandaki tek bir metin kutusu satırı. `id`, satırın ekrandaki pozisyonundan
 * (index) bağımsız, kalıcı bir kimliktir; bir satır silindiğinde altındaki
 * satırların index'i kayar ama `id`'leri kaymaz. `OptionsScreen`'in
 * `itemsIndexed` çağrısı bu `id`'yi `key` olarak kullanır: index'i key
 * olarak kullanmak (ilk sürümde yapılan bir hataydı) Compose'un satır silme
 * sırasında hangi satırın hangisi olduğunu yanlış eşlemesine (ör. odak/imleç
 * konumunun beklenmedik bir satıra sıçramasına) yol açabilirdi.
 */
data class OptionField(
    val id: String,
    val text: String,
)

private fun newBlankField() = OptionField(id = UUID.randomUUID().toString(), text = "")

/**
 * Seçenek girişi ekranının UI durumu.
 *
 * `data class` (sealed değil) kullanıyoruz çünkü bu ekranda "farklı
 * durumlar" yok, tek bir sürekli değişen form durumu var (kullanıcı harf
 * harf yazarken her tuş vuruşunda güncellenen bir state). Bu, [SelectionUiState]
 * ile aradaki farkı göstermesi açısından öğreticidir: bir ekranın state'i
 * her zaman `sealed interface` olmak zorunda değildir. "Birbirini dışlayan
 * durumlar" varsa `sealed`, "tek bir sürekli formun alanları" varsa düz
 * `data class` daha doğru araçtır.
 *
 * @property fields Kullanıcının o ana kadar yazdığı, henüz doğrulanmamış
 *   satırlar (her biri bir metin kutusuna karşılık gelir, kalıcı bir `id` taşır).
 * @property validationError Son "devam et" denemesinde bir hata oluştuysa,
 *   o hata; her şey yolundaysa `null`.
 * @property validatedOptions Doğrulama başarılı olduysa üretilen [Option]
 *   listesi (bir sonraki ekrana, mod seçimine, geçmek için kullanılır).
 */
data class OptionsUiState(
    val fields: List<OptionField> = listOf(newBlankField(), newBlankField()),
    val validationError: ValidationError? = null,
    val validatedOptions: List<Option>? = null,
)
