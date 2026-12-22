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

    // Mülakat hatırlatması açık mı (varsayılan: açık)
    fun hatirlatmaAcik(context: Context): Boolean =
        tercih(context).getBoolean("hatirlatma", true)

    fun hatirlatmaKaydet(context: Context, acik: Boolean) {
        tercih(context).edit().putBoolean("hatirlatma", acik).apply()
    }

    // Veri tabanındaki soru bankasının sürümü
    fun bankaSurumu(context: Context): Int = tercih(context).getInt("banka_surumu", 0)

    fun bankaSurumuKaydet(context: Context, surum: Int) {
        tercih(context).edit().putInt("banka_surumu", surum).apply()
    }

    // Kartlardaki örnek cevaplar: yapay zekâ bir kez yazar, burada saklanır
    fun ornekCevap(context: Context, soru: String): String? =
        tercih(context).getString("ornek2_${soru.hashCode()}", null)

    fun ornekCevapKaydet(context: Context, soru: String, cevap: String) {
        tercih(context).edit().putString("ornek2_${soru.hashCode()}", cevap).apply()
    }

    // Yapay zekâya veri gönderme onayı
    fun yapayZekaOnayli(context: Context): Boolean =
        tercih(context).getBoolean("yapay_zeka_onay", false)

    fun yapayZekaOnayKaydet(context: Context, onay: Boolean) {
        tercih(context).edit().putBoolean("yapay_zeka_onay", onay).apply()
    }

    fun tarihSoruldu(context: Context): Boolean =
        tercih(context).getBoolean("tarih_soruldu", false)

    // Üyelik (DEMO). Kart bilgisi hiçbir yerde saklanmaz; sadece durum tutulur.
    fun denemeBaslangici(context: Context): Long = tercih(context).getLong("deneme_baslangic", 0L)
    fun denemeIptal(context: Context): Boolean = tercih(context).getBoolean("deneme_iptal", false)
    fun premiumAlindi(context: Context): Boolean = tercih(context).getBoolean("premium", false)
    fun cvAlindi(context: Context): Boolean = tercih(context).getBoolean("cv_alindi", false)

    fun denemeyiBaslat(context: Context, baslangic: Long = System.currentTimeMillis()) {
        tercih(context).edit().putLong("deneme_baslangic", baslangic).putBoolean("deneme_iptal", false).apply()
    }

    fun denemeyiIptalEt(context: Context) {
        tercih(context).edit().putBoolean("deneme_iptal", true).apply()
    }

    fun premiumKaydet(context: Context) {
        tercih(context).edit().putBoolean("premium", true).apply()
    }

    fun cvKaydet(context: Context) {
        tercih(context).edit().putBoolean("cv_alindi", true).apply()
    }

    // Sunum için: üyelik bilgilerini sıfırlar
    fun uyeligiSifirla(context: Context) {
        tercih(context).edit().remove("deneme_baslangic").remove("deneme_iptal")
            .remove("premium").remove("cv_alindi").apply()
    }

    // Seri: kart çalışılan günler "2026-12-17" biçiminde tutulur
    private val gunBicimi = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun gunAnahtari(tarih: Date): String = gunBicimi.format(tarih)

    fun calisilanGunler(context: Context): Set<String> =
        tercih(context).getStringSet("calisilan_gunler", emptySet()) ?: emptySet()

    // Sunum öncesi: çalışılan günleri ve günlük kart sayılarını siler (seri ve bugünkü hedef 0 olur)
    fun calismaGecmisiniSil(context: Context) {
        val t = tercih(context)
        val duzenle = t.edit().remove("calisilan_gunler")
        t.all.keys.filter { it.startsWith("gun_") }.forEach { duzenle.remove(it) }
        duzenle.apply()
    }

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

    // Provadaki duygu analizi sonucu: her duygunun kaç karede görüldüğü (DuyguAnalizci.DURUMLAR sırasıyla: Mutlu, Nötr, Gergin)
    fun duygularKaydet(context: Context, provaId: Int, sayilar: IntArray) {
        tercih(context).edit().putString("duygu3_$provaId", sayilar.joinToString(",")).apply()
    }

    fun duygular(context: Context, provaId: Int): IntArray? =
        tercih(context).getString("duygu3_$provaId", null)?.split(",")?.mapNotNull { it.toIntOrNull() }?.toIntArray()

    fun duyguSorunuKaydet(context: Context, provaId: Int, neden: String) {
        tercih(context).edit().putString("duygu_sorun_$provaId", neden).apply()
    }

    fun duyguSorunu(context: Context, provaId: Int): String? = tercih(context).getString("duygu_sorun_$provaId", null)
}
