package com.chooseapp.app.data.mapper

import com.chooseapp.app.data.local.room.OptionEntity
import com.chooseapp.app.data.local.room.OptionListEntity
import com.chooseapp.app.data.local.room.OptionListWithOptions
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import com.chooseapp.app.domain.model.SavedOptionList
import java.time.Instant

// Bu dosya, Room Entity'leri (data katmanı) ile domain modelleri (Faz 1)
// arasındaki dönüşümü yapan "mapper" fonksiyonlarını içerir. Clean
// Architecture'daki sınırı koruyan kritik bir dosyadır: bu satırın ötesinde
// (domain/repository implementasyonlarında) artık Room tipi görünmez.
//
// Bir "OptionMapper" sınıfı yerine extension function olarak yazıyoruz
// (`fun OptionEntity.toDomain()`), çünkü bu dönüşümlerin kendi başlarına bir
// durumu (state) yok, sadece girdiden çıktı üreten saf fonksiyonlar. Kotlin'de
// bu tür "girdi -> çıktı" dönüşümlerini bir sınıf örneği oluşturmadan,
// doğrudan ilgili tipin üzerinde çağrılabilir hale getirmek
// (`entity.toDomain()`) yaygın ve okunaklı bir idiomdur.

/** Tek bir [OptionEntity] satırını domain'in [Option] modeline çevirir. */
fun OptionEntity.toDomain(): Option = Option(
    id = OptionId(id),
    label = label,
    colorHex = colorHex,
)

/**
 * Room'un ilişkili sorgu sonucunu ([OptionListWithOptions]) domain'in
 * [SavedOptionList] modeline çevirir.
 */
fun OptionListWithOptions.toDomain(): SavedOptionList = SavedOptionList(
    id = list.id,
    name = list.name,
    // `position` alanına göre sıralıyoruz. Room'un ilişkili sorgusu satırları
    // hangi sırada döndüreceğini garanti etmez, bu yüzden kullanıcının
    // girdiği sırayı korumak için elle sıralamamız gerekiyor.
    options = options.sortedBy { it.position }.map { it.toDomain() },
    createdAt = Instant.ofEpochMilli(list.createdAtEpochMillis),
)

/** [SavedOptionList]'in "liste" kısmını [OptionListEntity]'ye çevirir. */
fun SavedOptionList.toListEntity(): OptionListEntity = OptionListEntity(
    id = id,
    name = name,
    createdAtEpochMillis = createdAt.toEpochMilli(),
)

/**
 * [SavedOptionList]'in seçeneklerini [OptionEntity] satırlarına çevirir.
 * `mapIndexed`, her seçeneğin listedeki sırasını (`index`) `position`
 * alanına yazmamızı sağlar, böylece Room'dan geri okunduğunda sıra korunur.
 */
fun SavedOptionList.toOptionEntities(): List<OptionEntity> = options.mapIndexed { index, option ->
    OptionEntity(
        id = option.id.value,
        listId = id,
        label = option.label,
        colorHex = option.colorHex,
        position = index,
    )
}
