package com.chooseapp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooseapp.app.di.LocalAppContainer
import com.chooseapp.app.domain.model.AppSettings
import com.chooseapp.app.ui.navigation.ChooseNavHost
import com.chooseapp.app.ui.theme.ChooseAppTheme
import com.chooseapp.app.ui.theme.toColorOrNull

/**
 * Uygulamanın tek Activity'si. Compose mimarisinde, C#/WinForms'taki gibi her
 * ekran için ayrı bir Activity/Form açmak yerine, tek bir Activity içinde
 * [ChooseNavHost] ile ekranlar arasında Compose seviyesinde geçiş yapılır.
 * Activity burada sadece Compose UI ağacını Android sistemine bağlayan bir
 * köprü görevi görür.
 *
 * `ComponentActivity`, Jetpack Compose'un çalışması için yeterli olan minimum
 * Activity temelidir; eski `AppCompatActivity`'ye ihtiyaç yoktur, bu da bir
 * bağımlılık daha az demektir.
 */
class MainActivity : ComponentActivity() {

    // Activity ilk oluşturulduğunda (uygulama açıldığında) sistem tarafından
    // çağrılan yaşam döngüsü metodu. `savedInstanceState`, ekran döndürme gibi
    // durumlarda önceki durumu geri yüklemek için kullanılabilir; C#'taki
    // "state restoration" kavramına benzer, ama Android'de framework seviyesinde
    // daha önemlidir çünkü Activity'ler bellek baskısı altında sistem
    // tarafından tamamen yok edilip yeniden oluşturulabilir.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // Android çerçevesinin standart başlangıç mantığı

        // Uygulamanın sistem çubuklarının (status/navigation bar) arkasına kadar
        // çizim yapabilmesini sağlar. Modern, "kenardan kenara" (edge-to-edge)
        // ve daha akıcı hissettiren bir görsel deneyim için kullanılıyor.
        enableEdgeToEdge()

        // `(application as ChooseApp).container`: Application sınıfında
        // `by lazy` ile tanımlı DI konteynerine burada tek bir yerden erişip
        // Compose ağacının tamamına CompositionLocalProvider ile dağıtıyoruz.
        // Bu sayede hiçbir Composable "application as ChooseApp" yazmak
        // zorunda kalmıyor, sadece `LocalAppContainer.current` yeterli.
        val appContainer = (application as ChooseApp).container

        // setContent: Bu Activity'nin ekranını Compose UI ile doldurur. İçindeki
        // lambda, Compose'un "kompozisyon" dediği süreçle çalışır: state
        // değiştiğinde bu blok (veya sadece etkilenen alt parçaları) otomatik
        // olarak yeniden çalıştırılır (recomposition). WinForms'taki gibi manuel
        // "Invalidate()/Refresh()" çağrısına gerek yok.
        setContent {
            CompositionLocalProvider(LocalAppContainer provides appContainer) {
                // Faz 7: kullanıcının Ayarlar'dan seçtiği tema tercihlerini
                // (dinamik renk açık/kapalı, özel tohum renk) burada tek bir
                // yerden okuyup `ChooseAppTheme`e aktarıyoruz. Bu sayede kullanıcı
                // ayarları değiştirdiği anda (DataStore → Flow → StateFlow →
                // `collectAsStateWithLifecycle`) tüm uygulama yeniden çizilir.
                val settings by appContainer.settingsRepository.observeSettings()
                    .collectAsStateWithLifecycle(initialValue = AppSettings())

                // Tüm ekranı ChooseAppTheme ile sarmalıyoruz ki alt Composable'lar
                // MaterialTheme.colorScheme / typography'ye erişebilsin.
                ChooseAppTheme(
                    dynamicColor = settings.useDynamicColor,
                    seedColor = settings.themeSeedColorHex?.toColorOrNull(),
                ) {
                    ChooseNavHost()
                }
            }
        }
    }
}
