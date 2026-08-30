package com.chooseapp.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooseapp.app.domain.model.AppSettings
import com.chooseapp.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Ayarlar ekranının ViewModel'i (tema, varsayılan mod, eleme hızı, azaltılmış hareket vb.). */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settingsState: StateFlow<AppSettings> = settingsRepository.observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            // Bkz. HistoryViewModel üzerindeki açıklama, aynı desen.
            initialValue = AppSettings(),
        )

    /**
     * Kullanıcı bir ayarı değiştirdiğinde ekran bu metodu, güncel [AppSettings]'i
     * `copy()` ile tek bir alanı değiştirerek çağırır (ör.
     * `updateSettings(current.copy(reducedMotionEnabled = true))`).
     */
    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(settings)
        }
    }
}
