package com.chooseapp.app.domain.model

/**
 * Kullanıcının özelleştirebileceği uygulama ayarları (DataStore'da saklanacak, Faz 2).
 *
 * Tüm alanlar makul varsayılan değerlerle tanımlı, böylece ayarlar henüz hiç
 * kaydedilmemişse bile uygulama güvenli bir durumda açılır (C#'taki
 * `appsettings.json` içinde eksik bir anahtar için `IOptions<T>`'in
 * varsayılan constructor değerlerine düşmesine benzer bir güvenlik ağı).
 *
 * @property themeSeedColorHex Kullanıcının seçtiği özel tohum renk (hex, ör.
 *   "#6750A4"). `null` ise ve [useDynamicColor] açıksa sistem dinamik rengi,
 *   kapalıysa `ui/theme/Color.kt`'deki sabit tohum renk kullanılır.
 * @property defaultVisualMode Yeni bir karar başlatılırken önceden seçili
 *   gelecek görsel mod.
 * @property eliminationStepDelayMillis Eleme modunda her bir eleme adımı
 *   arasındaki gecikme (milisaniye), animasyon hızını belirler.
 * @property reducedMotionEnabled Kullanıcı "azaltılmış hareket" tercihini
 *   uygulama içinden açıkça istediyse `true` (sistem ayarına ek olarak).
 * @property useDynamicColor Android 12+ dinamik renk özelliğinin kullanılıp
 *   kullanılmayacağı. Varsayılan olarak kapalı, böylece uygulama ilk açılışta
 *   (kullanıcı henüz bir renk seçmeden) telefonun duvar kağıdına göre
 *   değişken bir renk yerine, [themeSeedColorHex] `null` olduğunda devreye
 *   giren sabit `SeedPrimary` (mor) markasıyla açılır (bkz. görev notu:
 *   "varsayılan rengi mor yap").
 */
data class AppSettings(
    val themeSeedColorHex: String? = null,
    val defaultVisualMode: VisualMode = VisualMode.WHEEL,
    val eliminationStepDelayMillis: Long = 3000L,
    val reducedMotionEnabled: Boolean = false,
    val useDynamicColor: Boolean = false,
)
