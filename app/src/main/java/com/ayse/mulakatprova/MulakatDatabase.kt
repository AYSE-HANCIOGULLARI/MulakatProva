package com.ayse.mulakatprova

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Veri tabanındaki tabloları ve şema sürümünü belirler.
@Database(
    entities = [Soru::class, ProvaSonucu::class, ProvaCevap::class],
    version = 3,
    exportSchema = false
)
abstract class MulakatDatabase : RoomDatabase() {

    // DAO nesnesine erişim sağlar.
    abstract fun soruDao(): SoruDao
    abstract fun provaDao(): ProvaDao

    companion object {
        @Volatile
        private var ornek: MulakatDatabase? = null

        // Uygulamanın her yerinde AYNI veri tabanı nesnesi kullanılır.
        // (Her ekranda yeniden oluşturmak hem yavaş olur hem de veriler karışabilir.)
        fun getir(context: Context): MulakatDatabase {
            return ornek ?: synchronized(this) {
                ornek ?: Room.databaseBuilder(
                    context.applicationContext,
                    MulakatDatabase::class.java,
                    "MulakatDB"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { ornek = it }
            }
        }

        // İlk açılışta soru bankasını veri tabanına yükler.
        suspend fun bankayiYukle(context: Context) {
            val dao = getir(context).soruDao()
            if (dao.soruSayisi() == 0) {
                dao.sorulariEkle(SoruBankasi.tumSorular())
            }
        }
    }
}
