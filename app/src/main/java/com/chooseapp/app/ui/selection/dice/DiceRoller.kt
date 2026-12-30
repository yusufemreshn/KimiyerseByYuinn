package com.chooseapp.app.ui.selection.dice

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import com.chooseapp.app.ui.selection.common.OptionLegend
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.launch

// Zar Atma görsel modu. Faz 12'de Öneri 5'e göre baştan çizildi, sonra
// kullanıcı geri bildirimiyle gerçek bir anlam kazandırıldı: eskiden zarın
// son gösterdiği sayı (1-6) kazananın kimliğiyle hiç ilişkili değildi (saf
// bir "gerilim" efektiydi). Artık değil: seçenekler altlarındaki numaralı
// listede (bkz. [OptionLegend]) 1'den başlayarak numaralandırılır, ve zarın
// son durduğu yüz her zaman [target]ın numarasına eşittir ("1. gelirse 1.
// seçenek kazansın/elensin" isteğinin karşılığı). Seçenek sayısı 6'yı
// aşarsa, zarın yüzü klasik nokta (pip) deseni yerine düz bir sayı gösterir
// (6 nokta ile 7+ değeri temsil etmek mümkün değil).
//
// Gerçek bir 3B küp modeli yine çizilmiyor (Compose'un 2B çizim araçlarıyla
// gereksiz karmaşık olurdu), ama illüzyon tek eksenli değil: `rotationX` ve
// `rotationY` birlikte kullanılıyor (gerçek bir zarın havada döner gibi
// "tumbling" etmesi), yere inişte fiziksel bir yay (spring) sekmesi var,
// zarın altında senkron kayan bir temas gölgesi var ve iniş anında kısa bir
// "toz/parıltı" halkası patlıyor. Tüm bunlar Canvas ve graphicsLayer ile,
// harici bir 3B/animasyon kütüphanesi olmadan.

/**
 * Zarı "yuvarlayan", [target]ın numarasında durduran ve altında seçeneklerin
 * numaralı listesini gösteren, durum sahibi Composable.
 *
 * @param options Tüm seçenekler; sıradaki konumu (1'den başlayarak) zarın
 *   yüzüyle birebir eşleşir.
 * @param target Zarın üzerinde durması gereken seçenek: Mod A'da kazanan,
 *   Eleme Sistemi'nde o adımda elenecek seçenek. Zar kendisi bir rastgelelik
 *   üretmez, sadece domain'in zaten belirlediği bu sonucu görselleştirir.
 * @param reducedMotion `true` ise çok daha az devrilme adımıyla (ve her
 *   adım çok daha kısa sürede) yuvarlanır, sekme/parıltı efektleri devre
 *   dışı kalır; bkz. SelectionScreen.kt.
 * @param rollKey Faz 13: varsayılan olarak [target] her değiştiğinde zar
 *   yeniden yuvarlanır. Eleme Sistemi'nde her adımda yeni bir `target`
 *   geldiği için bu zaten doğal olarak çalışır; çağıran taraf isterse farklı
 *   bir anahtar da verebilir.
 * @param highlightColor Zar durduktan sonra, alttaki listede [target]
 *   satırının vurgulanacağı renk. Mod A'da "kazandın" hissi için farklı
 *   (ör. `tertiary`), Eleme Sistemi'nde "elendin" hissi için farklı (ör.
 *   `error`) bir renk verilmesi önerilir (bkz. SelectionScreen.kt çağrıları).
 * @param eliminatedIds Eleme Sistemi'nde zaten elenmiş seçenekler; alttaki
 *   listede soluk/üstü çizili gösterilir.
 * @param tumbleSteps Sallanma animasyonunun kaç "devrilme" adımından
 *   oluşacağı. Eleme Sistemi, art arda birçok adım oynatacağı ve her
 *   adımdan sonra elenen seçeneğin görünür kalması gerektiği için (bkz.
 *   SelectionScreen.kt'deki `EliminatingWithDice`), Mod A'nın tek seferlik
 *   büyük sallanmasından bilerek daha az adımlıdır. Aksi halde "Eleme
 *   Hızı" ayarındaki sürenin neredeyse tamamı sallanmaya gider, elenenin
 *   göründüğü an için hiç pay kalmazdı.
 */
