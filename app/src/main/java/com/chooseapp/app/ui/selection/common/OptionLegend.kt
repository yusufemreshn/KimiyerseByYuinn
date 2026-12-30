package com.chooseapp.app.ui.selection.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId

// [com.chooseapp.app.ui.selection.wheel.WheelSpinner], seçenek sayısı
// yüksekken (bkz. `LEGEND_THRESHOLD` sabiti) dilim üzerinde tam etiket
// yerine sadece bir numara çizer; bu Composable, o numaraların hangi
// seçeneğe karşılık geldiğini okunaklı bir listede eşler.
//
// [com.chooseapp.app.ui.selection.dice.DiceRoller] de aynı numaralandırmayı
// kullanır (zarın son gösterdiği yüz, o numaralı seçeneği kazandırır/eler),
// bu yüzden `highlightedId`/`eliminatedIds` parametreleri de burada
// yaşıyor: zarın hangi seçeneği işaret ettiği ve hangilerinin zaten elendiği
// aynı listede, tek bakışta görülebilsin diye.

/**
 * Numaralandırılmış dilim/pozisyon → seçenek etiketi eşlemesini gösteren,
 * kendi içinde kaydırılabilir kompakt bir liste.
 *
 * @param options Numaralandırılacak tam seçenek listesi; sıradaki
 *   konumu (1'den başlayarak) çark/rulet/zar üzerindeki numarayla birebir eşleşir.
 * @param highlightedId Şu an "işaret edilen" (ör. zarın az önce üzerine
 *   landığı) seçenek; o satır [highlightColor] ile vurgulanır. `null` ise
 *   hiçbir satır vurgulanmaz.
 * @param eliminatedIds Eleme Sistemi'nde zaten elenmiş seçenekler; bu
 *   satırlar soluk ve üstü çizili gösterilir.
 */
@Composable
fun OptionLegend(
    options: List<Option>,
    modifier: Modifier = Modifier,
    highlightedId: OptionId? = null,
    highlightColor: Color = MaterialTheme.colorScheme.primary,
    eliminatedIds: Set<OptionId> = emptySet(),
) {
    val listState = rememberLazyListState()

    // Vurgulanan satır görünür alanın dışındaysa listeyi ona kaydırır; uzun
    // listelerde işaret edilen seçenek gizli kalmasın.
    LaunchedEffect(highlightedId) {
        val index = options.indexOfFirst { it.id == highlightedId }
        if (index >= 0) {
            val layout = listState.layoutInfo
            val row = layout.visibleItemsInfo.firstOrNull { it.index == index }
            val fullyVisible = row != null &&
                row.offset >= layout.viewportStartOffset &&
                row.offset + row.size <= layout.viewportEndOffset
            if (!fullyVisible) listState.animateScrollToItem(index)
        }
    }

    LazyColumn(
        state = listState,
        // Sekiz satır tam sığar; daha uzun listede dokuzuncu satır yarım
        // görünerek kaydırılabildiğini belli eder.
        modifier = modifier.heightIn(max = 330.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(items = options, key = { _, option -> option.id.value }) { index, option ->
            val isEliminated = option.id in eliminatedIds
            val isHighlighted = option.id == highlightedId
            val textColor = when {
                isHighlighted -> highlightColor
                isEliminated -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text(
                text = "${index + 1}. ${option.label}",
                style = MaterialTheme.typography.titleLarge,
                color = textColor,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                textDecoration = if (isEliminated) TextDecoration.LineThrough else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isHighlighted) {
                            Modifier.background(highlightColor.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}
