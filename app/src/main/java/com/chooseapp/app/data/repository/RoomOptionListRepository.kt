package com.chooseapp.app.data.repository

import com.chooseapp.app.data.local.room.OptionListDao
import com.chooseapp.app.data.mapper.toDomain
import com.chooseapp.app.data.mapper.toListEntity
import com.chooseapp.app.data.mapper.toOptionEntities
import com.chooseapp.app.domain.model.SavedOptionList
import com.chooseapp.app.domain.repository.OptionListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [OptionListRepository]'nin Room ile yazılmış GERÇEK implementasyonu.
 *
 * Bu sınıf, `domain/repository/OptionListRepository.kt` içindeki arayüzü
 * implement eder; yani `data`, `domain`'i import eder, asla tersi değil
 * (bkz. CODE_EXPLANATION.md bölüm 1, "Bağımlılık yönü kritik"). Bu sınıfın
 * dışarıdan (ör. bir ViewModel'den) kullanılan her metodu, imzasında (dönüş
 * tipinde, parametrelerinde) sadece domain modelleri taşır; çağıran kod
 * `OptionEntity` diye bir tipin var olduğunu bile bilmez.
 *
 * @param dao Room tarafından KSP ile otomatik üretilen DAO implementasyonu.
 *   Bu sınıfa constructor'dan enjekte ediliyor (Faz 3'te `AppContainer`
 *   tarafından), böylece bu repository testlerde sahte (fake/mock) bir DAO
 *   ile de kolayca test edilebilir hale gelir.
 */
class RoomOptionListRepository(
    private val dao: OptionListDao,
) : OptionListRepository {

    override fun observeAll(): Flow<List<SavedOptionList>> =
        // Flow.map: DAO'dan gelen Room Entity akışını, her yeni değer
        // geldiğinde otomatik olarak domain modeline çeviren bir "dönüştürücü
        // boru hattı" kurar. C#'taki LINQ `.Select()`'in, ama zaman içinde
        // akan bir diziye uygulanmış hali gibi düşünülebilir.
        dao.observeAllWithOptions().map { entities -> entities.map { it.toDomain() } }

    override suspend fun save(list: SavedOptionList) {
        dao.upsertListWithOptions(list.toListEntity(), list.toOptionEntities())
    }

    override suspend fun delete(listId: String) {
        // OptionEntity satırları, OptionListEntity üzerindeki
        // `onDelete = CASCADE` yabancı anahtar kuralı sayesinde otomatik
        // silinir; burada elle "önce seçenekleri sil" çağrısı yapmamıza gerek yok.
        dao.deleteListById(listId)
    }
}
