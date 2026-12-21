package com.ayse.mulakatprova

// Yapay zekâya ulaşılamadığında (internet yok, anahtar yok, servis dolu) CV'yi uygulamanın kendi kurallarıyla düzenler.
// MulakatAi gibi internet kullanmaz; sunumda bağlantı olmasa da CV yine düzgün çıkar.
object CvYazici {

    // Yaptıkların notlarını CV maddesine çevirir: baştaki işaretleri atar, ilk harfi büyütür, sonuna nokta koyar,
    // 18 kelimeden uzun maddeyi kısaltır, kayıt başına en fazla 3 (iki sayfada 4) madde bırakır.
    private fun maddeler(notlar: String, enFazla: Int): String =
        notlar.split("\n", ";").map { it.trim().trimStart('-', '•', '*').trim().trimEnd('.', ',') }
            .filter { it.length > 2 }
            .take(enFazla)
            .joinToString("\n") { satir ->
                val kelimeler = satir.split(Regex("\\s+"))
                val kisa = if (kelimeler.size > 18) kelimeler.take(18).joinToString(" ") else satir
                kisa.replaceFirstChar { it.titlecase(java.util.Locale.forLanguageTag("tr")) } + "."
            }

    // Özet: bölüm, durum, öne çıkan beceriler, deneyim/proje sayısı ve hedeften üç cümle kurar
    private fun ozet(v: CvVerisi): String {
        val okul = v.okullar.firstOrNull()
        val bolum = okul?.bolum?.ifBlank { null } ?: okul?.okul
        val derece = okul?.derece?.lowercase()?.let { if (it.isBlank()) "" else " $it" } ?: ""
        val devam = okul?.tarih?.contains("devam", true) == true
        val ilkCumle = when {
            bolum == null -> "${v.hedef.ifBlank { "Yeni mezun" }} pozisyonuna aday."
            v.durum == "Öğrenciyim" || devam -> "$bolum$derece öğrencisi."
            else -> "$bolum$derece mezunu."
        }
        val beceriler = (v.programlar.sortedByDescending { it.seviye == "İleri" }.map { it.ad } + v.beceriler).distinct().take(3)
        val deneyim = when {
            v.deneyimler.isNotEmpty() && v.projeler.isNotEmpty() -> "staj ve proje deneyimi"
            v.deneyimler.isNotEmpty() -> "iş deneyimi"
            v.projeler.isNotEmpty() -> "proje deneyimi"
            else -> "okulda edindiği bilgi"
        }
        val ikinci = if (beceriler.isNotEmpty()) "${beceriler.joinToString(", ")} konularında $deneyim var." else "Alanında $deneyim var."
        val baslama = when (v.baslama) { "Hemen" -> "hemen"; "Mezun olunca" -> "mezun olunca"; else -> v.baslama.lowercase() }
        val ucuncu = if (v.hedef.isNotBlank()) "${v.hedef} olarak $baslama başlayabilecek, öğrenmeye açık bir aday."
        else "Öğrenmeye açık, $baslama başlayabilecek bir aday."
        return "$ilkCumle $ikinci $ucuncu"
    }

    fun duzenle(v: CvVerisi) {
        val enFazla = if (v.sayfa == 1) 3 else 4
        if (v.ozet.isBlank()) v.ozet = ozet(v)
        (v.deneyimler + v.projeler).forEach { it.yaptiklari = maddeler(it.yaptiklari, enFazla) }
    }
}
