@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.chooseapp.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooseapp.app.BuildConfig
import com.chooseapp.app.domain.model.VisualMode
import com.chooseapp.app.ui.common.displayName
import com.chooseapp.app.ui.theme.toColorOrNull
import com.chooseapp.app.ui.theme.toHexString

/**
 * Kullanıcının özelleştirme ayarlarını değiştirdiği ekran.
 *
 * Faz 7 ile birlikte, "Dinamik Renk" kapalıyken kullanıcı [SeedColorPicker]
 * ile tamamen kendi tema rengini seçebiliyor. Bu seçim, `AppSettings`
 * üzerinden DataStore'a kaydedilir ve `MainActivity` tarafından okunup
 * [com.chooseapp.app.ui.theme.ChooseAppTheme]'e uygulanır (bkz. Theme.kt).
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Geri") } },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Azaltılmış Hareket")
                Switch(
                    checked = settings.reducedMotionEnabled,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings(settings.copy(reducedMotionEnabled = checked))
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Dinamik Renk (Android 12+)")
                Switch(
                    checked = settings.useDynamicColor,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings(settings.copy(useDynamicColor = checked))
                    },
                )
            }

            // Renk seçici artık her zaman görünür (eskiden sadece "Dinamik
            // Renk" kapalıyken görünüyordu; kullanıcı bu gizli bağımlılığı
            // bilmediği için genel rengi değiştiremiyormuş gibi hissediyordu).
            // Kullanıcı bir renk seçtiğinde `useDynamicColor` da otomatik
            // kapanır (bkz. `onColorSelected`), aksi halde ChooseAppTheme'deki
            // 3 kademeli öncelik sırasında dinamik renk hâlâ üstün geleceği
            // için seçim görünürde hiçbir şeyi değiştirmezdi.
            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tema Rengi", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Aşağıdaki renklerden birine dokunarak seç. Bir renk " +
                        "seçtiğinde \"Dinamik Renk\" otomatik kapanır. Metin renkleri, " +
                        "okunabilirlik için otomatik olarak ayarlanır.",
                    style = MaterialTheme.typography.bodySmall,
                )
                SeedColorPicker(
                    initialColor = settings.themeSeedColorHex?.toColorOrNull(),
                    onColorSelected = { color ->
                        viewModel.updateSettings(
                            settings.copy(themeSeedColorHex = color.toHexString(), useDynamicColor = false),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            HorizontalDivider()

            Column {
                Text(
                    text = "Eleme Hızı: ${settings.eliminationStepDelayMillis} ms",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Slider(
                    value = settings.eliminationStepDelayMillis.toFloat(),
                    onValueChange = { newValue ->
                        viewModel.updateSettings(settings.copy(eliminationStepDelayMillis = newValue.toLong()))
                    },
                    valueRange = 200f..4000f,
                )
            }

            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Varsayılan Görsel Mod",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Yeni bir karar akışına başlarken Mod Seç ekranında önceden seçili gelecek görsel mod.",
                    style = MaterialTheme.typography.bodySmall,
                )
                // Bkz. ModeSetupScreen.kt, aynı selectableGroup/RadioButton
                // erişilebilirlik deseni (satırın tamamı dokunulabilir,
                // TalkBack doğru anons eder).
                Column(modifier = Modifier.selectableGroup()) {
                    VisualMode.entries.forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = settings.defaultVisualMode == mode,
                                    onClick = { viewModel.updateSettings(settings.copy(defaultVisualMode = mode)) },
                                    role = Role.RadioButton,
                                )
                                .padding(vertical = 4.dp),
                        ) {
                            RadioButton(selected = settings.defaultVisualMode == mode, onClick = null)
                            Text(mode.displayName(), modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }

            HorizontalDivider()
            TextButton(onClick = onOpenLicenses) {
                Text("Açık Kaynak Lisansları")
            }

            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hakkında", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Kimiyerse, karar veremediğin anlarda imdadına yetişir: " +
                        "seçeneklerini gir, çarkı çevir, zarı at ya da kartları çevir, " +
                        "gerisini şansa bırak. Anında bir kazanan seçebilir ya da " +
                        "seçenekleri teker teker eleyerek gerilimi artırabilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "Geliştirici: Yusuf Emre Şahin",
                    style = MaterialTheme.typography.bodySmall,
                )
                // "V" + versionName: `Sürümler/` klasöründeki APK dosya adıyla
                // (KimiyerseV0.1.0.apk) birebir aynı formatta; tek doğruluk
                // kaynağı `build.gradle.kts`'teki `versionName` (bkz. görev notu).
                Text(
                    text = "Sürüm: V${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
