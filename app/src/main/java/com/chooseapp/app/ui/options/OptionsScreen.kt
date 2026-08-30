// Scaffold/TopAppBar Material3'te hâlâ "Experimental" işaretli; bu bir
// hata/eksiklik değil, Google'ın bu API'lerde geri uyumluluk sözü vermediğini
// belirten bilinçli bir uyarı sistemidir. Dosya seviyesinde opt-in vererek
// "bu riski bilerek kabul ediyorum" diyoruz (bkz. CODE_EXPLANATION.md).
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.chooseapp.app.ui.options

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.usecase.OptionRules
import com.chooseapp.app.ui.common.toUserMessage

/**
 * Kullanıcının N adet metin seçeneği girdiği ilk ekran (uygulamanın
 * `startDestination`'ı, bkz. `ChooseNavHost`).
 *
 * @param onContinue Doğrulama başarılı olduğunda çağrılır; bir sonraki
 *   ekrana (mod seçimi) hangi seçeneklerle geçileceğini taşır.
 */
@Composable
fun OptionsScreen(
    viewModel: OptionsViewModel,
    onContinue: (List<Option>) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seçenekleri Gir") },
                actions = {
                    TextButton(onClick = onOpenHistory) { Text("Geçmiş") }
                    TextButton(onClick = onOpenSettings) { Text("Ayarlar") }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // LazyColumn: sadece ekranda görünen satırları çizer (ör. 50
            // seçenek olsa bile, aynı anda ekranda sığan ~10 tanesi
            // render edilir); RecyclerView'ın Compose karşılığı.
            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(
                    items = uiState.fields,
                    // `key`: Compose'a, bir satırın "kimliğinin" ne olduğunu
                    // söyler. Satırın ekrandaki pozisyonu (`index`) değil,
                    // [OptionField.id] kullanılıyor. Index'i key olarak
                    // kullanmak, aradaki bir satır silindiğinde altındaki
                    // satırların Compose tarafında yanlış eşlenmesine (ör.
                    // odağın/imlecin başka bir satıra sıçramasına) yol
                    // açabilecek bilinen bir anti-pattern'dir.
                    key = { _, field -> field.id },
                ) { index, field ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = field.text,
                            onValueChange = { viewModel.updateField(field.id, it) },
                            label = { Text("Seçenek ${index + 1}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        if (uiState.fields.size > OptionRules.MIN_OPTIONS) {
                            TextButton(onClick = { viewModel.removeOptionField(field.id) }) {
                                Text("Kaldır")
                            }
                        }
                    }
                }
            }

            uiState.validationError?.let { error ->
                Text(
                    text = error.toUserMessage(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }

            OutlinedButton(
                onClick = { viewModel.addOptionField() },
                enabled = uiState.fields.size < OptionRules.MAX_OPTIONS,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("+ Seçenek Ekle")
            }

            Button(
                onClick = { viewModel.validateAndContinue()?.let(onContinue) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Devam Et")
            }
        }
    }
}
