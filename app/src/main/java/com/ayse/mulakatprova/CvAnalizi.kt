package com.ayse.mulakatprova

// CV metnini kurallara göre değerlendirir (MulakatAi gibi; internet ve yapay zekâ kullanmaz).
// Metin ya doğrudan yapıştırılır ya da PDF sayfalarından ML Kit ile okunur.
object CvAnalizi {

    data class Kontrol(val baslik: String, val tamam: Boolean, val aciklama: String)

    data class Sonuc(
        val puan: Int,
        val kontroller: List<Kontrol>,
        val bulunanKelimeler: List<String>,
        val eksikKelimeler: List<String>,
        val kelimeSayisi: Int
    )

    // Her alan için ATS'in aradığı temel anahtar kelimeler
    private val ALAN_KELIMELERI = mapOf(
        "Yazılım geliştirme" to listOf("Python", "Java", "C#", "SQL", "Git", "REST", "API", "Spring", "HTML", "CSS",
            "JavaScript", "nesne yönelimli", "veri tabanı", "test", "Android", "Kotlin"),
        "Veri analizi" to listOf("SQL", "Excel", "Python", "Power BI", "Tableau", "istatistik", "pandas", "görselleştirme",
            "veri temizleme", "rapor", "dashboard", "analiz"),
        "İş analisti / ERP" to listOf("ERP", "SAP", "süreç", "gereksinim", "analiz", "BPMN", "UML", "SQL", "Excel",
            "dokümantasyon", "test", "paydaş", "iş akışı"),
        "Proje yönetimi" to listOf("proje", "planlama", "Scrum", "Agile", "Jira", "risk", "paydaş", "bütçe", "zaman",
            "ekip", "raporlama", "MS Project", "koordinasyon")
    )

    fun alanKelimeleri(alan: String?): List<String> = ALAN_KELIMELERI[alan] ?: ALAN_KELIMELERI.values.first()

    private val BOLUMLER = listOf(
        "Eğitim" to listOf("eğitim", "education", "üniversite", "lisans"),
        "Deneyim veya staj" to listOf("deneyim", "staj", "experience", "iş deneyimi", "internship"),
        "Projeler" to listOf("proje", "project"),
        "Beceriler" to listOf("beceri", "yetkinlik", "skills", "teknik bilgi")
    )

    private val EYLEM_FIILLERI = listOf("geliştirdim", "tasarladım", "yönettim", "analiz ettim", "hazırladım",
        "kurdum", "uyguladım", "oluşturdum", "azalttım", "artırdım", "koordine ettim", "raporladım", "yaptım",
        "geliştirildi", "developed", "designed", "managed", "built", "led")

    // İlan metninden anahtar kelime çıkarırken atlanan genel kelimeler
    private val DOLGU = setOf("ve", "ile", "için", "bir", "olan", "olarak", "gibi", "veya", "en", "az", "çok", "iyi",
        "olmak", "sahip", "bilgi", "bilgisi", "deneyim", "deneyimi", "tercihen", "aranan", "nitelikler", "yıl",
        "konusunda", "the", "and", "with", "for", "ekip", "çalışma", "kişi", "adayların", "adaylar", "yetkin",
        "üzere", "olması", "bilen", "alanında", "mezun", "bölümü", "bölümlerinden", "iş", "işi", "işler")

    // OCR bazen Türkçe harfleri düz harf okur ("ş" yerine "s"); karşılaştırma bu yüzden sadeleştirilmiş metinde yapılır
    private fun sade(metin: String): String = metin.lowercase(java.util.Locale.forLanguageTag("tr"))
        .replace('ı', 'i').replace('ş', 's').replace('ğ', 'g').replace('ü', 'u').replace('ö', 'o').replace('ç', 'c')

    private fun icerir(metin: String, kelime: String) = sade(metin).contains(sade(kelime))

    // İlan metninde geçen, 3 harften uzun ve genel olmayan kelimeleri en sık geçenden başlayarak döndürür
    private fun ilandakiKelimeler(ilan: String): List<String> {
        val dolgu = DOLGU.map(::sade).toSet()
        val ilkHali = linkedMapOf<String, String>()   // sadeleştirilmiş hali -> ilandaki ilk yazılışı
        val sayac = mutableMapOf<String, Int>()
        Regex("[\\p{L}#+]{3,}").findAll(ilan).map { it.value }.forEach { k ->
            val s = sade(k)
            if (s in dolgu) return@forEach
            ilkHali.putIfAbsent(s, k)
            sayac[s] = (sayac[s] ?: 0) + 1
        }
        return sayac.entries.sortedByDescending { it.value }.take(20).map { ilkHali.getValue(it.key) }
    }

