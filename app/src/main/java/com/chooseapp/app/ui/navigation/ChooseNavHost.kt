package com.chooseapp.app.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chooseapp.app.di.LocalAppContainer
import com.chooseapp.app.di.ViewModelFactory
import com.chooseapp.app.domain.model.AppSettings
import com.chooseapp.app.domain.model.DecisionMode
import com.chooseapp.app.domain.model.Option
import com.chooseapp.app.ui.history.HistoryScreen
import com.chooseapp.app.ui.history.HistoryViewModel
import com.chooseapp.app.ui.modesetup.ModeSetupScreen
import com.chooseapp.app.ui.options.OptionsScreen
import com.chooseapp.app.ui.options.OptionsViewModel
import com.chooseapp.app.ui.selection.SelectionScreen
import com.chooseapp.app.ui.selection.SelectionViewModel
import com.chooseapp.app.ui.settings.LicensesScreen
import com.chooseapp.app.ui.settings.SettingsScreen
import com.chooseapp.app.ui.settings.SettingsViewModel

/**
 * Uygulamanın tüm ekranlarını birbirine bağlayan navigasyon grafiği.
 *
 * C#/.NET analojisi: WPF'teki `Frame.Navigate()` / bir `NavigationService`e,
 * ya da ASP.NET Core MVC'deki routing tablosuna benzer bir kavram: "hangi
 * rota, hangi ekranı gösterir ve ekranlar arası geçişte hangi veri taşınır?"
 *
 * Önemli tasarım kararı, "akış durumu" nerede tutuluyor: `flowOptions`,
 * `flowDecisionMode`, `flowVisualMode` değişkenleri bu Composable'da
 * `remember` ile tutuluyor (bir ViewModel'de değil). Bunun sebebi, bu veri
 * sadece "seçenek girişi → mod seçimi → seçim ekranı" akışı sürerken
 * anlamlıdır, kalıcı olması gerekmez (uygulama arka plana alınıp geri
 * gelindiğinde bile teknik olarak kaybolabilir; süreç ölümüne karşı
 * dayanıklılık bilerek bu fazın kapsamı dışında bırakıldı, TODO.md'de not
 * edildi). Bu, Navigation-Compose'ta argüman olarak karmaşık nesneler
 * (bir `List<Option>`) taşımanın zor olmasının (rotalar sadece basit
 * String/Int argüman alır) pratik bir çözümüdür.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ChooseNavHost(navController: NavHostController = rememberNavController()) {
    val container = LocalAppContainer.current

    // Ayarlar akışını tek bir yerde, NavHost seviyesinde okuyoruz: hem
    // aşağıdaki `flowVisualMode`'un başlangıç değerini kullanıcının
    // Ayarlar'dan seçtiği varsayılan görsel modla doldurmak için, hem de
    // SELECTION rotasının eleme hızı/azaltılmış hareket tercihini okuması
    // için (tek bir DataStore aboneliği, iki ayrı yerde tekrar açılmıyor).
    val settings by container.settingsRepository.observeSettings()
        .collectAsStateWithLifecycle(initialValue = AppSettings())

    // `by remember { mutableStateOf(...) }`: bu değerler, ChooseNavHost
    // Composable'ı ekrandan tamamen kaldırılmadığı sürece (yani NavHost'un
    // kendisi değil, içindeki tek tek ekranlar değiştikçe) yaşamaya devam eder.
    var flowOptions by remember { mutableStateOf<List<Option>>(emptyList()) }
    var flowDecisionMode by remember { mutableStateOf<DecisionMode>(DecisionMode.Instant) }
    // `remember(settings.defaultVisualMode)`: DataStore'dan gerçek değer
    // yüklenene kadar `settings` geçici olarak `AppSettings()`in varsayılanını
    // (WHEEL) taşır; gerçek değer geldiğinde (anahtar değiştiğinde) bu state
    // bir kez o değere sıfırlanır. Kullanıcı Mod Seç ekranında elle farklı
    // bir görsel mod seçerse, `settings.defaultVisualMode` bir daha
    // değişmediği sürece bu seçim korunur (Ayarlar'a ancak Seçenekler
    // ekranından, akış başlamadan önce erişilebilir).
    var flowVisualMode by remember(settings.defaultVisualMode) { mutableStateOf(settings.defaultVisualMode) }

    // Faz 14: `SharedTransitionLayout`, tüm NavHost'u sarmalayarak, içindeki
    // farklı rotalara ait composable'ların (ModeSetupScreen ↔ SelectionScreen)
    // aynı geçiş uzayına ait olduğunu bildirir. `sharedElement`/`sharedBounds`
    // çağrıları sadece bu kapsam içinde anlamlıdır. Bu, `androidx.compose.
    // animation`ın first-party bir API'sidir (Compose Animation 1.7+'ten
    // beri kararlı), ek bir bağımlılık gerektirmez.
    SharedTransitionLayout {
        val sharedTransitionScope = this
        NavHost(navController = navController, startDestination = Destinations.OPTIONS) {
            composable(Destinations.OPTIONS) {
            val optionsViewModel: OptionsViewModel = viewModel(
                factory = ViewModelFactory { OptionsViewModel(container.validateOptionsUseCase) },
            )
            OptionsScreen(
                viewModel = optionsViewModel,
                onContinue = { validatedOptions ->
                    flowOptions = validatedOptions
                    navController.navigate(Destinations.MODE_SETUP)
                },
                onOpenHistory = { navController.navigate(Destinations.HISTORY) },
                onOpenSettings = { navController.navigate(Destinations.SETTINGS) },
            )
        }

        composable(Destinations.MODE_SETUP) {
            ModeSetupScreen(
                options = flowOptions,
                selectedDecisionMode = flowDecisionMode,
                selectedVisualMode = flowVisualMode,
                onDecisionModeChange = { flowDecisionMode = it },
                onVisualModeChange = { flowVisualMode = it },
                onStart = { navController.navigate(Destinations.SELECTION) },
                onBack = { navController.popBackStack() },
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = this@composable,
            )
        }

        composable(Destinations.SELECTION) {
            val selectionViewModel: SelectionViewModel = viewModel(
                factory = ViewModelFactory {
                    SelectionViewModel(
                        pickInstantWinnerUseCase = container.pickInstantWinnerUseCase,
                        generateEliminationSequenceUseCase = container.generateEliminationSequenceUseCase,
                        historyRepository = container.historyRepository,
                    )
                },
            )
            // Faz 8: kullanıcının Ayarlar'dan belirlediği gerçek eleme hızını
            // ve azaltılmış hareket tercihini okuyoruz (yukarıda NavHost
            // seviyesinde hoisted edilen `settings`), artık sabit bir
            // varsayılana bağlı değil (bkz. AppSettings.kt'deki varsayılan: 3000L).
            SelectionScreen(
                viewModel = selectionViewModel,
                options = flowOptions,
                decisionMode = flowDecisionMode,
                visualMode = flowVisualMode,
                stepDelayMillis = settings.eliminationStepDelayMillis,
                reducedMotion = settings.reducedMotionEnabled,
                onNewDecision = {
                    selectionViewModel.reset()
                    // `popBackStack(OPTIONS, inclusive = false)`: geri yığınında
                    // "options" rotasına kadar olan her şeyi (mod seçimi, seçim
                    // ekranı) temizler ama "options" ekranının kendisini ekranda
                    // bırakır; kullanıcı sıfırdan yeni bir karar akışına başlar.
                    navController.popBackStack(Destinations.OPTIONS, inclusive = false)
                },
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = this@composable,
            )
        }

        composable(Destinations.HISTORY) {
            val historyViewModel: HistoryViewModel = viewModel(
                factory = ViewModelFactory { HistoryViewModel(container.historyRepository) },
            )
            HistoryScreen(viewModel = historyViewModel, onBack = { navController.popBackStack() })
        }

        composable(Destinations.SETTINGS) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = ViewModelFactory { SettingsViewModel(container.settingsRepository) },
            )
            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() },
                onOpenLicenses = { navController.navigate(Destinations.LICENSES) },
            )
        }

        composable(Destinations.LICENSES) {
            LicensesScreen(onBack = { navController.popBackStack() })
        }
        }
    }
}
