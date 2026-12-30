@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.animation.ExperimentalSharedTransitionApi::class,
)

package com.chooseapp.app.ui.selection

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooseapp.app.domain.model.DecisionMode
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.domain.model.OptionId
import com.chooseapp.app.domain.model.VisualMode
import com.chooseapp.app.ui.common.displayName
import com.chooseapp.app.ui.selection.cardflip.CardBack
import com.chooseapp.app.ui.selection.cardflip.CardFlipReveal
import com.chooseapp.app.ui.selection.cardflip.scrollToItemIfHidden
import com.chooseapp.app.ui.selection.common.ConfettiBurst
import com.chooseapp.app.ui.selection.common.OptionLegend
import com.chooseapp.app.ui.selection.dice.DICE_ELIMINATION_TUMBLE_STEPS
import com.chooseapp.app.ui.selection.dice.DiceRoller
import com.chooseapp.app.ui.selection.wheel.WheelCanvas
import com.chooseapp.app.ui.selection.wheel.WheelSpinner
import com.chooseapp.app.ui.modesetup.SHARED_KEY_MODE_BADGE
import com.chooseapp.app.ui.modesetup.SHARED_KEY_MODE_TITLE
import com.chooseapp.app.ui.theme.GradientBackground
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay

/**
 * Kararın gerçekten alındığı ekran; [SelectionViewModel]'in ürettiği
 * [SelectionUiState]'i, seçilen [visualMode]'a uygun animasyonla ekrana yansıtır.
 *
 * @param stepDelayMillis Eleme modundaki adımlar arası gecikme; `ChooseNavHost`
 *   tarafından Ayarlar'daki gerçek kullanıcı tercihinden okunur (Faz 8).
 * @param reducedMotion Kullanıcı Ayarlar'dan "Azaltılmış Hareket"i açtıysa
 *   `true`. Bu durumda tüm görsel modlar, sonucu hâlâ animasyonla ama çok
 *   daha kısa sürede gösterir (tamamen animasyonsuz değil; ani bir "sıçrama"
 *   yerine kısa/yumuşak bir geçiş, kullanıcının "bir şey olduğunu" hâlâ
 *   hissetmesi için tercih edildi).
 * @param sharedTransitionScope Faz 14: `ModeSetupScreen`den taşınan mod
 *   rozeti/adı için; bkz. `ModeSetupScreen.kt`'deki aynı parametrenin notu.
 * @param animatedVisibilityScope Bu ekranın Navigation-Compose giriş/çıkış
 *   geçiş kapsamı.
 */
