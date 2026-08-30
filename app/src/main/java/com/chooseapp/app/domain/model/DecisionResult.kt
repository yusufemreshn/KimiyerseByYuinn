package com.chooseapp.app.domain.model

/**
 * Bir karar sürecinin sonucunu temsil eden domain modeli.
 *
 * Bu da bir `sealed interface`, çünkü "Anında" ve "Eleme" modlarının
 * sonuçları farklı veri taşır: Anında modda sadece kazananı biliriz, Eleme
 * modunda ise tüm eleme sırasını da biliriz (UI bunu adım adım animasyonla
 * oynatabilsin diye). `when (result) { is InstantResult -> ...
 * is EliminationResult -> ... }` yazan bir kod, derleyici tarafından her iki
 * durumu da ele almaya zorlanır. Bu da çalışma zamanında "unutulmuş bir
 * durum" hatasını imkansız hale getirir (C#'taki `switch` üzerinde `default`
 * unutulduğunda oluşabilecek sessiz hatalara kıyasla çok daha güvenli bir
 * yaklaşım).
 */
sealed interface DecisionResult {

    /** Mod A (Anında Kazanım) sonucu: tek bir kazanan. */
    data class InstantResult(val winner: Option) : DecisionResult

    /**
     * Mod B (Eleme Sistemi) sonucu.
     *
     * @property eliminationOrder Seçeneklerin elenme sırası. Yani
     *   `eliminationOrder[0]` ilk elenen, `eliminationOrder[1]` ikinci elenen,
     *   ... `eliminationOrder.last()` ise hiç elenmeyen, yani kazanandır.
     *   Bu liste, orijinal seçenek listesinin tam bir permütasyonudur (hiçbir
     *   seçenek eksilmez veya çoğalmaz, sadece sırası karışır); bkz.
     *   `GenerateEliminationSequenceUseCase`.
     * @property winner Kazanan seçenek, `eliminationOrder.last()` ile aynı
     *   değer, ama UI kodunun her seferinde `.last()` çağırıp "acaba doğru mu"
     *   diye düşünmesini önlemek için ayrı bir alan olarak da sunuyoruz.
     */
    data class EliminationResult(
        val eliminationOrder: List<Option>,
        val winner: Option,
    ) : DecisionResult
}