@Composable
fun DiceRoller(
    options: List<Option>,
    target: Option,
    onRollFinished: () -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    rollKey: Any = target.id.value,
    highlightColor: Color = MaterialTheme.colorScheme.primary,
    eliminatedIds: Set<OptionId> = emptySet(),
    tumbleSteps: Int = TUMBLE_STEPS,
) {
    val targetFace = remember(options, target) {
        (options.indexOfFirst { it.id == target.id } + 1).coerceAtLeast(1)
    }
    var currentFace by remember { mutableIntStateOf(targetFace) }
    var landed by remember(rollKey) { mutableStateOf(false) }
    val rotationX = remember { Animatable(0f) }
    val rotationY = remember { Animatable(0f) }
    // `bounceY`: 0f = zeminde, NEGATİF değerler = havada. Zar tumble ederken
    // hafifçe zıplar; SON adımda yay (spring) fiziğiyle zemine "oturur".
    val bounceY = remember { Animatable(0f) }
    // İniş anında BİR KEZ genişleyip sönen bir "toz/parıltı" halkası.
    val impactRing = remember { Animatable(0f) }
    var impactVisible by remember { mutableStateOf(false) }
    val density = LocalDensity.current.density

    LaunchedEffect(rollKey) {
        landed = false
        val faceCount = options.size
        val effectiveTumbleSteps = if (reducedMotion) REDUCED_MOTION_TUMBLE_STEPS else tumbleSteps
        val minStepMillis = if (reducedMotion) REDUCED_MOTION_MIN_STEP_MILLIS else MIN_STEP_MILLIS
        val maxStepMillis = if (reducedMotion) REDUCED_MOTION_MAX_STEP_MILLIS else MAX_STEP_MILLIS

        // Dikey eksendeki dönüş her adımda rastgele, ama toplamı her zaman tam
        // tur (360°'nin katı): zar hangi yoldan yuvarlanırsa yuvarlansın düz
        // durur. Hedefler baştan hesaplanır, böylece bir adım erken kesilse
        // bile kayma sonraki adımlara birikmez.
        val rotationYTargets = fullTurnTargets(effectiveTumbleSteps)
        rotationX.snapTo(0f)
        rotationY.snapTo(0f)

        repeat(effectiveTumbleSteps) { stepIndex ->
            currentFace = Random.nextInt(1, faceCount + 1)
            val progress = stepIndex / (effectiveTumbleSteps - 1f)
            val stepDurationMillis = (minStepMillis + progress * (maxStepMillis - minStepMillis)).toInt()

            if (!reducedMotion) {
                // Her tumble adımında küçük bir zıplama; çift eksenli dönüşle
                // birleşince "havada yuvarlanıyor" hissini güçlendirir.
                launch {
                    bounceY.animateTo(-0.10f, animationSpec = tween(stepDurationMillis / 2, easing = LinearEasing))
                    bounceY.animateTo(0f, animationSpec = tween(stepDurationMillis / 2, easing = LinearEasing))
                }
            }
            launch {
                rotationY.animateTo(
                    targetValue = rotationYTargets[stepIndex],
                    animationSpec = tween(durationMillis = stepDurationMillis, easing = LinearEasing),
                )
            }
            rotationX.animateTo(
                targetValue = (stepIndex + 1) * 180f,
                animationSpec = tween(durationMillis = stepDurationMillis, easing = LinearEasing),
            )
        }

        // Son durak: domain'in zaten belirlediği hedefin numarası (bkz. dosya başı notu).
        currentFace = targetFace
        rotationX.snapTo(0f)
        rotationY.snapTo(0f)

        if (!reducedMotion) {
            // Son "oturuş": hafif bir aşırı-sekme (overshoot) ile zemine
            // yumuşakça oturur; sert bir "tak" yerine fiziksel bir "tosss".
            bounceY.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            )
            impactVisible = true
            impactRing.snapTo(0f)
            launch { impactRing.animateTo(1f, animationSpec = tween(IMPACT_RING_DURATION_MILLIS, easing = LinearEasing)) }
        }
        landed = true
        onRollFinished()
    }

    val shadowColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(0.6f).aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            // Temas gölgesi: zar yükseldikçe küçülüp soluyor, zemine indikçe
            // tam boyuta/opaklığa dönüyor; klasik, ucuz ama etkili bir "havada
            // asılı değil, gerçekten temas ediyor" ipucu.
            val groundedness = (1f + bounceY.value / 0.10f).coerceIn(0f, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationY = size.height * 0.34f },
            ) {
                if (impactVisible && impactRing.value < 1f) {
                    val ringRadius = size.minDimension * (0.28f + impactRing.value * 0.55f)
                    drawCircle(
                        color = shadowColor.copy(alpha = (1f - impactRing.value) * 0.5f),
                        radius = ringRadius,
                        center = Offset(size.width / 2f, size.height * 0.06f),
                        style = Stroke(width = size.minDimension * 0.02f),
                    )
                }
                val shadowRadius = size.minDimension * (0.30f + (1f - groundedness) * 0.12f)
                val shadowCenter = Offset(size.width / 2f, size.height * 0.06f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.30f * groundedness), Color.Transparent),
                        center = shadowCenter,
                        radius = shadowRadius,
                    ),
                    topLeft = Offset(shadowCenter.x - shadowRadius, shadowCenter.y - shadowRadius * 0.35f),
                    size = androidx.compose.ui.geometry.Size(shadowRadius * 2, shadowRadius * 0.7f),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.rotationX = rotationX.value
                        this.rotationY = rotationY.value
                        translationY = bounceY.value * size.height
                        // `cameraDistance`: rotationX/Y ile 3B perspektif illüzyonu
                        // yaratırken kullanılan sanal "kamera uzaklığı".
                        this.cameraDistance = 12f * density
                    },
                contentAlignment = Alignment.Center,
            ) {
                DiceFace(
                    value = currentFace,
                    faceCount = options.size,
                    outlineColor = outlineColor,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        OptionLegend(
            options = options,
            highlightedId = if (landed) target.id else null,
            highlightColor = highlightColor,
            eliminatedIds = eliminatedIds,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Tek bir zar yüzünü çizen stateless Composable; [faceCount] 6'yı aşarsa nokta (pip) yerine düz bir sayı gösterir (bkz. dosya başı notu). */
@Composable
private fun DiceFace(value: Int, faceCount: Int, outlineColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cornerRadius = CornerRadius(size.minDimension * 0.16f)

        // Zarın gövdesi: sıcak beyaz zemin. Gerçek bir zarın rengi, tema
        // rengine bağlı değil (bilinçli bir fiziksel-gerçekçilik kararı),
        // ama ince bir üstten-alta gradyanla düz bir kartondan çok, hafif
        // cilalı bir yüzey hissi verir.
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1EFEC))),
            cornerRadius = cornerRadius,
        )
        // Kontur artık sabit koyu gri değil, temanın `onSurface` rengi;
        // koyu/açık tema arasında otomatik kontrast sağlar.
        drawRoundRect(
            color = outlineColor.copy(alpha = 0.75f),
            cornerRadius = cornerRadius,
            style = Stroke(width = size.minDimension * 0.025f),
        )

        if (faceCount <= 6) {
            val pipRadius = size.minDimension * 0.075f
            pipGridPositions(value).forEach { (columnFraction, rowFraction) ->
                drawCircle(
                    color = PIP_COLOR,
                    radius = pipRadius,
                    center = Offset(size.width * columnFraction, size.height * rowFraction),
                )
            }
        } else {
            val text = value.toString()
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                color = PIP_COLOR.toArgb()
                textSize = size.minDimension * (if (text.length <= 1) 0.46f else 0.36f)
            }
            val fontMetrics = paint.fontMetrics
            drawContext.canvas.nativeCanvas.drawText(
                text,
                size.width / 2f,
                size.height / 2f - (fontMetrics.ascent + fontMetrics.descent) / 2f,
                paint,
            )
        }
    }
}