@Composable
fun SelectionScreen(
    viewModel: SelectionViewModel,
    options: List<Option>,
    decisionMode: DecisionMode,
    visualMode: VisualMode,
    stepDelayMillis: Long,
    reducedMotion: Boolean,
    onNewDecision: () -> Unit,
    sharedTransitionScope: androidx.compose.animation.SharedTransitionScope,
    animatedVisibilityScope: androidx.compose.animation.AnimatedVisibilityScope,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Faz 11: gerçek, donanım-hızlandırmalı bir cam/blur etkisi için; bkz.
    // GradientBackground.kt'nin `hazeState` parametresi notu. Üst çubuk artık
    // sadece yarı saydam bir renk değil, arkasındaki gradyan lekelerini
    // gerçekten bulanıklaştıran bir Haze etkisi taşıyor.
    val hazeState = rememberHazeState()

    // `LaunchedEffect(options, decisionMode)`: bu Composable ekrana
    // geldiğinde (ya da `options`/`decisionMode` değiştiğinde) bir kez
    // çalışan bir coroutine başlatır. Compose'un "yan etki" (side-effect)
    // API'lerinden biridir; normal Composable gövdesi içinde doğrudan
    // `viewModel.startInstant(...)` çağırmak yasaktır (Composable'lar her
    // recomposition'da yeniden çalışabilir; side-effect'ler sadece
    // `LaunchedEffect` gibi kontrollü noktalarda tetiklenmelidir).
    LaunchedEffect(options, decisionMode) {
        when (decisionMode) {
            DecisionMode.Instant -> viewModel.startInstant(options)
            // Adımlar arası ilerleme artık burada/ViewModel'de değil; her
            // görsel modun kendi Composable'ı, kendi animasyonu bittiğinde
            // `viewModel.advanceElimination()`'ı çağırır (bkz.
            // SelectionViewModel.kt'deki `startElimination`/
            // `advanceElimination` üzerindeki "sıralama geçmişi" notu).
            DecisionMode.Elimination -> viewModel.startElimination(options)
        }
    }

    // `GradientBackground`, tüm Scaffold'u sarmalar ve Scaffold'un kendi
    // arka planını `Color.Transparent` yaparak, altında yavaşça hareket eden
    // gradyan lekelerinin görünmesine izin verir (bkz. ui/theme/GradientBackground.kt).
    GradientBackground(modifier = Modifier.fillMaxSize(), hazeState = hazeState) {
        Scaffold(
            containerColor = Color.Transparent,
            // Saydam zeminin karşılığı bir yazı rengi yok; verilmezse yazılar
            // siyaha düşer ve koyu temada okunmaz.
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                // Faz 11: artık sadece yarı saydam bir renk değil. Haze
                // (`hazeEffect`), altındaki gradyan lekelerini gerçekten
                // bulanıklaştırıp üstüne ince bir yüzey rengi tonu bindirerek
                // gerçek bir "buzlu cam" (glassmorphism) etkisi üretir.
                val surfaceColor = MaterialTheme.colorScheme.surface
                TopAppBar(
                    title = {
                        // Faz 14: rozet ve başlık, `ModeSetupScreen`deki
                        // seçili satırdan buraya "morph" ederek gelir; bkz.
                        // ModeSetupScreen.kt'deki SHARED_KEY_* sabitleri.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            with(sharedTransitionScope) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState(key = SHARED_KEY_MODE_BADGE),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                        ),
                                )
                            }
                            with(sharedTransitionScope) {
                                Text(
                                    visualMode.displayName(),
                                    modifier = Modifier
                                        .padding(start = 10.dp)
                                        .sharedBounds(
                                            sharedContentState = rememberSharedContentState(key = SHARED_KEY_MODE_TITLE),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                        ),
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    modifier = Modifier.hazeEffect(state = hazeState) {
                        style = HazeStyle(
                            backgroundColor = surfaceColor,
                            tints = listOf(HazeTint(surfaceColor.copy(alpha = 0.45f))),
                            blurRadius = 20.dp,
                            noiseFactor = 0f,
                        )
                    },
                )
            },
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                // `widthIn(max = ...)`: geniş ekranlarda (tablet, katlanabilir
                // cihaz) içeriğin kenardan kenara gerilip çirkin görünmesini
                // önler; resmi `WindowSizeClass` API'sini (ek bir bağımlılık
                // gerektirirdi) eklemeden, aynı pratik faydayı sağlayan basit
                // bir üst sınır. Bkz. CODE_EXPLANATION.md "Faz 8" notu.
                // `verticalScroll`: uzun listelerde kazanan ve "Yeni Karar"
                // düğmesi ekranın altında kalıp kesilmesin.
                Box(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .verticalScroll(rememberScrollState())
                        // Zıplayan zar ve çarkın oku üst kenarda kesilmesin.
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // `when (val state = uiState)`: sealed interface'in tüm alt
                    // tiplerini ele almak zorundayız; bir tanesini unutursak bu
                    // kod derlenmez (bkz. CODE_EXPLANATION.md, DecisionResult notu).
                    when (val state = uiState) {
                        SelectionUiState.Idle -> CircularProgressIndicator()

                        is SelectionUiState.Eliminating -> {
                            // Faz 13: Eleme Sistemi artık tüm görsel modlarla
                            // entegre (bkz. "ChooseApp UI Değerlendirme
                            // Raporu v2" Öneri 2). Domain her adımda zaten
                            // kimin elendiğini belirlemiş durumda
                            // (`SelectionViewModel.startElimination`); bu
                            // katman sadece o anki `remaining`/`lastEliminated`
                            // anlık görüntüsünü, seçilen modun kendi diliyle
                            // görselleştirir.
                            when (visualMode) {
                                VisualMode.WHEEL -> EliminatingWithWheel(
                                    options = options,
                                    state = state,
                                    reducedMotion = reducedMotion,
                                    onAdvance = viewModel::advanceElimination,
                                )
                                VisualMode.DICE -> EliminatingWithDice(
                                    options = options,
                                    state = state,
                                    reducedMotion = reducedMotion,
                                    onAdvance = viewModel::advanceElimination,
                                )
                                VisualMode.CARD_FLIP -> EliminatingWithCardFlip(
                                    options = options,
                                    state = state,
                                    reducedMotion = reducedMotion,
                                    stepDelayMillis = stepDelayMillis,
                                    onAdvance = viewModel::advanceElimination,
                                )
                            }
                        }

                        is SelectionUiState.InstantResult -> {
                            // Önemli sınırlama (Faz 6 kapsamı): görsel modlar şu an
                            // sadece Mod A (Anında Kazanım) ile birleştirildi. Görsel
                            // mod + Eleme Sistemi kombinasyonları kasıtlı olarak ileri
                            // bir cilalama fazına bırakıldı; bkz. WheelSpinner.kt/
                            // DiceRoller.kt dosyalarının başındaki notlar. Henüz
                            // implemente edilmemiş görsel modlar bu metin tabanlı
                            // gösterimi kullanmaya devam eder.
                            when (visualMode) {
                                VisualMode.WHEEL -> InstantResultWithWheel(
                                    options = options,
                                    winner = state.winner,
                                    reducedMotion = reducedMotion,
                                    onNewDecision = onNewDecision,
                                )
                                VisualMode.DICE -> InstantResultWithDice(
                                    options = options,
                                    winner = state.winner,
                                    reducedMotion = reducedMotion,
                                    onNewDecision = onNewDecision,
                                )
                                VisualMode.CARD_FLIP -> InstantResultWithCardFlip(
                                    options = options,
                                    winner = state.winner,
                                    reducedMotion = reducedMotion,
                                    onNewDecision = onNewDecision,
                                )
                            }
                        }

                        is SelectionUiState.Finished ->
                            WinnerContent(winnerLabel = state.winner.label, onNewDecision = onNewDecision)
                    }
                }
            }
        }
    }
}

