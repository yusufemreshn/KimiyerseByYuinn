package com.chooseapp.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chooseapp.app.domain.model.AppSettings
import com.chooseapp.app.domain.model.VisualMode
import com.chooseapp.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [SettingsRepository]'nin DataStore ile yazılmış implementasyonu.
 *
 * Room'un aksine, DataStore için KSP/annotation processor gerekmez; burada
 * "anahtar-değer" (key-value) modeliyle çalışıyoruz. Her ayar, [Keys] içinde
 * tipli bir anahtarla (`stringPreferencesKey`, `longPreferencesKey` vb.)
 * tanımlanır. Bu, C#'taki `appsettings.json` + `IConfiguration["Key"]`
 * yaklaşımına benzer, ama derleme zamanında tip güvenlidir (yanlış tipte
 * bir anahtar kullanamazsınız).
 *
 * @param dataStore Bkz. `SettingsDataStoreProvider.kt`, `context.settingsDataStore`
 *   ile Faz 3'te `AppContainer` tarafından oluşturulup buraya enjekte edilecek.
 */
class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    /**
     * DataStore anahtarlarını tek bir yerde toplayan iç nesne. Sihirli metin
     * sabitlerinin ("theme_seed_color_hex" gibi) kodun her yerine dağılmasını
     * önler.
     */
    private object Keys {
        val THEME_SEED_COLOR_HEX = stringPreferencesKey("theme_seed_color_hex")
        val DEFAULT_VISUAL_MODE = stringPreferencesKey("default_visual_mode")
        val ELIMINATION_STEP_DELAY_MILLIS = longPreferencesKey("elimination_step_delay_millis")
        val REDUCED_MOTION_ENABLED = booleanPreferencesKey("reduced_motion_enabled")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
    }

    override fun observeSettings(): Flow<AppSettings> =
        // `dataStore.data`: Preferences dosyasındaki değerleri, dosya her
        // değiştiğinde otomatik yeni bir değer yayınlayan bir Flow olarak
        // sunar. `map` içinde, ham `Preferences` nesnesini (anahtar->değer
        // sözlüğü) tip güvenli [AppSettings] domain modeline çeviriyoruz.
        dataStore.data.map { prefs ->
            AppSettings(
                themeSeedColorHex = prefs[Keys.THEME_SEED_COLOR_HEX],
                // `?:` (Elvis operatörü, C#'taki `??` ile aynı): anahtar
                // DataStore'da hiç yoksa (ör. uygulama ilk kez açılıyorsa)
                // [AppSettings]'in varsayılan değerine düşer.
                defaultVisualMode = prefs[Keys.DEFAULT_VISUAL_MODE]
                    ?.let { runCatching { VisualMode.valueOf(it) }.getOrNull() }
                    ?: AppSettings().defaultVisualMode,
                eliminationStepDelayMillis = prefs[Keys.ELIMINATION_STEP_DELAY_MILLIS]
                    ?: AppSettings().eliminationStepDelayMillis,
                reducedMotionEnabled = prefs[Keys.REDUCED_MOTION_ENABLED]
                    ?: AppSettings().reducedMotionEnabled,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR]
                    ?: AppSettings().useDynamicColor,
            )
        }

    override suspend fun updateSettings(settings: AppSettings) {
        // `dataStore.edit { }`: dosyaya yazma işlemini atomik bir şekilde
        // yapar (yazma sırasında uygulama çökerse dosya yarım/bozuk kalmaz).
        dataStore.edit { prefs ->
            if (settings.themeSeedColorHex != null) {
                prefs[Keys.THEME_SEED_COLOR_HEX] = settings.themeSeedColorHex
            } else {
                // null = "kullanıcı özel bir renk seçmedi, dinamik/varsayılanı kullan"
                // anlamına geldiği için anahtarı tamamen kaldırıyoruz (boş
                // string yazmak yerine). Bu da `observeSettings()` tarafında
                // `prefs[Keys.THEME_SEED_COLOR_HEX]`'in doğal olarak `null`
                // dönmesini sağlar.
                prefs.remove(Keys.THEME_SEED_COLOR_HEX)
            }
            prefs[Keys.DEFAULT_VISUAL_MODE] = settings.defaultVisualMode.name
            prefs[Keys.ELIMINATION_STEP_DELAY_MILLIS] = settings.eliminationStepDelayMillis
            prefs[Keys.REDUCED_MOTION_ENABLED] = settings.reducedMotionEnabled
            prefs[Keys.USE_DYNAMIC_COLOR] = settings.useDynamicColor
        }
    }
}
