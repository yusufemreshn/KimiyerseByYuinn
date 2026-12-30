package com.chooseapp.app.ui.selection.cardflip

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.chooseapp.app.domain.model.Option
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay

// Kart Çevirme görsel modu. Faz 12'de Öneri 5'e göre baştan çizildi, sonra
// kullanıcı geri bildirimiyle mekaniği sadeleştirildi: artık kartların
// tamamı değil, aralarından rastgele seçilen (her seferinde farklı bir
// konumdaki, asla hep aynı/1. kart olmayan) tek bir kart açılır; o kartın
// üzerinde yazan kazanandır. Diğer tüm kartlar hiç açılmadan kapalı kalır
// (gizemini korur). Kapalı kartların arkasında compose-shimmer (bkz.
// OssLibrary.kt) ile ince bir "canlı" parıltı akışı var, çevirme anında
// kartın kenarında dönüşün 90°'sinde zirve yapan holografik bir kenar ışığı
// beliriyor, ve açılan kart hafifçe kalkıyor (elevation) ve arkasında
// yumuşak bir ışıma (glow) oluşuyor.

private const val SUSPENSE_DELAY_MILLIS = 550L
private const val FLIP_DURATION_MILLIS = 420
private const val REDUCED_MOTION_SUSPENSE_DELAY_MILLIS = 120L
private const val REDUCED_MOTION_FLIP_DURATION_MILLIS = 150

/**
 * Kısa bir gerilim beklemesinin ardından, seçenekler arasından rastgele tek
 * bir kartı açıp kazananı gösteren, durum sahibi Composable.
 *
 * @param reducedMotion `true` ise bekleme/çevirme çok daha hızlı olur,
 *   holografik kenar ışığı ve shimmer devre dışı kalır; bkz. SelectionScreen.kt.
 */
@Composable
fun CardFlipReveal(
    options: List<Option>,
    winner: Option,
    onRevealFinished: () -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
) {
    // `-1`: henüz hiçbir kart açılmadı; grid'deki hiçbir pozisyon bu
    // değere eşit olamayacağı için "kapalı" durumun güvenli bir işaretidir.
    var revealedIndex by remember(winner) { mutableStateOf(-1) }
    val flipDurationMillis = if (reducedMotion) REDUCED_MOTION_FLIP_DURATION_MILLIS else FLIP_DURATION_MILLIS

    val gridState = rememberLazyGridState()

    LaunchedEffect(winner) {
        revealedIndex = -1
        val suspenseDelayMillis = if (reducedMotion) REDUCED_MOTION_SUSPENSE_DELAY_MILLIS else SUSPENSE_DELAY_MILLIS
        delay(suspenseDelayMillis)
        // Kazananın metni sabit (`winner.label`); sadece hangi pozisyondaki
        // kartın onu göstereceği rastgele, "her seferinde farklı kart
        // çevrilsin, hep 1. kart çevrilmesin" isteğinin karşılığı.
        val index = options.indices.random()
        gridState.scrollToItemIfHidden(index)
        revealedIndex = index
        delay(flipDurationMillis.toLong())
        onRevealFinished()
    }

    LazyVerticalGrid(
        state = gridState,
        // Dörtten fazla kart iki sütunda ekrana sığmıyor.
        columns = GridCells.Fixed(if (options.size <= 4) 2 else 3),
        modifier = modifier.heightIn(max = 540.dp),
        // Kazanan kart büyüyüp yükselir; bu boşluk olmazsa kenarı kesilir.
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(items = options, key = { _, option -> option.id.value }) { index, _ ->
            val isRevealed = index == revealedIndex
            FlipCard(
                // Kapalı kartlar hiçbir zaman kendi etiketini göstermez;
                // sadece açılan kart, o da kendi etiketini değil,
                // kazananın etiketini gösterir (o kart kazananın "temsili"dir).
                label = winner.label,
                isRevealed = isRevealed,
                isWinner = isRevealed,
                flipDurationMillis = flipDurationMillis,
                reducedMotion = reducedMotion,
            )
        }
    }
}

/** [index]'teki kart tam görünmüyorsa ızgarayı ona kaydırır. */
internal suspend fun LazyGridState.scrollToItemIfHidden(index: Int) {
    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
    val fullyVisible = item != null &&
        item.offset.y >= layoutInfo.viewportStartOffset &&
        item.offset.y + item.size.height <= layoutInfo.viewportEndOffset
    if (!fullyVisible) animateScrollToItem(index)
}

@Composable
private fun FlipCard(
    label: String,
    isRevealed: Boolean,
    isWinner: Boolean,
    flipDurationMillis: Int,
    reducedMotion: Boolean,
) {
    val density = LocalDensity.current.density

    val rotationY by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(durationMillis = flipDurationMillis),
        label = "cardFlipRotation",
    )
    val scale by animateFloatAsState(
        targetValue = if (isWinner) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "winnerCardPulse",
    )
    val elevation by animateFloatAsState(
        targetValue = if (isWinner) 16f else 2f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "winnerCardLift",
    )
    // Holografik kenar ışığının şiddeti: dönüşün tam ortasında (90°, kart
    // "kenardan" göründüğünde) zirve yapar, 0°/180°'de (kart düz durduğunda) söner.
    val holoIntensity = if (reducedMotion) 0f else abs(sin(Math.toRadians(rotationY.toDouble()))).toFloat()

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val glowColor = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = Modifier
            .aspectRatio(0.72f)
            .drawBehind {
                if (isWinner && isRevealed) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.45f), glowColor.copy(alpha = 0f)),
                            center = center,
                            radius = size.maxDimension * 0.75f,
                        ),
                        radius = size.maxDimension * 0.75f,
                        center = center,
                    )
                }
            }
            .graphicsLayer {
                this.rotationY = rotationY
                this.scaleX = scale
                this.scaleY = scale
                this.cameraDistance = 16f * density
                translationY = if (isWinner) -6f * density else 0f
            }
            .shadow(elevation = elevation.dp, shape = RoundedCornerShape(14.dp))
            .then(
                if (holoIntensity > 0.05f) {
                    Modifier.border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                primary.copy(alpha = holoIntensity),
                                secondary.copy(alpha = holoIntensity),
                                tertiary.copy(alpha = holoIntensity),
                            ),
                        ),
                        shape = RoundedCornerShape(14.dp),
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        if (rotationY <= 90f) {
            CardBack(reducedMotion = reducedMotion)
        } else {
            Box(modifier = Modifier.graphicsLayer { this.rotationY = 180f }) {
                CardFront(label = label, isWinner = isWinner)
            }
        }
    }
}

/** Bilerek `internal` (dosya-özel değil); Eleme Sistemi'nin kart-çevirme görünümü (`SelectionScreen.kt`), "kapalı kart" görselinin aynısını paylaşmak için bunu doğrudan kullanır. */
@Composable
internal fun CardBack(reducedMotion: Boolean) {
    val shimmerInstance = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (reducedMotion) Modifier else Modifier.shimmer(shimmerInstance))
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun CardFront(label: String, isWinner: Boolean) {
    val backgroundColor = if (isWinner) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isWinner) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor, RoundedCornerShape(14.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
        )
    }
}
