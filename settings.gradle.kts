// Bu dosya, Gradle'a projede hangi modüllerin bulunduğunu ve bağımlılıkların
// nereden indirileceğini söyler. C#/.NET dünyasında ".sln" (solution) dosyasına
// benzer bir rolü var: hangi projelerin (modüllerin) build'e dahil olduğunu tanımlar.

// pluginManagement bloğu: Gradle plugin'lerinin (AGP, Kotlin, KSP vb.) hangi
// repository'lerden indirileceğini belirler. Bu, "hangi NuGet feed'lerini kullanacağım"
// sorusunun Gradle karşılığı gibi düşünülebilir.
pluginManagement {
    repositories {
        google() // Android Gradle Plugin ve AndroidX kütüphaneleri buradan gelir
        mavenCentral() // Kotlin ve diğer genel JVM kütüphaneleri buradan gelir
        gradlePluginPortal() // Gradle'ın kendi plugin portalı
    }
}

// dependencyResolutionManagement: uygulama kodunun (app modülünün) bağımlılıklarının
// nereden indirileceğini belirler. FAIL_ON_PROJECT_REPOS, modüllerin kendi repository
// tanımlaması yapmasını engelleyip tek bir merkezi kaynaktan yönetimi zorunlu kılar
// (tutarlılık için en iyi pratik).
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Projenin görünen adı (IDE'de solution/proje ismi gibi düşünülebilir)
rootProject.name = "ChooseApp"

// Bu satır, ":app" adlı bir Gradle modülünü projeye dahil eder.
// Şimdilik tek modül kullanıyoruz (bkz. plan: "Tek Gradle modülü, paket bazlı katmanlar").
include(":app")
