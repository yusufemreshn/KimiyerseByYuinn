package com.chooseapp.app.domain.model

import java.time.Instant

/**
 * Kullanıcının "tekrar kullanmak üzere" kaydettiği, isimlendirilmiş bir
 * seçenek listesi (ör. "Akşam Yemeği Seçenekleri" adıyla kayıtlı 5 seçenek).
 *
 * `java.time.Instant`: Android'in `java.time` API'si API 26'dan itibaren
 * doğal olarak (ekstra "desugaring" kütüphanesi gerekmeden) kullanılabilir;
 * `minSdk = 26` seçimimizin küçük ama pratik bir faydası da bu (bkz.
 * CODE_EXPLANATION.md). `Instant`, C#'taki `DateTimeOffset`e (UTC tabanlı,
 * zaman dilimi belirsizliği taşımayan bir zaman noktası) yakındır.
 *
 * @property id Benzersiz kimlik (Room'a taşınınca birincil anahtar olacak).
 * @property name Kullanıcının bu listeye verdiği isim.
 * @property options Listenin içerdiği seçenekler.
 * @property createdAt Listenin oluşturulma zamanı (geçmiş ekranında sıralama için).
 */
data class SavedOptionList(
    val id: String,
    val name: String,
    val options: List<Option>,
    val createdAt: Instant,
)
