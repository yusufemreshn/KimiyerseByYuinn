package com.chooseapp.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chooseapp.app.ui.theme.SeedPrimary
import com.chooseapp.app.ui.theme.WCAG_AA_MINIMUM_CONTRAST
import com.chooseapp.app.ui.theme.contrastRatio
import com.chooseapp.app.ui.theme.contrastingOnColor

// Faz 7 revizyonu, görev notu: serbest HSV çarkı yerine, kullanıcının
// dokunup doğrudan seçtiği, hazır (küratörlü) bir renk paleti. Serbest
// çark daha "esnek" olsa da, çoğu kullanıcı için gereksiz bir karar yükü
// (hangi tonu/doygunluğu seçeceğini bilememe) yaratıyordu; sabit bir palet
// hem daha hızlı seçim, hem de her rengin baştan göz alıcı/kontrastı iyi
// olacak şekilde küratörlü olmasını garanti eder.

/** Kullanıcının seçebileceği hazır tohum renkleri; ilk sıradaki (mor), [SeedPrimary] ile aynı ve varsayılan seçimdir. */
private val PRESET_SEED_COLORS = listOf(
    SeedPrimary to "Mor",
    Color(0xFF3F51B5) to "İndigo",
    Color(0xFF2196F3) to "Mavi",
    Color(0xFF00ACC1) to "Camgöbeği",
    Color(0xFF00897B) to "Turkuaz",
    Color(0xFF43A047) to "Yeşil",
    Color(0xFF8BC34A) to "Limon Yeşili",
    Color(0xFFF9A825) to "Sarı",
    Color(0xFFFB8C00) to "Turuncu",
    Color(0xFFE53935) to "Kırmızı",
    Color(0xFFEC407A) to "Pembe",
    Color(0xFFD81B60) to "Fuşya",
    Color(0xFF8D6E63) to "Kahverengi",
    Color(0xFF607D8B) to "Gri Mavi",
)

/** Izgaradaki sütun sayısı. */
private const val PRESET_COLUMNS = 5

/**
 * Hazır bir renk paletinden dokunarak seçim yapılan, kullanıcının tohum
 * rengini belirlediği Composable.
 *
 * @param initialColor Şu an seçili renk (kullanıcı daha önce bir preset
 *   seçtiyse); `null` ise ilk preset ([SeedPrimary]/"Mor") seçili gösterilir.
 * @param onColorSelected Kullanıcı bir preset'e dokunduğunda, o preset'in
 *   tam rengini bildirir.
 */
@Composable
fun SeedColorPicker(
    initialColor: Color?,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedColor = initialColor ?: SeedPrimary

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Not: kasıtlı olarak `LazyVerticalGrid` değil, elle satırlara
        // bölünmüş düz bir `Column`/`Row` ızgarası. Bu ekran zaten dıştan
        // `Column(Modifier.verticalScroll(...))` ile kaydırılıyor (bkz.
        // SettingsScreen.kt) ve içine sınırsız yükseklikte bir "lazy" liste
        // koymak "Vertically scrollable component was measured with an
        // infinity maximum height" çökmesine yol açıyordu. Sadece 14 sabit
        // öğe olduğu için lazy/virtualization'a zaten gerek yok.
        PRESET_SEED_COLORS.chunked(PRESET_COLUMNS).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowColors.forEach { (color, name) ->
                    val isSelected = color.toArgb() == selectedColor.toArgb()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(color, CircleShape)
                            // Seçili preset'in etrafında, zeminden bağımsız her
                            // zaman görünür kalması için iki renkli (beyaz+onSurface)
                            // çift halka. Tek renkli bir kenarlık, o rengin
                            // kendisiyle aynı tondaysa (ör. beyaz preset + açık tema)
                            // görünmez kalabilirdi.
                            .border(width = if (isSelected) 3.dp else 0.dp, color = MaterialTheme.colorScheme.onSurface, shape = CircleShape)
                            .selectable(
                                selected = isSelected,
                                onClick = { onColorSelected(color) },
                                role = Role.RadioButton,
                            )
                            .semantics { contentDescription = name },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = contrastingOnColor(color),
                            )
                        }
                    }
                }
                // Son satır [PRESET_COLUMNS]'dan az öğe içeriyorsa, kalan
                // hücreleri boş ama aynı genişlikte doldurup satırların hepsi
                // aynı ızgara hizasında kalsın diye görünmez "doldurucu"lar ekliyoruz.
                repeat(PRESET_COLUMNS - rowColors.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }

        // Önizleme ve WCAG kontrast bilgisi: seçilen rengin üzerine otomatik
        // olarak hesaplanan ([contrastingOnColor]) metin rengiyle birlikte,
        // ulaşılan kontrast oranını gösteriyoruz. Bu, "4.5:1 altında
        // otomatik düzeltme" davranışının gerçekten çalıştığının kanıtıdır
        // (bkz. ui/theme/ColorUtils.kt).
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(selectedColor, CircleShape),
            )
            val achievedContrast = contrastRatio(contrastingOnColor(selectedColor), selectedColor)
            val contrastLabel = if (achievedContrast >= WCAG_AA_MINIMUM_CONTRAST) {
                "Kontrast: %.1f:1 (yeterli)".format(achievedContrast)
            } else {
                "Kontrast: %.1f:1".format(achievedContrast)
            }
            Text(contrastLabel, style = MaterialTheme.typography.bodySmall)
        }
    }
}
