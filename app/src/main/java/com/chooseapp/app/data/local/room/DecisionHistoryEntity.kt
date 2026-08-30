package com.chooseapp.app.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Geçmişte alınmış bir kararın veritabanı satırı.
 *
 * @property mode [com.chooseapp.app.domain.model.DecisionMode]'un metin
 *   karşılığı (`"INSTANT"` / `"ELIMINATION"`). Room'a özel bir
 *   `TypeConverter` yazmak yerine bilinçli olarak basit bir `String`
 *   kullanıyoruz; bu hem daha az kod hem de veritabanını doğrudan (ör.
 *   `adb shell` ile) incelerken okunabilir kalmasını sağlıyor. Dönüşüm
 *   `data/mapper/DecisionHistoryMappers.kt` içinde yapılıyor.
 */
@Entity(tableName = "decision_history")
data class DecisionHistoryEntity(
    @PrimaryKey val id: String,
    val sourceListId: String?,
    val mode: String,
    val winnerLabel: String,
    val occurredAtEpochMillis: Long,
)