    // ikiSutun: PDF'ten okunduysa sayfa düzeni (CvKontrolActivity yazı bloklarının konumundan bulur), yapıştırılan metinde null
    fun analiz(metin: String, alan: String, ilan: String = "", ikiSutun: Boolean? = null): Sonuc {
        val kelimeler = Regex("\\S+").findAll(metin).count()
        val kontroller = mutableListOf<Kontrol>()
        var puan = 100

        fun kontrol(baslik: String, tamam: Boolean, iyi: String, kotu: String, ceza: Int) {
            kontroller += Kontrol(baslik, tamam, if (tamam) iyi else kotu)
            if (!tamam) puan -= ceza
        }

        kontrol("Metin okunabiliyor", kelimeler >= 80,
            "CV'den $kelimeler kelime okundu; ATS metni görebiliyor.",
            "Sadece $kelimeler kelime okunabildi. CV resim olarak kaydedilmiş olabilir; ATS bu metni okuyamaz.", 30)

        if (ikiSutun != null) kontrol("Tek sütunlu düzen", !ikiSutun, "Yazılar tek sütunda; ATS sırayı karıştırmaz.",
            "Sayfada iki sütun var. ATS satırları soldan sağa okuyunca iki sütunun yazısını birbirine karıştırabilir.", 10)

        val eposta = Regex("[\\w.+-]+@[\\w-]+\\.[\\w.]+").containsMatchIn(metin)
        val telefon = Regex("(\\+?90)?\\s*0?\\s*5\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{2}[\\s-]?\\d{2}").containsMatchIn(metin)
        kontrol("İletişim bilgileri", eposta && telefon, "E-posta ve telefon var.",
            "Eksik: " + listOfNotNull("e-posta".takeIf { !eposta }, "telefon".takeIf { !telefon }).joinToString(", ") + ".", 10)

        val baglanti = icerir(metin, "linkedin") || icerir(metin, "github")
        kontrol("LinkedIn ya da GitHub", baglanti, "Profil bağlantısı var.",
            "LinkedIn ya da GitHub bağlantısı eklemek işe alımcının seni tanımasını kolaylaştırır.", 5)

        BOLUMLER.forEach { (ad, karsiliklar) ->
            val bulundu = karsiliklar.any { icerir(metin, it) }
            kontrol("$ad bölümü", bulundu, "Bölüm başlığı bulundu.",
                "\"$ad\" başlıklı bir bölüm bulunamadı; ATS bölümleri başlıklarından tanır.", 8)
        }

        kontrol("Uzunluk", kelimeler in 200..900,
            "$kelimeler kelime; yeni mezun için uygun uzunluk.",
            if (kelimeler < 200) "$kelimeler kelime; projelerini ve stajını biraz daha ayrıntılı yaz."
            else "$kelimeler kelime; yeni mezun CV'si tek sayfayı geçmemeli, kısalt.", 7)

        val sayilar = Regex("%\\s?\\d+|\\d+\\s?%|\\d+\\s?(kişi|kullanıcı|saat|gün|ay|proje|kat|TL)", RegexOption.IGNORE_CASE)
            .containsMatchIn(metin)
        kontrol("Ölçülebilir sonuç", sayilar, "Sonuçlar sayıyla anlatılmış.",
            "Hiç sayı yok. \"Rapor süresini %30 kısalttım\" gibi ölçülebilir sonuçlar ekle.", 7)

        // Tarih biçimleri: "05/2024", "Mayıs 2024", "2024" gibi farklı yazımlar karışık mı
        val bicimler = listOf(
            Regex("\\b(0?[1-9]|1[0-2])[./](19|20)\\d{2}\\b"),
            Regex("\\b(Oca|Şub|Mar|Nis|May|Haz|Tem|Ağu|Eyl|Eki|Kas|Ara)[a-zçğıöşü]*\\.? (19|20)\\d{2}\\b", RegexOption.IGNORE_CASE)
        ).count { it.containsMatchIn(metin) }
        kontrol("Tarihler tutarlı", bicimler <= 1, "Tarihler tek biçimde yazılmış.",
            "Tarihler farklı biçimlerde (05/2024 ve Mayıs 2024 gibi); hepsini aynı biçimde yaz.", 3)

        val fiiller = EYLEM_FIILLERI.count { icerir(metin, it) }
        kontrol("Eylem fiilleri", fiiller >= 2, "Ne yaptığın fiillerle anlatılmış.",
            "\"Geliştirdim, tasarladım, analiz ettim\" gibi fiillerle neyi senin yaptığını göster.", 5)

        // Anahtar kelimeler: ilan yapıştırıldıysa ilandan, yoksa seçili alanın listesinden
        val aranan = if (ilan.isNotBlank()) ilandakiKelimeler(ilan) else ALAN_KELIMELERI[alan] ?: ALAN_KELIMELERI.values.first()
        val bulunan = aranan.filter { icerir(metin, it) }
        val eksik = aranan - bulunan.toSet()
        val oran = if (aranan.isEmpty()) 1.0 else bulunan.size.toDouble() / aranan.size
        kontrol("Anahtar kelimeler", oran >= 0.5,
            "Aranan kelimelerin ${bulunan.size}/${aranan.size} tanesi CV'de var.",
            "Aranan kelimelerin sadece ${bulunan.size}/${aranan.size} tanesi var. Bildiğin eksikleri CV'ye ekle.",
            ((1 - oran) * 20).toInt())

        return Sonuc(puan.coerceIn(0, 100), kontroller, bulunan, eksik, kelimeler)
    }

    fun puanYorumu(puan: Int) = when {
        puan >= 85 -> "ATS'e hazır. Başvurudan önce ilana göre anahtar kelimeleri bir kez daha kontrol et."
        puan >= 65 -> "İyi bir temel. Kırmızı maddeleri düzeltince ATS'den geçme şansın artar."
        else -> "ATS bu CV'yi elemeye yatkın. Önce metnin okunabildiğinden ve bölüm başlıklarından emin ol."
    }
}
