package com.ayse.mulakatprova

import android.content.Context
import kotlin.math.ceil

// Ücretsiz / ücretli kullanım kuralları (DEMO: gerçek ödeme alınmaz).
// - Soru kartları her zaman ücretsiz.
// - Prova, sesli mülakat ve yapay zekâ geri bildirimi Premium'a dahil.
// - Kullanıcı 7 günlük denemeyi kabul ederse bu süre boyunca Premium açık.
//   7 gün içinde iptal ederse ücret alınmaz; iptal etmezse deneme sonunda Premium'a geçer (159,99 TL, demo).
// - CV PDF ayrıca 59,99 TL; Premium'a dahil.
object Erisim {

    const val DENEME_GUN = 7
    const val PREMIUM_FIYAT = "159,99 TL"
    const val CV_FIYAT = "59,99 TL"

    private const val GUN_MS = 24L * 60 * 60 * 1000

    enum class Durum { BASLAMADI, DENEMEDE, IPTAL, PREMIUM }

    fun durum(context: Context): Durum {
        if (Tercihler.premiumAlindi(context)) return Durum.PREMIUM
        val baslangic = Tercihler.denemeBaslangici(context)
        if (baslangic == 0L) return Durum.BASLAMADI
        if (Tercihler.denemeIptal(context)) return Durum.IPTAL
        // İptal edilmeden biten deneme Premium'a döner (gerçek uygulamada kayıtlı karttan ücret çekilirdi)
        return if (denemeKalanGun(context) > 0) Durum.DENEMEDE else Durum.PREMIUM
    }

    // Denemede kalan gün (0 ise deneme bitti ya da başlamadı)
    fun denemeKalanGun(context: Context): Int {
        val baslangic = Tercihler.denemeBaslangici(context)
        if (baslangic == 0L) return 0
        val kalan = DENEME_GUN - (System.currentTimeMillis() - baslangic).toDouble() / GUN_MS
        return if (kalan <= 0) 0 else ceil(kalan).toInt()
    }

    // Prova, sesli mülakat ve yapay zekâ açık mı
    fun premiumAcik(context: Context): Boolean = durum(context).let { it == Durum.DENEMEDE || it == Durum.PREMIUM }

    // CV PDF'i kaydetme hakkı
    fun cvAcik(context: Context): Boolean = premiumAcik(context) || Tercihler.cvAlindi(context)

    // Ekranlarda gösterilen kısa durum yazısı
    fun durumYazisi(context: Context): String = when (durum(context)) {
        Durum.BASLAMADI -> "7 gün ücretsiz dene"
        Durum.DENEMEDE -> "Deneme: ${denemeKalanGun(context)} gün kaldı"
        Durum.IPTAL -> "Ücretsiz sürüm"
        Durum.PREMIUM -> "Premium"
    }
}