/**
 * Standart bir zarın 1-6 yüzlerindeki pip (nokta) yerleşimlerini, 3x3'lük
 * bir ızgaranın (sol/orta/sağ, üst/orta/alt) kesirli koordinatları olarak
 * döndürür. Bu yerleşim, gerçek bir zarın yüzyıllardır standart olan
 * düzenidir (kültürel/telif açısından tamamen serbest bir geometrik desen).
 */
private fun pipGridPositions(value: Int): List<Pair<Float, Float>> {
    val left = 0.27f
    val center = 0.5f
    val right = 0.73f
    val top = 0.27f
    val middle = 0.5f
    val bottom = 0.73f

    return when (value) {
        1 -> listOf(center to middle)
        2 -> listOf(left to top, right to bottom)
        3 -> listOf(left to top, center to middle, right to bottom)
        4 -> listOf(left to top, right to top, left to bottom, right to bottom)
        5 -> listOf(left to top, right to top, center to middle, left to bottom, right to bottom)
        else -> listOf(left to top, right to top, left to middle, right to middle, left to bottom, right to bottom)
    }
}

/**
 * [steps] adımlık rastgele bir dönüşün her adım sonundaki açısını döndürür;
 * son açı her zaman 360°'nin tam katıdır.
 */
internal fun fullTurnTargets(steps: Int, random: Random = Random): List<Float> {
    val increments = List(steps) { 70f + random.nextFloat() * 40f }
    val total = increments.sum()
    val fullTurn = 360f * (total / 360f).roundToInt().coerceAtLeast(1)
    var sum = 0f
    return increments.mapIndexed { index, increment ->
        sum += increment
        if (index == steps - 1) fullTurn else sum * fullTurn / total
    }
}

/** Nokta ve rakam rengi. Zarın gövdesi iki temada da beyaz olduğu için bu da temaya bağlı değil. */
private val PIP_COLOR = Color(0xFF1C1B1F)

private const val TUMBLE_STEPS = 14
private const val MIN_STEP_MILLIS = 70f
private const val MAX_STEP_MILLIS = 190f

/** Eleme Sistemi'nde kullanılacak kısa sallanma adım sayısı; bkz. [DiceRoller]'ın `tumbleSteps` parametre notu. */
const val DICE_ELIMINATION_TUMBLE_STEPS = 6
private const val IMPACT_RING_DURATION_MILLIS = 380

private const val REDUCED_MOTION_TUMBLE_STEPS = 4
private const val REDUCED_MOTION_MIN_STEP_MILLIS = 40f
private const val REDUCED_MOTION_MAX_STEP_MILLIS = 90f
