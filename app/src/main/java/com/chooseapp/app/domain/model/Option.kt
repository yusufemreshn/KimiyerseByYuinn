package com.chooseapp.app.domain.model

/**
 * Bir seçeneğin (kullanıcının girdiği N adet metinden biri) benzersiz kimliği.
 *
 * `@JvmInline value class`: Kotlin'e özgü bir yapı, çalışma zamanında ek bir
 * nesne oluşturmadan (derleme zamanında düz bir `String`e "inline" edilerek)
 * tip güvenliği sağlar. Yani performans maliyeti neredeyse sıfırdır ama artık
 * kodun hiçbir yerinde yanlışlıkla herhangi bir String'i OptionId yerine
 * geçiremezsiniz (derleyici izin vermez). C#'ta doğrudan karşılığı yoktur;
 * en yakın benzetme "strongly-typed ID" desenini elle bir struct ile
 * yazmaya benzer, ama burada dil bunu birinci sınıf destekler.
 */
@JvmInline
value class OptionId(val value: String)

/**
 * Kullanıcının girdiği tek bir seçeneği temsil eden domain modeli.
 *
 * Önemli: bu sınıf saf Kotlin'dir; içinde Room'un `@Entity` gibi bir
 * anotasyonu, Compose'un `Color` tipi gibi bir UI kavramı yoktur. Bunun
 * nedeni, domain katmanının verinin nasıl saklandığından (Room) veya nasıl
 * çizildiğinden (Compose) tamamen habersiz olması gerektiğidir; bu Clean
 * Architecture'ın temel kuralıdır (bkz. CODE_EXPLANATION.md bölüm 1).
 *
 * @property id Seçeneğin benzersiz kimliği. Aynı metne sahip iki seçenek
 *   (örn. iki farklı "Pizza" seçeneği eklenebilseydi) bile bu ID sayesinde
 *   birbirinden ayırt edilebilirdi. (Doğrulama kuralımız zaten metin
 *   tekrarını engelliyor, ama ID'yi metne değil, kendi kimliğine dayandırmak
 *   daha sağlam bir tasarımdır.)
 * @property label Kullanıcının gördüğü/girdiği metin (ör. "Pizza").
 * @property colorHex Bu seçeneğe atanan görsel rengin hex kodu (ör. "#FF5733").
 *   `null` ise UI katmanı otomatik bir renk üretecektir (bkz. Faz 6, Tema).
 *   Rengi burada `String` olarak tutuyoruz (Compose'un `Color` tipini değil)
 *   çünkü domain katmanı Compose'u tanımaz.
 */
data class Option(
    val id: OptionId,
    val label: String,
    val colorHex: String? = null,
)
