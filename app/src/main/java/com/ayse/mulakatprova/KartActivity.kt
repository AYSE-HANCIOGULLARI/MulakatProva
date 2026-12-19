package com.ayse.mulakatprova

import android.content.res.ColorStateList
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch
import java.util.Locale

// Soru kartı ekranı: soru gösterilir, dokununca ipucu açılır,
// kullanıcı "Bilmiyorum / Emin değilim / Biliyorum" ile işaretler.
class KartActivity : AppCompatActivity() {

    companion object {
        const val ALAN = "alan"   // veri tabanındaki alan değeri ("Ortak" ya da alan adı)
        const val KONU = "konu"   // bir konunun kartları
        const val SECILI_ALAN = "secili_alan"
        const val MOD = "mod"     // konu verilmediyse: tekrar ya da favori
        const val MOD_TEKRAR = "tekrar"
        const val MOD_FAVORI = "favori"

        // Görüşmeci bu tür soruyla neye bakıyor (KATEGORI_RENKLERI sırasıyla: İK, teknik, davranışsal, vaka)
        val OLCULEN = listOf(
            "Neye bakıyorlar: Kendini kısa ve derli toplu anlatıp bu işe bağlayabiliyor musun?",
            "Neye bakıyorlar: Kavramı doğru ve sade anlatıp bir örnekle gösterebiliyor musun?",
            "Neye bakıyorlar: Gerçek bir olayı durum, görev, eylem, sonuç sırasıyla anlatabiliyor musun?",
            "Neye bakıyorlar: Sorunu adım adım çözüp gerekçeli bir karar verebiliyor musun?"
        )
    }

