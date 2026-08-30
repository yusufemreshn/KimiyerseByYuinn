package com.chooseapp.app.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Uygulamanın Room veritabanı tanımı. `@Database` anotasyonu, Room'a hangi
 * Entity'lerin (tabloların) bu veritabanına ait olduğunu ve şu anki şema
 * sürüm numarasını söyler.
 *
 * Bu sınıf `abstract`; Room, KSP ile derleme sırasında bunun somut bir alt
 * sınıfını (`AppDatabase_Impl` gibi) otomatik üretir. Biz bu somut sınıfı asla
 * elle görmeyiz/yazmayız, sadece `Room.databaseBuilder(context, AppDatabase::class.java, ...)`
 * ile bir örneğini oluştururuz (bu kurulum kodu Faz 3'te `AppContainer`
 * içinde yazılacak, çünkü veritabanı oluşturmak bir `Context` gerektirir ve
 * `Context`'e sahip olmak "DI kablolama" katmanının işidir, `data` katmanının
 * kendisinin değil).
 *
 * `version = 1`: uygulamanın ilk şema sürümü. İleride bir tabloya yeni bir
 * sütun eklemek gibi bir şema değişikliği yapıldığında bu sayı artırılacak ve
 * eski veriyi kaybetmemek için bir `Migration` nesnesi yazılacak (bkz.
 * TODO.md, migration stratejisi v1'den itibaren planlanıyor).
 */
@Database(
    entities = [
        OptionListEntity::class,
        OptionEntity::class,
        DecisionHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    /** Room, bu soyut metodun implementasyonunu otomatik üretir. */
    abstract fun optionListDao(): OptionListDao

    /** Aynı şekilde, bu metodun implementasyonu da Room tarafından üretilir. */
    abstract fun decisionHistoryDao(): DecisionHistoryDao

    companion object {
        /** Room veritabanı dosyasının cihaz diskinde saklanacağı dosya adı. */
        const val DATABASE_NAME = "choose_app.db"
    }
}
