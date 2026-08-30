<p align="center">
  <img src="kapakfoto.png" alt="Kimiyerse" width="160" />
</p>

<h1 align="center">Kimiyerse</h1>

<p align="center">
  Karar veremediğin anlarda imdadına yetişen, Android için native bir seçim uygulaması.
</p>

## Ne işe yarar

Seçeneklerini gir, bir mod seç, gerisini şansa bırak. İki karar modu var:

- **Anında Kazanım** — tek adımda doğrudan bir kazanan seçilir.
- **Eleme Sistemi** — seçenekler teker teker elenir, son kalan kazanır.

Sonucu göstermek için üç farklı görsel mod kullanılabilir: **Çarkıfelek**, **Zar Atma** ve **Kart Çevirme**. Her ikisi de kendi animasyonuyla, gerçek bir sürpriz hissi vermek için tasarlandı.

Ayrıca:
- Sık kullandığın seçenek listelerini kaydedip tekrar kullanabilirsin.
- Alınan kararlar geçmişte tutulur.
- Tema rengini kendin seçebilir, Android 12+ üzerinde dinamik renk açabilirsin.
- "Azaltılmış Hareket" ayarıyla animasyonları kısaltabilirsin.

## Teknoloji

- Kotlin + Jetpack Compose (Material 3)
- Room (kayıtlı listeler ve karar geçmişi)
- DataStore (kullanıcı ayarları)
- Manuel dependency injection (harici bir DI kütüphanesi kullanılmıyor)
- Katmanlı mimari: `domain` katmanı Android'e bağımlı değil, sadece saf Kotlin

Minimum Android sürümü: Android 8.0 (API 26).

## Derleme

```bash
./gradlew assembleDebug
```

Testleri çalıştırmak için:

```bash
./gradlew testDebugUnitTest
```

## Lisans

Bu proje [MIT lisansı](LICENSE) ile lisanslanmıştır.

Kullanılan açık kaynak kütüphanelerin listesi uygulama içinde Ayarlar → Açık Kaynak Lisansları ekranında da görülebilir.
