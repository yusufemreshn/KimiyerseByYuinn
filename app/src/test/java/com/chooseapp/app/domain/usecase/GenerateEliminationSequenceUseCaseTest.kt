package com.chooseapp.app.domain.usecase

import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateEliminationSequenceUseCaseTest {

    private fun option(label: String) = Option(id = OptionId(label), label = label)

    @Test
    fun `eleme sirasi tam olarak N eleman icerir`() {
        val options = (1..7).map { option("Secenek $it") }

        val result = GenerateEliminationSequenceUseCase(random = Random(seed = 5))(options)

        // N seçenek varsa N-1 eleme olayı olur (her adımda bir tanesi elenir),
        // ama eliminationOrder listesi kazananı da içerdiği için toplam N eleman taşır.
        assertEquals(options.size, result.eliminationOrder.size)
    }

    @Test
    fun `kazanan eleme sirasindaki son elemandir`() {
        val options = (1..5).map { option("Secenek $it") }

        val result = GenerateEliminationSequenceUseCase(random = Random(seed = 9))(options)

        assertEquals(result.eliminationOrder.last(), result.winner)
    }

    @Test
    fun `orijinal seceneklerin hepsi eleme sirasinda tam olarak bir kez gecer`() {
        val options = (1..12).map { option("Secenek $it") }

        val result = GenerateEliminationSequenceUseCase(random = Random(seed = 123))(options)

        // Bir Set'e dönüştürünce eleman sayısı değişmediyse, tekrar eden
        // (veya kaybolan) bir eleman yok demektir; permütasyonun tam ve
        // eksiksiz olduğunu doğrulayan tek satırlık bir kontrol.
        assertEquals(options.toSet(), result.eliminationOrder.toSet())
        assertEquals(options.size, result.eliminationOrder.size)
    }

    @Test
    fun `sabit tohumlu Random ile eleme sirasi deterministiktir`() {
        val options = (1..6).map { option("Secenek $it") }

        val result1 = GenerateEliminationSequenceUseCase(random = Random(seed = 77))(options)
        val result2 = GenerateEliminationSequenceUseCase(random = Random(seed = 77))(options)

        assertEquals(result1.eliminationOrder, result2.eliminationOrder)
    }

    @Test
    fun `tek elemanli listede sifir eleme ile aninda kazanan belirlenir`() {
        val onlyOption = option("Tek Secenek")

        val result = GenerateEliminationSequenceUseCase(random = Random(seed = 3))(listOf(onlyOption))

        assertEquals(listOf(onlyOption), result.eliminationOrder)
        assertEquals(onlyOption, result.winner)
    }

    @Test
    fun `farkli tohumlar genellikle farkli siralar uretir`() {
        val options = (1..8).map { option("Secenek $it") }

        val orders = (0..9).map { seed ->
            GenerateEliminationSequenceUseCase(random = Random(seed = seed))(options).eliminationOrder
        }

        // 10 farklı tohumun hepsinin aynı sırayı üretmesi istatistiksel olarak
        // imkansıza yakındır (8! = 40320 olası sıralama); bu da shuffled()'ın
        // gerçekten rastgelelik ürettiğini (sabit bir sıra döndürmediğini) doğrular.
        assertTrue(orders.toSet().size > 1)
    }
}