/** Azaltılmış hareket açıkken eleme adımları arası kullanılacak, çok kısa gecikme. */
private const val REDUCED_MOTION_STEP_DELAY_MILLIS = 120L

/**
 * Eleme Sistemi'nin ilk anlık görüntüsünde (henüz kimse elenmedi) ilk adıma
 * geçmeden önceki sabit kısa bekleme; bkz. `EliminatingWithWheel`/
 * `EliminatingWithDice`/`EliminatingWithCardFlip`'teki `onAdvance` tetikleyici
 * `LaunchedEffect`ler. Kullanıcı "Eleme Hızı" ayarını yükseğe çekse bile
 * "Eleniyor…" yazısından sonra ilk elemenin görünmesi için o kadar beklemek
 * gereksiz uzun hissettirdiği için bu bilerek sabit ve kısa.
 */
private const val INITIAL_STEP_DELAY_MILLIS = 500L

/**
 * Mod A + Çarkıfelek kombinasyonu: önce çarkı döndürür, animasyon
 * bitmeden kazananı metin olarak göstermez (aksi halde çarkın "sürpriz"
 * etkisi tamamen kaybolurdu; kullanıcı zaten cevabı okuyup çarkı
 * izlemeyi bırakırdı).
 */
@Composable
private fun InstantResultWithWheel(
    options: List<Option>,
    winner: Option,
    reducedMotion: Boolean,
    onNewDecision: () -> Unit,
) {
    // `remember(winner)`: state'i `winner`in kimliğine bağlıyoruz. Yeni bir
    // karar (yeni bir `winner`) geldiğinde bu değişken otomatik olarak
    // `false`a sıfırlanır, böylece çark her yeni karar için yeniden döner.
    var spinFinished by remember(winner) { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        WheelSpinner(
            options = options,
            winner = winner,
            reducedMotion = reducedMotion,
            onSpinFinished = { spinFinished = true },
            modifier = Modifier.fillMaxWidth(0.85f),
        )
        // Kazanan metni, sadece dönüş animasyonu bittikten sonra belirir.
        if (spinFinished) {
            WinnerContent(winnerLabel = winner.label, onNewDecision = onNewDecision)
        }
    }
}

