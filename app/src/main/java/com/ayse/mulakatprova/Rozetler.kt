package com.ayse.mulakatprova

import android.content.Context

// Rozetler kaydedilmez; her seferinde kartlardan, provalardan ve hikâyelerden hesaplanır.
data class Rozet(val ad: String, val aciklama: String, val ikon: Int, val kazanildi: Boolean)

object Rozetler {

    suspend fun hesapla(context: Context): List<Rozet> {
        val db = MulakatDatabase.getir(context)
        val sorular = db.soruDao().tumSorular()
        val provalar = db.provaDao().tumProvalar()
        val hikayeSayisi = db.hikayeDao().hikayeSayisi()
        val seri = Tercihler.seri(context)

        val calisilan = sorular.count { it.durum != KartDurumu.GORULMEDI }
        val konuBitti = sorular.groupBy { it.alan to it.konu }.values
            .any { konu -> konu.all { it.durum == KartDurumu.BILIYORUM } }

        return listOf(
            Rozet("İlk adım", "İlk kartını çalış", R.drawable.ic_kartlar, calisilan > 0),
            Rozet("50 kart", "50 kart çalış", R.drawable.ic_kartlar, calisilan >= 50),
            Rozet("Konu bitirici", "Bir konunun bütün kartlarını \"Biliyorum\" diye işaretle", R.drawable.ic_yildiz, konuBitti),
            Rozet("3 gün seri", "Üst üste 3 gün çalış", R.drawable.ic_takvim, seri >= 3),
            Rozet("7 gün seri", "Üst üste 7 gün çalış", R.drawable.ic_takvim, seri >= 7),
            Rozet("İlk prova", "İlk provanı tamamla", R.drawable.ic_prova, provalar.isNotEmpty()),
            Rozet("Prova ustası", "5 prova tamamla", R.drawable.ic_prova, provalar.size >= 5),
            Rozet("80 puan", "Bir provada 80 ya da üstü al", R.drawable.ic_ilerleme, provalar.any { it.puan >= 80 }),
            Rozet("Akıcı konuşma", "Bir provada hiç dolgu kelime kullanma", R.drawable.ic_mesaj,
                provalar.any { it.kelimeSayisi > 0 && it.dolguSayisi == 0 }),
            Rozet("Göz teması", "Bir provada yüzde 80 kameraya bak", R.drawable.ic_arama, provalar.any { it.kameraOrani >= 80 }),
            Rozet("Hikâye anlatıcı", "3 STAR hikâyesi yaz", R.drawable.ic_kalem, hikayeSayisi >= 3)
        )
    }
}
