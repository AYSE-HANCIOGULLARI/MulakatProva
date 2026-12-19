package com.ayse.mulakatprova

// Mülakat asistanı: provadaki ölçümleri kurallarla değerlendirir,
// puan verir ve öneriler üretir. İnternet gerekmez.
object MulakatAi {

    // Dolgu kelimeler. Ses tanıma "ııı" gibi sesleri her zaman yazıya dökmeyebilir.
    private val dolguKelimeler = setOf(
        "şey", "yani", "hani", "işte", "ıı", "ııı", "ıııı", "ee", "eee", "eh", "hmm", "ımm"
    )

    fun kelimeler(metin: String): List<String> =
        metin.lowercase(TURKCE).split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }

    fun dolguSay(metin: String): Int = kelimeler(metin).count { it in dolguKelimeler }

    // Tek bir cevap için öneriler. kategori: 0 İK, 1 teknik, 2 davranışsal, 3 vaka
    fun cevapYorumu(kategori: Int, metin: String): String {
        val kelime = kelimeler(metin)
        val n = kelime.size
        if (n == 0) return "Cevap yazıya dökülemedi. Mikrofona yakın ve net konuşmayı dene."

        val yorumlar = mutableListOf<String>()
        when {
            n < 30 -> yorumlar.add("Cevabın kısa ($n kelime). Bir örnek ekleyerek genişlet.")
            n > 260 -> yorumlar.add("Cevabın uzun ($n kelime). Ana fikri 1-2 dakikada toparla.")
            else -> yorumlar.add("Cevap uzunluğu iyi ($n kelime).")
        }

        val dolgu = dolguSay(metin)
        if (dolgu * 100 / n >= 6) {
            yorumlar.add("Dolgu kelime fazla ($dolgu tane). Kısa bir duraklama, \"şey\" demekten iyidir.")
        }

        val kucuk = metin.lowercase(TURKCE)
        fun geciyor(vararg kokler: String) = kokler.any { kucuk.contains(it) }
        when (kategori) {
            0 -> if (!geciyor("proje", "staj", "ders", "ekip", "takım", "kulüp")) {
                yorumlar.add("Bir proje, staj ya da ekip çalışmasından somut örnek ver.")
            }
            1 -> if (!geciyor("örnek", "mesela", "örneğin", "projemde", "kullandım")) {
                yorumlar.add("Tanımın yanında kendi projenden kısa bir örnek ver.")
            }
            2 -> {
                if (!geciyor("yaptım", "ettim", "hazırladım", "konuştum", "çözdüm", "geliştirdim", "planladım", "önerdim")) {
                    yorumlar.add("STAR: kendi yaptığını \"ben ... yaptım\" diye net anlat.")
                }
                if (!geciyor("sonuç", "öğrendim", "başardık", "başardım", "arttı", "azaldı", "kazandı")) {
                    yorumlar.add("STAR: sonucu söylemeyi unutma. Ne değişti, ne öğrendin?")
                }
            }
            3 -> if (!geciyor("önce", "sonra", "ardından", "ilk olarak", "son olarak")) {
                yorumlar.add("Vakayı adım adım anlat: önce, sonra, en son.")
            }
        }
        return yorumlar.joinToString("\n")
    }

    // kesintiler: puanın neden düştüğü (açıklama, düşen puan); sonuç ekranında gösterilir
    class Degerlendirme(
        val puan: Int,
        val guclu: List<String>,
        val gelistir: List<String>,
        val kesintiler: List<Pair<String, Int>>
    )

    // Bütün provanın değerlendirmesi. Kamera ölçümü yoksa oranlar -1 gelir.
    fun degerlendir(
        toplamKelime: Int,
        toplamSure: Int,
        dolgu: Int,
        kamera: Int,
        gulumseme: Int,
        hareket: Int,
        cevapKelimeleri: List<Int>
    ): Degerlendirme {
        var puan = 100
        val kesintiler = mutableListOf<Pair<String, Int>>()
        fun kes(miktar: Int, neden: String) {
            puan -= miktar
            kesintiler.add(neden to miktar)
        }
        val guclu = mutableListOf<String>()
        val gelistir = mutableListOf<String>()

        // Konuşma
        if (toplamKelime == 0) {
            gelistir.add("Cevapların okunamadı, bu yüzden puan verilmedi. Mikrofon iznini ve internet bağlantısını kontrol et.")
        } else {
            val hiz = toplamKelime * 60 / maxOf(1, toplamSure)
            when {
                hiz < 70 -> {
                    kes(10, "Konuşma hızı yavaş")
                    gelistir.add("Konuşma hızın yavaş ($hiz kelime/dk). Cevabını önceden kafanda 2-3 maddeye ayır.")
                }
                hiz > 150 -> {
                    kes(10, "Konuşma hızı çok hızlı")
                    gelistir.add("Çok hızlı konuştun ($hiz kelime/dk). Cümle aralarında nefes al.")
                }
                else -> guclu.add("Konuşma hızın dengeli ($hiz kelime/dk).")
            }

            val oran = dolgu * 100 / toplamKelime
            when {
                oran >= 8 -> {
                    kes(15, "Dolgu kelimeler çok sık")
                    gelistir.add("Dolgu kelimeler çok sık ($dolgu tane). \"Şey, yani\" yerine kısa bir duraklama yap.")
                }
                oran >= 4 -> {
                    kes(7, "Dolgu kelimeler biraz fazla")
                    gelistir.add("Dolgu kelimeleri biraz azaltabilirsin ($dolgu tane).")
                }
                else -> guclu.add("Dolgu kelimeleri az kullandın.")
            }

            val kisa = cevapKelimeleri.count { it < 30 }
            if (kisa > 0) {
                kes(8 * kisa, "$kisa cevap çok kısa (her biri -8)")
                gelistir.add("$kisa cevabın çok kısa kaldı. Her cevaba bir örnek ekle.")
            } else {
                guclu.add("Cevapların yeterince ayrıntılı.")
            }
        }

        // Kamera
        if (kamera < 0) {
            gelistir.add("Kamera analizi yapılamadı. Kamera iznini kontrol et.")
        } else {
            when {
                kamera >= 70 -> guclu.add("Çoğunlukla kameraya baktın (yüzde $kamera).")
                kamera >= 40 -> {
                    kes(5, "Kameraya bakış orta")
                    gelistir.add("Kameraya daha çok bak (yüzde $kamera). Görüşmecinin gözüne bakıyor gibi düşün.")
                }
                else -> {
                    kes(12, "Kameraya bakış az")
                    gelistir.add("Kameraya az baktın (yüzde $kamera). Ekrana değil kameraya bakmayı dene.")
                }
            }
        }
        if (gulumseme >= 0) {
            if (gulumseme >= 15) guclu.add("Güler yüzlüydün.")
            else if (gulumseme < 5) {
                kes(5, "Az gülümseme")
                gelistir.add("Biraz daha gülümse; özellikle tanışma ve kapanış sorularında.")
            }
        }
        if (hareket >= 0) {
            if (hareket > 35) {
                kes(6, "Baş hareketi fazla")
                gelistir.add("Başını sık hareket ettirdin. Sakin bir duruş daha güven verir.")
            } else {
                guclu.add("Duruşun sakindi.")
            }
        }

        // Hiç cevap okunamadıysa puan verilmez (-1)
        return Degerlendirme(if (toplamKelime == 0) -1 else puan.coerceIn(0, 100), guclu, gelistir, kesintiler)
    }

    fun puanYorumu(puan: Int): String = when {
        puan < 0 -> "Cevapların okunamadı, puan verilmedi."
        puan >= 85 -> "Harika! Mülakata hazırsın."
        puan >= 70 -> "İyi gidiyorsun, birkaç noktayı geliştir."
        puan >= 50 -> "Fena değil; önerileri uygulayıp tekrar dene."
        else -> "Biraz daha prova yapmalısın."
    }
}
