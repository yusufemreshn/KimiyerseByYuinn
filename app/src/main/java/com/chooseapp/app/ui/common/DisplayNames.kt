package com.chooseapp.app.ui.common

import com.chooseapp.app.domain.model.DecisionMode
import com.chooseapp.app.domain.model.ValidationError
import com.chooseapp.app.domain.model.VisualMode

// Bu dosya, domain modellerini kullanıcıya gösterilecek Türkçe metinlere
// çeviren extension function'ları toplar. Bilerek `domain/` paketinde değil,
// `ui/` paketinde yaşarlar. Domain katmanı "ekranda hangi dilde/hangi
// metinle gösterileceğini" bilmemelidir (yarın İngilizce dil desteği
// eklemek istersek, sadece bu dosyaya dokunuruz, domain'e hiç dokunmayız).

/** [VisualMode]'un kullanıcıya gösterilecek Türkçe adı. */
fun VisualMode.displayName(): String = when (this) {
    VisualMode.WHEEL -> "Çarkıfelek"
    VisualMode.DICE -> "Zar Atma"
    VisualMode.CARD_FLIP -> "Kart Çevirme"
}

/** [DecisionMode]'un kullanıcıya gösterilecek Türkçe adı. */
fun DecisionMode.displayName(): String = when (this) {
    DecisionMode.Instant -> "Anında Kazanım"
    DecisionMode.Elimination -> "Eleme Sistemi"
}

/** [ValidationError]'ı kullanıcıya gösterilecek, anlaşılır bir Türkçe hata mesajına çevirir. */
fun ValidationError.toUserMessage(): String = when (this) {
    ValidationError.EmptyText -> "Boş bırakılmış bir seçenek var, lütfen tüm alanları doldurun."
    is ValidationError.DuplicateText -> "\"$label\" seçeneği birden fazla kez girildi."
    is ValidationError.TooFewOptions -> "En az $minimumRequired seçenek girmelisiniz."
    is ValidationError.TooManyOptions -> "En fazla $maximumAllowed seçenek girebilirsiniz."
}
