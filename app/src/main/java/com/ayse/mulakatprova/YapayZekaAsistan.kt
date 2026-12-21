package com.ayse.mulakatprova

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// İsteğe bağlı yapay zekâ geri bildirimi: Groq'un ücretsiz API'si (OpenAI uyumlu).
// İnternet yoksa, anahtar girilmemişse ya da sınır dolduysa null döner; uygulama MulakatAi ile devam eder.
// Gönderilen: soru metinleri, yazıya dökülmüş cevaplar ve ölçüm sayıları. Kamera görüntüsü ve ses gönderilmez.
object YapayZekaAsistan {

    private const val ADRES = "https://api.groq.com/openai/v1/chat/completions"

    // Ücretsiz katmandaki modeller; biri yoğunsa ya da kaldırıldıysa sıradakine geçilir
    private val MODELLER = listOf("openai/gpt-oss-120b", "qwen/qwen3.8-27b", "openai/gpt-oss-20b")

    // Mesaj: rol ("system", "user", "assistant") ve metin
    data class Mesaj(val rol: String, val metin: String)

    // Anahtar local.properties'te tanımlı mı
    fun hazir(): Boolean = BuildConfig.GROQ_API_KEY.isNotBlank()

    // Prova sonucu için tek seferlik değerlendirme
    suspend fun degerlendir(p: ProvaSonucu, cevaplar: List<ProvaCevap>): String? =
        sohbet(listOf(Mesaj("system", UZMAN), Mesaj("user", istem(p, cevaplar))))

    // Soru kartı için kısa bir örnek cevap (öğrenci ağzından)
    suspend fun ornekCevap(soru: String, ipucu: String, alan: String): String? = sohbet(
        listOf(
            Mesaj(
                "system",
                "Yönetim Bilişim Sistemleri son sınıf öğrencisine \"$alan\" pozisyonu için mülakat sorusuna " +
                        "kısa bir cevap rehberi hazırlıyorsun. Türkçe yaz, markdown kullanma ve TAM OLARAK şu biçimi kullan:\n" +
                        "ADIMLAR:\n1) ...\n2) ...\n3) ...\nÖRNEK: ...\nKAÇIN: ...\n" +
                        "Kurallar: Her adım en fazla 8 kelime. ÖRNEK birinci tekil şahıs, en fazla 3 cümle ve 55 kelime; " +
                        "teknik soruda tanımı doğru ve sade ver, sonra kısa bir örnek ekle. " +
                        "Gerçek şirket ya da kişi adı uydurma; \"bitirme projemde\", \"stajımda\" gibi genel ifadeler kullan. " +
                        "KAÇIN tek satır, en fazla 12 kelime. Başka hiçbir şey yazma."
            ),
            Mesaj("user", "Soru: $soru\nCevap planı: $ipucu")
        )
    )

    // CV yazımı: sadece kişisel olmayan bilgiler gönderilir (CvVerisi.yapayZekaMetni).
    // Cevap "OZET:", "DENEYIM 1:", "PROJE 1:" başlıklı düz metin olarak istenir ve CvOlusturActivity'de ayrıştırılır.
    suspend fun cvYaz(bilgiler: String, deneyimSayisi: Int, projeSayisi: Int, sayfa: Int): String? = sohbet(
        listOf(
            Mesaj(
                "system",
                "Türkiye'de iş arayan bir aday için ATS'e uygun CV metni yazıyorsun. Türkçe yaz, markdown kullanma, " +
                        "bilgi uydurma: yalnızca verilen bilgileri daha iyi ifade et. TAM OLARAK şu biçimi kullan:\n" +
                        "OZET: (hedef pozisyona göre 2-3 cümle, birinci tekil şahıs, \"ben\" demeden)\n" +
                        (1..deneyimSayisi).joinToString("") { "DENEYIM $it:\n- madde\n- madde\n" } +
                        (1..projeSayisi).joinToString("") { "PROJE $it:\n- madde\n- madde\n" } +
                        "Kurallar: Her madde \"geliştirdim, hazırladım, yönettim\" gibi geçmiş zaman eylem fiiliyle başlasın; " +
                        "verilen sayıları koru, yeni sayı uydurma. Her kayıt için en fazla ${if (sayfa == 1) 3 else 4} madde, " +
                        "her madde en fazla 18 kelime. Başka hiçbir şey yazma."
            ),
            Mesaj("user", bilgiler)
        )
    )

    // Mesaj geçmişini gönderir, modelin cevabını döndürür. Sesli mülakatta da kullanılır.
    suspend fun sohbet(mesajlar: List<Mesaj>): String? {
        if (!hazir()) return null
        return withContext(Dispatchers.IO) {
            for (model in MODELLER) {
                try {
                    val yanit = istekGonder(model, mesajlar)
                    if (!yanit.isNullOrBlank()) return@withContext yanit
                } catch (e: Exception) {
                    Log.w("YapayZekaAsistan", "$model yanıt vermedi", e)
                }
            }
            null
        }
    }

