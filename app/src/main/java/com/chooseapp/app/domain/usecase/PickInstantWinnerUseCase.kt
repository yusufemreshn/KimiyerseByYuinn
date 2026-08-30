package com.chooseapp.app.domain.usecase

import com.chooseapp.app.domain.model.Option
import kotlin.random.Random

/**
 * Mod A (Anında Kazanım): verilen seçenekler arasından tek bir kazanan seçer.
 *
 * @param random Rastgelelik kaynağı. Varsayılan olarak `Random.Default`
 *   kullanılır (uygulamanın gerçek çalışmasında), ama constructor'dan
 *   enjekte edilebilir olması sayesinde testlerde `Random(seed)` vererek
 *   her seferinde aynı sonucu üretmesini sağlayabiliriz. Bu olmasaydı
 *   "rastgele seçim doğru mu çalışıyor" testini yazmak neredeyse imkansız
 *   olurdu (bkz. `PickInstantWinnerUseCaseTest`).
 *
 * Not: `java.security.SecureRandom` değil, `kotlin.random.Random` kullanıyoruz.
 * Bu bir kumar/finans uygulaması değil, kriptografik güvenlik gerekmiyor;
 * `SecureRandom`ın ekstra maliyeti burada gereksiz olurdu.
 */
class PickInstantWinnerUseCase(
    private val random: Random = Random.Default,
) {
    /**
     * @param options Aralarından seçim yapılacak seçenekler. Ön koşul: bu
     *   liste [ValidateOptionsUseCase] tarafından zaten doğrulanmış olmalı
     *   (yani en az [OptionRules.MIN_OPTIONS] eleman içermeli). Bu use-case
     *   validasyonu tekrarlamaz; her use-case'in tek bir sorumluluğu olması
     *   prensibine uygun olarak, doğrulama sorumluluğu [ValidateOptionsUseCase]'e aittir.
     */
    operator fun invoke(options: List<Option>): Option {
        require(options.isNotEmpty()) {
            "PickInstantWinnerUseCase boş bir liste ile çağrılamaz, önce ValidateOptionsUseCase ile doğrulayın."
        }
        // List<T>.random(random): Kotlin standart kütüphanesinin, verilen
        // Random kaynağını kullanarak listeden eşit olasılıkla bir eleman
        // seçen hazır fonksiyonu; kendi rastgele indeks hesaplamamıza gerek yok.
        return options.random(random)
    }
}
