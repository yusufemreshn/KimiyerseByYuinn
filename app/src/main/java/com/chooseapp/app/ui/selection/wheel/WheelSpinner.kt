package com.chooseapp.app.ui.selection.wheel

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.ui.selection.common.OptionLegend
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.launch

// Çarkıfelek görsel modu. Kullanıcı geri bildirimiyle görsel olarak baştan
// çizildi: artık düz dilimler ve ince bir gösterge yerine, gerçek bir
// panayır/TV yarışması çarkını andıran katmanlı bir çizim var. Çarkın
// altında gerçek bir Compose gölgesi (`Modifier.shadow`), dilimlerin
// dışında metalik bir "jant" (rim) ve döner küçük "diş"ler (pegs), tam
// ortada parlak bir göbek (hub), ve tepede daha belirgin, gölgeli, jant
// üzerine binen bir gösterge (pointer) var. Dilimler yine temanın `primary`
// tonundan türetilmiş bir gradyan paleti taşır; dönerken yüksek hızda hafif
// bir hareket bulanıklığı (API 31+'ta gerçek `RenderEffect`, altında
// zarifçe devre dışı) verir, gösterge her dilim sınırından geçtiğinde küçük
// bir yay (spring) sıçraması yapar ve çark durunca kazanan dilimin arkasında
// yumuşak bir ışıma (glow) belirir. Yine de hiçbir harici çizim kütüphanesi
// kullanılmıyor, bunların tamamı `Canvas` ve `graphicsLayer` ile yapılıyor.

/**
 * Çarkı döndüren ve sonunda [winner]'ı gösterge altında durduran, durum
 * sahibi (stateful) Composable.
 *
 * @param options Çark üzerinde gösterilecek tüm seçenekler.
 * @param winner Domain tarafından zaten belirlenmiş kazanan; çark sadece
 *   bu sonucu görselleştirir, kendisi bir rastgelelik üretmez.
 * @param onSpinFinished Dönüş animasyonu tamamlandığında (çark durduğunda) çağrılır.
 * @param reducedMotion `true` ise dönüş süresi çok kısaltılır ve hareket
 *   bulanıklığı/sıçrama efektleri devre dışı kalır (Ayarlar'daki "Azaltılmış
 *   Hareket" tercihi, bkz. SelectionScreen.kt).
 * @param spinDurationMillis Tek bir dönüşün süresi. Eleme Sistemi, art arda
 *   birçok adım oynatacağı için Mod A'nın büyük tek dönüşünden bilerek daha
 *   kısa bir süre geçebilir (bkz. SelectionScreen.kt'deki `EliminatingWithWheel`).
 * @param fullSpinTurns Durmadan önce atılacak tam tur sayısı; aynı gerekçeyle ayarlanabilir.
 */
