package com.chooseapp.app

import android.app.Application
import com.chooseapp.app.di.AppContainer

/**
 * Uygulamanın "Application" sınıfı. Tüm Activity'lerden önce, uygulama sürecinin
 * en başında bir kez oluşturulur ve uygulama açık olduğu sürece tek bir örnek
 * (singleton) olarak yaşar.
 *
 * C#/.NET analojisi: ASP.NET Core'daki `Program.cs` içinde `Startup`/`Program`
 * sınıfının yaptığı "uygulama başlarken bir kere kur" işine benzer. Burası
 * uygulamanın kompozisyon köküdür (composition root); bağımlılık grafiğinin
 * tamamı ([AppContainer]) tek bir yerde kuruluyor.
 */
class ChooseApp : Application() {

    /**
     * Manuel DI konteynerimiz. `by lazy` ile tanımlanmış olsa da, [onCreate]
     * içinde ilk kez erişildiği için pratikte uygulama açılır açılmaz
     * oluşturulmuş olur; `Application` context'i (`this`) bu noktada zaten
     * kullanıma hazırdır.
     *
     * Bu özelliğin `public` (varsayılan görünürlük) olması bilinçli bir tercih:
     * `MainActivity`, `(application as ChooseApp).container` şeklinde buraya
     * erişip Compose ağacına [com.chooseapp.app.di.LocalAppContainer] ile
     * dağıtacak (bkz. MainActivity.kt).
     */
    val container: AppContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate() {
        super.onCreate() // Android çerçevesinin kendi başlangıç mantığını çalıştırmasına izin veriyoruz
    }
}
