package com.chooseapp.app.domain.usecase

import com.chooseapp.app.domain.model.DecisionResult
import com.chooseapp.app.domain.model.Option
import kotlin.random.Random

/**
 * Mod B (Eleme Sistemi): tüm eleme sırasını tek seferde, önceden hesaplayan use-case.
 *
 * Neden önceden hesaplama (adım adım canlı hesaplama değil)?
 * 1. Test edilebilirlik: bu fonksiyon `suspend` bile değil, hiçbir
 *    coroutine/zamanlama bilgisi taşımaz, sadece saf bir hesaplamadır. Bu da
 *    onu seeded bir `Random` ile tamamen deterministik şekilde test etmeyi
 *    mümkün kılar (bkz. `GenerateEliminationSequenceUseCaseTest`).
 * 2. Adalet algısı: kazanan, animasyon başlamadan önce zaten bellidir.
 *    Animasyonun kendisi (hangi adımda ne kadar bekleneceği) sonucu
 *    etkilemez, sadece onu görsel olarak oynatır. Bu da "animasyon
 *    kesintiye uğrarsa sonuç değişir mi?" gibi kafa karıştırıcı bir
 *    duruma engel olur.
 * 3. Sorumluluk ayrımı: "ne kadar bekleneceği" (gecikme/animasyon süresi)
 *    tamamen bir sunum (UI/ViewModel) kaygısıdır; domain katmanı zamanlama
 *    veya coroutine kavramlarını bilmemelidir. Adım adım oynatma işini
 *    ViewModel, bu use-case'in ürettiği listeyi `delay()` ile birlikte
 *    tüketerek yapacaktır (bkz. Faz 4).
 *
 * @param random Bkz. [PickInstantWinnerUseCase] üzerindeki açıklama, aynı
 *   gerekçeyle enjekte edilebilir tutuluyor.
 */
class GenerateEliminationSequenceUseCase(
    private val random: Random = Random.Default,
) {
    /**
     * @param options Eleme sırası üretilecek seçenekler. Ön koşul: en az
     *   [OptionRules.MIN_OPTIONS] eleman içermeli (bkz. [PickInstantWinnerUseCase]
     *   üzerindeki aynı gerekçe).
     * @return `eliminationOrder` listesinin ilk elemanı ilk elenen, son
     *   elemanı ise hiç elenmeyen (yani kazanan) seçenektir.
     */
    operator fun invoke(options: List<Option>): DecisionResult.EliminationResult {
        require(options.isNotEmpty()) {
            "GenerateEliminationSequenceUseCase boş bir liste ile çağrılamaz."
        }

        // `shuffled(random)`: Kotlin standart kütüphanesinin Fisher-Yates
        // algoritmasını kullanan hazır fonksiyonu. Bu algoritma, listenin
        // tüm olası sıralamalarının (n! adet) eşit olasılıkla üretilmesini
        // matematiksel olarak garanti eder. "Listeden rastgele bir eleman
        // seçip çıkar, tekrarla" şeklinde elle yazılacak bir döngüye göre
        // hem daha az kod hem de test edilmiş/kanıtlanmış bir çözümdür.
        val eliminationOrder = options.shuffled(random)

        // Son eleman = hiç elenmeyen = kazanan. `last()` burada güvenlidir
        // çünkü yukarıdaki `require` sayesinde listenin boş olmadığını biliyoruz.
        val winner = eliminationOrder.last()

        return DecisionResult.EliminationResult(
            eliminationOrder = eliminationOrder,
            winner = winner,
        )
    }
}