    private var sorular = mutableListOf<Soru>()
    private var sira = 0
    private var ipucuAcik = false
    private val sonuclar = IntArray(4) // durumlara göre sayaç
    private var kartiGoster: (() -> Unit)? = null // tur bitince baştan başlatmak için
    private var tts: TextToSpeech? = null
    private var sesHazir = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kart)
        kenarlariAyarla(findViewById(R.id.main))

        val dao = MulakatDatabase.getir(this).soruDao()
        val alan = intent.getStringExtra(ALAN) ?: Alanlar.ORTAK
        val konu = intent.getStringExtra(KONU)
        val seciliAlan = intent.getStringExtra(SECILI_ALAN) ?: alan
        val mod = intent.getStringExtra(MOD) ?: MOD_TEKRAR
        val tekrarModu = konu == null && mod == MOD_TEKRAR
        val favoriModu = konu == null && mod == MOD_FAVORI

        val txtKonu = findViewById<TextView>(R.id.txtKonu)
        val txtSayac = findViewById<TextView>(R.id.txtSayac)
        val ilerleme = findViewById<LinearProgressIndicator>(R.id.ilerleme)
        val kart = findViewById<View>(R.id.kart)
        val txtEtiket = findViewById<TextView>(R.id.txtEtiket)
        val txtSoru = findViewById<TextView>(R.id.txtSoru)
        val txtIpucu = findViewById<TextView>(R.id.txtIpucu)
        val ipucuKutusu = findViewById<View>(R.id.ipucuKutusu)
        val txtDokun = findViewById<TextView>(R.id.txtDokun)
        val btnCevabiGoster = findViewById<Button>(R.id.btnCevabiGoster)
        val btnOrnek = findViewById<TextView>(R.id.btnOrnek)
        val ornekAlani = findViewById<LinearLayout>(R.id.ornekAlani)
        val txtOlcer = findViewById<TextView>(R.id.txtOlcer)
        val dugmeler = findViewById<View>(R.id.dugmeler)

        // Soruyu sesli okumak için Türkçe seslendirme
        tts = TextToSpeech(this) { durum ->
            if (durum == TextToSpeech.SUCCESS) {
                sesHazir = (tts?.setLanguage(Locale.forLanguageTag("tr-TR")) ?: -2) >= TextToSpeech.LANG_AVAILABLE
            }
        }
        findViewById<View>(R.id.btnSesli).setOnClickListener {
            if (sesHazir) tts?.speak(txtSoru.text, TextToSpeech.QUEUE_FLUSH, null, "soru")
            else Toast.makeText(this, "Telefonda Türkçe seslendirme bulunamadı.", Toast.LENGTH_SHORT).show()
        }
        val btnFavori = findViewById<ImageButton>(R.id.btnFavori)

        txtKonu.text = when {
            tekrarModu -> "Bugünkü tekrar"
            favoriModu -> "Favori sorular"
            else -> konu
        }

        fun yildizGoster(favori: Boolean) {
            btnFavori.setImageResource(if (favori) R.drawable.ic_yildiz_dolu else R.drawable.ic_yildiz)
            btnFavori.contentDescription = if (favori) "Favorilerden çıkar" else "Favorilere ekle"
        }
        sira = savedInstanceState?.getInt("sira") ?: 0

        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }

        fun goster() {
            if (sira >= sorular.size) {
                // Favorilerde tur bitince kartlar karıştırılıp baştan döndürülebilir
                bitir(favoriModu)
                return
            }
            val soru = sorular[sira]
            txtSayac.text = "${sira + 1} / ${sorular.size}"
            ilerleme.setProgressCompat((sira * 100) / sorular.size, true)


            // Kart, sorunun kategorisinin renginde (İK erik, teknik lime, davranışsal limon, vaka toz moru)
            val renk = KATEGORI_RENKLERI[Alanlar.kategoriSirasi(seciliAlan, soru)]
            kart.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, renk.zemin))
            txtSoru.setTextColor(ContextCompat.getColor(this, renk.yazi))
            txtDokun.setTextColor(ContextCompat.getColor(this, renk.altYazi))

            ipucuAcik = false
            kart.animate().cancel()
            kart.rotationY = 0f
            txtEtiket.text = "${renk.kisaAd} · ${soru.konu}"
            txtSoru.text = soru.soru
            txtIpucu.text = soru.ipucu
            txtOlcer.text = OLCULEN[Alanlar.kategoriSirasi(seciliAlan, soru)]
            // Kart önce kapalı: soru ve "Cevabı göster"; işaretleme düğmeleri açılınca gelir
            ipucuKutusu.visibility = View.GONE
            txtDokun.visibility = View.VISIBLE
            btnCevabiGoster.visibility = View.VISIBLE
            dugmeler.visibility = View.GONE
            ornekAlani.visibility = View.GONE
            btnOrnek.visibility = View.VISIBLE
            tts?.stop()
            yildizGoster(soru.favori)
        }

        // Yıldız: kartı favorilere ekler ya da çıkarır
        btnFavori.setOnClickListener {
            if (sira >= sorular.size) return@setOnClickListener
            val yeni = sorular[sira].copy(favori = !sorular[sira].favori)
            sorular[sira] = yeni
            lifecycleScope.launch { dao.soruGuncelle(yeni) }
            yildizGoster(yeni.favori)
            Toast.makeText(this, if (yeni.favori) "Favorilere eklendi" else "Favorilerden çıkarıldı", Toast.LENGTH_SHORT).show()
        }

        // "Cevabı göster" ya da karta dokununca kart döner: nasıl cevaplanacağı açılır,
        // altta "ne kadar biliyorsun?" düğmeleri belirir. Kart yarıya kadar döner, içerik değişir, geri döner.
        kart.cameraDistance = 8000 * resources.displayMetrics.density
        fun cevabiAc() {
            if (ipucuAcik || sira >= sorular.size) return
            ipucuAcik = true
            kart.animate().rotationY(90f).setDuration(140).withEndAction {
                ipucuKutusu.visibility = View.VISIBLE
                txtDokun.visibility = View.GONE
                btnCevabiGoster.visibility = View.GONE
                dugmeler.visibility = View.VISIBLE
                kart.rotationY = -90f
                kart.animate().rotationY(0f).setDuration(140).start()
            }.start()
        }
        kartiGoster = { goster() }
        btnCevabiGoster.setOnClickListener { cevabiAc() }
        kart.setOnClickListener { cevabiAc() }

        // Örnek cevap: yapay zekâ bir kez yazar, sonra telefonda saklanır (internetsiz de görünür)
        btnOrnek.setOnClickListener {
            if (sira >= sorular.size) return@setOnClickListener
            val soru = sorular[sira]
            val kayitli = Tercihler.ornekCevap(this, soru.soru)
            if (kayitli != null) {
                ornekCiz(ornekAlani, kayitli)
                btnOrnek.visibility = View.GONE
                return@setOnClickListener
            }
            btnOrnek.text = "Örnek cevap hazırlanıyor…"
            btnOrnek.isEnabled = false
            lifecycleScope.launch {
                val ornek = YapayZekaAsistan.ornekCevap(soru.soru, soru.ipucu, seciliAlan)
                btnOrnek.isEnabled = true
                btnOrnek.text = "Örnek cevabı göster"
                if (sira < sorular.size && sorular[sira].soru == soru.soru) {
                    if (ornek != null) {
                        Tercihler.ornekCevapKaydet(this@KartActivity, soru.soru, ornek)
                        ornekCiz(ornekAlani, ornek)
                        btnOrnek.visibility = View.GONE
                    } else {
                        Toast.makeText(this@KartActivity, "Örnek cevap için internet gerekiyor.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        fun isaretle(durum: Int) {
            if (sira >= sorular.size) return
            val guncel = sorular[sira].copy(durum = durum, guncellenme = System.currentTimeMillis())
            sonuclar[durum]++
            lifecycleScope.launch { dao.soruGuncelle(guncel) }
            Tercihler.bugunuCalisildiYap(this)
            sira++
            goster()
        }

        // Düğmelerde kartın ne zaman yeniden sorulacağı da yazar (ikinci satır küçük)
        fun ikiSatir(id: Int, ust: String, alt: String) {
            val metin = android.text.SpannableString("$ust\n$alt")
            metin.setSpan(android.text.style.RelativeSizeSpan(0.78f), ust.length + 1, metin.length, 0)
            findViewById<Button>(id).text = metin
        }
        ikiSatir(R.id.btnBilmiyorum, "Bilmiyorum", "yarın tekrar")
        ikiSatir(R.id.btnEminDegilim, "Emin değilim", "3 gün sonra")
        ikiSatir(R.id.btnBiliyorum, "Biliyorum", "7 gün sonra")

        findViewById<View>(R.id.btnBilmiyorum).setOnClickListener { isaretle(KartDurumu.BILMIYORUM) }
        findViewById<View>(R.id.btnEminDegilim).setOnClickListener { isaretle(KartDurumu.EMIN_DEGILIM) }
        findViewById<View>(R.id.btnBiliyorum).setOnClickListener { isaretle(KartDurumu.BILIYORUM) }


        // Kartları veri tabanından yükle
        lifecycleScope.launch {
            sorular = when {
                tekrarModu -> dao.tekrarSorulari(seciliAlan, Tercihler.bugununBaslangici())
                favoriModu -> dao.favoriSorulari(seciliAlan)
                else -> dao.konuSorulari(alan, konu!!)
            }.toMutableList()
            if (sorular.isEmpty()) {
                txtSoru.text = "Bu bölümde kart yok."
                btnCevabiGoster.visibility = View.GONE
                dugmeler.visibility = View.GONE
                btnFavori.visibility = View.GONE
            } else {
                goster()
            }
        }
    }

    // Yapay zekânın "ADIMLAR / ÖRNEK / KAÇIN" biçimindeki cevabını bölümlere ayırıp çizer.
    // Biçim tutmazsa metnin tamamı örnek kutusunda gösterilir.
    private fun ornekCiz(alan: LinearLayout, metin: String) {
        alan.removeAllViews()
        val satirlar = metin.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val adimlar = satirlar.filter { Regex("^\\d[).:-]").containsMatchIn(it) }
            .map { it.replaceFirst(Regex("^\\d[).:-]\\s*"), "") }
        val ornek = satirlar.firstOrNull { it.startsWith("ÖRNEK", true) }?.substringAfter(":")?.trim()
        val kacin = satirlar.firstOrNull { it.startsWith("KAÇIN", true) }?.substringAfter(":")?.trim()

        fun baslik(yazi: String, renk: Int) = TextView(this).apply {
            text = yazi
            textSize = 13f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@KartActivity, renk))
            setPadding(0, dp(10), 0, dp(6))
        }
        fun kutu(yazi: String, zemin: Int, renk: Int) = TextView(this).apply {
            text = yazi
            textSize = 15f
            setLineSpacing(dp(3).toFloat(), 1f)
            setTextColor(ContextCompat.getColor(this@KartActivity, renk))
            setBackgroundResource(R.drawable.bg_yuvarlak)
            backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this@KartActivity, zemin))
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        if (adimlar.isNotEmpty()) {
            alan.addView(baslik("Cevap iskeleti", R.color.lime_koyu))
            adimlar.take(4).forEachIndexed { i, adim ->
                val satir = LinearLayout(this)
                satir.orientation = LinearLayout.HORIZONTAL
                satir.gravity = android.view.Gravity.CENTER_VERTICAL
                satir.setPadding(0, dp(3), 0, dp(3))
                val no = TextView(this).apply {
                    text = "${i + 1}"
                    gravity = android.view.Gravity.CENTER
                    textSize = 13f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@KartActivity, R.color.patlican))
                    setBackgroundResource(R.drawable.bg_yuvarlak)
                    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this@KartActivity, R.color.lime))
                }
                satir.addView(no, LinearLayout.LayoutParams(dp(28), dp(28)))
                val yazi = TextView(this).apply {
                    text = adim
                    textSize = 15f
                    setTextColor(ContextCompat.getColor(this@KartActivity, R.color.patlican))
                    setPadding(dp(10), 0, 0, 0)
                }
                satir.addView(yazi, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                alan.addView(satir)
            }
        }
        alan.addView(baslik("Örnek cevap", R.color.lime_koyu))
        alan.addView(kutu(ornek ?: metin, R.color.lime_acik, R.color.patlican))
        if (!kacin.isNullOrBlank()) {
            alan.addView(baslik("Bundan kaçın", R.color.durum_bilmiyorum))
            alan.addView(kutu(kacin, R.color.erik_acik, R.color.erik))
        }
        alan.visibility = View.VISIBLE
    }

    // Tur bitince kısa bir özet göster.
    // baştanDonebilir: favori sorularda kartlar karıştırılıp yeniden başlatılabilir.
    private fun bitir(bastanDonebilir: Boolean) {
        val mesaj = "Biliyorum: ${sonuclar[KartDurumu.BILIYORUM]}\n" +
                "Emin değilim: ${sonuclar[KartDurumu.EMIN_DEGILIM]}\n" +
                "Bilmiyorum: ${sonuclar[KartDurumu.BILMIYORUM]}\n\n" +
                "Bilmediklerin yarın, emin olmadıkların 3 gün sonra, bildiklerin 7 gün sonra " +
                "Kartlar ekranındaki \"Bugünkü tekrar\" bölümünde yeniden karşına çıkacak."
        val pencere = MaterialAlertDialogBuilder(this)
            .setTitle("Tur bitti")
            .setMessage(mesaj)
            .setCancelable(false)
        if (!bastanDonebilir) {
            pencere.setPositiveButton("Tamam") { _, _ -> finish() }
        } else {
            // Favorilerde asıl düğme "tekrar çöz": aynı sorular karıştırılıp baştan gelir
            pencere.setNegativeButton("Kapat") { _, _ -> finish() }
            pencere.setPositiveButton("Soruları tekrar çöz") { _, _ ->
                sorular.shuffle()
                sira = 0
                sonuclar.fill(0)
                kartiGoster?.invoke()
            }
        }
        pencere.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("sira", sira)
        super.onSaveInstanceState(outState)
    }
}
