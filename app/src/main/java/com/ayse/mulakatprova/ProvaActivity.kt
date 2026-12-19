package com.ayse.mulakatprova

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.abs

// Prova: her kategoriden bir soru sorulur. Cevap verirken
// - süre sayılır (en fazla 2 dakika),
// - SpeechRecognizer konuşmayı yazıya döker,
// - CameraX + ML Kit yüzü izler (kameraya bakış, gülümseme, baş hareketi).
// Sonunda MulakatAi değerlendirir ve sonuç Room'a kaydedilir.
class ProvaActivity : AppCompatActivity() {

    companion object {
        const val SORU_SURESI = 120 // saniye
    }

    private val sorular = mutableListOf<Soru>()
    private val kategoriler = mutableListOf<Int>()
    private val cevaplar = mutableListOf<ProvaCevap>()
    private var sira = 0
    private var alan = ""

    // Cevap sırasında
    private var cevapVeriyor = false
    private var cevapBaslangic = 0L
    private val metin = StringBuilder()
    private var kismiMetin = ""
    private var sayac: CountDownTimer? = null

    // Ses tanıma
    private var tanima: SpeechRecognizer? = null
    private var sesAcik = false
    private var hataSayisi = 0
    private val bekletici = Handler(Looper.getMainLooper())

