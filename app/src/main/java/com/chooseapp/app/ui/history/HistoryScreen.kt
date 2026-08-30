@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.chooseapp.app.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooseapp.app.ui.common.displayName

/** Geçmişte alınmış kararların listelendiği ekran. */
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onBack: () -> Unit,
) {
    val history by viewModel.historyState.collectAsStateWithLifecycle()
    // Geri alınamaz bir işlem (tüm geçmişi siler) olduğu için, "Temizle"ye
    // basar basmaz değil, kullanıcı bir onay diyaloğunu kabul ettiğinde
    // gerçekten siliniyor (bkz. görev notu: "geçmişi sil ekle").
    var showClearConfirmation by remember { mutableStateOf(false) }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text("Geçmişi sil") },
            text = { Text("Kaydedilmiş tüm karar geçmişi silinecek. Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearHistory()
                    showClearConfirmation = false
                }) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Vazgeç")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Geçmiş") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Geri") } },
                actions = {
                    if (history.isNotEmpty()) {
                        TextButton(onClick = { showClearConfirmation = true }) {
                            Text("Temizle")
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        if (history.isEmpty()) {
            Box(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Henüz bir karar alınmadı.")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                items(items = history, key = { it.id }) { entry ->
                    ListItem(
                        headlineContent = { Text(entry.winnerLabel) },
                        supportingContent = { Text(entry.mode.displayName()) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
