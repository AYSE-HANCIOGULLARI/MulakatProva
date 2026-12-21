package com.ayse.mulakatprova

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// CV sihirbazında doldurulan bilgiler. Hepsi telefonda JSON olarak saklanır (SharedPreferences);
// kullanıcı yarıda bırakıp sonra kaldığı yerden devam edebilir.
data class Deneyim(var baslik: String, var kurum: String, var tarih: String, var yaptiklari: String)
data class Okul(var okul: String, var bolum: String, var derece: String, var tarih: String, var not: String)
data class Seviyeli(var ad: String, var seviye: String)      // program ve dil: "C#" - "İyi"
data class Belge(var ad: String, var kurum: String, var yil: String)

class CvVerisi {
    // 1. Kişisel bilgiler: telefonda kalır, yapay zekâya gönderilmez
    var ad = ""; var telefon = ""; var eposta = ""; var sehir = ""; var linkedin = ""; var portfolyo = ""
    // 2. Hedef
    var hedef = ""; var durum = "Öğrenciyim"; var baslama = "Hemen"
    // 3-6
    val deneyimler = mutableListOf<Deneyim>()
    val projeler = mutableListOf<Deneyim>()
    val okullar = mutableListOf<Okul>()
    val beceriler = mutableListOf<String>()
    val programlar = mutableListOf<Seviyeli>()
    val diller = mutableListOf<Seviyeli>()
    val belgeler = mutableListOf<Belge>()
    var ozet = ""          // yapay zekânın ya da kullanıcının yazdığı özet
    var sayfa = 1          // istenen uzunluk: 1 ya da 2 sayfa

    // Çizim için düz metne çevrilir (CvCizici bu biçimi okur: boş satırla ayrılmış kayıtlar)
    fun cvBilgi(): CvBilgi {
        fun bloklar(liste: List<Deneyim>) = liste.joinToString("\n\n") { d ->
            listOf(listOf(d.baslik, d.kurum).filter { it.isNotBlank() }.joinToString(", ") +
                    (if (d.tarih.isNotBlank()) " (${d.tarih})" else ""))
                .plus(d.yaptiklari.lines().filter { it.isNotBlank() })
                .joinToString("\n")
        }
        val egitim = okullar.joinToString("\n\n") { o ->
            listOf(listOf(o.bolum, o.derece).filter { it.isNotBlank() }.joinToString(", ").ifBlank { o.okul } +
                    (if (o.tarih.isNotBlank()) " (${o.tarih})" else ""),
                if (o.bolum.isNotBlank() || o.derece.isNotBlank()) o.okul else "",
                if (o.not.isNotBlank()) "Not ortalaması: ${o.not}" else "")
                .filter { it.isNotBlank() }.joinToString("\n")
        }
        val tumBeceriler = beceriler + programlar.map { "${it.ad} (${it.seviye.lowercase()})" }
        val ekler = diller.map { "${it.ad}: ${it.seviye}" } + belgeler.map { b ->
            listOf(b.ad, b.kurum, b.yil).filter { it.isNotBlank() }.joinToString(", ")
        }
        return CvBilgi(ad, hedef, eposta, telefon, sehir, listOf(linkedin, portfolyo).filter { it.isNotBlank() }.joinToString("  |  "),
            ozet, egitim, bloklar(deneyimler), bloklar(projeler), tumBeceriler.joinToString(", "), ekler.joinToString("\n"))
    }

    // Yapay zekâya gidecek kısım: ad, telefon, e-posta, şehir ve bağlantılar YOK
    fun yapayZekaMetni(): String = buildString {
        append("Hedef pozisyon: $hedef\nDurum: $durum\n")
        if (deneyimler.isNotEmpty()) append("\nDENEYİMLER\n" + deneyimler.joinToString("\n") { "- ${it.baslik}, ${it.kurum} (${it.tarih}): ${it.yaptiklari.replace("\n", "; ")}" })
        if (projeler.isNotEmpty()) append("\nPROJELER\n" + projeler.joinToString("\n") { "- ${it.baslik} (${it.kurum}): ${it.yaptiklari.replace("\n", "; ")}" })
        if (okullar.isNotEmpty()) append("\nEĞİTİM\n" + okullar.joinToString("\n") { "- ${it.derece} ${it.bolum}, ${it.okul} (${it.tarih})" })
        if (beceriler.isNotEmpty() || programlar.isNotEmpty())
            append("\nBECERİLER: " + (beceriler + programlar.map { "${it.ad} ${it.seviye}" }).joinToString(", "))
        if (diller.isNotEmpty()) append("\nDİLLER: " + diller.joinToString(", ") { "${it.ad} ${it.seviye}" })
        if (belgeler.isNotEmpty()) append("\nBELGELER: " + belgeler.joinToString(", ") { it.ad })
    }