/** Mod A + Zar Atma kombinasyonu; bkz. [InstantResultWithWheel] açıklaması, aynı desen. */
@Composable
private fun InstantResultWithDice(
    options: List<Option>,
    winner: Option,
    reducedMotion: Boolean,
    onNewDecision: () -> Unit,
) {
    var rollFinished by remember(winner) { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        DiceRoller(
            options = options,
            target = winner,
            reducedMotion = reducedMotion,
            onRollFinished = { rollFinished = true },
            highlightColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.fillMaxWidth(0.75f),
        )
        if (rollFinished) {
            WinnerContent(winnerLabel = winner.label, onNewDecision = onNewDecision)
        }
    }
}

/** Mod A + Kart Çevirme kombinasyonu; bkz. [InstantResultWithWheel] açıklaması, aynı desen. */
@Composable
private fun InstantResultWithCardFlip(
    options: List<Option>,
    winner: Option,
    reducedMotion: Boolean,
    onNewDecision: () -> Unit,
) {
    var revealFinished by remember(winner) { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        CardFlipReveal(
            options = options,
            winner = winner,
            reducedMotion = reducedMotion,
            onRevealFinished = { revealFinished = true },
            modifier = Modifier.fillMaxWidth(),
        )
        if (revealFinished) {
            WinnerContent(winnerLabel = winner.label, onNewDecision = onNewDecision)
        }
    }
}

/**
 * Faz 13: tüm eleme görselleri tarafından paylaşılan üst kısım: her yeni
 * eleme adımında TalkBack'in otomatik duyuru yapması için haptik "tık" ve
 * canlı bölge (live region), artı görsel bir durum satırı. Bu, eski
 * `EliminatingContent`'in erişilebilirlik mantığının birebir devamıdır;
 * sadece artık her modun kendi görseliyle birlikte, üstte küçük bir başlık
 * olarak kullanılıyor.
 */
