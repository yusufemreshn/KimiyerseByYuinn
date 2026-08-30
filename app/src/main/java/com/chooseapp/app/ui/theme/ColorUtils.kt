package com.chooseapp.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

// Bu dosya, kullanıcının Ayarlar'dan özgürce seçebileceği bir tohum rengiyle
// çalışırken WCAG (Web Content Accessibility Guidelines) kontrast kurallarını
// uygulamak için gereken saf matematik fonksiyonlarını içerir. Kullanıcı
// "açık sarı" gibi bir renk seçse bile, üzerindeki metnin okunaklı kalmasını
// garanti etmek istiyoruz (bkz. plan: "kullanıcı renklerinde kontrast
// kontrolü, 4.5:1 altında otomatik düzeltme").

/**
 * İki rengin WCAG 2.1 kontrast oranını hesaplar (1:1 ile 21:1 arasında bir değer).
 * 4.5:1 ve üzeri, normal boyuttaki metin için "yeterli" kabul edilir (WCAG AA).
 *
 * `Color.luminance()`: Compose'un kendisinin sağladığı, bir rengin göreceli
 * parlaklığını (0f = siyah, 1f = beyaz) WCAG formülüne göre hesaplayan hazır
 * bir extension function'dır; bu hesabı elle yeniden yazmamıza gerek yok.
 */
fun contrastRatio(foreground: Color, background: Color): Float {
    val lighter = maxOf(foreground.luminance(), background.luminance()) + 0.05f
    val darker = minOf(foreground.luminance(), background.luminance()) + 0.05f
    return lighter / darker
}

/**
 * Verilen [background] rengi üzerinde en yüksek kontrastı sağlayan metin
 * rengini (siyah ya da beyaz) döndürür.
 *
 * Neden sadece siyah/beyaz arasından seçiyoruz (ör. arka planla aynı tonda
 * ama daha koyu bir renk üretmüyoruz)? Çünkü luminance 0 (siyah) ve
 * luminance 1 (beyaz), herhangi bir arka plan rengine karşı ulaşılabilecek
 * matematiksel olarak en yüksek kontrastı temsil eden iki uç noktadır. Bu
 * yüzden "hangisi daha kontrastlı, o kazansın" basit kuralı, her durumda
 * (kullanıcı ne renk seçerse seçsin) mümkün olan en iyi okunabilirliği
 * matematiksel olarak garanti eder. Bu, planın istediği "4.5:1 altında
 * otomatik düzeltme" davranışının, uyarı göstermek yerine sorunu baştan
 * ortadan kaldıran (daha güçlü) bir uygulamasıdır.
 */
fun contrastingOnColor(background: Color): Color {
    val contrastWithWhite = contrastRatio(Color.White, background)
    val contrastWithBlack = contrastRatio(Color.Black, background)
    return if (contrastWithWhite >= contrastWithBlack) Color.White else Color.Black
}

/** WCAG AA standardının normal metin için istediği asgari kontrast oranı. */
const val WCAG_AA_MINIMUM_CONTRAST = 4.5f

/**
 * Bir [Color]'ı, DataStore'da saklamaya uygun `"#RRGGBB"` biçimindeki bir
 * metne çevirir. `AppSettings.themeSeedColorHex` alanı bilerek bir Compose
 * `Color` değil, düz bir `String` tutar, çünkü `domain` katmanı (bu alanın
 * tanımlı olduğu yer) Compose'u tanımamalıdır (bkz. CODE_EXPLANATION.md
 * bölüm 1); bu yüzden dönüşüm her zaman `ui/` katmanının sorumluluğundadır.
 */
fun Color.toHexString(): String {
    val argb = this.toArgb()
    // `0xFFFFFF and argb`: en baştaki alfa (saydamlık) baytını atıyoruz.
    // Tema renklerinde saydamlığı saklamıyoruz, her zaman tam opak kabul ediyoruz.
    return "#%06X".format(0xFFFFFF and argb)
}

/** [toHexString]'in tersi; geçersiz/bozuk bir metin verilirse (ör. eski bir sürümden kalma
 * uyumsuz veri) çökmek yerine güvenle `null` döner. */
fun String.toColorOrNull(): Color? = runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrNull()
