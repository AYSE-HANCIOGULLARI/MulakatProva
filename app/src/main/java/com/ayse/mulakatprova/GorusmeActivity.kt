package com.ayse.mulakatprova

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

// Yapay zekâ ile sesli mülakat.
// Görüşmeci (Groq) soruyu yazar, TextToSpeech sesli okur, aday SpeechRecognizer ile cevaplar.
// Görüşmeci cevaba göre takip sorusu sorar ya da sıradaki konuya geçer; sonunda değerlendirme yapar.
// Yapay zekâ yanıt vermezse sorular soru bankasından gelir, görüşme yarıda kalmaz.
class GorusmeActivity : AppCompatActivity() {

    companion object {
        private const val EN_FAZLA_TUR = 9 // görüşmeci en fazla bu kadar konuşur, sonra görüşme kapanır
        private val DEGERLENDIRME = Regex("DE[ĞG]ERLEND[İI]RME\\s*:", RegexOption.IGNORE_CASE)
    }

    private enum class Balon { GORUSMECI, ADAY, NOT, DEGERLENDIRME }

    private lateinit var mesajListesi: LinearLayout
    private lateinit var kaydirma: ScrollView
    private lateinit var txtDurum: TextView
    private lateinit var txtCanli: TextView
    private lateinit var btnKonus: Button

    private var alan = ""
    private val gecmis = mutableListOf<YapayZekaAsistan.Mesaj>()
    private var gorusmeciTuru = 0
    private var bitti = false

    // Yedek: yapay zekâ yanıt vermezse soru bankasından sorulacak sorular
    private val yedekSorular = mutableListOf<String>()
    private var yedekModu = false

    // Seslendirme
    private var tts: TextToSpeech? = null
    private var sesHazir = false
    private var ttsHazirlandi = false      // seslendirme motoru açıldı mı (başarılı ya da değil)
    private var baslamayiBekliyor = false   // izinler tamam ama seslendirme henüz hazır değil

    // Ses tanıma (ProvaActivity'deki gibi: sessizlikte durunca yeniden başlatılır)
    private var tanima: SpeechRecognizer? = null
    private var dinliyor = false
    private val metin = StringBuilder()
    private var kismiMetin = ""
    private var hataSayisi = 0
    private val bekletici = Handler(Looper.getMainLooper())

