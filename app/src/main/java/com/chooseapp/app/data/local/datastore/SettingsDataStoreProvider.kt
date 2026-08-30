package com.chooseapp.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * `preferencesDataStore(name = ...)`: Kotlin'in "property delegate" (özellik
 * temsilcisi) mekanizmasını kullanan bir fabrika fonksiyonudur. `Context`
 * üzerinde `settingsDataStore` adında yeni bir özellik "ekliyormuş" gibi
 * davranır (bu bir extension property'dir; Context sınıfının kendisini
 * değiştirmeyiz, sadece dışarıdan yeni bir yetenek ekleriz, C#'taki
 * extension method'un bir "property" versiyonu gibi düşünebilirsiniz).
 *
 * Önemli: bu delege, tüm uygulama boyunca aynı DataStore örneğini
 * (singleton) döndürmeyi Android'in kendisi garanti eder. Birden fazla
 * yerde `context.settingsDataStore` çağırsak bile hepsi aynı dosyaya
 * (`settings.preferences_pb`) yazar/okur, çakışma olmaz.
 */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
