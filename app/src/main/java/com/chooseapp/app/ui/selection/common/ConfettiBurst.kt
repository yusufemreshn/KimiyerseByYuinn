package com.chooseapp.app.ui.selection.common

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import java.util.concurrent.TimeUnit
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter

// Kazanma anı "konfeti" efekti. Faz 11'den itibaren elle yazılmış bir fizik
// döngüsü yerine Konfetti (nl.dionsegijn:konfetti-compose, ISC lisansı)
// kullanır (bkz. "ChooseApp UI Değerlendirme Raporu v2" Öneri 4); bu, sabit/
// tekrar eden (seçenek sayısından bağımsız) bir kutlama anı olduğu için,
// kütüphaneye devretmenin tam yerinde olduğu değerlendirildi. Renkler
// sabit değil, `MaterialTheme.colorScheme`den türetilir; böylece kullanıcının
// seçtiği tohum renk ve koyu/açık tema konfetiye de otomatik yansır.

private const val BURST_DURATION_MILLIS = 260
private const val PARTICLE_COUNT = 140

/**
 * Kazanan belli olduğunda bir kez patlayıp kendi kendine sönen bir konfeti
 * gösterisi çizer. Konfetti'nin kendi emitter/ömür yönetimi sayesinde ekstra
 * bir "bitince dur" mantığına gerek kalmaz.
 */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary.toArgb()
    val secondary = MaterialTheme.colorScheme.secondary.toArgb()
    val tertiary = MaterialTheme.colorScheme.tertiary.toArgb()

    val parties = remember(primary, secondary, tertiary) {
        listOf(
            Party(
                speed = 8f,
                maxSpeed = 24f,
                damping = 0.91f,
                spread = 360,
                colors = listOf(primary, secondary, tertiary),
                emitter = Emitter(duration = BURST_DURATION_MILLIS.toLong(), TimeUnit.MILLISECONDS)
                    .max(PARTICLE_COUNT),
                position = Position.Relative(0.5, 0.35),
            ),
        )
    }

    KonfettiView(modifier = modifier.fillMaxSize(), parties = parties)
}
