// app modülünün build dosyası. Burada "bu modül nasıl derlenecek" (plugins),
// "hangi kütüphanelere ihtiyacım var" (dependencies) ve "APK'nın kimlik bilgileri
// ne olacak" (android bloğu) tanımlanır. C# tarafındaki .csproj dosyasının
// Android/Gradle karşılığı gibi düşünülebilir.
plugins {
    // Bu modülün bir Android UYGULAMASI (APK üreten) olduğunu belirtir.
    // AGP 9.0+ ile Kotlin derleyicisi bu plugin'e GÖMÜLÜ geldiğinden ayrıca
    // "org.jetbrains.kotlin.android" uygulamıyoruz (uygularsak build hata verir).
    alias(libs.plugins.android.application)
    // Jetpack Compose derleyici desteğini etkinleştirir.
    alias(libs.plugins.kotlin.compose)
    // Room'un @Dao arayüzlerinin implementasyonunu DERLEME ZAMANINDA otomatik
    // üretmesini sağlayan annotation processor (KAPT'ın modern, daha hızlı yerine geçeni).
    alias(libs.plugins.ksp)
}

// Room'a, veritabanı şemasının her sürümünün bir JSON dosyası olarak
// diske yazılmasını söylüyoruz; bu dosyalar ileride yazılacak Room
// migration testlerinin (bkz. TODO.md) referans aldığı "şema geçmişi"dir.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Kotlin derleyicisinin JVM hedef sürümü. Bu blok, eski "android { kotlinOptions {} }"
// yazımının yerini alan güncel (Kotlin 2.x) yapılandırma şeklidir.
kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

android {
    // "namespace", üretilen R sınıfının (kaynaklara erişim sınıfı) hangi Kotlin
    // paketinde oluşturulacağını belirler. Şimdilik geçici bir paket adı kullanıyoruz;
    // gerçek paket adına karar verildiğinde burası ve applicationId güncellenecek.
    namespace = "com.chooseapp.app"

    // Uygulamanın hangi Android SDK sürümüne karşı derleneceği.
    // Bu makinede sadece platform 37 kurulu olduğu için 37 kullanıyoruz.
    compileSdk = 37

    defaultConfig {
        // Play Store / cihazlarda uygulamayı benzersiz şekilde tanımlayan kimlik.
        // Not: kullanıcı paket adına daha sonra karar verecek, bu değer geçicidir.
        applicationId = "com.chooseapp.app"

        // Uygulamanın çalışabileceği EN DÜŞÜK Android sürümü (API 26 = Android 8.0).
        // Seçim gerekçesi: geniş cihaz kapsaması ile modern Kotlin/Compose API'lerini
        // gereksiz eski-sürüm uyumluluk kodu yazmadan kullanabilme dengesi.
        minSdk = 26

        // Uygulamanın test edildiği/hedeflediği en güncel sürüm.
        targetSdk = 37

        // Dahili sürüm numarası (her Play Store yüklemesinde artırılır); henüz yayınlamıyoruz.
        versionCode = 1
        // Kullanıcıya görünen sürüm adı. Ayarlar > Hakkında'da "V" ön ekiyle
        // gösterilir (bkz. SettingsScreen.kt) ve `Sürümler/` klasöründeki APK
        // dosya adıyla (KimiyerseV0.1.0.apk) birebir eşleşir; tek doğruluk
        // kaynağı burası, ikisi de buradan türetilir.
        versionName = "0.1.0"

        // Enstrümante (cihaz/emülatör üzerinde çalışan) testler için hangi test
        // çalıştırıcısının kullanılacağını belirtir.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Kod küçültme/obfuscation şimdilik kapalı; ileride release optimizasyonu
            // yapılacaksa burası true yapılıp proguard-rules.pro doldurulacak.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Compose (ve genel olarak View sistemi dışı) özelliklerini etkinleştiriyoruz.
    // `buildConfig = true`: Ayarlar > Hakkında'da gösterilen sürüm numarası
    // için `BuildConfig.VERSION_NAME`'e erişebilmek amacıyla açıldı; AGP 8+'ta
    // varsayılan olarak kapalı geliyor.
    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Java kaynak/hedef uyumluluk sürümü (Kotlin derleyicisiyle tutarlı olması için 21).
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    // Derleme sırasında bazı meta-dosyaların (lisans/notice dosyaları gibi)
    // birden fazla bağımlılıkta aynı isimle bulunup çakışmasını önler.
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // --- Çekirdek Android/Kotlin ---
    implementation(libs.androidx.core.ktx)

    // --- Lifecycle / ViewModel (MVVM'in omurgası) ---
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // --- Activity + Compose köprüsü ---
    implementation(libs.androidx.activity.compose)

    // --- Compose BOM: platform() ile ekleniyor, alt kütüphanelerin sürümünü hizalar ---
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.foundation)

    // --- Navigasyon ---
    implementation(libs.androidx.navigation.compose)

    // --- Coroutines: domain'in Flow<T> kullanımı ve gelecek ViewModel'ler için ---
    implementation(libs.kotlinx.coroutines.core)

    // --- Room: seçenek listeleri + karar geçmişi kalıcı depolaması ---
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx) // Flow/suspend destekli Room uzantıları
    ksp(libs.androidx.room.compiler)       // DAO implementasyonlarını derleme zamanında üretir

    // --- DataStore: kullanıcı ayarları ---
    implementation(libs.androidx.datastore.preferences)

    // --- Faz 11: görsel yenileme kütüphaneleri (bkz. libs.versions.toml'daki not) ---
    implementation(libs.konfetti.compose)             // kazanma anı parçacık sistemi (ISC)
    implementation(libs.haze)                          // gerçek blur / cam efekti (Apache 2.0)
    implementation(libs.compose.shimmer)               // bekleme yüzeyi parıltısı (MIT)

    // --- Sadece geliştirme sırasında kullanılan araçlar (APK'ya dahil edilmez) ---
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // --- Birim testleri (JVM üzerinde, cihaz gerektirmez) ---
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test) // ViewModel'lerin coroutine/StateFlow testleri için

    // --- Enstrümante testler (cihaz/emülatör gerektirir) ---
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
