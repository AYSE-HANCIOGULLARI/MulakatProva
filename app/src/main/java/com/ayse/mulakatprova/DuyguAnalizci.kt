package com.ayse.mulakatprova

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

// Görüntü İşleme dersindeki Duygu Analizi projemde eğittiğim duygu modeli (MobileNetV2, v3, %65 test doğruluğu)
// burada TensorFlow Lite olarak çalışır. Prova sırasında saniyede bir kare alınır, ML Kit'in bulduğu yüz kesilir ve
// Python projesindeki ön işlemenin aynısı uygulanır: kare kırpma (%12 kenar payı) -> gri ton -> 96x96 -> histogram eşitleme
// -> 3 kanal. Model 7 duygudan birini tahmin eder; sonuç sadece bilgi olarak gösterilir, prova puanını etkilemez.
// Model dosyası (assets/duygu_model.tflite) yoksa ya da yüklenemezse olustur() null döner ve prova eskisi gibi çalışır.
class DuyguAnalizci private constructor(private val yorumlayici: Interpreter) {

    private val girdi = ByteBuffer.allocateDirect(BOYUT * BOYUT * 3 * 4).order(ByteOrder.nativeOrder())
    private val cikti = Array(1) { FloatArray(SINIFLAR.size) }

    // Kameradaki dik görüntü ve ML Kit'in yüz kutusu verilir; 7 duygunun olasılıkları döner
    fun tahmin(goruntu: Bitmap, yuz: Rect): FloatArray? {
        val kesit = kareKes(goruntu, yuz) ?: return null
        val kucuk = Bitmap.createScaledBitmap(kesit, BOYUT, BOYUT, true)
        val pikseller = IntArray(BOYUT * BOYUT)
        kucuk.getPixels(pikseller, 0, BOYUT, 0, 0, BOYUT, BOYUT)

        // Gri ton (OpenCV ile aynı katsayılar)
        val gri = IntArray(pikseller.size) { i ->
            val p = pikseller[i]
            (0.299 * (p shr 16 and 0xFF) + 0.587 * (p shr 8 and 0xFF) + 0.114 * (p and 0xFF)).toInt()
        }
        // Histogram eşitleme (cv2.equalizeHist ile aynı formül): parlaklık 0-255 aralığına yayılır
        val histogram = IntArray(256)
        gri.forEach { histogram[it]++ }
        val birikimli = IntArray(256)
        var toplam = 0
        for (i in 0 until 256) { toplam += histogram[i]; birikimli[i] = toplam }
        val enKucuk = birikimli.first { it > 0 }
        val payda = (gri.size - enKucuk).coerceAtLeast(1)
        val tablo = IntArray(256) { i -> (((birikimli[i] - enKucuk).toFloat() * 255f / payda) + 0.5f).toInt().coerceIn(0, 255) }

        // Model 0-255 aralığında 3 kanal bekler (ölçekleme modelin içindeki Rescaling katmanında)
        girdi.rewind()
        gri.forEach { g ->
            val v = tablo[g].toFloat()
            girdi.putFloat(v); girdi.putFloat(v); girdi.putFloat(v)
        }
        yorumlayici.run(girdi, cikti)
        return cikti[0].copyOf()
    }

    // Karma karar: model tek başına mülakat ortamında yeterince güvenilir değil (konuşan, sakin yüzlerde
    // Şaşkın'ı fazla seçiyor). Bu yüzden 3 durum kullanılıyor:
    // - Mutlu: ML Kit'in gülümseme olasılığı yüksekse (bu ölçüm güvenilir).
    // - Gergin: gülümseme yokken modelin olumsuz duygulara (Kızgın, İğrenme, Korku, Üzgün) verdiği toplam olasılık
    //   kişinin kendi normalinden belirgin şekilde yüksekse. Kaş çatmak model için çoğunlukla Kızgın'dır.
    // - Nötr: diğer her durum.
    // Kişiye göre ayar (kalibrasyon): herkesin düz yüzü model için farklı görünür; bazı yüzler sakinken bile
    // "üzgün" ya da "kızgın" gibi okunur. Bu yüzden provanın ilk 6 ölçümünün ortalaması o kişinin "normal" değeri
    // kabul edilir. Gergin için bu normalin en az 0,20 üstüne ve en az 0,55'e çıkmak gerekir. Ayar bitene kadar
    // Gergin denmez.
    // Gergin denmesi için son 3 ölçümün en az 2'sinin gergin olması gerekir (tek bir yanlış kare yetmez).
    // Nötr ve Mutlu ise hemen gösterilir; yüz düzelince etiket beklemeden geri döner.
    private val sonKararlar = ArrayDeque<Int>()
    private val ayarOlcumleri = mutableListOf<Float>()
    private var normal: Float? = null

