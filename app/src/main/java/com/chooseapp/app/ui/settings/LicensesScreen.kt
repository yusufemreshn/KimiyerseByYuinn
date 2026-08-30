@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.chooseapp.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Ayarlar'dan ulaşılan, projede kullanılan açık kaynak kütüphanelerin
 * (bkz. [OssLibraries]) adını/yazarını/lisansını/amacını listeleyen basit
 * bir bilgi ekranı. Apache License 2.0'ın "iyi pratik" beklentisi olan
 * atıf (attribution) gereksinimini karşılar.
 */
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Açık Kaynak Lisansları") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Geri") } },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Bu uygulama, aşağıdaki açık kaynak kütüphaneleri kullanır. " +
                        "Tümü Apache License 2.0 ile lisanslanmıştır, üçüncü parti/telif " +
                        "riskli hiçbir kütüphane kullanılmamıştır.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
            items(items = OssLibraries, key = { it.name }) { library ->
                LicenseCard(library)
            }
            item {
                Text(
                    text = "Bu liste elle güncel tutulur (bkz. OssLibrary.kt); otomatik " +
                        "bir lisans tarama aracı kullanılmamıştır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun LicenseCard(library: OssLibrary) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = library.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = library.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(text = library.purpose, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = library.license,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
