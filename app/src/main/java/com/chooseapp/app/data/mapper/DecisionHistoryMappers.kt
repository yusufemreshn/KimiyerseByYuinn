package com.chooseapp.app.data.mapper

import com.chooseapp.app.data.local.room.DecisionHistoryEntity
import com.chooseapp.app.domain.model.DecisionHistoryEntry
import com.chooseapp.app.domain.model.DecisionMode
import java.time.Instant

/** [DecisionMode]'u, Room'da saklanabilecek basit bir metne çevirir. */
private fun DecisionMode.toStorageString(): String = when (this) {
    // `when` burada bir değer üretir (expression), C#'taki `switch`
    // expression'a benzer, ama `sealed interface` sayesinde derleyici tüm alt
    // tiplerin ele alındığını garanti eder. Bir `DecisionMode` alt tipi
    // eklenip burası güncellenmezse kod derlenmez; hatayı çalışma zamanını
    // beklemeden anında yakalarız.
    DecisionMode.Instant -> "INSTANT"
    DecisionMode.Elimination -> "ELIMINATION"
}

/** Room'dan okunan metni tekrar [DecisionMode]'a çevirir. */
private fun String.toDecisionMode(): DecisionMode = when (this) {
    "INSTANT" -> DecisionMode.Instant
    "ELIMINATION" -> DecisionMode.Elimination
    // Buraya asla ulaşılmamalı (yazdığımız tek yer yukarıdaki `toStorageString`).
    // Yine de veritabanı elle/başka bir sürümle bozulursa sessizce yanlış
    // davranmak yerine açıkça hata fırlatmayı tercih ediyoruz.
    else -> error("Bilinmeyen DecisionMode değeri veritabanında bulundu: $this")
}

fun DecisionHistoryEntity.toDomain(): DecisionHistoryEntry = DecisionHistoryEntry(
    id = id,
    sourceListId = sourceListId,
    mode = mode.toDecisionMode(),
    winnerLabel = winnerLabel,
    occurredAt = Instant.ofEpochMilli(occurredAtEpochMillis),
)

fun DecisionHistoryEntry.toEntity(): DecisionHistoryEntity = DecisionHistoryEntity(
    id = id,
    sourceListId = sourceListId,
    mode = mode.toStorageString(),
    winnerLabel = winnerLabel,
    occurredAtEpochMillis = occurredAt.toEpochMilli(),
)