    fun karar(olasiliklar: FloatArray, gulumseme: Float?): Int {
        val gerginlik = olasiliklar[KIZGIN] + olasiliklar[IGRENME] + olasiliklar[KORKU] + olasiliklar[UZGUN]
        val gulumsuyor = (gulumseme ?: 0f) > 0.6f
        if (normal == null && !gulumsuyor) {
            ayarOlcumleri.add(gerginlik)
            if (ayarOlcumleri.size >= AYAR_OLCUM) normal = ayarOlcumleri.average().toFloat()
        }
        val esik = normal?.let { maxOf(0.55f, it + 0.20f) }
        val ham = when {
            gulumsuyor -> MUTLU
            esik != null && gerginlik > esik -> GERGIN
            else -> NOTR
        }
        sonKararlar.addLast(ham)
        if (sonKararlar.size > 3) sonKararlar.removeFirst()
        return if (ham == GERGIN && sonKararlar.count { it == GERGIN } < 2) NOTR else ham
    }

    // Yüz kutusu merkezi korunarak kareye çevrilir ve %12 kenar payı eklenir (Python'daki yuz_kesitleri gibi)
    private fun kareKes(g: Bitmap, yuz: Rect): Bitmap? {
        val kenar = (maxOf(yuz.width(), yuz.height()) * 1.24f).toInt()
        val sol = (yuz.centerX() - kenar / 2).coerceIn(0, g.width - 1)
        val ust = (yuz.centerY() - kenar / 2).coerceIn(0, g.height - 1)
        val genislik = minOf(kenar, g.width - sol)
        val yukseklik = minOf(kenar, g.height - ust)
        if (genislik < 24 || yukseklik < 24) return null
        return Bitmap.createBitmap(g, sol, ust, genislik, yukseklik)
    }

    fun kapat() = yorumlayici.close()

    companion object {
        const val BOYUT = 96
        // Modelin sınıfları (eğitimdeki sıra)
        private const val AYAR_OLCUM = 6
        private const val KIZGIN = 0
        private const val IGRENME = 1
        private const val KORKU = 2
        private const val UZGUN = 4
        // Ekranda gösterilen durumlar
        const val MUTLU = 0
        const val NOTR = 1
        const val GERGIN = 2
        val DURUMLAR = listOf("Mutlu", "Nötr", "Gergin")
        val SINIFLAR = listOf("Kızgın", "İğrenme", "Korku", "Mutlu", "Üzgün", "Şaşkın", "Nötr")

        @Volatile var sonHata: String? = null   // model yüklenemezse nedeni

        fun olustur(context: Context): DuyguAnalizci? = try {
            val baytlar = context.assets.open("duygu_model.tflite").use { it.readBytes() }
            val model = ByteBuffer.allocateDirect(baytlar.size).order(ByteOrder.nativeOrder())
            model.put(baytlar).rewind()
            DuyguAnalizci(Interpreter(model, Interpreter.Options().setNumThreads(2)))
        } catch (t: Throwable) {
            sonHata = "${t.javaClass.simpleName}: ${t.message}"
            android.util.Log.w("DuyguAnalizi", "Model yüklenemedi", t)
            null  // dosya yok ya da cihazda çalışmıyor: duygu analizi atlanır
        }
    }
}