    fun json(): String = JSONObject().apply {
        put("ad", ad); put("telefon", telefon); put("eposta", eposta); put("sehir", sehir)
        put("linkedin", linkedin); put("portfolyo", portfolyo); put("hedef", hedef); put("durum", durum)
        put("baslama", baslama); put("ozet", ozet); put("sayfa", sayfa)
        put("deneyimler", JSONArray(deneyimler.map { JSONArray(listOf(it.baslik, it.kurum, it.tarih, it.yaptiklari)) }))
        put("projeler", JSONArray(projeler.map { JSONArray(listOf(it.baslik, it.kurum, it.tarih, it.yaptiklari)) }))
        put("okullar", JSONArray(okullar.map { JSONArray(listOf(it.okul, it.bolum, it.derece, it.tarih, it.not)) }))
        put("beceriler", JSONArray(beceriler))
        put("programlar", JSONArray(programlar.map { JSONArray(listOf(it.ad, it.seviye)) }))
        put("diller", JSONArray(diller.map { JSONArray(listOf(it.ad, it.seviye)) }))
        put("belgeler", JSONArray(belgeler.map { JSONArray(listOf(it.ad, it.kurum, it.yil)) }))
    }.toString()

    companion object {
        private const val DOSYA = "cv_sihirbazi"

        fun yukle(context: Context): CvVerisi {
            val v = CvVerisi()
            val metin = context.getSharedPreferences(DOSYA, Context.MODE_PRIVATE).getString("veri", null) ?: return v
            try {
                val j = JSONObject(metin)
                v.ad = j.optString("ad"); v.telefon = j.optString("telefon"); v.eposta = j.optString("eposta")
                v.sehir = j.optString("sehir"); v.linkedin = j.optString("linkedin"); v.portfolyo = j.optString("portfolyo")
                v.hedef = j.optString("hedef"); v.durum = j.optString("durum", v.durum); v.baslama = j.optString("baslama", v.baslama)
                v.ozet = j.optString("ozet"); v.sayfa = j.optInt("sayfa", 1)
                fun dizi(ad: String, her: (JSONArray) -> Unit) {
                    val d = j.optJSONArray(ad) ?: return
                    for (i in 0 until d.length()) d.optJSONArray(i)?.let(her)
                }
                fun s(a: JSONArray, i: Int) = a.optString(i)
                dizi("deneyimler") { v.deneyimler += Deneyim(s(it, 0), s(it, 1), s(it, 2), s(it, 3)) }
                dizi("projeler") { v.projeler += Deneyim(s(it, 0), s(it, 1), s(it, 2), s(it, 3)) }
                dizi("okullar") { v.okullar += Okul(s(it, 0), s(it, 1), s(it, 2), s(it, 3), s(it, 4)) }
                dizi("programlar") { v.programlar += Seviyeli(s(it, 0), s(it, 1)) }
                dizi("diller") { v.diller += Seviyeli(s(it, 0), s(it, 1)) }
                dizi("belgeler") { v.belgeler += Belge(s(it, 0), s(it, 1), s(it, 2)) }
                j.optJSONArray("beceriler")?.let { for (i in 0 until it.length()) v.beceriler += it.optString(i) }
            } catch (e: Exception) {
                // bozuk kayıt: boş formla başlanır
            }
            return v
        }

        fun kaydet(context: Context, v: CvVerisi) {
            context.getSharedPreferences(DOSYA, Context.MODE_PRIVATE).edit().putString("veri", v.json()).apply()
        }
    }
}
