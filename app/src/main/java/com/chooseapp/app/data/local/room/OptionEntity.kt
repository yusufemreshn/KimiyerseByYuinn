package com.chooseapp.app.data.local.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Bir seçenek listesine ait tek bir seçeneğin veritabanı satırı.
 *
 * `foreignKeys`: `listId` sütununun, `OptionListEntity`'nin `id`'sine işaret
 * eden bir yabancı anahtar olduğunu belirtir (EF Core'daki `[ForeignKey]`
 * ile aynı kavram), yani bir-çok ilişkisi (bir liste, çok sayıda seçenek).
 * `onDelete = CASCADE`: bir liste silindiğinde ona ait tüm seçeneklerin de
 * otomatik olarak silinmesini sağlar. Bu sayede `RoomOptionListRepository`
 * içinde "önce seçenekleri, sonra listeyi sil" gibi manuel bir sıralama
 * yazmamıza gerek kalmaz.
 * `Index("listId")`: bu sütun üzerinde sık sorgu yapılacağı (bir listenin
 * seçeneklerini bulmak) için bir veritabanı indeksi oluşturur; SQL
 * performansı için standart bir pratik.
 *
 * @property position Bu seçeneğin liste içindeki sırası. SQLite'ta satırların
 *   doğal bir sırası garanti edilmez, bu yüzden kullanıcının girdiği sırayı
 *   korumak için bu alanı elle tutuyoruz.
 */
@Entity(
    tableName = "options",
    foreignKeys = [
        ForeignKey(
            entity = OptionListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("listId")],
)
data class OptionEntity(
    @PrimaryKey val id: String,
    val listId: String,
    val label: String,
    val colorHex: String?,
    val position: Int,
)
