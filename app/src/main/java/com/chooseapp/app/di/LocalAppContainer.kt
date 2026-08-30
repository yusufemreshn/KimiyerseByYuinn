package com.chooseapp.app.di

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * `CompositionLocal`: Compose'un, bir değeri Composable ağacının her
 * seviyesinde parametre olarak elle geçirmeden (`options: OptionsScreen(container, ...)`
 * gibi "parametre zincirleme" yapmadan) alt Composable'lara ulaştırmasını
 * sağlayan bir mekanizma.
 *
 * C#/.NET analojisi: WPF'teki `DependencyProperty` kalıtımına veya
 * ASP.NET Core'daki `HttpContext.RequestServices` (bir isteğin ömrü boyunca
 * ortamda asılı duran bir servis sağlayıcısı) kavramına benzer bir fikir.
 *
 * `compositionLocalOf` yerine `staticCompositionLocalOf` seçiyoruz, çünkü
 * [AppContainer] uygulama boyunca asla değişmeyecek (tek bir örnek, `ChooseApp`
 * içinde bir kez oluşturulup hiç değiştirilmeyecek). "Static" varyantı,
 * Compose'a "bu değer değiştiğinde ağacın tamamını yeniden çizmene gerek yok,
 * çünkü zaten hiç değişmeyecek" diyerek küçük bir performans kazancı sağlar.
 *
 * `error { }` içindeki lambda: biri (yanlışlıkla) bu değeri
 * `CompositionLocalProvider` ile sağlamadan `LocalAppContainer.current`'a
 * erişmeye çalışırsa, anlamlı bir hata mesajıyla çökmesini sağlıyoruz;
 * "null pointer" gibi anlamsız bir hata yerine, sorunun tam olarak ne
 * olduğunu söyleyen bir mesaj.
 */
val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error(
        "LocalAppContainer sağlanmadı. MainActivity'nin setContent{} bloğu " +
            "içinde CompositionLocalProvider(LocalAppContainer provides ...) " +
            "ile bir AppContainer örneği sağlandığından emin olun.",
    )
}
