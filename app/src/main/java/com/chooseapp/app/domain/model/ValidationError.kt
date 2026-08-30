package com.chooseapp.app.domain.model

/**
 * Kullanıcının girdiği seçenek listesi geçersizse, sebebini taşıyan hata tipi.
 *
 * Neden `Exception` fırlatmıyoruz (ör. `throw IllegalArgumentException(...)`)
 * da bunun yerine bir `sealed interface` döndürüyoruz? Çünkü "kullanıcı boş
 * bir kutu bıraktı" gibi bir durum bir bug değil, uygulamanın normal akışının
 * beklenen bir parçasıdır. Exception'lar "beklenmedik" durumlar için
 * ayrılmalı; "beklenen ama olumsuz" sonuçlar için bir `sealed` tip döndürmek
 * hem daha hızlıdır (exception fırlatmanın stack-trace oluşturma maliyeti
 * yoktur) hem de UI katmanını `when` ile tüm olası hataları ele almaya
 * zorlar (bkz. [DecisionResult] üzerindeki yorum ile aynı fikir).
 *
 * C#/.NET analojisi: ASP.NET Core'da bir `Result<T>` / `OneOf<Success,Error>`
 * deseni kullanmaya, ya da F#'ın `Result` tipine benzer. .NET'in yerleşik bir
 * karşılığı yoktur, genelde kütüphanelerle (ör. FluentResults) elde edilir;
 * Kotlin'de ise dilin kendisiyle (sealed interface) sıfır bağımlılıkla
 * yazabiliyoruz.
 */
sealed interface ValidationError {
    /** Kullanıcı bir alanı boş bıraktı veya sadece boşluk karakteri girdi. */
    data object EmptyText : ValidationError

    /**
     * Aynı metin (büyük/küçük harf fark etmeksizin) birden fazla kez girildi.
     * @property label Tekrar eden metnin kendisi; hata mesajında kullanıcıya
     *   hangi metni tekrar ettiğini gösterebilmek için taşınır.
     */
    data class DuplicateText(val label: String) : ValidationError

    /**
     * Girilen seçenek sayısı, anlamlı bir karar için gereken asgari sayının
     * (bkz. [com.chooseapp.app.domain.usecase.OptionRules.MIN_OPTIONS]) altında.
     */
    data class TooFewOptions(val minimumRequired: Int) : ValidationError

    /**
     * Girilen seçenek sayısı, UI'nin (özellikle çark gibi görsel modların)
     * makul şekilde gösterebileceği azami sayının üzerinde.
     */
    data class TooManyOptions(val maximumAllowed: Int) : ValidationError
}
