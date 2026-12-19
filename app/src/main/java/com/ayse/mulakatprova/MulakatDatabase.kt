package com.ayse.mulakatprova

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Veri tabanındaki tabloları ve şema sürümünü belirler.
@Database(
    entities = [Soru::class, ProvaSonucu::class, ProvaCevap::class, Hikaye::class],
    version = 4,
    exportSchema = false
)
abstract class MulakatDatabase : RoomDatabase() {

    // DAO nesnesine erişim sağlar.
    abstract fun soruDao(): SoruDao
    abstract fun provaDao(): ProvaDao
    abstract fun hikayeDao(): HikayeDao

    companion object {
        @Volatile
        private var ornek: MulakatDatabase? = null

        // Sürüm 3'ten 4'e geçiş: yalnızca hikâye tablosu eklenir,
        // kartlar ve prova sonuçları silinmez.
        private val GECIS_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Table_Hikaye` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`baslik` TEXT NOT NULL, `durum` TEXT NOT NULL, `gorev` TEXT NOT NULL, " +
                            "`eylem` TEXT NOT NULL, `sonuc` TEXT NOT NULL, `guncellenme` INTEGER NOT NULL)"
                )
            }
        }

        // Uygulamanın her yerinde AYNI veri tabanı nesnesi kullanılır.
        // (Her ekranda yeniden oluşturmak hem yavaş olur hem de veriler karışabilir.)
        fun getir(context: Context): MulakatDatabase {
            return ornek ?: synchronized(this) {
                ornek ?: Room.databaseBuilder(
                    context.applicationContext,
                    MulakatDatabase::class.java,
                    "MulakatDB"
                ).addMigrations(GECIS_3_4)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { ornek = it }
            }
        }

        // İlk açılışta soru bankasını veri tabanına yükler.
        // Soru bankası güncellendiyse (SURUM arttıysa) eski sorular silinip yenileri yüklenir;
        // bu durumda kartlardaki ilerleme sıfırlanır, provalar ve hikâyeler silinmez.
        suspend fun bankayiYukle(context: Context) {
            val dao = getir(context).soruDao()
            val guncel = Tercihler.bankaSurumu(context) == SoruBankasi.SURUM
            if (dao.soruSayisi() == 0 || !guncel) {
                dao.tumSorulariSil()
                dao.sorulariEkle(SoruBankasi.tumSorular())
                Tercihler.bankaSurumuKaydet(context, SoruBankasi.SURUM)
            }
        }
    }
}
