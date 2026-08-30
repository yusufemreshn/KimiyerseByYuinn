package com.chooseapp.app.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.math.max

// Bu dosya, planımızdaki "koyu yüzeyler üzerinde canlı gradyan" görsel kimlik
// hedefini uygular. Hiçbir resim/asset kullanılmaz; sadece iki "yumuşak"
// radyal gradyan lekesi, `rememberInfiniteTransition` ile yavaşça (9-13
// saniyelik döngülerle) konum değiştirerek "canlı", asla tam olarak
// tekrarlamayan bir arka plan hissi verir.
//
// Faz 8 performans düzeltmesi: bu dosyanın ilk versiyonunda, `Brush.
// radialGradient(...)` her lekenin `drawBehind` bloğu içinde, merkezi
// animasyonlu `drift` değerine göre her frame yeniden hesaplanarak
// oluşturuluyordu. Bu, WheelSpinner'da bulunan `Paint`-per-frame hatasıyla
// aynı sınıftan bir sorundu, ama daha kötüsü: bu ekran görünür olduğu
// sürece (sadece bir animasyon adımı boyunca değil, sürekli) çalışıyordu.
// Çözüm: her lekenin `Brush`ı sadece rengi/yarıçapı değiştiğinde
// (`remember`) bir kez oluşturulur; kendi sabit yerel alanının ortasında
// sabit durur, hareket ise lekeyi saran `Box`ın `Modifier.graphicsLayer
// { translationX/Y }`ı ile verilir. `State<Float>`in `.value`sı graphicsLayer
// bloğunun içinde okunduğu için (bir üst seviyede `by` ile değil), Compose
// bu okumayı sadece o katmanın konumunu yeniden hesaplamak için kullanır;
// ne yeniden komposizyon, ne de yeniden çizim (rasterization) tetiklenir,
// sadece ucuz bir matris ötelemesi olur.

private const val BLOB_ONE_PERIOD_MILLIS = 9000
private const val BLOB_TWO_PERIOD_MILLIS = 13000

/**
 * Temanın `primary`/`secondary` renklerinden türetilen, yavaşça hareket eden
 * iki gradyan lekesiyle "canlı" bir arka plan çizen kapsayıcı Composable.
 *
 * @param content Bu arka planın üzerine çizilecek normal ekran içeriği
 *   (bir `Scaffold` gibi). [BoxScope] alması, içeriğin `Modifier.align(...)`
 *   gibi Box'a özgü konumlandırma araçlarını kullanabilmesini sağlar.
 * @param hazeState Faz 11: verilirse, gradyan lekeleri Haze (bkz.
 *   `ui/settings/OssLibrary.kt`) ile "bulanıklaştırılabilir" bir kaynak
 *   (`hazeSource`) olarak işaretlenir; çağıran taraf (ör. üst çubuk),
 *   `Modifier.hazeEffect(hazeState, ...)` ile bu leke katmanının üzerinde
 *   gerçek bir cam/blur etkisi oluşturabilir. `null` ise (varsayılan),
 *   davranış öncekiyle birebir aynıdır; geri kalan tüm çağıranlar etkilenmez.
 */
@Composable
fun GradientBackground(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    // `rememberInfiniteTransition`: `Animatable`in aksine, belli bir hedefe
    // ulaşıp durmaz; sürekli, sonsuz döngüde (burada: ileri-geri "Reverse"
    // modunda) çalışan bir animasyon üretir. Bekleme durumundaki (idle)
    // "ambiyans" efektleri için standart Compose aracı budur.
    //
    // Bilerek `by` ile delege edilmiyor: `by driftOneState` yazsaydık, her
    // frame'de bu Composable'ın kendisi yeniden komposize olurdu (gereksiz
    // yere pahalı). Ham `State<Float>` nesnesini alt Composable'lara
    // aktarıyoruz; `.value`sı sadece `graphicsLayer` bloğunun içinde okunacak.
    val infiniteTransition = rememberInfiniteTransition(label = "gradientDrift")
    val driftOneState: State<Float> = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(BLOB_ONE_PERIOD_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftOne",
    )
    val driftTwoState: State<Float> = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(BLOB_TWO_PERIOD_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftTwo",
    )

    val baseBackground = MaterialTheme.colorScheme.background
    val blobOneColor = MaterialTheme.colorScheme.primary
    val blobTwoColor = MaterialTheme.colorScheme.secondary

    // Lekelerin yarıçapını kapsayıcının piksel boyutuna göre hesaplamak için
    // gerçek boyutu bir kez (ve ekran döndüğünde/yeniden boyutlandığında)
    // öğreniyoruz. `onSizeChanged` sadece boyut değiştiğinde tetiklenir,
    // frame başına değil.
    var containerSizePx by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBackground)
            .onSizeChanged { containerSizePx = it },
    ) {
        if (containerSizePx != IntSize.Zero) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (hazeState != null) Modifier.hazeSource(state = hazeState) else Modifier),
            ) {
                GradientBlob(
                    color = blobOneColor,
                    alpha = 0.20f,
                    radiusPx = max(containerSizePx.width, containerSizePx.height) * 0.55f,
                    centerXFractionAt = { 0.15f + driftOneState.value * 0.35f },
                    centerYFractionAt = { 0.10f + driftOneState.value * 0.25f },
                    containerSizePx = containerSizePx,
                )
                GradientBlob(
                    color = blobTwoColor,
                    alpha = 0.18f,
                    radiusPx = max(containerSizePx.width, containerSizePx.height) * 0.5f,
                    centerXFractionAt = { 0.90f - driftTwoState.value * 0.30f },
                    centerYFractionAt = { 0.85f - driftTwoState.value * 0.30f },
                    containerSizePx = containerSizePx,
                )
            }
        }
        content()
    }
}

/**
 * Tek bir yumuşak radyal gradyan lekesi. `brush` sadece [color]/[alpha]/
 * [radiusPx] değiştiğinde yeniden oluşturulur (`remember`); konumu ise
 * sürekli değişen [centerXFractionAt]/[centerYFractionAt] okumaları
 * `graphicsLayer` bloğunun içinde yapılarak, brush'ı yeniden oluşturmadan
 * ucuza ötelenir.
 */
@Composable
private fun GradientBlob(
    color: Color,
    alpha: Float,
    radiusPx: Float,
    centerXFractionAt: () -> Float,
    centerYFractionAt: () -> Float,
    containerSizePx: IntSize,
) {
    val brush = remember(color, alpha, radiusPx) {
        Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            radius = radiusPx,
        )
    }
    val diameterDp = with(LocalDensity.current) { (radiusPx * 2).toDp() }

    Box(
        modifier = Modifier
            .size(diameterDp)
            .graphicsLayer {
                // Bu bloğun içindeki state okumaları, Compose'a "sadece bu
                // katmanın dönüşümünü (transform) güncelle" der; ne üst
                // Composable'ı yeniden komposize eder ne de `brush`ı yeniden
                // çizdirir (rasterize eder).
                translationX = containerSizePx.width * centerXFractionAt() - radiusPx
                translationY = containerSizePx.height * centerYFractionAt() - radiusPx
            }
            .drawBehind { drawCircle(brush = brush, radius = radiusPx) },
    )
}
