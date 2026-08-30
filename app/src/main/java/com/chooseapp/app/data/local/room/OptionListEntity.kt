package com.chooseapp.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room "Entity"si: bir veritabanı tablosunu temsil eden sınıf. `@Entity`
 * anotasyonu, Room'a "bu sınıfa karşılık gelen bir tablo oluştur" der.
 * C#/EF Core'daki bir `DbSet<T>` için tanımlanan Entity sınıfına birebir
 * karşılık gelir.
 *
 * Önemli: bu sınıf `data/` paketinde yaşar, `domain/` paketinde değil.
 * `domain.model.SavedOptionList` (Faz 1) buna hiç benzemiyor bile
 * görünebilir; aralarındaki dönüşümü `data/mapper/OptionListMappers.kt`
 * (bu fazda ayrıca yazılacak) yapıyor. Bu ayrım sayesinde, yarın Room'u
 * başka bir veritabanı teknolojisiyle değiştirsek bile `domain` katmanında
 * tek satır değişmez.
 *
 * @property id Birincil anahtar (`@PrimaryKey`), C#/EF Core'daki `[Key]`
 *   anotasyonuyla aynı işi görür.
 * @property name Kullanıcının listeye verdiği isim.
 * @property createdAtEpochMillis Oluşturulma zamanı, UNIX epoch'tan bu yana
 *   geçen milisaniye olarak saklanır (SQLite'ın doğal olarak `Instant` gibi
 *   zengin bir tarih tipini desteklememesi nedeniyle basit bir `Long`
 *   kullanıyoruz, mapper bu `Long`'u domain'deki `Instant`'a çevirir).
 */
@Entity(tableName = "option_lists")
data class OptionListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAtEpochMillis: Long,
)