@Composable
fun WheelSpinner(
    options: List<Option>,
    winner: Option,
    onSpinFinished: () -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    spinDurationMillis: Int = SPIN_DURATION_MILLIS,
    fullSpinTurns: Int = FULL_SPIN_TURNS,
) {
    val rotationDegrees = remember { Animatable(0f) }
    // Hareket bulanıklığı şiddeti: dönüşün başında yüksek başlar, dönüşle
    // aynı eğriyle sıfıra iner. Anlık açısal hız hesaplamaya gerek kalmadan,
    // "hızlıyken bulanık, yavaşlarken keskin" hissini basitçe verir.
    val motionBlurRadius = remember { Animatable(0f) }
    // Gösterge sıçraması: her dilim sınırı geçildiğinde küçük bir yay itmesi alır.
    val pointerKick = remember { Animatable(0f) }
    var lastCrossedSegment by remember(winner) { mutableIntStateOf(-1) }

    LaunchedEffect(winner) {
        rotationDegrees.snapTo(0f)
        pointerKick.snapTo(0f)

        val winnerIndex = options.indexOfFirst { it.id == winner.id }
        val sweepPerSegment = 360f / options.size
        val targetRotation = fullSpinTurns * 360f - (winnerIndex * sweepPerSegment + sweepPerSegment / 2f)
        val durationMillis = if (reducedMotion) REDUCED_MOTION_SPIN_DURATION_MILLIS else spinDurationMillis
        val easing = CubicBezierEasing(0.1f, 0.7f, 0.2f, 1f)

        if (reducedMotion) {
            motionBlurRadius.snapTo(0f)
        } else {
            motionBlurRadius.snapTo(MAX_MOTION_BLUR_RADIUS)
            // `launch`: bulanıklığın sıfıra inişi, dönüşle aynı anda (paralel)
            // ilerlesin diye ayrı bir coroutine'de başlatılır. Sıraya
            // koysaydık (await ederek) önce bulanıklık biter, sonra çark
            // dönmeye başlardı (yanlış sıralama).
            launch {
                motionBlurRadius.animateTo(0f, animationSpec = tween(durationMillis = durationMillis, easing = easing))
            }
        }

        rotationDegrees.animateTo(
            targetValue = targetRotation,
            animationSpec = tween(durationMillis = durationMillis, easing = easing),
        )
        onSpinFinished()
    }

    // Dilim sınırı geçişlerini izleyip geçildiğinde göstergeye küçük bir yay
    // itmesi veriyoruz. `rotationDegrees.value`nin okunduğu her recomposition'da
    // (yani her animasyon frame'inde) çalışır.
    val sweepPerSegment = if (options.isNotEmpty()) 360f / options.size else 360f
    val currentSegment = (rotationDegrees.value / sweepPerSegment).toInt()
    LaunchedEffect(currentSegment) {
        if (!reducedMotion && lastCrossedSegment != -1 && currentSegment != lastCrossedSegment) {
            pointerKick.snapTo(1f)
            pointerKick.animateTo(0f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
        lastCrossedSegment = currentSegment
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WheelCanvas(
            options = options,
            rotationDegrees = rotationDegrees.value,
            motionBlurRadius = motionBlurRadius.value,
            pointerKick = pointerKick.value,
            settled = !rotationDegrees.isRunning && rotationDegrees.targetValue != 0f,
            modifier = Modifier.fillMaxWidth(),
        )
        if (options.size > LEGEND_THRESHOLD) {
            OptionLegend(options = options, modifier = Modifier.fillMaxWidth())
        }
    }
}

/**
 * Çarkın görsel çizimini yapan, durumu kendisi tutmayan (stateless) Composable.
 *
 * Faz 13 notu: bilerek `public` (dosya-özel/`private` değil). Eleme Sistemi
 * entegrasyonu, çarkın henüz hiçbir adım oynamadığı ilk anlık görüntüde
 * (spin animasyonu olmadan) o anki popülasyonu statik olarak göstermesi
 * için bu Composable'ı `SelectionScreen.kt`'den doğrudan çağırır (bkz.
 * `EliminatingWithWheel`).
 */
@Composable
fun WheelCanvas(
    options: List<Option>,
    rotationDegrees: Float,
    motionBlurRadius: Float,
    pointerKick: Float,
    settled: Boolean,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryHue = remember(primaryColor) { hueOf(primaryColor) }
    val segmentColors = remember(options, primaryHue) { generateSegmentColors(options.size, primaryHue) }
    val dividerColor = MaterialTheme.colorScheme.surface
    val rimBase = MaterialTheme.colorScheme.secondary
    val hubColor = MaterialTheme.colorScheme.surface
    val hubBorderColor = MaterialTheme.colorScheme.primary
    val pointerColor = MaterialTheme.colorScheme.error
    val pointerOutline = MaterialTheme.colorScheme.onSurface
    val glowColor = MaterialTheme.colorScheme.tertiary
    val sweepPerSegment = 360f / options.size
    val cachedLabelPaint = remember(options.size) { labelPaint(options.size) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            // Çarkın altında gerçek bir Compose gölgesi. Eskiden çark
            // "kağıttan kesilmiş, arka plana yapışık" görünüyordu, artık
            // gerçekten yükseltilmiş hissediyor.
            .shadow(elevation = 18.dp, shape = CircleShape, clip = false)
            .graphicsLayer {
                // Sadece API 31+'ta gerçek bir Gauss bulanıklığı uygula.
                // Altında Canvas keskin kalır (görsel bozulma yok, sadece
                // ekstra "hız" hissi eksik kalır, kabul edilebilir bir
                // kademeli iyileştirme/"progressive enhancement").
                if (Build.VERSION.SDK_INT >= 31 && motionBlurRadius > 0.5f) {
                    renderEffect = RenderEffect
                        .createBlurEffect(motionBlurRadius, motionBlurRadius, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
            },
    ) {
        // `wheelRadius`: dilimlerin/jantın oturduğu dış sınır. Göstergenin
        // rim'in hemen dışına taşması için biraz pay bırakır.
        val wheelRadius = min(size.width, size.height) / 2f * 0.90f
        val rimWidth = wheelRadius * 0.055f
        val sliceRadius = wheelRadius - rimWidth
        val center = Offset(size.width / 2f, size.height / 2f)

        rotate(degrees = rotationDegrees, pivot = center) {
            // --- Jant (rim): dilimlerin dışında, metalik görünümlü, dönen bir bant. ---
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        rimBase.copy(alpha = 0.55f),
                        rimBase,
                        rimBase.copy(alpha = 0.85f),
                        rimBase,
                        rimBase.copy(alpha = 0.55f),
                    ),
                    center = center,
                ),
                radius = wheelRadius,
                center = center,
                style = Stroke(width = rimWidth * 2f),
            )
            // Jant üzerinde her dilim sınırında küçük bir "diş" (peg),
            // panayır çarklarının karakteristik detayı.
            options.indices.forEach { index ->
                val angle = -90f + index * sweepPerSegment
                val angleRadians = Math.toRadians(angle.toDouble())
                val pegCenter = Offset(
                    center.x + (wheelRadius * cos(angleRadians)).toFloat(),
                    center.y + (wheelRadius * sin(angleRadians)).toFloat(),
                )
                drawCircle(color = dividerColor, radius = rimWidth * 0.55f, center = pegCenter)
            }

            options.forEachIndexed { index, option ->
                val startAngle = -90f + index * sweepPerSegment
                val midAngleDegrees = startAngle + sweepPerSegment / 2f
                val midAngleRadians = Math.toRadians(midAngleDegrees.toDouble())

                // Dilim gradyanı: dilim renginden, merkeze doğru hafifçe
                // koyulaşan bir radyal gradyan. Düz renk yerine ince bir
                // "hacim" hissi verir.
                val brush = Brush.radialGradient(
                    colors = listOf(
                        segmentColors[index].copy(alpha = 0.72f),
                        segmentColors[index],
                    ),
                    center = center,
                    radius = sliceRadius,
                )
                drawArc(
                    brush = brush,
                    startAngle = startAngle,
                    sweepAngle = sweepPerSegment,
                    useCenter = true,
                    topLeft = Offset(center.x - sliceRadius, center.y - sliceRadius),
                    size = Size(sliceRadius * 2, sliceRadius * 2),
                )
                // İnce ayraç çizgisi: dilimler arasında zarif bir sınır.
                drawLine(
                    color = dividerColor.copy(alpha = 0.4f),
                    start = center,
                    end = Offset(
                        center.x + (sliceRadius * cos(Math.toRadians(startAngle.toDouble()))).toFloat(),
                        center.y + (sliceRadius * sin(Math.toRadians(startAngle.toDouble()))).toFloat(),
                    ),
                    strokeWidth = 2f,
                )

                val labelRadius = sliceRadius * 0.62f
                val labelX = center.x + (labelRadius * cos(midAngleRadians)).toFloat()
                val labelY = center.y + (labelRadius * sin(midAngleRadians)).toFloat()

                drawContext.canvas.nativeCanvas.apply {
                    save()
                    translate(labelX, labelY)
                    val onScreenAngle = normalizeDegrees(midAngleDegrees + rotationDegrees)
                    val readableAngle = if (onScreenAngle in 90f..270f) {
                        midAngleDegrees + 180f
                    } else {
                        midAngleDegrees
                    }
                    rotate(readableAngle)
                    val labelText = if (options.size > LEGEND_THRESHOLD) {
                        (index + 1).toString()
                    } else {
                        truncateLabelForWheel(option.label, options.size)
                    }
                    drawText(labelText, 0f, 0f, cachedLabelPaint)
                    restore()
                }
            }
        }

        // Çark durduğunda: kazanan dilim göstergenin altında (tam tepede)
        // olacak şekilde tasarlandığı için, ışımayı sabit tepe noktasında
        // çizmek yeterli; dönüşün kendisiyle yeniden hesaplamaya gerek yok.
        if (settled) {
            val glowCenter = Offset(center.x, center.y - sliceRadius * 0.62f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.55f), glowColor.copy(alpha = 0f)),
                    center = glowCenter,
                    radius = sliceRadius * 0.42f,
                ),
                radius = sliceRadius * 0.42f,
                center = glowCenter,
            )
        }

        // --- Göbek (hub): tam ortada, dönmeyen, parlak bir merkez kapağı. ---
        val hubRadius = wheelRadius * 0.135f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(hubColor, hubColor.copy(alpha = 0.85f)),
                center = center - Offset(hubRadius * 0.28f, hubRadius * 0.28f),
                radius = hubRadius * 1.6f,
            ),
            radius = hubRadius,
            center = center,
        )
        drawCircle(
            color = hubBorderColor.copy(alpha = 0.8f),
            radius = hubRadius,
            center = center,
            style = Stroke(width = hubRadius * 0.16f),
        )

        // --- Gösterge (pointer): jantın üzerine binen, gölgeli bir "damla" biçimi. ---
        val pointerHalfWidth = wheelRadius * 0.095f
        val kickOffset = pointerKick * wheelRadius * 0.05f
        val pointerTipY = center.y - wheelRadius - rimWidth * 0.4f + kickOffset
        val pointerBaseY = center.y - wheelRadius + rimWidth * 1.6f + kickOffset
        val pointerPath = Path().apply {
            moveTo(center.x, pointerTipY)
            lineTo(center.x - pointerHalfWidth, pointerBaseY)
            quadraticTo(center.x, pointerBaseY + pointerHalfWidth * 0.7f, center.x + pointerHalfWidth, pointerBaseY)
            close()
        }
        // Not: `BlurMaskFilter` donanım hızlandırmalı Canvas'ta desteklenmez
        // (sessizce çizilmeyebilir); bunun yerine hafifçe kaydırılmış, yarı
        // saydam düz bir "kontur gölgesi" kullanıyoruz, her cihazda güvenilir.
        translate(left = 0f, top = wheelRadius * 0.025f) {
            drawPath(pointerPath, color = Color.Black.copy(alpha = 0.28f))
        }
        drawPath(pointerPath, color = pointerColor)
        drawPath(pointerPath, color = pointerOutline.copy(alpha = 0.5f), style = Stroke(width = wheelRadius * 0.012f))
        drawCircle(color = pointerColor, radius = pointerHalfWidth * 0.42f, center = Offset(center.x, pointerBaseY - pointerHalfWidth * 0.1f))
        drawCircle(color = pointerOutline.copy(alpha = 0.6f), radius = pointerHalfWidth * 0.42f, center = Offset(center.x, pointerBaseY - pointerHalfWidth * 0.1f), style = Stroke(width = wheelRadius * 0.01f))
    }
}

