package com.chooseapp.app.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Hilt kullanmadığımız için, Compose'un `viewModel()` fonksiyonuna bu
 * ViewModel'i nasıl oluşturacağını elle söylememiz gerekiyor. Bu genel
 * (generic) fabrika sınıfı tam olarak bunu yapar.
 *
 * Kullanımı (Faz 5'te ekranlarda): her ekran, kendi ViewModel'ini
 * `AppContainer`'daki bağımlılıklarla nasıl kuracağını bilen küçük bir
 * lambda geçirir:
 * ```kotlin
 * val viewModel: SelectionViewModel = viewModel(
 *     factory = ViewModelFactory {
 *         SelectionViewModel(
 *             container.pickInstantWinnerUseCase,
 *             container.generateEliminationSequenceUseCase,
 *             container.historyRepository,
 *         )
 *     },
 * )
 * ```
 *
 * C#/.NET analojisi: ASP.NET Core'daki `IServiceProvider.GetService<T>()`
 * çağrısının yaptığı işe benzer bir amaca hizmet eder. "Bu tipi nasıl inşa
 * edeceğimi biliyorum" bilgisini merkezi bir yerde tutar, ama burada
 * reflection yoktur, sadece düz bir lambda çağrısı vardır.
 *
 * @param create ViewModel'in nasıl oluşturulacağını bilen fonksiyon.
 *   Generic olarak `() -> ViewModel` alıyoruz (belirli bir ViewModel tipine
 *   bağlı değil), bu sayede tek bir `ViewModelFactory` sınıfı, projedeki
 *   tüm ViewModel'ler için yeniden kullanılabilir.
 */
class ViewModelFactory(
    private val create: () -> ViewModel,
) : ViewModelProvider.Factory {

    // `@Suppress("UNCHECKED_CAST")`: Kotlin derleyicisine, bu tip dönüşümünün
    // bilerek ve güvenli olduğunu söylüyoruz. Güvenli olmasının sebebi: bu
    // factory'yi çağıran kod zaten doğru tipte bir `create` lambdası verdi
    // (yukarıdaki kullanım örneğinde olduğu gibi), yani `T` ile `create()`'in
    // ürettiği tip her zaman eşleşir, sadece Kotlin'in tip sistemi bunu
    // statik olarak kanıtlayamaz (çünkü `ViewModelProvider.Factory` arayüzü
    // Android tarafından bu şekilde tasarlanmış).
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = create() as T
}
