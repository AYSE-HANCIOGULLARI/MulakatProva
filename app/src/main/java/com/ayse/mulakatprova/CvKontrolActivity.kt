package com.ayse.mulakatprova

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// ATS kontrolü. PDF'in sayfaları PdfRenderer ile resme çevrilir, resimdeki yazı ML Kit ile okunur;
// yazı bloklarının sayfadaki konumundan tek mi iki sütun mu olduğu bulunur. Sonra CvAnalizi kurallarla kontrol eder.
// Yapay zekâ kullanılmaz, CV telefondan çıkmaz. "Alanlara yerleştir" okunan bilgileri CV sihirbazına aktarır.
class CvKontrolActivity : AppCompatActivity() {

    private lateinit var icerik: LinearLayout
    private var okunanMetin = ""
    private var ilkSayfa: Bitmap? = null

    private val pdfSec = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pdfOku(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cv_kontrol)
        kenarlariAyarla(findViewById(R.id.main))
        icerik = findViewById(R.id.icerik)
        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }
        secenekleriGoster()
    }

    private fun secenekleriGoster() {
        icerik.removeAllViews()
        CvArayuz.baslik(this, icerik, "ATS kontrolü", "CV'ni yükle; şirketlerin aday takip sistemlerinin (ATS) onu okuyup okuyamadığına bakalım.")
        val kart = CvArayuz.kart(this, icerik, 18)
        CvArayuz.satir(this, kart, R.drawable.ic_belge, "PDF seç", "İlk 3 sayfa okunur") { pdfSec.launch(arrayOf("application/pdf")) }
        CvArayuz.satir(this, kart, R.drawable.ic_metin, "Metni yapıştır", "Dosyan yoksa CV'nin metnini kopyala, buraya yapıştır") {
            metinPenceresi("CV metni", "") { metin -> if (metin.isNotBlank()) { okunanMetin = metin; ilkSayfa = null; sonucuGoster("Yapıştırılan metin", null) } }
        }
        CvArayuz.not(this, icerik, "Kontrol ücretsizdir ve yapay zekâ kullanmaz: metnin okunabilirliğine, sütun düzenine, iletişim " +
                "bilgisine, bölüm başlıklarına, tarih biçimine ve anahtar kelimelere bakarız. CV'n telefondan çıkmaz.")
    }

    private fun metinPenceresi(baslik: String, deger: String, tamam: (String) -> Unit) {
        val govde = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        var yazi = deger
        CvArayuz.alan(this, govde, baslik, deger, satir = 8) { yazi = it }
        MaterialAlertDialogBuilder(this).setTitle(baslik).setView(ScrollView(this).apply { addView(govde) })
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Tamam") { _, _ -> tamam(yazi.trim()) }
            .show()
    }

    // ---------------------------------------------------------------- PDF okuma (görüntü işleme)

    private fun pdfOku(uri: Uri) {
        val ilerleme = findViewById<View>(R.id.ilerleme)
        ilerleme.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val sayfalar = withContext(Dispatchers.IO) { sayfaResimleri(uri) }
                if (sayfalar.isEmpty()) { mesaj("PDF açılamadı"); return@launch }
                val okuyucu = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                val sonuclar = sayfalar.map { metniOku(okuyucu, it) }
                okuyucu.close()
                okunanMetin = sonuclar.joinToString("\n\n") { it.text }
                ilkSayfa = sayfalar.first()
                val ikiSutun = sonuclar.zip(sayfalar).any { (s, b) -> ikiSutunMu(s, b.width) }
                sonucuGoster("${dosyaAdi(uri)} · ${sayfalar.size} sayfa", ikiSutun)
            } catch (e: Exception) {
                mesaj("PDF okunamadı: ${e.message}")
            } finally {
                ilerleme.visibility = View.GONE
            }
        }
    }

    private fun sayfaResimleri(uri: Uri): List<Bitmap> {
        val dosya = contentResolver.openFileDescriptor(uri, "r") ?: return emptyList()
        val sonuc = mutableListOf<Bitmap>()
        val pdf = PdfRenderer(dosya)  // PdfRenderer dosyayı sahiplenir, kapanınca dosyayı da kapatır
        try {
            for (i in 0 until minOf(pdf.pageCount, 3)) {
                val sayfa = pdf.openPage(i)
                val bitmap = Bitmap.createBitmap(sayfa.width * 2, sayfa.height * 2, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)  // PDF zemini şeffaf olabilir; OCR için beyaz zemin
                sayfa.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                sayfa.close()
                sonuc += bitmap
            }
        } finally {
            pdf.close()
        }
        return sonuc
    }

    private suspend fun metniOku(okuyucu: TextRecognizer, resim: Bitmap): Text =
        suspendCancellableCoroutine { devam ->
            okuyucu.process(InputImage.fromBitmap(resim, 0))
                .addOnSuccessListener { devam.resume(it) }
                .addOnFailureListener { devam.resumeWithException(it) }
        }

    // Sütun tespiti: ML Kit her yazı bloğunun sayfadaki kutusunu verir. En az 3 kelimelik bloklardan
    // en az üçü sayfanın sol yarısında, en az üçü sağ yarısında duruyorsa sayfa iki sütunlu sayılır.
    // (Sağa yaslanmış tarihler gibi kısa bloklar 3 kelime şartıyla dışarıda kalır.)
    private fun ikiSutunMu(sonuc: Text, genislik: Int): Boolean {
        val bloklar = sonuc.textBlocks.filter { b -> b.boundingBox != null && b.text.split(Regex("\\s+")).size >= 3 }
        val sol = bloklar.count { it.boundingBox!!.right < genislik * 0.55 }
        val sag = bloklar.count { it.boundingBox!!.left > genislik * 0.45 }
        return sol >= 3 && sag >= 3
    }

    private fun dosyaAdi(uri: Uri): String =
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "CV.pdf"

    // ---------------------------------------------------------------- sonuç

    private fun sonucuGoster(kaynak: String, ikiSutun: Boolean?) {
        val s = CvAnalizi.analiz(okunanMetin, Tercihler.alan(this) ?: "", ikiSutun = ikiSutun)
        icerik.removeAllViews()
        CvArayuz.baslik(this, icerik, "ATS kontrolü", kaynak)
        ilkSayfa?.let { resim ->
            val kart = CvArayuz.kart(this, icerik, 14)
            kart.addView(ImageView(this).apply {
                setImageBitmap(resim); adjustViewBounds = true; maxHeight = dp(260); contentDescription = "CV'nin ilk sayfası"
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(10); bottomMargin = dp(10)
            })
        }
        val tamam = s.kontroller.count { it.tamam }
        CvArayuz.serit(this, icerik, "$tamam / ${s.kontroller.size} kontrol tamam · ${s.kelimeSayisi} kelime okundu")
        val kart = CvArayuz.kart(this, icerik, 12)
        s.kontroller.forEach { k ->
            CvArayuz.satir(this, kart, if (k.tamam) R.drawable.ic_tik else R.drawable.ic_uyari, k.baslik, k.aciklama, null,
                ikonRenk = if (k.tamam) R.color.durum_biliyorum else R.color.durum_bilmiyorum, tikla = null)
        }
        CvArayuz.altBaslik(this, icerik, "Anahtar kelimeler (alanına göre)")
        if (s.bulunanKelimeler.isNotEmpty()) CvArayuz.not(this, icerik, "Var: " + s.bulunanKelimeler.joinToString(", "))
        if (s.eksikKelimeler.isNotEmpty()) CvArayuz.not(this, icerik, "Eksik: " + s.eksikKelimeler.joinToString(", ") +
                ". Gerçekten biliyorsan CV'ne ekle.")
        CvArayuz.not(this, icerik, "\"Geçer\" ya da \"garanti\" demeyiz; şirketlerin ATS programları farklıdır. Biçimin okunabilirliğine ve içeriğin eksiklerine bakarız.")
        CvArayuz.ekleDugmesi(this, icerik, "Alanlara yerleştir") { alanlaraYerlestir() }
        CvArayuz.ekleDugmesi(this, icerik, "Başka bir CV kontrol et") { okunanMetin = ""; ilkSayfa = null; secenekleriGoster() }
        findViewById<NestedScrollView>(R.id.kaydirma).scrollTo(0, 0)
    }

    // Okunan metinden iletişim bilgileri, okul ve beceriler bulunup CV sihirbazına aktarılır (boş alanlar doldurulur)
    private fun alanlaraYerlestir() {
        val v = CvVerisi.yukle(this)
        val satirlar = okunanMetin.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (v.ad.isBlank()) satirlar.firstOrNull { s -> s.split(" ").size in 2..4 && s.all { it.isLetter() || it == ' ' } }?.let { v.ad = it }
        if (v.eposta.isBlank()) Regex("[\\w.+-]+@[\\w-]+\\.[\\w.]+").find(okunanMetin)?.let { v.eposta = it.value }
        if (v.telefon.isBlank()) Regex("(\\+?90)?\\s*0?\\s*5\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{2}[\\s-]?\\d{2}").find(okunanMetin)?.let { v.telefon = it.value.trim() }
        if (v.linkedin.isBlank()) Regex("linkedin\\.com/\\S+", RegexOption.IGNORE_CASE).find(okunanMetin)?.let { v.linkedin = it.value }
        if (v.portfolyo.isBlank()) Regex("github\\.com/\\S+", RegexOption.IGNORE_CASE).find(okunanMetin)?.let { v.portfolyo = it.value }
        if (v.okullar.isEmpty()) satirlar.firstOrNull { it.contains("Üniversite", true) || it.contains("Universite", true) }?.let {
            v.okullar += Okul(it, "", "Lisans", "", "")
        }
        CvAnalizi.alanKelimeleri(Tercihler.alan(this)).filter { okunanMetin.contains(it, true) && it !in v.beceriler }.forEach { v.beceriler += it }
        CvVerisi.kaydet(this, v)
        startActivity(Intent(this, CvOlusturActivity::class.java).putExtra(CvOlusturActivity.ESKI_CVDEN, true))
    }

    private fun mesaj(metin: String) = Toast.makeText(this, metin, Toast.LENGTH_SHORT).show()
}
