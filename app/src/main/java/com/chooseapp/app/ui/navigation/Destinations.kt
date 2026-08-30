package com.chooseapp.app.ui.navigation

/**
 * Uygulamadaki tüm ekranların rota (route) isimlerini tek bir yerde toplar.
 * Bu sabitleri kod içinde dağınık string literal'lar ("mode_setup" gibi)
 * olarak tekrar tekrar yazmak yerine burada tanımlayıp her yerde
 * `Destinations.MODE_SETUP` şeklinde kullanıyoruz. Bir rota adını
 * değiştirmek istediğimizde tek satır değişir, tüm proje genelinde
 * arama-değiştirme yapmaya gerek kalmaz.
 *
 * C#/.NET analojisi: ASP.NET Core MVC'deki route sabitlerine veya WPF'te
 * sayfa isimlerini bir `enum`/sabitler sınıfında toplamaya benzer.
 */
object Destinations {
    const val OPTIONS = "options"
    const val MODE_SETUP = "mode_setup"
    const val SELECTION = "selection"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val LICENSES = "licenses"
}
