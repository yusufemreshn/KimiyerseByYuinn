package com.chooseapp.app.domain.model

/**
 * Elle yazılmış, bağımlılık gerektirmeyen "başarılı sonuç ya da hata" sarmalayıcısı.
 *
 * Neden kendi tipimizi yazıyoruz da hazır bir kütüphane (ör. Arrow'un `Either`i)
 * kullanmıyoruz? Çünkü ihtiyacımız olan şey çok basit (iki durumlu bir sonuç) ve
 * projenin "üçüncü parti kütüphane eklemeyelim, mümkünse her şeyi biz yazalım"
 * ilkesine uygun olarak, 15 satırlık bir sınıf için koca bir kütüphane
 * eklemenin (APK boyutu + öğrenme eğrisi + her fonksiyon imzasında görünen
 * ekstra bir tip) karşılığı yoktur.
 *
 * `out T`: Kotlin'de "kovaryans" işaretidir. `Failure`'ın `DomainResult<Nothing>`
 * olması ve `Nothing`'in her tipin alt tipi olması sayesinde, `Failure`
 * örneği `DomainResult<List<Option>>` bekleyen bir yere de sorunsuzca
 * atanabilir. C#'ta `out` generic parametre işaretiyle (`interface IResult<out T>`)
 * kavramsal olarak aynı şeydir.
 */
sealed interface DomainResult<out T> {
    /** İşlem başarılı oldu; [value] üretilen sonucu taşır. */
    data class Success<T>(val value: T) : DomainResult<T>

    /** İşlem başarısız oldu; [error] başarısızlığın sebebini taşır. */
    data class Failure(val error: ValidationError) : DomainResult<Nothing>
}
