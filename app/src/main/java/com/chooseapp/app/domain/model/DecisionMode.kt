package com.chooseapp.app.domain.model

/**
 * Kullanıcının seçebileceği iki ana çalışma modu (plandaki "Mod A" ve "Mod B").
 *
 * `sealed interface`: C#'taki `enum`'a benzer ama çok daha güçlüdür. Her iki
 * alt tipin de şu an ekstra veri taşımasına gerek yok, bu yüzden `data object`
 * kullanıyoruz (Kotlin'de "veri taşımayan ama `equals`/`toString` gibi
 * otomatik üretilen tekil bir nesne" demek). İleride, örneğin `Elimination`
 * moduna "eleme hızı" gibi mod-özel bir parametre eklemek istersek, sadece o
 * alt tipi `data class Elimination(val stepDelayMillis: Long)` şeklinde
 * değiştirmemiz yeterli olur; `when` bloklarını kullanan tüm kod derleyici
 * tarafından "yeni durumu da ele al" diye uyarılır (exhaustive `when`).
 */
sealed interface DecisionMode {
    /** Mod A, Anında Kazanım: sistem tek seferde doğrudan bir kazanan seçer. */
    data object Instant : DecisionMode

    /** Mod B, Eleme Sistemi: seçenekler teker teker elenir, son kalan kazanır. */
    data object Elimination : DecisionMode
}