@Composable
private fun EliminationAnnouncer(lastEliminated: Option?) {
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(lastEliminated) {
        if (lastEliminated != null) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    Text(
        text = if (lastEliminated != null) "Az önce elendi: ${lastEliminated.label}" else "Eleniyor…",
        style = MaterialTheme.typography.titleMedium,
        color = if (lastEliminated != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/**
 * Eleme × Çarkıfelek: çark her eleme adımında gerçekten döner ve o adımda
 * elenen dilimin üstünde durur. `wheelPopulation`, bir sonraki dönüş
 * tamamlanana kadar en son elenen seçeneği hâlâ içerir; aksi halde çark
 * o dilime hiç dönemeden dilim aniden kaybolurdu (bkz. `onSpinFinished`).
 *
 * Sıralama (görev notu düzeltmesi): eskiden `state.lastEliminated` state'e
 * girer girmez "Az önce elendi: X" metni anında görünüyordu; çark henüz
 * dönmeye başlamadan kazanan/elenen belli oluyordu, çark sonra "boşuna"
 * dönüyordu. Artık `revealed` bayrağı yalnızca [WheelSpinner]'ın
 * `onSpinFinished` callback'i çağrıldığında (yani çark gerçekten durduğunda)
 * `true` olur; metin de ancak o zaman gösterilir. Ayrıca elenen dilim artık
 * bu açığa çıkıştan hemen sonra değil, kullanıcı elenenin kim olduğunu
 * görebilsin diye [POST_REVEAL_HOLD_MILLIS] kadar bekledikten sonra
 * popülasyondan çıkarılıp bir sonraki çark için yer açılır.
 *
 * İlerleme artık buradan tetiklenir: `onAdvance` (bkz.
 * `SelectionViewModel.advanceElimination`), ilk anlık görüntüde kısa bir
 * gecikme sonra, sonraki her adımda ise çark durup [POST_REVEAL_HOLD_MILLIS]
 * beklemesinden sonra çağrılır. Yani bir sonraki dönüş hiçbir zaman mevcut
 * dönüş+açığa-çıkış+bekleme tamamlanmadan başlamaz (eskiden bu, Ayarlar'daki
 * "Eleme Hızı" ile sabit ve animasyondan bağımsız ilerlediği için çark
 * durmadan/elenen açığa çıkmadan bir sonraki adıma geçilebiliyordu).
 */
@Composable
private fun EliminatingWithWheel(
    options: List<Option>,
    state: SelectionUiState.Eliminating,
    reducedMotion: Boolean,
    onAdvance: () -> Unit,
) {
    var wheelPopulation by remember { mutableStateOf(options) }
    val target = state.lastEliminated
    var revealed by remember(target) { mutableStateOf(false) }

    LaunchedEffect(state) {
        if (target == null) {
            delay(if (reducedMotion) REDUCED_MOTION_STEP_DELAY_MILLIS else INITIAL_STEP_DELAY_MILLIS)
            onAdvance()
        }
    }

    LaunchedEffect(target, revealed) {
        if (revealed && target != null) {
            delay(if (reducedMotion) REDUCED_MOTION_STEP_DELAY_MILLIS else POST_REVEAL_HOLD_MILLIS)
            if (state.remaining.size > 1) wheelPopulation = state.remaining
            onAdvance()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EliminationAnnouncer(if (revealed) target else null)
        if (target != null && wheelPopulation.any { it.id == target.id }) {
            WheelSpinner(
                options = wheelPopulation,
                winner = target,
                reducedMotion = reducedMotion,
                spinDurationMillis = ELIMINATION_SPIN_DURATION_MILLIS,
                fullSpinTurns = ELIMINATION_SPIN_TURNS,
                onSpinFinished = { revealed = true },
                modifier = Modifier.fillMaxWidth(0.85f),
            )
        } else {
            WheelCanvas(
                options = wheelPopulation,
                rotationDegrees = 0f,
                motionBlurRadius = 0f,
                pointerKick = 0f,
                settled = false,
                modifier = Modifier.fillMaxWidth(0.85f),
            )
        }
        if (wheelPopulation.size > ELIMINATION_LEGEND_THRESHOLD) {
            OptionLegend(options = wheelPopulation, modifier = Modifier.fillMaxWidth(0.85f))
        }
    }
}

/** Eleme modunda tek bir dönüşün süresi/tur sayısı; Mod A'daki büyük tek dönüşten kasıtlı olarak kısa (art arda birçok adım oynatılacağı için). */
private const val ELIMINATION_SPIN_DURATION_MILLIS = 1100
private const val ELIMINATION_SPIN_TURNS = 2

/** Çark/zar durup elenen açığa çıktıktan sonra, o dilim/satırın popülasyondan çıkarılmasından önce beklenecek süre; kullanıcı kimin elendiğini görsün diye. */
private const val POST_REVEAL_HOLD_MILLIS = 1000L

/**
 * Eleme × Zar Atma: zar her adımda, o adımda elenecek seçeneğin numarasına
 * döner; [DiceRoller] altındaki numaralı listede o satır önce vurgulanır,
 * sonra üstü çizili olarak kalır; böylece hangisinin elendiği asla
 * belirsiz kalmaz (bkz. görev notu: eskiden sadece üstteki metin değişip
 * geçiyordu).
 *
 * Sıralama (görev notu düzeltmesi, çarkıfelekteki aynı hata): eskiden hem
 * üstteki "Az önce elendi: X" metni hem de alttaki listede o satırın soluk/
 * üstü-çizili hâli, zar henüz atılmadan/inmeden anında görünüyordu. Artık
 * `revealed` bayrağı yalnızca [DiceRoller]'ın `onRollFinished` callback'i
 * çağrıldığında (zar gerçekten yüzüne inip durduğunda) `true` olur; metin de,
 * listedeki üstü-çizili işaret de ancak o zaman (ve struck-through işareti
 * çarkla tutarlı olacak şekilde ekstra [POST_REVEAL_HOLD_MILLIS] sonra)
 * güncellenir.
 *
 * İlerleme artık buradan tetiklenir; bkz. `EliminatingWithWheel`'in aynı
 * başlıklı notu: `onAdvance`, ilk anlık görüntüde kısa bir gecikme sonra,
 * sonraki her adımda ise zar inip [POST_REVEAL_HOLD_MILLIS] beklemesinden
 * sonra çağrılır.
 */
@Composable
private fun EliminatingWithDice(
    options: List<Option>,
    state: SelectionUiState.Eliminating,
    reducedMotion: Boolean,
    onAdvance: () -> Unit,
) {
    val target = state.lastEliminated
    var revealed by remember(target) { mutableStateOf(false) }
    var struckThroughIds by remember { mutableStateOf(computeEliminatedIds(options, state.remaining)) }

    LaunchedEffect(state) {
        if (target == null) {
            delay(if (reducedMotion) REDUCED_MOTION_STEP_DELAY_MILLIS else INITIAL_STEP_DELAY_MILLIS)
            onAdvance()
        }
    }

    LaunchedEffect(target, revealed) {
        if (revealed && target != null) {
            delay(if (reducedMotion) REDUCED_MOTION_STEP_DELAY_MILLIS else POST_REVEAL_HOLD_MILLIS)
            struckThroughIds = computeEliminatedIds(options, state.remaining)
            onAdvance()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EliminationAnnouncer(if (revealed) target else null)
        if (target != null) {
            DiceRoller(
                options = options,
                target = target,
                onRollFinished = { revealed = true },
                reducedMotion = reducedMotion,
                // Her eleme adımında yeni bir anahtar, zar yeniden yuvarlanır
                // (bkz. DiceRoller.kt'deki `rollKey` notu).
                rollKey = target.id.value,
                highlightColor = MaterialTheme.colorScheme.error,
                eliminatedIds = struckThroughIds,
                tumbleSteps = DICE_ELIMINATION_TUMBLE_STEPS,
                modifier = Modifier.fillMaxWidth(0.75f),
            )
        } else {
            // Henüz hiçbir eleme adımı oynamadı (ilk state anlık görüntüsü);
            // zar boşuna yuvarlanmasın, sadece numaralı listeyi göster.
            OptionLegend(options = options, modifier = Modifier.fillMaxWidth(0.75f))
        }
        // Önemli: `state.remaining.size` değil. O, ViewModel yeni adıma
        // geçer geçmez anında düşer ve zar henüz atılmadan "birisi elendi"
        // izlenimi verirdi (aynı erken-açığa-çıkma hatası). Bunun yerine
        // `struckThroughIds` ile aynı gecikmeli kaynaktan türetiliyor, böylece
        // sayı da tıpkı isim/üstü-çizili işaret gibi ancak zar indikten ve
        // [POST_REVEAL_HOLD_MILLIS] sonra değişir.
        Text(
            text = "Kalan: ${options.size - struckThroughIds.size}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** [options] içinde artık [remaining]'de olmayan (yani elenmiş) seçeneklerin id kümesi. */
private fun computeEliminatedIds(options: List<Option>, remaining: List<Option>): Set<OptionId> {
    val remainingIds = remaining.map { it.id }.toSet()
    return options.map { it.id }.filterNot { it in remainingIds }.toSet()
}

/**
 * Eleme × Kart Çevirme: Mod A'daki (Anında Kazanım) tek kart açma
 * mekaniğinden bilerek farklı; burada tüm kartlar kapalı başlar, her
 * elenen seçeneğin kartı açılıp etiketini üstü çizili gösterir, kapalı
 * kalan tek kart (kazanan) hiç açılmaz (bkz. görev notu: "açılanlar
 * elensin, kapalı en sona kalan kazansın").
 *
 * Çarkıfelek/Zar'ın aksine bu modda uzun/kendi başına biten bir animasyon
 * yok (kart çevirmesi anlık); bu yüzden ilerleme hâlâ eski modelle, sabit
 * `stepDelayMillis` (Ayarlar'daki "Eleme Hızı") kadar bekleyip [onAdvance]'i
 * çağıran basit bir zamanlayıcıyla sürüyor.
 */
@Composable
private fun EliminatingWithCardFlip(
    options: List<Option>,
    state: SelectionUiState.Eliminating,
    reducedMotion: Boolean,
    stepDelayMillis: Long,
    onAdvance: () -> Unit,
) {
    val remainingIds = remember(state.remaining) { state.remaining.map { it.id }.toSet() }

    val gridState = rememberLazyGridState()

    // Elenen kart ekranda değilse ona kaydırır.
    LaunchedEffect(state.lastEliminated) {
        val index = options.indexOfFirst { it.id == state.lastEliminated?.id }
        if (index >= 0) gridState.scrollToItemIfHidden(index)
    }

    LaunchedEffect(state) {
        val effectiveDelay = when {
            reducedMotion -> REDUCED_MOTION_STEP_DELAY_MILLIS
            state.lastEliminated == null -> INITIAL_STEP_DELAY_MILLIS
            else -> stepDelayMillis
        }
        delay(effectiveDelay)
        onAdvance()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EliminationAnnouncer(state.lastEliminated)
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(3),
            modifier = Modifier.heightIn(max = 540.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items = options, key = { it.id.value }) { option ->
                EliminationCard(
                    label = option.label,
                    isAlive = option.id in remainingIds,
                    reducedMotion = reducedMotion,
                )
            }
        }
    }
}

@Composable
private fun EliminationCard(label: String, isAlive: Boolean, reducedMotion: Boolean) {
    val density = LocalDensity.current.density
    // Dikkat: bu, Mod A'daki [FlipCard]'ın tam tersi; burada `isAlive`
    // (hâlâ hayatta, yani henüz elenmemiş) kart kapalı kalır, sadece
    // elenen kartlar açılır.
    val rotationY by animateFloatAsState(targetValue = if (isAlive) 0f else 180f, label = "eliminationCardFlip")

    Box(
        modifier = Modifier
            .aspectRatio(0.72f)
            .graphicsLayer {
                this.rotationY = rotationY
                this.cameraDistance = 16f * density
            },
    ) {
        if (rotationY <= 90f) {
            CardBack(reducedMotion = reducedMotion)
        } else {
            Box(modifier = Modifier.graphicsLayer { this.rotationY = 180f }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(14.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
            }
        }
    }
}

/** Bkz. WheelSpinner.kt'deki aynı isimli sabit; Eleme görünümünde de aynı eşik/gerekçe geçerli. */
private const val ELIMINATION_LEGEND_THRESHOLD = 12

@Composable
private fun WinnerContent(winnerLabel: String, onNewDecision: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    // `LaunchedEffect(Unit)`: bu Composable ekrana geldiğinde (yani kazanan
    // açıklandığında) bir kez çalışır; belirgin bir "kazanan belli oldu"
    // titreşimi vererek, ekrana bakmayan kullanıcıya bile sonucun geldiğini hissettirir.
    LaunchedEffect(Unit) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // Kazanan, uzun bir listenin altında ekran dışında kalırsa sayfayı ona kaydırır.
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) { bringIntoViewRequester.bringIntoView() }

    // `Box` ile konfetiyi (arka planda) ve kazanan metnini (ön planda) üst
    // üste bindiriyoruz. Konfeti kendi kendine bir kez patlayıp söner
    // (bkz. ConfettiBurst.kt), kazanan metniyle etkileşmez, sadece onu kutlar.
    Box(contentAlignment = Alignment.Center) {
        ConfettiBurst(modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp))
        Column(
            modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Kazanan", style = MaterialTheme.typography.titleMedium)
            Text(
                text = winnerLabel,
                style = MaterialTheme.typography.headlineMedium,
                // Kazananın adı da bir "canlı bölge"; TalkBack kullanıcısı
                // hangi görsel modun oynadığını izleyemese bile, sonucu
                // otomatik olarak duyar.
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Button(onClick = onNewDecision) { Text("Yeni Karar") }
        }
    }
}