    private val mikrofonIzni = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { verildi ->
        if (!verildi || !SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Sesli mülakat için mikrofon izni gerekiyor.", Toast.LENGTH_LONG).show()
            finish()
        } else {
            gorusmeyiBaslat()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Sesli mülakat Premium'a dahil
        if (!Erisim.premiumAcik(this)) {
            startActivity(Intent(this, UyelikActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_gorusme)
        kenarlariAyarla(findViewById(R.id.main), koyu = true)

        mesajListesi = findViewById(R.id.mesajListesi)
        kaydirma = findViewById(R.id.kaydirma)
        txtDurum = findViewById(R.id.txtGorusmeDurum)
        txtCanli = findViewById(R.id.txtCanli)
        btnKonus = findViewById(R.id.btnKonus)
        alan = Tercihler.alan(this) ?: ""

        findViewById<View>(R.id.btnKapat).setOnClickListener { finish() }
        btnKonus.setOnClickListener {
            when {
                bitti -> finish()
                dinliyor -> cevabiGonder()
                else -> dinlemeyeBasla()
            }
        }
        findViewById<View>(R.id.btnBitir).setOnClickListener {
            if (bitti) finish() else erkenBitir()
        }

        // Türkçe seslendirme hazırlanır; yoksa sorular sadece yazılı gösterilir
        tts = TextToSpeech(this) { durum ->
            if (durum == TextToSpeech.SUCCESS) {
                val sonuc = tts?.setLanguage(Locale.forLanguageTag("tr-TR")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                sesHazir = sonuc >= TextToSpeech.LANG_AVAILABLE
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        runOnUiThread { if (!bitti) dinlemeyeBasla() }
                    }
                    @Deprecated("Eski Android sürümleri için")
                    override fun onError(utteranceId: String?) {
                        runOnUiThread { sirasende() }
                    }
                })
            }
            // Seslendirme hazır olunca, bekleyen görüşme başlatılır
            runOnUiThread {
                ttsHazirlandi = true
                if (baslamayiBekliyor) {
                    baslamayiBekliyor = false
                    gorusmeyiBaslat()
                }
            }
        }

        onayAl()
    }

    // Groq'a ne gönderileceği bir kez anlatılır (prova sonuç ekranındaki onayla aynı)
    private fun onayAl() {
        if (Tercihler.yapayZekaOnayli(this)) {
            mikrofonIzni.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Sesli mülakat")
            .setMessage(
                "Konuşman telefonda yazıya dökülür ve bu metin Groq yapay zekâ servisine gönderilir. " +
                        "Ses kaydın ve kamera görüntün gönderilmez. İnternet gerekir."
            )
            .setCancelable(false)
            .setNegativeButton("Vazgeç") { _, _ -> finish() }
            .setPositiveButton("Başla") { _, _ ->
                Tercihler.yapayZekaOnayKaydet(this, true)
                mikrofonIzni.launch(Manifest.permission.RECORD_AUDIO)
            }
            .show()
    }

    private fun gorusmeyiBaslat() {
        if (!ttsHazirlandi) {
            baslamayiBekliyor = true
            return
        }
        if (!sesHazir) balon("Telefonda Türkçe seslendirme bulunamadı; sorular yazılı gösterilecek.", Balon.NOT)
        lifecycleScope.launch {
            // Yedek sorular: her kategoriden birer soru
            val tum = MulakatDatabase.getir(this@GorusmeActivity).soruDao().alanSorulari(alan)
            for (k in 0..3) {
                tum.filter { Alanlar.kategoriSirasi(alan, it) == k }.randomOrNull()?.let { yedekSorular.add(it.soru) }
            }
            gecmis.add(YapayZekaAsistan.Mesaj("system", sistemMesaji()))
            gorusmeciyeGonder("Görüşmeyi başlat.", gorunsun = false)
        }
    }

    private fun sistemMesaji() = """
        Sen "Mülakat Prova" uygulamasında sesli bir iş görüşmesi yapan görüşmecisin.
        Aday Yönetim Bilişim Sistemleri son sınıf öğrencisi ve "$alan" pozisyonuna başvuruyor.
        Kurallar:
        - Türkçe konuş. Yazdıkların sesli okunacak: madde işareti, emoji, parantez, markdown ve kısaltma kullanma.
        - Her mesajın en fazla 3 kısa cümle olsun ve yalnızca bir soru içersin.
        - Senin adın Ayşe. İlk mesajda "Merhaba, ben Mülakat Prova'dan Ayşe, bugünkü görüşmeni ben yapacağım" diye kendini tanıt ve ilk soruyu sor. Başka bir isim kullanma.
        - Adayın cevabına bir cümleyle doğal bir karşılık ver. Cevap çok kısa ya da belirsizse bir takip sorusu sor; yeterliyse sıradaki konuya geç.
        - Konu sırası: kendini tanıtma, motivasyon, alanla ilgili teknik bir soru, "bir zamanı anlat" diye başlayan davranışsal bir soru, kısa bir vaka sorusu.
        - Beş konu bitince ya da aday bitirmek isterse görüşmeyi nazikçe kapat. Kapanış mesajının sonuna yeni bir satırda tam olarak "DEĞERLENDİRME:" yaz ve ardından 4-5 cümlelik değerlendirme yaz: adayın güçlü yönü, geliştirmesi gereken yönü ve bir cevabı için daha iyi bir örnek.
        - Cevaplar konuşmadan yazıya döküldüğü için küçük hatalar olabilir; bunları görmezden gel.
    """.trimIndent()

    // Adayın cevabını (ya da gizli bir komutu) görüşmeciye gönderir
    private fun gorusmeciyeGonder(kullanici: String, gorunsun: Boolean = true) {
        if (gorunsun) balon(kullanici, Balon.ADAY)
        gecmis.add(YapayZekaAsistan.Mesaj("user", kullanici))
        txtDurum.text = "Düşünüyor…"
        btnKonus.isEnabled = false
        btnKonus.text = "Görüşmeci düşünüyor…"
        txtCanli.text = ""

        lifecycleScope.launch {
            val yanit = if (yedekModu) null else YapayZekaAsistan.sohbet(gecmis)
            if (yanit == null) {
                yedekleDevamEt()
                return@launch
            }
            gecmis.add(YapayZekaAsistan.Mesaj("assistant", yanit))
            gorusmeciTuru++

            // Görüşmeci "DEĞERLENDİRME:" yazdıysa görüşme bitmiştir
            val parca = DEGERLENDIRME.split(yanit, limit = 2)
            if (parca.size == 2) {
                gorusmeyiKapat(parca[0].trim(), parca[1].trim())
            } else if (gorusmeciTuru >= EN_FAZLA_TUR) {
                balon(yanit, Balon.GORUSMECI)
                // Çok uzadıysa görüşmeciden kapanış istenir
                gorusmeciyeGonder("Görüşmeyi şimdi kapat ve değerlendirmeni yaz.", gorunsun = false)
            } else {
                konus(yanit)
            }
        }
    }

    // Yapay zekâ yanıt vermezse soru bankasıyla devam edilir
    private fun yedekleDevamEt() {
        if (!yedekModu) {
            yedekModu = true
            balon("Yapay zekâya ulaşılamadı; görüşme soru bankasıyla devam ediyor.", Balon.NOT)
        }
        val siradaki = yedekSorular.removeFirstOrNull()
        if (siradaki == null) {
            gorusmeyiKapat(
                "Görüşme bitti, teşekkürler.",
                "Yapay zekâ bu görüşmede yanıt veremedi. Ayrıntılı puan ve öneriler için Prova bölümündeki provayı kullanabilirsin."
            )
            return
        }
        val giris = if (gorusmeciTuru == 0) "Merhaba, ben Mülakat Prova'dan Ayşe. " else "Teşekkürler. "
        gorusmeciTuru++
        konus(giris + siradaki)
    }

    private fun erkenBitir() {
        if (txtDurum.text == "Düşünüyor…") return // görüşmeci zaten cevap hazırlıyor
        durdur()
        if (yedekModu) {
            gorusmeyiKapat("Görüşme bitti, teşekkürler.", "Görüşmeyi erken bitirdin.")
        } else {
            gorusmeciyeGonder("Görüşmeyi şimdi bitirmek istiyorum. Kapat ve değerlendirmeni yaz.", gorunsun = false)
        }
    }

    private fun gorusmeyiKapat(kapanis: String, degerlendirme: String) {
        bitti = true
        durdur()
        if (kapanis.isNotBlank()) balon(kapanis, Balon.GORUSMECI)
        balon(degerlendirme, Balon.DEGERLENDIRME)
        txtDurum.text = "Bitti"
        txtCanli.text = ""
        btnKonus.isEnabled = true
        btnKonus.text = "Kapat"
        if (sesHazir) tts?.speak("$kapanis Değerlendirmen ekranda.", TextToSpeech.QUEUE_FLUSH, null, "kapanis")
    }

    // Görüşmecinin mesajını ekrana yazar ve sesli okur; okuma bitince mikrofon açılır
    private fun konus(yazi: String) {
        balon(yazi, Balon.GORUSMECI)
        if (sesHazir) {
            txtDurum.text = "Konuşuyor"
            btnKonus.isEnabled = false
            btnKonus.text = "Görüşmeci konuşuyor…"
            tts?.speak(yazi, TextToSpeech.QUEUE_FLUSH, null, "soru$gorusmeciTuru")
        } else {
            sirasende()
        }
    }

    private fun sirasende() {
        txtDurum.text = "Sıra sende"
        btnKonus.isEnabled = true
        btnKonus.text = "Cevaplamaya başla"
    }

    // ---------- Ses tanıma ----------

    private val tanimaIstegi by lazy {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
    }

    private fun dinlemeyeBasla() {
        if (bitti) return
        dinliyor = true
        metin.clear()
        kismiMetin = ""
        hataSayisi = 0
        txtDurum.text = "Dinliyor"
        txtCanli.text = "Seni dinliyorum…"
        btnKonus.isEnabled = true
        btnKonus.text = "Cevabımı gönder"
        if (tanima == null) {
            tanima = SpeechRecognizer.createSpeechRecognizer(this)
            tanima?.setRecognitionListener(dinleyici)
        }
        tanima?.startListening(tanimaIstegi)
    }

    private fun durdur() {
        dinliyor = false
        bekletici.removeCallbacksAndMessages(null)
        tanima?.cancel()
        tts?.stop()
    }

    private fun cevabiGonder() {
        val cevap = (metin.toString() + " " + kismiMetin).trim()
        durdur()
        if (cevap.isEmpty()) {
            Toast.makeText(this, "Seni duyamadım, tekrar dene.", Toast.LENGTH_SHORT).show()
            sirasende()
            return
        }
        if (yedekModu) {
            balon(cevap, Balon.ADAY)
            yedekleDevamEt()
        } else {
            gorusmeciyeGonder(cevap)
        }
    }

    private fun yenidenDinle() {
        if (dinliyor) bekletici.postDelayed({ if (dinliyor) tanima?.startListening(tanimaIstegi) }, 300)
    }

    private val dinleyici = object : RecognitionListener {
        override fun onResults(sonuc: Bundle?) {
            sonuc?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                ?.takeIf { it.isNotBlank() }?.let { metin.append(it).append(' ') }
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

    private fun canliGoster() {
        val yazi = (metin.toString() + kismiMetin).trim()
        txtCanli.text = yazi.ifEmpty { "Seni dinliyorum…" }
    }

    // ---------- Mesaj balonları ----------

    private fun balon(yazi: String, tur: Balon) {
        val t = TextView(this)
        t.text = yazi
        t.textSize = if (tur == Balon.NOT) 13f else 15f
        t.setLineSpacing(dp(3).toFloat(), 1f)
        val p = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        p.topMargin = dp(10)
        t.maxWidth = (resources.displayMetrics.widthPixels * 0.8).toInt()

        fun renk(id: Int) = ContextCompat.getColor(this, id)
        when (tur) {
            Balon.GORUSMECI -> {
                t.setBackgroundResource(R.drawable.bg_kart)
                t.backgroundTintList = android.content.res.ColorStateList.valueOf(renk(R.color.limon))
                t.setTextColor(renk(R.color.patlican))
                p.gravity = Gravity.START
            }
            Balon.ADAY -> {
                t.setBackgroundResource(R.drawable.bg_kart)
                t.backgroundTintList = android.content.res.ColorStateList.valueOf(renk(R.color.lime))
                t.setTextColor(renk(R.color.patlican))
                p.gravity = Gravity.END
            }
            Balon.NOT -> {
                t.setTextColor(renk(R.color.toz_mor))
                t.gravity = Gravity.CENTER
                p.width = LinearLayout.LayoutParams.MATCH_PARENT
            }
            Balon.DEGERLENDIRME -> {
                t.text = "Değerlendirme\n\n$yazi"
                t.setBackgroundResource(R.drawable.bg_kart)
                t.backgroundTintList = android.content.res.ColorStateList.valueOf(renk(R.color.lime_acik))
                t.setTextColor(renk(R.color.patlican))
                t.maxWidth = Int.MAX_VALUE
                p.width = LinearLayout.LayoutParams.MATCH_PARENT
            }
        }
        if (tur != Balon.NOT) t.setPadding(dp(16), dp(12), dp(16), dp(12))
        t.layoutParams = p
        mesajListesi.addView(t)
        kaydirma.post { kaydirma.fullScroll(View.FOCUS_DOWN) }
    }

    override fun onDestroy() {
        super.onDestroy()
        bekletici.removeCallbacksAndMessages(null)
        tanima?.destroy()
        tts?.stop()
        tts?.shutdown()
    }
}
