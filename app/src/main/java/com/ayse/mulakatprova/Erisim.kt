package com.ayse.mulakatprova

import android.content.Context
import kotlin.math.ceil

// Ücretsiz / ücretli kullanım kuralları.
// İlk 3 gün her şey açık (deneme). Sonra her konudan ilk 3 kart ücretsiz,
// tamamı için "Tüm kartlar" paketi gerekir.
// Not: Tablete APK olarak kurulan uygulama gerçek ödeme alamaz; satın alma DEMO'dur.
object Erisim {

    const val DENEME_GUN = 3
    const val UCRETSIZ_KART = 3
    const val TUM_KARTLAR_FIYAT = "59 TL"

    private const val GUN_MS = 24L * 60 * 60 * 1000

    // Denemede kalan gün (0 ise deneme bitti)
    fun denemeKalanGun(context: Context): Int {
        val gecen = System.currentTimeMillis() - Tercihler.ilkAcilis(context)
        val kalan = DENEME_GUN - gecen.toDouble() / GUN_MS
        return if (kalan <= 0) 0 else ceil(kalan).toInt()
    }

    fun denemede(context: Context): Boolean = denemeKalanGun(context) > 0

    // Konudaki sırası "sira" olan kart açık mı
    fun kartAcik(context: Context, sira: Int): Boolean =
        denemede(context) || Tercihler.tumKartlarAlindi(context) || sira < UCRETSIZ_KART

    // Kullanıcıya gösterilecek kısa durum yazısı
    fun durumYazisi(context: Context): String = when {
        Tercihler.tumKartlarAlindi(context) -> "Tüm kartlar açık"
        denemede(context) -> "Deneme: ${denemeKalanGun(context)} gün kaldı"
        else -> "Ücretsiz sürüm"
    }
}