    // Kamera ve yüz analizi
    private var kameraAcik = false
    private lateinit var kameraIs: ExecutorService
    private val dedektor by lazy {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build()
        )
    }
    private var analizKare = 0
    private var yuzKare = 0
    private var bakisKare = 0
    private var gulumsemeKare = 0
    private var hareketKare = 0
    private var oncekiY: Float? = null

    private lateinit var txtSoruSayac: TextView
    private lateinit var txtSure: TextView
    private lateinit var txtKameraDurum: TextView
    private lateinit var txtKategori: TextView
    private lateinit var txtProvaSoru: TextView
    private lateinit var txtCanliMetin: TextView
    private lateinit var txtNot: TextView
    private lateinit var btnCevap: Button
    private lateinit var onizleme: PreviewView

    // Kamera ve mikrofon izni birlikte istenir; verilmeyen kısım atlanır.
    private val izinIste = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { sonuc ->
        kameraAcik = sonuc[Manifest.permission.CAMERA] == true
        sesAcik = sonuc[Manifest.permission.RECORD_AUDIO] == true &&
                SpeechRecognizer.isRecognitionAvailable(this)
        if (kameraAcik) {
            kamerayiBaslat()
        } else {
            txtKameraDurum.text = "Kamera izni verilmedi"
            txtKameraDurum.visibility = View.VISIBLE
        }
        if (!sesAcik) txtNot.text = "Ses tanıma kullanılamıyor. Yine de sesli cevap ver; süren ve kamera analizin kaydedilir."
        soruyuGoster()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Prova Premium'a dahil; deneme ya da Premium yoksa üyelik ekranına yönlendirilir
        if (!Erisim.premiumAcik(this)) {
            startActivity(Intent(this, UyelikActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_prova)
        kenarlariAyarla(findViewById(R.id.main), koyu = true)

        txtSoruSayac = findViewById(R.id.txtSoruSayac)
        txtSure = findViewById(R.id.txtSure)
        txtKameraDurum = findViewById(R.id.txtKameraDurum)
        txtKategori = findViewById(R.id.txtKategori)
        txtProvaSoru = findViewById(R.id.txtProvaSoru)
        txtCanliMetin = findViewById(R.id.txtCanliMetin)
        txtNot = findViewById(R.id.txtNot)
        btnCevap = findViewById(R.id.btnCevap)
        onizleme = findViewById(R.id.onizleme)
        kameraIs = Executors.newSingleThreadExecutor()

        findViewById<View>(R.id.btnKapat).setOnClickListener { finish() }
        btnCevap.isEnabled = false
        btnCevap.setOnClickListener { if (cevapVeriyor) cevabiBitir() else cevabaBasla() }

        // 10 soru, gerçek bir mülakatın sırasıyla seçilir (provaSorulariniSec)
        alan = Tercihler.alan(this) ?: ""
        lifecycleScope.launch {
            val tum = MulakatDatabase.getir(this@ProvaActivity).soruDao().alanSorulari(alan)
            provaSorulariniSec(tum)
            if (sorular.isEmpty()) {
                finish()
                return@launch
            }
            izinAciklamasiGoster()
        }
    }

    // Gerçek bir görüşmenin akışı: tanışma ve motivasyonla açılır, teknik ve davranışsal sorular
    // sırayla gelir, bir vaka çözülür, maaş ve kapanışla biter. Her konudan rastgele bir soru seçilir;
    // teknik sorular üç farklı konudan gelir, aynı soru iki kez sorulmaz.
    private fun provaSorulariniSec(tum: List<Soru>) {
        fun ekle(soru: Soru?) {
            if (soru != null && sorular.none { it.id == soru.id }) {
                sorular.add(soru)
                kategoriler.add(Alanlar.kategoriSirasi(alan, soru))
            }
        }
        fun konudan(konu: String) = tum.filter { it.konu == konu && sorular.none { s -> s.id == it.id } }.randomOrNull()
        fun kategoriden(k: Int, haric: Set<String> = emptySet()) =
            tum.filter { Alanlar.kategoriSirasi(alan, it) == k && it.konu !in haric && sorular.none { s -> s.id == it.id } }
                .randomOrNull()

        // 1-2: açılış. Görüşmeler hemen hep "Kendinden bahseder misin?" ile başlar.
        ekle(tum.firstOrNull { it.soru == "Kendinden bahseder misin?" } ?: konudan("Tanışma ve özgeçmiş"))
        ekle(konudan("Motivasyon ve şirket uyumu"))
        // 3-4: iki farklı teknik konu
        val teknik1 = kategoriden(1); ekle(teknik1)
        val teknik2 = kategoriden(1, setOfNotNull(teknik1?.konu)); ekle(teknik2)
        // 5: geçmişten bir olay (STAR)
        ekle(konudan("Bir zamanı anlat (STAR)"))
        // 6: üçüncü teknik konu
        ekle(kategoriden(1, setOfNotNull(teknik1?.konu, teknik2?.konu)))
        // 7: vaka
        ekle(kategoriden(3))
        // 8: durumsal ya da zor soru
        ekle(konudan(listOf("Durumsal sorular", "Zor sorular").random()))
        // 9-10: maaş ve kapanış
        ekle(konudan("Maaş ve çalışma şartları"))
        ekle(konudan("Kapanış"))
    }

    // Her provadan önce Türkçe açıklama gösterilir. Android'in kendi izin penceresi
    // yalnızca izin daha önce verilmediyse (ya da "Yalnızca bu sefer" seçildiyse) çıkar.
    private fun izinAciklamasiGoster() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Kamera ve mikrofon")
            .setMessage(
                "Provada kameran ve mikrofonun kullanılacak.\n\n" +
                        "Kamera: başının kameraya dönük olmasını, gülümsemeni ve baş hareketini ölçer.\n" +
                        "Mikrofon: konuşmanı yazıya döker; hızını ve \"şey, yani\" gibi kelimeleri sayar.\n\n" +
                        "Görüntün kaydedilmez, sadece bu cihazda analiz edilir."
            )
            .setCancelable(false)
            .setPositiveButton("İzin ver ve başla") { _, _ ->
                izinIste.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
            }
            .setNegativeButton("Vazgeç") { _, _ -> finish() }
            .show()
    }

    private fun soruyuGoster() {
        val soru = sorular[sira]
        txtSoruSayac.text = "Soru ${sira + 1} / ${sorular.size}"
        txtKategori.text = KATEGORI_RENKLERI[kategoriler[sira]].kisaAd
        txtProvaSoru.text = soru.soru
        txtSure.text = sureYazisi(SORU_SURESI)
        txtCanliMetin.text = "Hazır olunca başla. Cevap için en fazla 2 dakikan var."
        btnCevap.text = "Cevaplamaya başla"
        btnCevap.isEnabled = true
    }

    private fun sureYazisi(saniye: Int) = "%d:%02d".format(saniye / 60, saniye % 60)

    private fun cevabaBasla() {
        cevapVeriyor = true
        metin.clear()
        kismiMetin = ""
        hataSayisi = 0
        cevapBaslangic = SystemClock.elapsedRealtime()
        btnCevap.text = if (sira == sorular.size - 1) "Cevabı bitir ve sonucu gör" else "Cevabı bitir"
        txtCanliMetin.text = if (sesAcik) "Dinleniyor..." else "Süre başladı, cevabını sesli söyle."

        sayac = object : CountDownTimer(SORU_SURESI * 1000L, 1000) {
            override fun onTick(kalanMs: Long) {
                txtSure.text = sureYazisi(((kalanMs + 999) / 1000).toInt())
            }

            override fun onFinish() {
                txtSure.text = sureYazisi(0)
                cevabiBitir()
            }
        }.start()

        if (sesAcik) dinlemeyiBaslat()
    }

    private fun cevabiBitir() {
        if (!cevapVeriyor) return
        cevapVeriyor = false
        sayac?.cancel()
        bekletici.removeCallbacksAndMessages(null)
        tanima?.cancel()

        val cevap = (metin.toString() + " " + kismiMetin).trim()
        val sure = ((SystemClock.elapsedRealtime() - cevapBaslangic) / 1000).toInt().coerceAtLeast(1)
        val k = kategoriler[sira]
        cevaplar.add(
            ProvaCevap(
                provaId = 0,
                sira = sira,
                kategori = KATEGORI_RENKLERI[k].kisaAd,
                soru = sorular[sira].soru,
                cevap = cevap,
                sure = sure,
                kelimeSayisi = MulakatAi.kelimeler(cevap).size,
                dolguSayisi = MulakatAi.dolguSay(cevap),
                yorum = MulakatAi.cevapYorumu(k, cevap)
            )
        )

        sira++
        if (sira < sorular.size) soruyuGoster() else provayiBitir()
    }

    // ---------- Ses tanıma ----------

    private val tanimaIstegi by lazy {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    private fun dinlemeyiBaslat() {
        if (tanima == null) {
            tanima = SpeechRecognizer.createSpeechRecognizer(this)
            tanima?.setRecognitionListener(dinleyici)
        }
        tanima?.startListening(tanimaIstegi)
    }

    // SpeechRecognizer kısa bir sessizlikte durur; cevap sürdükçe yeniden başlatılır.
    private fun yenidenDinle() {
        if (cevapVeriyor) bekletici.postDelayed({ if (cevapVeriyor) dinlemeyiBaslat() }, 300)
    }

    private fun canliGoster() {
        val yazi = (metin.toString() + kismiMetin).trim()
        txtCanliMetin.text = if (yazi.isEmpty()) "Dinleniyor..." else yazi
    }

    private val dinleyici = object : RecognitionListener {
        override fun onResults(sonuc: Bundle?) {
            val yazi = sonuc?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (!yazi.isNullOrBlank()) metin.append(yazi).append(' ')
            kismiMetin = ""
            hataSayisi = 0
            canliGoster()
            yenidenDinle()
        }

        override fun onPartialResults(sonuc: Bundle?) {
            kismiMetin = sonuc?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
            canliGoster()
        }

        override fun onError(hata: Int) {
            if (kismiMetin.isNotBlank()) metin.append(kismiMetin).append(' ')
            kismiMetin = ""
            if (hata == SpeechRecognizer.ERROR_NETWORK || hata == SpeechRecognizer.ERROR_NETWORK_TIMEOUT) {
                txtNot.text = "Ses tanıma için internet bağlantısı gerekiyor."
            }
            // Sessizlik ve meşgul hataları normaldir; sürekli hata varsa dinleme bırakılır.
            hataSayisi++
            if (hataSayisi <= 5) yenidenDinle()
        }

        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    // ---------- Kamera ve yüz analizi ----------

    private fun kamerayiBaslat() {
        val saglayiciGorevi = ProcessCameraProvider.getInstance(this)
        saglayiciGorevi.addListener({
            val saglayici = saglayiciGorevi.get()
            val onizlemeKullanimi = Preview.Builder().build()
            onizlemeKullanimi.setSurfaceProvider(onizleme.surfaceProvider)

            val analiz = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analiz.setAnalyzer(kameraIs) { kare -> kareyiIsle(kare) }

            try {
                saglayici.unbindAll()
                saglayici.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, onizlemeKullanimi, analiz)
            } catch (e: Exception) {
                kameraAcik = false
                txtKameraDurum.text = "Ön kamera açılamadı"
                txtKameraDurum.visibility = View.VISIBLE
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun kareyiIsle(kare: ImageProxy) {
        val medya = kare.image
        if (medya == null) {
            kare.close()
            return
        }
        val girdi = InputImage.fromMediaImage(medya, kare.imageInfo.rotationDegrees)
        dedektor.process(girdi)
            .addOnSuccessListener { yuzler -> yuzleriDegerlendir(yuzler) }
            .addOnFailureListener {
                txtKameraDurum.text = "Yüz analizi yapılamadı"
                txtKameraDurum.visibility = View.VISIBLE
            }
            .addOnCompleteListener { kare.close() }
    }

    // Baş en fazla 15 derece dönükse "kameraya bakıyor" sayılır.
    // ML Kit göz bebeğini izlemez; başın yönünü ölçer.
    private fun yuzleriDegerlendir(yuzler: List<Face>) {
        val yuz = yuzler.maxByOrNull { it.boundingBox.width() }
        val bakiyor = yuz != null && abs(yuz.headEulerAngleY) < 15 && abs(yuz.headEulerAngleX) < 15
        txtKameraDurum.text = when {
            yuz == null -> "Yüzün görünmüyor"
            bakiyor -> "Kameraya bakıyorsun"
            else -> "Kameraya dön"
        }
        if (!cevapVeriyor) return

        analizKare++
        if (yuz == null) {
            oncekiY = null
            return
        }
        yuzKare++
        if (bakiyor) bakisKare++
        if ((yuz.smilingProbability ?: 0f) > 0.6f) gulumsemeKare++
        oncekiY?.let { if (abs(yuz.headEulerAngleY - it) > 3f) hareketKare++ }
        oncekiY = yuz.headEulerAngleY
    }

    // ---------- Sonuç ----------

    private fun provayiBitir() {
        btnCevap.isEnabled = false
        btnCevap.text = "Değerlendiriliyor..."

        val toplamKelime = cevaplar.sumOf { it.kelimeSayisi }
        val toplamSure = cevaplar.sumOf { it.sure }
        val dolgu = cevaplar.sumOf { it.dolguSayisi }
        val kamera = if (kameraAcik && analizKare > 0) bakisKare * 100 / analizKare else -1
        val gulumseme = if (yuzKare > 0) gulumsemeKare * 100 / yuzKare else -1
        val hareket = if (yuzKare > 0) hareketKare * 100 / yuzKare else -1

        val d = MulakatAi.degerlendir(
            toplamKelime, toplamSure, dolgu, kamera, gulumseme, hareket,
            cevaplar.map { it.kelimeSayisi }
        )

        lifecycleScope.launch {
            val dao = MulakatDatabase.getir(this@ProvaActivity).provaDao()
            val id = dao.provaEkle(
                ProvaSonucu(
                    tarih = System.currentTimeMillis(),
                    alan = alan,
                    soruSayisi = cevaplar.size,
                    toplamSure = toplamSure,
                    kelimeSayisi = toplamKelime,
                    dakikadaKelime = toplamKelime * 60 / maxOf(1, toplamSure),
                    dolguSayisi = dolgu,
                    kameraOrani = kamera,
                    gulumsemeOrani = gulumseme,
                    hareketOrani = hareket,
                    puan = d.puan,
                    gucluYonler = d.guclu.joinToString("\n"),
                    gelistirilecekler = d.gelistir.joinToString("\n")
                )
            ).toInt()
            dao.cevaplariEkle(cevaplar.map { it.copy(provaId = id) })

            val sonuc = Intent(this@ProvaActivity, ProvaSonucActivity::class.java)
            sonuc.putExtra(ProvaSonucActivity.PROVA_ID, id)
            startActivity(sonuc)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sayac?.cancel()
        bekletici.removeCallbacksAndMessages(null)
        tanima?.destroy()
        // Premium yoksa ekran hiç kurulmadan kapanır; o durumda kamera nesneleri de oluşmamıştır
        if (::kameraIs.isInitialized) {
            dedektor.close()
            kameraIs.shutdown()
        }
    }
}
