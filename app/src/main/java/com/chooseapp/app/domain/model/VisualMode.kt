package com.chooseapp.app.domain.model

/**
 * Kullanıcının seçebileceği görsel sunum modu (çark, zar, vurgulama vb.).
 *
 * Önemli ayrım: [DecisionMode] ("Anında" mı "Eleme" mi?) ile [VisualMode]
 * ("Çark mı Zar mı?") birbirinden bağımsızdır. Kullanıcı ikisini birlikte
 * seçer (ör. "Çark + Eleme Sistemi"). Domain katmanı hangisinin seçildiğini
 * bilir ama görsel modun nasıl çizileceğini bilmez/bilmemelidir; o tamamen
 * `ui/selection/<mod-adı>/` paketlerinin (Faz 6) sorumluluğundadır. Burada
 * sadece "hangi mod seçili" bilgisini taşıyan basit bir `enum` yeterlidir
 * (bu durumların hiçbiri ekstra veri taşımadığı için `sealed interface`e
 * gerek yok, `enum class` burada daha basit ve yeterli bir araçtır).
 */
enum class VisualMode {
    WHEEL,        // Çarkıfelek
    DICE,         // Zar Atma
    CARD_FLIP,    // Kart Çevirme
}
