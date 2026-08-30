package com.chooseapp.app.di

import android.content.Context
import androidx.room.Room
import com.chooseapp.app.data.local.datastore.settingsDataStore
import com.chooseapp.app.data.local.room.AppDatabase
import com.chooseapp.app.data.repository.DataStoreSettingsRepository
import com.chooseapp.app.data.repository.RoomHistoryRepository
import com.chooseapp.app.data.repository.RoomOptionListRepository
import com.chooseapp.app.domain.repository.HistoryRepository
import com.chooseapp.app.domain.repository.OptionListRepository
import com.chooseapp.app.domain.repository.SettingsRepository
import com.chooseapp.app.domain.usecase.GenerateEliminationSequenceUseCase
import com.chooseapp.app.domain.usecase.PickInstantWinnerUseCase
import com.chooseapp.app.domain.usecase.ValidateOptionsUseCase

/**
 * Uygulamanın manuel Dependency Injection (DI) konteyneri.
 *
 * "DI konteyneri" ne demek? Bağımlılıkların (Room, DataStore, Repository'ler,
 * UseCase'ler) nasıl oluşturulacağını ve birbirine nasıl bağlanacağını tek bir
 * yerde toplayan bir sınıf. Bunu bir DI kütüphanesi (Hilt/Koin) kullanmadan
 * elle yazıyoruz; planımızdaki "mümkünse dışa bağımlılık olmasın, öğretim
 * amaçlı DI'ın kendisini sihirsiz göstermek istiyoruz" kararının doğrudan
 * sonucu (bkz. plan dosyası "Karar Noktaları").
 *
 * C#/.NET analojisi: ASP.NET Core'daki `IServiceCollection`/`Startup.
 * ConfigureServices()` ile aynı amaca hizmet eder ("hangi arayüz hangi somut
 * sınıfla karşılanacak?"), ama orada bunu bir framework (reflection tabanlı
 * bir container) yapar; burada bunu sadece Kotlin'in constructor'ları ve
 * `by lazy` ile, hiçbir "sihir" (reflection, anotasyon işleme) olmadan elle
 * yapıyoruz. Bu da her bağımlılığın nereden geldiğini tam olarak
 * görebilmenizi sağlıyor: bir IDE'de "Go to definition" ile buraya
 * geldiğinizde, "demek ki OptionListRepository burada, Room ile kuruluyormuş"
 * diye açıkça görürsünüz (Hilt'te bu bağlantı anotasyonlar arasında gizli
 * kalır).
 *
 * @param appContext Uygulamanın yaşam boyu (application-scoped) context'i.
 *   Bilerek `Context` (herhangi bir Activity context'i değil) alıyoruz, çünkü
 *   bu konteyner Activity'lerden daha uzun yaşayacak (bkz. [ChooseApp]
 *   tarafından oluşturulma şekli); bir Activity context'i tutmak bellek
 *   sızıntısına (memory leak) yol açardı.
 */
class AppContainer(private val appContext: Context) {

    // --- Alt seviye (Room/DataStore) örnekleri ---

    /**
     * `by lazy`: bu değer ilk erişildiğinde (uygulama açılır açılmaz değil)
     * bir kez hesaplanır ve sonrasında önbellekten döner, tıpkı C#'taki
     * `Lazy<T>` sınıfı gibi. Room veritabanını açmak (disk I/O) ucuz olmadığı
     * için, buna gerçekten ihtiyaç duyulana kadar erteliyoruz.
     */
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME,
        ).build()
    }

    // --- Repository'ler: domain arayüzlerini gerçek implementasyonlarıyla eşliyoruz ---

    /** Domain'in `OptionListRepository` arayüzünü, Room tabanlı gerçek implementasyonla karşılıyoruz. */
    val optionListRepository: OptionListRepository by lazy {
        RoomOptionListRepository(database.optionListDao())
    }

    val historyRepository: HistoryRepository by lazy {
        RoomHistoryRepository(database.decisionHistoryDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        // `appContext.settingsDataStore`: bkz. SettingsDataStoreProvider.kt,
        // Context üzerinde tanımlı extension property'yi burada kullanıyoruz.
        DataStoreSettingsRepository(appContext.settingsDataStore)
    }

    // --- Use-case'ler: Faz 1'de yazılan saf domain sınıfları ---
    // Bunlar durumsuz (stateless) olduğu için normalde her seferinde
    // `ValidateOptionsUseCase()` ile yeni bir örnek oluşturmak da sorun
    // olmazdı; yine de tüm bağımlılık grafiğinin tek bir yerden (bu
    // konteynerden) akmasını sağlamak için burada da merkezi olarak
    // tanımlıyoruz. ViewModel'ler (Faz 4) bu sınıfları hiçbir zaman kendi
    // başlarına `new`lamayacak.

    val validateOptionsUseCase: ValidateOptionsUseCase by lazy { ValidateOptionsUseCase() }

    val pickInstantWinnerUseCase: PickInstantWinnerUseCase by lazy { PickInstantWinnerUseCase() }

    val generateEliminationSequenceUseCase: GenerateEliminationSequenceUseCase by lazy {
        GenerateEliminationSequenceUseCase()
    }
}
