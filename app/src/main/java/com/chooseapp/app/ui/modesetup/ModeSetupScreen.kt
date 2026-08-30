@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package com.chooseapp.app.ui.modesetup

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.chooseapp.app.domain.model.DecisionMode
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.VisualMode
import com.chooseapp.app.ui.common.displayName

/**
 * Kullanıcının Karar Modunu (Anında/Eleme) ve Görsel Modu (Çark/Zar/...)
 * seçtiği ekran.
 *
 * Not: görsel mod seçenekleri hâlâ animasyonlu bir önizleme taşımıyor (bu,
 * ayrı ele alınması gereken bir sonraki adım olarak not edildi, bkz.
 * "ChooseApp UI Değerlendirme Raporu v2" Öneri 3). Faz 14'te bunun yerine
 * daha küçük ama gerçek bir süreklilik ipucu eklendi: seçili modun rozeti
 * ve adı, [com.chooseapp.app.ui.selection.SelectionScreen]'e geçerken aynı
 * öğeymiş gibi "morph" ediyor (bkz. `sharedElement`/`sharedBounds`
 * çağrıları aşağıda), `androidx.compose.animation`'ın first-party
 * `SharedTransitionLayout` API'si ile, ek bir bağımlılık gerekmeden.
 *
 * @param sharedTransitionScope Faz 14: `ChooseNavHost`'u saran tek bir
 *   `SharedTransitionLayout`den gelir; paylaşılan öğelerin aynı "geçiş
 *   uzayına" ait olduğunu bildirir.
 * @param animatedVisibilityScope Bu ekranın Navigation-Compose tarafından
 *   yönetilen giriş/çıkış animasyon kapsamı; `sharedElement`in hangi geçiş
 *   sırasında animasyonlanacağını bilmesi için gerekir.
 */
@Composable
fun ModeSetupScreen(
    options: List<Option>,
    selectedDecisionMode: DecisionMode,
    selectedVisualMode: VisualMode,
    onDecisionModeChange: (DecisionMode) -> Unit,
    onVisualModeChange: (VisualMode) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mod Seç") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "${options.size} seçenek: " + options.joinToString(", ") { it.label },
                style = MaterialTheme.typography.bodyLarge,
            )

            Text("Karar Modu", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedDecisionMode == DecisionMode.Instant,
                    onClick = { onDecisionModeChange(DecisionMode.Instant) },
                    label = { Text(DecisionMode.Instant.displayName()) },
                )
                FilterChip(
                    selected = selectedDecisionMode == DecisionMode.Elimination,
                    onClick = { onDecisionModeChange(DecisionMode.Elimination) },
                    label = { Text(DecisionMode.Elimination.displayName()) },
                )
            }

            Text("Görsel Mod", style = MaterialTheme.typography.titleMedium)
            Column(modifier = Modifier.selectableGroup()) {
                VisualMode.entries.forEach { mode ->
                    val isSelected = selectedVisualMode == mode
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = isSelected,
                                onClick = { onVisualModeChange(mode) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 8.dp),
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        // Rozet: sadece o an seçili olan satırda paylaşılan
                        // elemana dönüşür. Aynı anahtarı birden fazla
                        // eşzamanlı satıra vermek (hepsine `sharedElement`
                        // takmak) geçersiz/belirsiz olurdu, bu yüzden koşullu.
                        with(sharedTransitionScope) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(14.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    .then(
                                        if (isSelected) {
                                            Modifier.sharedElement(
                                                sharedContentState = rememberSharedContentState(key = SHARED_KEY_MODE_BADGE),
                                                animatedVisibilityScope = animatedVisibilityScope,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                        }
                        with(sharedTransitionScope) {
                            Text(
                                mode.displayName(),
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .then(
                                        if (isSelected) {
                                            Modifier.sharedBounds(
                                                sharedContentState = rememberSharedContentState(key = SHARED_KEY_MODE_TITLE),
                                                animatedVisibilityScope = animatedVisibilityScope,
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                Text("Başlat")
            }
        }
    }
}

/** [SelectionScreen]'in üst çubuğundaki aynı anahtarla eşleşir; bkz. o dosyadaki kullanım. */
const val SHARED_KEY_MODE_BADGE = "mode-badge"

/** [SelectionScreen]'in başlık metniyle aynı anahtarla eşleşir; bkz. o dosyadaki kullanım. */
const val SHARED_KEY_MODE_TITLE = "mode-title"
