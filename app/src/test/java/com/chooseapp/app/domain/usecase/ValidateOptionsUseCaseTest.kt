package com.chooseapp.app.domain.usecase

import com.chooseapp.app.domain.model.DomainResult
import com.chooseapp.app.domain.model.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [ValidateOptionsUseCase] için birim testleri.
 *
 * Bu testler `app/src/test/` altında yaşıyor; yani cihaz/emülatör gerektirmez,
 * doğrudan geliştirme makinenizde JVM üzerinde saniyeler içinde çalışır
 * (`./gradlew testDebugUnitTest`). Bu, domain katmanının Android'e hiç
 * bağımlı olmamasının somut faydasıdır: C#'ta bir sınıf kütüphanesi
 * projesindeki birim testlerini çalıştırmaya çok benzer bir hız/izolasyon.
 */
class ValidateOptionsUseCaseTest {

    // Her testte taze bir örnek kullanmak için basit bir fabrika fonksiyonu.
    private fun createUseCase() = ValidateOptionsUseCase()

    @Test
    fun `bos metin iceren liste reddedilir`() {
        val result = createUseCase()(listOf("Pizza", "   ", "Burger"))

        assertTrue(result is DomainResult.Failure)
        assertEquals(ValidationError.EmptyText, (result as DomainResult.Failure).error)
    }

    @Test
    fun `buyuk kucuk harf farketmeksizin tekrar eden metin reddedilir`() {
        val result = createUseCase()(listOf("Pizza", "pizza", "Burger"))

        assertTrue(result is DomainResult.Failure)
        val error = (result as DomainResult.Failure).error
        assertTrue(error is ValidationError.DuplicateText)
        assertEquals("pizza", (error as ValidationError.DuplicateText).label)
    }

    @Test
    fun `asgari sayidan az secenek reddedilir`() {
        val result = createUseCase()(listOf("Tek Secenek"))

        assertTrue(result is DomainResult.Failure)
        val error = (result as DomainResult.Failure).error
        assertTrue(error is ValidationError.TooFewOptions)
        assertEquals(OptionRules.MIN_OPTIONS, (error as ValidationError.TooFewOptions).minimumRequired)
    }

    @Test
    fun `azami sayidan fazla secenek reddedilir`() {
        val tooMany = (1..OptionRules.MAX_OPTIONS + 1).map { "Secenek $it" }

        val result = createUseCase()(tooMany)

        assertTrue(result is DomainResult.Failure)
        val error = (result as DomainResult.Failure).error
        assertTrue(error is ValidationError.TooManyOptions)
        assertEquals(OptionRules.MAX_OPTIONS, (error as ValidationError.TooManyOptions).maximumAllowed)
    }

    @Test
    fun `gecerli ve baslangic-son bosluklu metinler kabul edilip temizlenir`() {
        val result = createUseCase()(listOf("  Pizza  ", "Burger"))

        assertTrue(result is DomainResult.Success)
        val options = (result as DomainResult.Success).value
        assertEquals(listOf("Pizza", "Burger"), options.map { it.label })
    }

    @Test
    fun `her secenege benzersiz bir kimlik atanir`() {
        val result = createUseCase()(listOf("Pizza", "Burger", "Sushi"))

        val options = (result as DomainResult.Success).value
        val uniqueIdCount = options.map { it.id }.toSet().size
        assertEquals(options.size, uniqueIdCount)
    }
}