/** Bir açı değerini [0, 360) aralığına normalleştirir (bkz. eski dosyadaki not, `%` negatifte negatif verebilir). */
private fun normalizeDegrees(angle: Float): Float {
    val remainder = angle % 360f
    return if (remainder < 0f) remainder + 360f else remainder
}

/** Bir [Color]'ın HSV renk çemberindeki (hue, 0-360°) konumunu döndürür. */
private fun hueOf(color: Color): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    return hsv[0]
}

/**
 * `n` dilim için, göz alıcı ve birbirinden kolayca ayırt edilebilir renkler
 * üretir. Renk çemberini `n` eşit dilime bölmek yerine artık [baseHue]
 * (temanın `primary` rengi) ile başlıyor; böylece palet hem ayırt edici
 * kalıyor hem de kullanıcının seçtiği tohum renge/koyu-açık temaya bağlı
 * kalıyor (sabit bir "gökkuşağı" yerine markanın bir uzantısı gibi görünür).
 */
private fun generateSegmentColors(count: Int, baseHue: Float): List<Color> {
    return List(count) { index ->
        val hue = (baseHue + index * 360f / count) % 360f
        val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.58f, 0.86f))
        Color(argb)
    }
}

private fun truncateLabelForWheel(label: String, optionCount: Int): String {
    val maxChars = if (optionCount <= 6) 14 else 9
    return if (label.length <= maxChars) label else label.take(maxChars - 1) + "…"
}

private fun labelPaint(optionCount: Int): android.graphics.Paint {
    val fontSizeSp = when {
        optionCount <= 6 -> 15f
        optionCount <= 12 -> 12f
        else -> 10f
    }
    return android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        color = android.graphics.Color.WHITE
        setShadowLayer(3f, 0f, 1f, android.graphics.Color.argb(140, 0, 0, 0))
        textSize = fontSizeSp * 2.8f
    }
}

private const val FULL_SPIN_TURNS = 5
private const val SPIN_DURATION_MILLIS = 3800
private const val REDUCED_MOTION_SPIN_DURATION_MILLIS = 350
private const val MAX_MOTION_BLUR_RADIUS = 7f

/** Bu sayıdan fazla seçenekte, dilim üzerinde tam etiket yerine sadece numara gösterilir. */
private const val LEGEND_THRESHOLD = 12
