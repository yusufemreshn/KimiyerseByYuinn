package com.chooseapp.app.data.local.room

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Room'un "ilişkili sorgu" (relation) sonucu: bir [OptionListEntity] ile ona
 * ait tüm [OptionEntity] satırlarını tek bir Kotlin nesnesinde birleştirir.
 *
 * `@Embedded`: `list` alanının sütunlarının, bu sınıfın kendi sütunlarıymış
 * gibi düz bir şekilde ele alınmasını sağlar (EF Core'daki "owned entity"ye
 * benzer bir kavram).
 * `@Relation`: Room'a "ayrıca, `options` tablosunda `listId`'si bu `list.id`'ye
 * eşit olan tüm satırları da getir ve buraya bir liste olarak doldur" der.
 * Bu, iki ayrı SQL sorgusuyla (biri liste için, biri seçenekler için)
 * gerçekleştirilir, ama Room bunu bizim için otomatik yönetir; elle `JOIN`
 * yazıp sonucu elle gruplamamıza gerek kalmaz.
 */
data class OptionListWithOptions(
    @Embedded val list: OptionListEntity,
    @Relation(parentColumn = "id", entityColumn = "listId")
    val options: List<OptionEntity>,
)
