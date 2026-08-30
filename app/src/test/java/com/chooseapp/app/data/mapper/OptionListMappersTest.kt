package com.chooseapp.app.data.mapper

import com.chooseapp.app.data.local.room.OptionEntity
import com.chooseapp.app.data.local.room.OptionListEntity
import com.chooseapp.app.data.local.room.OptionListWithOptions
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import com.chooseapp.app.domain.model.SavedOptionList
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Mapper fonksiyonları saf (side-effect'siz) fonksiyonlar olduğu için, Room'un
 * kendisini (gerçek bir veritabanı) hiç çalıştırmadan, düz JVM birim testleriyle
 * test edilebilirler. Room anotasyonları sadece derleme-zamanı meta veridir,
 * bu sınıfları elle `new`lemek (Kotlin'de constructor çağırmak) hiçbir Android
 * çalışma zamanı gerektirmez.
 */
class OptionListMappersTest {

    @Test
    fun `entity domain donusumu sirayi position alanina gore korur`() {
        val listEntity = OptionListEntity(id = "list-1", name = "Akşam Yemeği", createdAtEpochMillis = 1_000L)
        // Kasıtlı olarak karışık sırada veriyoruz; mapper'ın `position`
        // alanına göre yeniden sıraladığını doğrulamak için.
        val optionEntities = listOf(
            OptionEntity(id = "opt-b", listId = "list-1", label = "Burger", colorHex = null, position = 1),
            OptionEntity(id = "opt-a", listId = "list-1", label = "Pizza", colorHex = null, position = 0),
        )

        val domain = OptionListWithOptions(list = listEntity, options = optionEntities).toDomain()

        assertEquals(listOf("Pizza", "Burger"), domain.options.map { it.label })
        assertEquals(Instant.ofEpochMilli(1_000L), domain.createdAt)
    }

    @Test
    fun `domain modelden entity ye donusum secenek sirasini position olarak yazar`() {
        val savedList = SavedOptionList(
            id = "list-1",
            name = "Akşam Yemeği",
            options = listOf(
                Option(id = OptionId("opt-a"), label = "Pizza"),
                Option(id = OptionId("opt-b"), label = "Burger"),
            ),
            createdAt = Instant.ofEpochMilli(2_000L),
        )

        val optionEntities = savedList.toOptionEntities()

        assertEquals(0, optionEntities.first { it.id == "opt-a" }.position)
        assertEquals(1, optionEntities.first { it.id == "opt-b" }.position)
        assertEquals("list-1", savedList.toListEntity().id)
    }
}
