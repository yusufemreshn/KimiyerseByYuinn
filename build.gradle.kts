// Kök (root) build.gradle.kts dosyası.
// Burada plugin'leri projeye "tanıtıyoruz" ama henüz hiçbir modüle "uygulamıyoruz"
// (apply false demek: "bu plugin'i biliyorum ama sadece alt modüller kullanacaksa kullansın").
// C# tarafındaki analojisi: solution seviyesinde ortak NuGet paket sürümlerini
// tek yerden sabitlemek gibi düşünülebilir (Directory.Packages.props'a benzer).
plugins {
    // Android uygulama derleme mantığını sağlayan Android Gradle Plugin (AGP).
    // AGP 9.0'dan itibaren Kotlin derleyicisi bu plugin'in İÇİNE gömülü geldiği
    // için ayrıca "org.jetbrains.kotlin.android" plugin'ini uygulamıyoruz.
    alias(libs.plugins.android.application) apply false
    // Jetpack Compose için Kotlin derleyici eklentisi (Kotlin 2.0+ ile Compose compiler
    // artık Kotlin reposunun bir parçası; ayrı sürüm takibi gerektirmiyor)
    alias(libs.plugins.kotlin.compose) apply false
    // KSP: Room'un derleme-zamanı kod üretimi için gereken annotation processor.
    alias(libs.plugins.ksp) apply false
}
