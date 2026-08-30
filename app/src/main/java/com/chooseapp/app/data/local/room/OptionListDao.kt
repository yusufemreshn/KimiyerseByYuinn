package com.chooseapp.app.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * `@Dao`: "Data Access Object". Room'a bu arayüzün implementasyonunu derleme
 * zamanında (KSP ile) otomatik üretmesini söyler. Biz sadece "ne istediğimizi"
 * (metod imzaları + SQL anotasyonları) yazarız, Room "nasıl yapılacağını"
 * (JDBC benzeri düşük seviye SQLite çağrıları) üretir. EF Core'daki bir
 * `DbContext` üzerinde LINQ sorgusu yazmaya benzer bir rahatlık sağlar, ama
 * SQL burada daha açık ve elle yazılmış durumda.
 */
@Dao
interface OptionListDao {

    /**
     * Tüm kayıtlı listeleri, seçenekleriyle birlikte, en yeniden en eskiye
     * sıralı olarak getirir. `Flow<...>` dönüş tipi sayesinde, tablo
     * değiştiğinde (ör. yeni bir liste kaydedildiğinde) bu akışı dinleyen
     * herkese otomatik olarak yeni bir değer yayınlanır; elle "yeniden
     * sorgula" çağrısı yapmaya gerek yok.
     *
     * `@Transaction`: `@Relation` ile ilişkili sorguların (bkz.
     * [OptionListWithOptions]) tutarlı bir anlık görüntü (snapshot) olarak
     * okunmasını garanti eder, iki ayrı sorgu arasında veritabanı değişirse
     * tutarsız bir sonuç almayı önler.
     */
    @Transaction
    @Query("SELECT * FROM option_lists ORDER BY createdAtEpochMillis DESC")
    fun observeAllWithOptions(): Flow<List<OptionListWithOptions>>

    /**
     * `OnConflictStrategy.REPLACE`: aynı `id`'ye sahip bir kayıt zaten varsa
     * onu silip yerine yenisini yazar. Bu da "insert veya update" (yaygın
     * adıyla "upsert") davranışını tek bir çağrıyla elde etmemizi sağlar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: OptionListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<OptionEntity>)

    /** Bir listeye ait tüm seçenekleri siler (yeniden yazmadan önce temiz bir sayfa açmak için). */
    @Query("DELETE FROM options WHERE listId = :listId")
    suspend fun deleteOptionsForList(listId: String)

    @Delete
    suspend fun deleteList(list: OptionListEntity)

    @Query("DELETE FROM option_lists WHERE id = :listId")
    suspend fun deleteListById(listId: String)

    /**
     * Bir listeyi ve seçeneklerini tek bir atomik işlemde kaydeder.
     *
     * Bu, Kotlin'e özgü bir Room özelliğidir: `@Dao` arayüzü içinde, arayüzün
     * diğer (soyut) metodlarını çağıran somut bir gövde (`{ }`) yazabiliyoruz.
     * Bu bir "default interface method"dur (Java 8+/Kotlin interface'lerinde
     * mevcut, C#'taki "default interface implementation" ile aynı fikir).
     * Room, bu metodun içindeki tüm veritabanı çağrılarını `@Transaction`
     * sayesinde tek bir atomik birim olarak çalıştırır: ya hepsi başarılı
     * olur ya da hiçbiri uygulanmaz (ör. uygulama bu işlem ortasında çökerse,
     * yarım kalmış/tutarsız bir liste asla diskte kalmaz).
     */
    @Transaction
    suspend fun upsertListWithOptions(list: OptionListEntity, options: List<OptionEntity>) {
        insertList(list)
        // Önce eski seçenekleri temizliyoruz. Bu, kullanıcı bir seçeneği
        // silerek güncellediğinde (ör. 5 seçenekten 4'e düşürdüğünde),
        // silinen 5. seçeneğin veritabanında yetim olarak kalmamasını sağlar.
        deleteOptionsForList(list.id)
        insertOptions(options)
    }
}