    private fun istekGonder(model: String, mesajlar: List<Mesaj>): String? {
        val dizi = JSONArray()
        mesajlar.forEach { dizi.put(JSONObject().put("role", it.rol).put("content", it.metin)) }
        val govde = JSONObject()
            .put("model", model)
            .put("messages", dizi)
            .put("temperature", 0.5)
            .put("max_tokens", 3000)
        // gpt-oss modelleri önce "düşünür"; kısa tutmak için düşük düzey istenir
        if (model.startsWith("openai/gpt-oss")) govde.put("reasoning_effort", "low")

        val baglanti = URL(ADRES).openConnection() as HttpURLConnection
        try {
            baglanti.requestMethod = "POST"
            baglanti.connectTimeout = 15_000
            baglanti.readTimeout = 45_000
            baglanti.doOutput = true
            baglanti.setRequestProperty("Content-Type", "application/json")
            baglanti.setRequestProperty("Authorization", "Bearer ${BuildConfig.GROQ_API_KEY}")
            baglanti.outputStream.use { it.write(govde.toString().toByteArray(Charsets.UTF_8)) }

            val kod = baglanti.responseCode
            if (kod != HttpURLConnection.HTTP_OK) {
                // 429: günlük/dakikalık sınır doldu, 404/400: model kaldırılmış olabilir
                val hata = baglanti.errorStream?.bufferedReader()?.use { it.readText() }
                Log.w("YapayZekaAsistan", "$model HTTP $kod: $hata")
                return null
            }
            val metin = baglanti.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val icerik = JSONObject(metin).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").optString("content")
            // Bazı modeller düşünme adımını <think> etiketiyle yazar; ekranda gösterilmez
            return icerik.replace(Regex("(?s)<think>.*?</think>"), "").trim()
        } finally {
            baglanti.disconnect()
        }
    }

    private const val UZMAN =
        "Sen deneyimli bir insan kaynakları uzmanısın. Türkçe, samimi ve kısa yazarsın. " +
                "Markdown işareti (*, #) kullanmazsın; madde başında \"-\" kullanırsın."

    private fun istem(p: ProvaSonucu, cevaplar: List<ProvaCevap>): String {
        val cevapMetni = cevaplar.joinToString("\n\n") { c ->
            "Soru (${c.kategori}): ${c.soru}\nCevap (${c.sure} sn): ${c.cevap.ifBlank { "(cevap yazıya dökülemedi)" }}"
        }
        fun oran(d: Int) = if (d < 0) "ölçülemedi" else "yüzde $d"
        return """
            Yönetim Bilişim Sistemleri son sınıf öğrencisi "${p.alan}" alanındaki bir iş görüşmesi için prova yaptı.
            Cevaplar konuşmadan yazıya döküldü, küçük yazım hataları olabilir; bunları dikkate alma.

            $cevapMetni

            Ölçümler: konuşma hızı ${p.dakikadaKelime} kelime/dk, dolgu kelime ${p.dolguSayisi},
            kameraya bakış ${oran(p.kameraOrani)}, gülümseme ${oran(p.gulumsemeOrani)}.

            Geri bildirim yaz:
            1. Genel izlenim (en fazla 2 cümle).
            2. Her soru için ayrı bir bölüm yaz. Bölümün ilk satırında sorunun kendisi olsun, sonra:
               - İçerik puanı: cevabın doğruluğuna ve yeterliliğine göre 10 üzerinden puan ve bir cümlelik gerekçe
                 (örnek: "İçerik puanı: 7/10 - tanım doğru ama örnek yok"). Teknik soruda bilgi yanlışsa açıkça söyle.
                 Cevap yazıya dökülemediyse "İçerik puanı: -" yaz.
               - Öneri: adayın cevabı için bir cümlelik somut öneri. Davranışsal soruda STAR yapısına bak.
               - Örnek cevap: bu soruya "${p.alan}" alanında başvuran bir YBS son sınıf öğrencisinin
                 verebileceği 2-3 cümlelik, birinci tekil şahısla yazılmış, doğal bir örnek cevap.
                 Davranışsal soruda örnek cevap Durum, Görev, Eylem, Sonuç sırasını izlesin.
                 Gerçek şirket ya da kişi adı uydurma; "bitirme projemde", "stajımda" gibi genel ifadeler kullan.
            3. Bir sonraki provada odaklanması gereken tek şey.
            Soru sayısı fazlaysa her bölümü kısa tut; toplam 900 kelimeyi geçme.
        """.trimIndent()
    }
}
