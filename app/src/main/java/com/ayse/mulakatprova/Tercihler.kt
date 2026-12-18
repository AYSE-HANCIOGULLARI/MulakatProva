package com.ayse.mulakatprova

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Küçük ayarlar (seçilen alan, mülakat tarihi, deneme başlangıcı, ajanda işaretleri)
// veri tabanına değil SharedPreferences'a kaydedilir.
object Tercihler {

    private const val DOSYA = "mulakat_ayarlari"
    const val TARIH_YOK = -1L

    private fun tercih(context: Context) =
        context.getSharedPreferences(DOSYA, Context.MODE_PRIVATE)

    // Seçilen alan (ör. "Veri analizi"); null ise kullanıcı henüz seçmedi
    fun alan(context: Context): String? = tercih(context).getString("alan", null)

    fun alanKaydet(context: Context, alan: String) {
        tercih(context).edit().putString("alan", alan).apply()
    }

    // Mülakat tarihi (milisaniye). TARIH_YOK ise "henüz belli değil"
    fun mulakatTarihi(context: Context): Long =
        tercih(context).getLong("mulakat_tarihi", TARIH_YOK)

    fun mulakatTarihiKaydet(context: Context, tarih: Long) {
        tercih(context).edit().putLong("mulakat_tarihi", tarih).putBoolean("tarih_soruldu", true).apply()
    }

    fun tarihSoruldu(context: Context): Boolean =
        tercih(context).getBoolean("tarih_soruldu", false)

    // Deneme süresi bu andan itibaren sayılır (ilk açılışta bir kez kaydedilir)
    fun ilkAcilis(context: Context): Long {
        val t = tercih(context)
        if (!t.contains("ilk_acilis")) {
            t.edit().putLong("ilk_acilis", System.currentTimeMillis()).apply()
        }
        return t.getLong("ilk_acilis", System.currentTimeMillis())
    }

    // Demo satın alma: tüm kartlar açıldı mı
    fun tumKartlarAlindi(context: Context): Boolean =
        tercih(context).getBoolean("tum_kartlar", false)

    fun tumKartlarKaydet(context: Context) {
        tercih(context).edit().putBoolean("tum_kartlar", true).apply()
    }

    // Seri: kart çalışılan günler "2026-12-17" biçiminde tutulur
    private val gunBicimi = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun gunAnahtari(tarih: Date): String = gunBicimi.format(tarih)

    fun calisilanGunler(context: Context): Set<String> =
        tercih(context).getStringSet("calisilan_gunler", emptySet()) ?: emptySet()

    // Kart işaretlenince çağrılır: bugünü seriye ekler ve bugünkü kart sayısını bir artırır
    fun bugunuCalisildiYap(context: Context) {
        val bugun = gunAnahtari(Date())
        val yeni = calisilanGunler(context).toMutableSet()
        yeni.add(bugun)
        tercih(context).edit()
            .putStringSet("calisilan_gunler", yeni)
            .putInt("gun_$bugun", gunlukKartSayisi(context, Date()) + 1)
            .apply()
    }

    // Bir günde işaretlenen kart sayısı (İlerleme ekranındaki 7 günlük grafik için)
    fun gunlukKartSayisi(context: Context, tarih: Date): Int =
        tercih(context).getInt("gun_${gunAnahtari(tarih)}", 0)

    // Seri: bugünden (bugün henüz çalışılmadıysa dünden) geriye kesintisiz çalışılan gün sayısı
    fun seri(context: Context): Int {
        val calisilan = calisilanGunler(context)
        val takvim = Calendar.getInstance()
        if (gunAnahtari(takvim.time) !in calisilan) takvim.add(Calendar.DAY_OF_YEAR, -1)
        var gun = 0
        while (gunAnahtari(takvim.time) in calisilan) {
            gun++
            takvim.add(Calendar.DAY_OF_YEAR, -1)
        }
        return gun
    }

    // Ajanda listesindeki her maddenin işaretli olup olmadığı
    fun ajandaIsaretli(context: Context, anahtar: String): Boolean =
        tercih(context).getBoolean("ajanda_$anahtar", false)

    fun ajandaKaydet(context: Context, anahtar: String, isaretli: Boolean) {
        tercih(context).edit().putBoolean("ajanda_$anahtar", isaretli).apply()
    }

    // Bugünün başlangıcı (00:00) — bugün çalışılan kartları saymak için
    fun bugununBaslangici(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    // Mülakata kalan gün; tarih yoksa null
    fun kalanGun(context: Context): Int? {
        val tarih = mulakatTarihi(context)
        if (tarih == TARIH_YOK) return null
        val fark = tarih - bugununBaslangici()
        // Yarım gün eklenir: yaz saati gibi 1 saatlik kaymalarda gün sayısı şaşmasın
        val gun = 24L * 60 * 60 * 1000
        return Math.floorDiv(fark + gun / 2, gun).toInt()
    }
}
