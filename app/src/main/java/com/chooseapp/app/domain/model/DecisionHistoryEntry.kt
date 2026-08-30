package com.chooseapp.app.domain.model

import java.time.Instant

/**
 * Geçmişte alınmış bir kararın kaydı (Geçmiş ekranında listelenir).
 *
 * @property id Benzersiz kimlik.
 * @property sourceListId Bu karar hangi kayıtlı listeden (varsa) üretildi;
 *   kullanıcı kayıtlı bir liste kullanmadan tek seferlik seçenekler girmiş
 *   olabileceği için `null` olabilir.
 * @property mode Kararın hangi modla ([DecisionMode]) alındığı.
 * @property winnerLabel Kazanan seçeneğin metni (o anki haliyle dondurulmuş
 *   bir kopyası; orijinal [Option] silinse/değişse bile geçmiş kaydı bozulmaz).
 * @property occurredAt Kararın alındığı zaman.
 */
data class DecisionHistoryEntry(
    val id: String,
    val sourceListId: String?,
    val mode: DecisionMode,
    val winnerLabel: String,
    val occurredAt: Instant,
)
