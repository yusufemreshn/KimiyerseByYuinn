package com.chooseapp.app.domain.repository

import com.chooseapp.app.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * Kullanıcı ayarlarına (tema, varsayılan görsel mod, azaltılmış hareket vb.)
 * erişimi soyutlayan arayüz. Gerçek implementasyonu Faz 2'de DataStore
 * kullanarak `data/repository/DataStoreSettingsRepository.kt` içinde yazılacak.
 */
interface SettingsRepository {

    /** Güncel ayarları, DEĞİŞTİKÇE otomatik güncellenen bir akış olarak verir. */
    fun observeSettings(): Flow<AppSettings>

    /** Ayarları tamamen günceller (UI, güncel [AppSettings]'i `copy()` ile değiştirip burayı çağırır). */
    suspend fun updateSettings(settings: AppSettings)
}
