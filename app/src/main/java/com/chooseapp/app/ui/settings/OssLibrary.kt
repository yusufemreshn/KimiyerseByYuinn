package com.chooseapp.app.ui.settings

/**
 * Projede kullanılan tek bir açık kaynak kütüphaneyi temsil eder; bkz.
 * [OssLibraries]deki kullanım notu.
 */
data class OssLibrary(
    val name: String,
    val author: String,
    val license: String,
    val purpose: String,
)

/**
 * "Açık Kaynak Lisansları" ekranında gösterilen, elle bakımı yapılan
 * kütüphane listesi.
 *
 * Neden elle bakım (otomatik bir Gradle eklentisi/lisans taraması yerine)?
 * Plan aşamasında bilinçli olarak verilmiş bir "Karar Noktası": bu projede
 * toplam dependency sayısı azdır (`gradle/libs.versions.toml`e bakınız),
 * otomatik bir lisans-tarama eklentisi eklemek (ekstra bir derleme-zamanı
 * bağımlılığı ve Gradle yapılandırma karmaşıklığı) bu ölçekte gereksiz kalır.
 * Yeni bir kütüphane eklendiğinde, bu listeye de bir satır eklenmesi
 * gerekir (derleme-zamanında otomatik doğrulanmaz; elle bakımın kabul
 * edilen dezavantajıdır).
 *
 * Faz 11 notu: "ChooseApp UI Değerlendirme Raporu v2"nde onaylanan yön
 * değişikliğiyle (bağımlılık sayısı artık kısıt değil, tek şart lisans
 * temizliği), listeye AndroidX/Kotlin dışı üç kütüphane eklendi. Hepsi
 * izin veren (permissive) lisanslı, copyleft/GPL yok.
 */
val OssLibraries: List<OssLibrary> = listOf(
    OssLibrary(
        name = "Kotlin stdlib / kotlinx.coroutines",
        author = "JetBrains",
        license = "Apache License 2.0",
        purpose = "Kotlin dili çalışma zamanı kütüphanesi ve Flow/coroutine tabanlı asenkron programlama desteği.",
    ),
    OssLibrary(
        name = "AndroidX Core KTX",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "Android çekirdek API'leri için Kotlin uzantı fonksiyonları.",
    ),
    OssLibrary(
        name = "AndroidX Lifecycle (Runtime / ViewModel / Compose entegrasyonu)",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "ViewModel yaşam döngüsü yönetimi ve StateFlow'un Compose'a güvenli biçimde bağlanması.",
    ),
    OssLibrary(
        name = "AndroidX Activity Compose",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "Bir Activity içinde Jetpack Compose arayüzü çizebilmeyi sağlayan köprü katmanı.",
    ),
    OssLibrary(
        name = "Jetpack Compose (UI / Foundation / Material3)",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "Uygulamanın tüm kullanıcı arayüzünü oluşturan deklaratif UI araç seti.",
    ),
    OssLibrary(
        name = "AndroidX Navigation Compose",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "Ekranlar arası gezinme (Seçenekler → Mod Seç → Seçim → Geçmiş/Ayarlar) yönetimi.",
    ),
    OssLibrary(
        name = "AndroidX Room",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "Kaydedilen seçenek listeleri ve karar geçmişi için SQLite üzerine tip-güvenli erişim katmanı.",
    ),
    OssLibrary(
        name = "AndroidX DataStore (Preferences)",
        author = "The Android Open Source Project",
        license = "Apache License 2.0",
        purpose = "Kullanıcı ayarlarının (tema rengi, eleme hızı, azaltılmış hareket vb.) kalıcı olarak saklanması.",
    ),
    OssLibrary(
        name = "Konfetti Compose",
        author = "Dion Segijn (DanielMartinus)",
        license = "ISC License",
        purpose = "Kazanan belli olduğunda oynatılan, fizik-tabanlı konfeti/parçacık gösterisi.",
    ),
    OssLibrary(
        name = "Haze",
        author = "Chris Banes",
        license = "Apache License 2.0",
        purpose = "Üst çubuk ve kart yüzeylerinde gerçek, donanım-hızlandırmalı arka plan bulanıklığı (cam efekti).",
    ),
    OssLibrary(
        name = "compose-shimmer",
        author = "Valentin Ilinski",
        license = "MIT License",
        purpose = "Kart Çevirme modunda bekleyen kartların arkasında oynatılan ince parıltı (shimmer) efekti.",
    ),
)
