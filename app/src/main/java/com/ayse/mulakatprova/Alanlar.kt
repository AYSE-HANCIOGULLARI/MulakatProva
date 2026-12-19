package com.ayse.mulakatprova

// Uygulamadaki bölümler, alanlar ve konular burada tanımlanır.
object Alanlar {

    const val YAZILIM = "Yazılım"
    const val YONETIM = "Yönetim"
    const val ORTAK = "Ortak"

    val bolumler = listOf(YAZILIM, YONETIM)

    // Her bölümün altındaki mülakat alanları
    val alanlar = mapOf(
        YAZILIM to listOf("Yazılım geliştirme", "Veri analizi"),
        YONETIM to listOf("İş analisti / ERP", "Proje yönetimi")
    )

    val alanAciklamalari = mapOf(
        "Yazılım geliştirme" to "Kodlama, veri tabanı, web ve mobil",
        "Veri analizi" to "SQL, Excel, raporlama ve Power BI",
        "İş analisti / ERP" to "Süreç analizi, gereksinim ve SAP",
        "Proje yönetimi" to "Planlama, Agile/Scrum ve risk"
    )

    // Her alanda sorulan, herkes için ortak konular
    val ortakKonular = listOf(
        "Tanışma ve özgeçmiş",
        "Motivasyon ve şirket uyumu",
        "Bir zamanı anlat (STAR)",
        "Durumsal sorular",
        "Maaş ve çalışma şartları",
        "Zor sorular",
        "Kapanış"
    )

    // Alana özel teknik konular
    val teknikKonular = mapOf(
        "Yazılım geliştirme" to listOf(
            "Python temelleri",
            "Java ve nesne yönelimli programlama",
            "C# ve .NET temelleri",
            "Spring Boot ve REST API",
            "SQL ve veri tabanı",
            "HTML, CSS ve web temelleri",
            "Vaka: canlıda çıkan hata",
            "Vaka: yavaş çalışan sayfa",
            "Vaka: yeni özellik isteği",
            "Vaka: ekipte kod karmaşası"
        ),
        "Veri analizi" to listOf(
            "SQL sorguları",
            "Python ile veri (pandas)",
            "Excel ve pivot",
            "İstatistik temelleri",
            "Görselleştirme ve raporlama",
            "Veri temizleme ve kalite",
            "Vaka: satışlar düştü",
            "Vaka: müşteri kaybı",
            "Vaka: kampanya ölçümü",
            "Vaka: tutarsız rapor"
        ),
        "İş analisti / ERP" to listOf(
            "Gereksinim toplama",
            "Süreç analizi",
            "ERP temelleri",
            "Veri ve SQL temelleri",
            "Dokümantasyon ve iletişim",
            "Test ve kullanıcı kabulü",
            "Vaka: süreç iyileştirme",
            "Vaka: ERP geçişi",
            "Vaka: çelişen talepler",
            "Vaka: kullanıcı sistemi kullanmıyor"
        ),
        "Proje yönetimi" to listOf(
            "Planlama ve takvim",
            "Öncelik ve zaman yönetimi",
            "Risk yönetimi",
            "Kapsam ve bütçe",
            "Ekip ve iletişim",
            "Takip ve raporlama",
            "Vaka: geciken proje",
            "Vaka: ekipte anlaşmazlık",
            "Vaka: kapsam büyüyor",
            "Vaka: bütçe aşımı"
        )
    )

    // Kartlar mülakatın gerçek akışına göre kategorilere ayrılır:
    // önce İK (genel) görüşmesi, sonra teknik görüşme, davranışsal sorular ve vaka çalışması.
    data class Kategori(
        val ad: String,
        val aciklama: String,
        val konular: List<Pair<String, String>> // (veri tabanındaki alan değeri, konu)
    )

    private val ikKonulari = listOf(
        "Tanışma ve özgeçmiş", "Motivasyon ve şirket uyumu", "Maaş ve çalışma şartları", "Kapanış"
    )
    private val davranissalKonular = listOf("Bir zamanı anlat (STAR)", "Durumsal sorular", "Zor sorular")

    fun kategoriler(alan: String): List<Kategori> {
        val teknik = teknikKonular[alan] ?: emptyList()
        return listOf(
            Kategori("İK mülakatı", "Genel sorular: kendini tanıtma, motivasyon, şartlar",
                ikKonulari.map { ORTAK to it }),
            Kategori("Teknik mülakat", "$alan alanına özel sorular",
                teknik.filterNot { it.startsWith("Vaka") }.map { alan to it }),
            Kategori("Davranışsal mülakat", "Geçmiş deneyimler ve \"ne yapardın\" soruları",
                davranissalKonular.map { ORTAK to it }),
            Kategori("Vaka çalışması", "Bir iş problemini adım adım çözme",
                teknik.filter { it.startsWith("Vaka") }.map { alan to it })
        )
    }

    // Bir sorunun hangi kategoride olduğu (0: İK, 1: teknik, 2: davranışsal, 3: vaka)
    fun kategoriSirasi(alan: String, soru: Soru): Int {
        val i = kategoriler(alan).indexOfFirst { (soru.alan to soru.konu) in it.konular }
        return if (i < 0) 0 else i
    }

    fun bolumAlanlari(bolum: String): List<String> = alanlar[bolum] ?: emptyList()

    fun alaninBolumu(alan: String): String =
        alanlar.entries.firstOrNull { alan in it.value }?.key ?: YAZILIM

    // Bir konunun veri tabanında hangi "alan" değeriyle saklandığı
    fun konuAlani(alan: String, konu: String): String =
        if (konu in ortakKonular) ORTAK else alan
}
