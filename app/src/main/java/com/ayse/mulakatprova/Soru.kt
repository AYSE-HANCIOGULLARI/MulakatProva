package com.ayse.mulakatprova

import androidx.room.Entity
import androidx.room.PrimaryKey

// Veri tabanında Table_Soru tablosunu oluşturur. Her satır bir soru kartıdır.
@Entity(tableName = "Table_Soru")
data class Soru(

    // Otomatik artan birincil anahtar
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // "Ortak" ya da alan adı (ör. "Yazılım geliştirme")
    val alan: String,
    val konu: String,
    val soru: String,
    val ipucu: String,

    // Konu içindeki sırası; ücretsiz kart sınırı bu sıraya göre uygulanır
    val sira: Int,

    // Kullanıcının kart için verdiği cevap (KartDurumu sabitleri)
    val durum: Int = KartDurumu.GORULMEDI,

    // Kartın en son işaretlendiği an (bugün kaç kart çalışıldığını bulmak için)
    val guncellenme: Long = 0,

    // Kullanıcının yıldızladığı kartlar "Favori sorular" bölümünde toplanır
    val favori: Boolean = false
)

// Kartın durumunu sayıyla tutarız; veri tabanında sade bir Int sütun olur.
object KartDurumu {
    const val GORULMEDI = 0
    const val BILIYORUM = 1
    const val EMIN_DEGILIM = 2
    const val BILMIYORUM = 3
}
