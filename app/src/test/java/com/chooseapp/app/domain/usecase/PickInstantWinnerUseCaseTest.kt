package com.chooseapp.app.domain.usecase

import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PickInstantWinnerUseCaseTest {

    private fun option(label: String) = Option(id = OptionId(label), label = label)

    @Test
    fun `sabit tohumlu Random ile sonuc deterministiktir`() {
        // Aynı tohuma (seed) sahip iki ayrı Random örneği, aynı çağrı sırasında
        // her zaman aynı sayı dizisini üretir; bu yüzden aynı seed ile iki kez
        // çalıştırınca aynı kazananı beklemek geçerli bir testtir.
        val options = listOf(option("A"), option("B"), option("C"), option("D"))

        val winner1 = PickInstantWinnerUseCase(random = Random(seed = 42))(options)
        val winner2 = PickInstantWinnerUseCase(random = Random(seed = 42))(options)

        assertEquals(winner1, winner2)
    }

    @Test
    fun `tek elemanli listede o eleman kazanir`() {
        val onlyOption = option("Tek Secenek")

        val winner = PickInstantWinnerUseCase(random = Random(seed = 1))(listOf(onlyOption))

        assertEquals(onlyOption, winner)
    }

    @Test
    fun `secilen kazanan her zaman verilen listenin bir elemanidir`() {
        val options = (1..10).map { option("Secenek $it") }

        // Farklı tohumlarla defalarca çalıştırıp, kazananın her seferinde
        // orijinal listeden biri olduğunu doğruluyoruz (listenin dışında bir
        // değer üretmediğinden emin olmak için).
        repeat(20) { iteration ->
            val winner = PickInstantWinnerUseCase(random = Random(seed = iteration))(options)
            assertTrue(winner in options)
        }
    }
}
