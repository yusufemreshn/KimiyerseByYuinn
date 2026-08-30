package com.chooseapp.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Tipografi (yazı tipi/font boyutları) tanımı. Şimdilik Android'in varsayılan
// sistem fontunu kullanıyoruz (FontFamily belirtmezsek Compose otomatik olarak
// platformun varsayılan fontunu, Roboto/cihaz fontu, kullanır). Bu, sıfır telif
// riski ve sıfır ek bağımlılık demektir. Özel bir marka fontu (ör. OFL lisanslı
// bir Google Font) eklemek istenirse bu karar "Faz 6, Tema/Özelleştirme"
// aşamasında ayrıca değerlendirilecek (bkz. plan: Karar Noktaları).
//
// C#/.NET analojisi: WPF'teki bir ResourceDictionary içinde tanımlanan ortak
// "TextBlock stilleri" gibi düşünülebilir; burada da tüm ekranlarda tutarlı
// tipografi kullanmak için tek bir merkezi tanım yapılıyor.

/**
 * Material3'ün beklediği [Typography] nesnesi. Sadece bu proje aşamasında
 * ihtiyaç duyduğumuz birkaç stili (başlık ve gövde metni) özelleştiriyoruz;
 * geri kalan stiller Material3'ün makul varsayılanlarından geliyor.
 */
val ChooseAppTypography = Typography(
    // Büyük başlıklar için (ör. "Seçenekleri Gir" ekran başlığı)
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
    ),
    // Standart gövde metni (ör. seçenek listesi elemanları)
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
    ),
)
