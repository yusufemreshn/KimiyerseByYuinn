package com.chooseapp.app.domain.usecase

import com.chooseapp.app.domain.model.DomainResult
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import com.chooseapp.app.domain.model.ValidationError
import java.util.UUID

/**
 * Seçenek sayısı kurallarını tek bir yerde tutan sabitler.
 *
 * Neden ayrı bir `object` içinde? Çünkü hem [ValidateOptionsUseCase] hem de
 * ileride UI katmanı (ör. "en fazla 50 seçenek girebilirsiniz" uyarısı) bu
 * sınırlara ihtiyaç duyacak. Sihirli sayıları (magic numbers) kodun içine
 * tekrar tekrar yazmak yerine tek bir kaynaktan okunmalarını sağlıyoruz.
 */
object OptionRules {
    /** Anlamlı bir rastgele seçim için gereken asgari seçenek sayısı. */
    const val MIN_OPTIONS = 2

    /** UI'nin (özellikle çark modunun) makul şekilde gösterebileceği azami sayı. */
    const val MAX_OPTIONS = 50
}

/**
 * Kullanıcının girdiği ham metin listesini doğrulayan ve geçerliyse
 * [Option] nesnelerine dönüştüren use-case.
 *
 * Bu sınıf `operator fun invoke` tanımlıyor; bu, Kotlin'e özgü bir
 * kısayoldur: bir sınıfın örneğini, sanki bir fonksiyonmuş gibi
 * çağırabilmenizi sağlar (`validateOptionsUseCase(listOf("A", "B"))`).
 * C#'ta doğrudan bir karşılığı yoktur (en yakını, bir delege/`Func<T,R>`
 * alanına sahip olmak olurdu, ama burada tip güvenli bir sınıfın kendisi
 * çağrılabilir hale geliyor). Bu, use-case sınıflarını "tek sorumluluğu
 * olan, çağrılabilir bir iş kuralı" gibi ifade etmenin yaygın bir Android/
 * Kotlin idiomudur.
 */
class ValidateOptionsUseCase {

    operator fun invoke(rawLabels: List<String>): DomainResult<List<Option>> {
        // 1. Adım: her metnin başındaki/sonundaki boşlukları temizle. Kullanıcı
        // yanlışlıkla "Pizza " ve "Pizza" girse bile bunlar aynı seçenek sayılmalı.
        val trimmedLabels = rawLabels.map { it.trim() }

        // 2. Adım: boş (veya sadece boşluktan oluşan) bir metin var mı kontrol et.
        val hasEmptyText = trimmedLabels.any { it.isEmpty() }
        if (hasEmptyText) {
            return DomainResult.Failure(ValidationError.EmptyText)
        }

        // 3. Adım: asgari/azami seçenek sayısı kurallarını kontrol et.
        if (trimmedLabels.size < OptionRules.MIN_OPTIONS) {
            return DomainResult.Failure(ValidationError.TooFewOptions(OptionRules.MIN_OPTIONS))
        }
        if (trimmedLabels.size > OptionRules.MAX_OPTIONS) {
            return DomainResult.Failure(ValidationError.TooManyOptions(OptionRules.MAX_OPTIONS))
        }

        // 4. Adım: büyük/küçük harf fark etmeksizin tekrar eden bir metin var mı
        // kontrol et. `seenLowercaseLabels` kümesine eklerken `add()`'in dönüş
        // değerini kullanıyoruz: `Set.add()` eleman zaten kümedeyse `false` döner,
        // bu da bize "ilk kez mi görüyoruz" bilgisini tek satırda verir.
        val seenLowercaseLabels = mutableSetOf<String>()
        for (label in trimmedLabels) {
            val isFirstOccurrence = seenLowercaseLabels.add(label.lowercase())
            if (!isFirstOccurrence) {
                return DomainResult.Failure(ValidationError.DuplicateText(label))
            }
        }

        // Tüm kurallar geçildi: her metne benzersiz bir kimlik atayıp Option
        // nesnelerine dönüştürüyoruz. UUID, java.util'in bir parçasıdır
        // (android.* değil), bu yüzden domain katmanının saflığını bozmaz.
        val options = trimmedLabels.map { label ->
            Option(id = OptionId(UUID.randomUUID().toString()), label = label)
        }
        return DomainResult.Success(options)
    }
}
