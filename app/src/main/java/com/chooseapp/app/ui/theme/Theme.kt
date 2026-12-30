package com.chooseapp.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext

// Bu dosya, uygulamanın "tema sağlayıcısı"dır: uygulamanın herhangi bir yerinde
// `MaterialTheme.colorScheme.primary` gibi ifadeler kullanabilmemizin nedeni,
// tüm ekranları bu Composable'ın içine sarmalayacak olmamızdır (bkz. MainActivity).
//
// C#/.NET analojisi: WPF/UWP'de App.xaml içinde tanımlanan global bir
// ResourceDictionary/Theme'in tüm pencerelere otomatik uygulanmasına benzer;
// farkı, burada bunun statik bir XML değil, ÇALIŞMA ZAMANINDA (runtime) tekrar
// hesaplanabilen bir Kotlin fonksiyonu olmasıdır (ör. sistem karanlık moda
// geçtiğinde bu fonksiyon otomatik olarak yeniden çalışır ve UI yeniden çizilir).

/**
 * Uygulamanın kök tema Composable'ı.
 *
 * @param darkTheme Karanlık tema kullanılıp kullanılmayacağı. Varsayılan olarak
 *   cihazın sistem ayarını okur ([isSystemInDarkTheme]).
 * @param dynamicColor Android 12+ (API 31+) cihazlarda, kullanıcının duvar
 *   kağıdından türetilen "dinamik renk" özelliğinin kullanılıp kullanılmayacağı.
 *   Bu API 26-30 arası cihazlarda mevcut olmadığından güvenli şekilde kapatılır.
 * @param seedColor Kullanıcının Ayarlar ekranından (Faz 7, bkz. `SeedColorPicker.kt`)
 *   seçtiği özel tohum renk. `dynamicColor` kapalıysa ve bu değer `null`
 *   değilse kullanılır; her ikisi de yoksa `Color.kt`'deki sabit
 *   `SeedPrimary`/`SeedSecondary`'ye düşer (3 kademeli bir öncelik sırası).
 * @param content Bu temanın uygulanacağı UI ağacı (ekranın geri kalanı).
 */
@Composable
fun ChooseAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    seedColor: Color? = null,
    content: @Composable () -> Unit,
) {
    // Kullanılacak renk şemasını, cihaz yeteneğine ve kullanıcı tercihine göre
    // üç kademeli bir öncelik sırasıyla seçiyoruz:
    // 1) Dinamik renk (kullanıcı açtıysa ve cihaz destekliyorsa)
    // 2) Kullanıcının Ayarlar'dan seçtiği özel tohum renk
    // 3) Sabit varsayılan tohum renk (Color.kt)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        seedColor != null -> buildSeedColorScheme(seedColor, darkTheme)
        // `onPrimary`/`onSecondary` verilmezse Material3 kendi açık mor tonuna
        // göre seçilmiş koyu yazı rengini kullanır; bizim koyu tohum
        // rengimizin üstünde bu yazı okunmaz.
        darkTheme -> darkColorScheme(
            primary = SeedPrimary,
            onPrimary = contrastingOnColor(SeedPrimary),
            secondary = SeedSecondary,
            onSecondary = contrastingOnColor(SeedSecondary),
            background = SurfaceDark,
        )
        else -> lightColorScheme(
            primary = SeedPrimary,
            secondary = SeedSecondary,
            background = SurfaceLight,
        )
    }

    // MaterialTheme: Compose'un tema sistemini kurar. `content` içindeki tüm
    // Composable'lar `MaterialTheme.colorScheme`/`MaterialTheme.typography`
    // üzerinden bu değerlere erişebilir (WPF'teki DynamicResource'a benzer bir
    // "kapsam içinde otomatik erişim" mekanizması, ama tip-güvenli).
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ChooseAppTypography,
        content = content,
    )
}

/**
 * Kullanıcının seçtiği tek bir [seed] renginden, hem ana (primary) hem
 * ikincil (secondary) rengi içeren, kontrastı garantili tam bir renk şeması üretir.
 *
 * Not: bu, Material3'ün "dinamik renk" özelliğinin yaptığı gibi tam bir
 * HCT/tonal palet üretimi yapmaz (bu, `material-color-utilities` gibi ek bir
 * kütüphane gerektirirdi; "minimum bağımlılık" ilkemize aykırı olurdu).
 * Bunun yerine, `onPrimary`/`onSecondary` gibi kritik okunabilirlik
 * renklerini [contrastingOnColor] ile hesaplayarak, daha basit ama
 * garantili okunabilir bir şema kuruyoruz.
 */
private fun buildSeedColorScheme(seed: Color, darkTheme: Boolean) = if (darkTheme) {
    darkColorScheme(
        primary = seed,
        onPrimary = contrastingOnColor(seed),
        secondary = deriveAnalogousColor(seed),
        onSecondary = contrastingOnColor(deriveAnalogousColor(seed)),
        background = SurfaceDark,
    )
} else {
    lightColorScheme(
        primary = seed,
        onPrimary = contrastingOnColor(seed),
        secondary = deriveAnalogousColor(seed),
        onSecondary = contrastingOnColor(deriveAnalogousColor(seed)),
        background = SurfaceLight,
    )
}

/**
 * Verilen rengin renk çemberinde (hue) 45° ötesindeki "analog" rengini üretir.
 * Tek bir kullanıcı seçimi tohum renginden, göze hoş gelen, uyumlu bir
 * ikincil renk türetmenin basit bir yolu (tamamlayıcı/180° yerine analog/45°
 * seçtik çünkü tamamlayıcı renkler yan yana kullanıldığında genelde daha
 * "çarpışan"/agresif bir görünüm verir).
 */
private fun deriveAnalogousColor(seed: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(seed.toArgb(), hsv)
    hsv[0] = (hsv[0] + 45f) % 360f
    return Color(android.graphics.Color.HSVToColor(hsv))
}
