package com.chooseapp.app.ui.theme

import androidx.compose.ui.graphics.Color

// Bu dosya, uygulamanın "tohum" (seed) renklerini tanımlar. Bunlar, Material3'ün
// açık/koyu tema renk şemalarını (ColorScheme) üretirken temel alacağı ana renklerdir.
//
// Önemli: bu sadece proje iskeletinin çalışması için gereken minimum tema.
// Kullanıcının özelleştirebileceği tam tema sistemi (dinamik renk, Canvas tabanlı
// HSV renk seçici, mod başına vurgu rengi vb.) TODO.md'deki "Faz 6, Tema/Özelleştirme"
// aşamasında ayrıca inşa edilecek. Şimdilik uygulama ikonuyla uyumlu, canlı bir
// mor->mavi gradyan kimliğine denk düşen tek bir tohum renk kullanıyoruz.

/** Ana marka rengi: canlı bir mor tonu (uygulama ikonundaki gradyanın başlangıcı). */
val SeedPrimary = Color(0xFF6750A4)

/** İkincil vurgu rengi: canlı bir mavi tonu (uygulama ikonundaki gradyanın sonu). */
val SeedSecondary = Color(0xFF3B82F6)

/** Koyu tema arka plan yüzeyi (glassmorphism/gradyan tasarım yönü için koyu zemin). */
val SurfaceDark = Color(0xFF121014)

/** Açık tema arka plan yüzeyi. */
val SurfaceLight = Color(0xFFFFFBFE)
