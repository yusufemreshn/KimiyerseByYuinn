package com.chooseapp.app.domain.repository

import com.chooseapp.app.domain.model.SavedOptionList
import kotlinx.coroutines.flow.Flow

/**
 * Kullanıcının kaydettiği seçenek listelerine erişimi soyutlayan arayüz.
 *
 * Bu bir arayüz (interface); gerçek implementasyonu (Room kullanarak) Faz 2'de
 * `data/repository/RoomOptionListRepository.kt` içinde yazılacak. Domain
 * katmanı (ve onu kullanan ViewModel'ler) sadece bu arayüzü bilir; verinin
 * Room mu, düz bir dosya mı, yoksa bellekte mi tutulduğunu bilmez. Bu da
 * Clean Architecture'ın "Dependency Inversion" ilkesinin ta kendisidir
 * (bkz. CODE_EXPLANATION.md bölüm 1); C#'ta bir `IRepository` arayüzünü
 * `Application`/`Domain` katmanında tanımlayıp `Infrastructure` katmanında
 * implement etmenizle birebir aynı fikir.
 *
 * `Flow<T>`: Kotlin coroutines'in bir parçası olan, "zaman içinde birden
 * fazla değer yayınlayabilen" bir akış tipidir. Burada `observeAll()`
 * çağrıldığı anda bir liste döndürmez; bunun yerine, veritabanındaki
 * listeler her değiştiğinde otomatik olarak yeni bir değer yayınlayan canlı
 * bir "abonelik" döndürür. C#'ta en yakın benzetme `IObservable<T>`
 * (Reactive Extensions) olurdu.
 */
interface OptionListRepository {

    /** Kayıtlı tüm seçenek listelerini, değiştikçe otomatik güncellenen bir akış olarak verir. */
    fun observeAll(): Flow<List<SavedOptionList>>

    /**
     * Bir listeyi kaydeder/günceller (aynı `id`'ye sahip bir liste zaten
     * varsa üzerine yazılır, "upsert" davranışı).
     *
     * `suspend fun`: bu işlemin (disk/veritabanı erişimi olduğu için) zaman
     * alabileceğini ve bir coroutine içinden çağrılması gerektiğini belirtir.
     * C#'taki `async Task SaveAsync(...)` ile kavramsal olarak aynı şeydir,
     * ama Kotlin'de "askıya alınabilir" fonksiyonlar dilin kendisine
     * gömülüdür (ekstra bir `Task<T>` sarmalayıcı tipi yoktur).
     */
    suspend fun save(list: SavedOptionList)

    /** Belirtilen kimlikteki listeyi siler. */
    suspend fun delete(listId: String)
}
