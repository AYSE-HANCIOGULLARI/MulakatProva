package com.ayse.mulakatprova

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// CV sihirbazı: 6 adımda bilgiler toplanır, son kontrolde özetlenir, istenirse yapay zekâ özeti ve maddeleri yazar,
// sonra CV önizlenip PDF ya da PNG olarak kaydedilir. Her adım CvArayuz'daki parçalarla kodda kurulur.
// Kaydetme hocanın QRCreateActivity'deki yöntemiyle yapılır: CreateDocument -> uri -> openOutputStream.
class CvOlusturActivity : AppCompatActivity() {

    private lateinit var veri: CvVerisi
    private lateinit var icerik: LinearLayout
    private var adim = 0
    private var onizlemeResmi: Bitmap? = null

    private val pngKaydet = registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val bitmap = onizlemeResmi
        if (uri != null && bitmap != null) {
            try {
                val kaydedildi = contentResolver.openOutputStream(uri)?.use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                } ?: false
                mesaj(if (kaydedildi) "CV resmi kaydedildi" else "Dosya kaydedilemedi")
            } catch (e: Exception) {
                mesaj("Kaydetme sırasında hata oluştu")
            }
        }
    }

    private val pdfKaydet = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            try {
                contentResolver.openOutputStream(uri)?.use { CvCizici.pdfYaz(veri.cvBilgi(), it) }
                mesaj("CV PDF olarak kaydedildi")
            } catch (e: Exception) {
                mesaj("Kaydetme sırasında hata oluştu")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cv_olustur)
        kenarlariAyarla(findViewById(R.id.main))
        veri = CvVerisi.yukle(this)
        icerik = findViewById(R.id.adimIcerik)
        adim = savedInstanceState?.getInt("adim") ?: 0

        val cubuk = findViewById<LinearLayout>(R.id.adimCubugu)
        repeat(ADIM_SAYISI) { i ->
            cubuk.addView(View(this).apply { setBackgroundResource(R.drawable.bg_adim_cubugu) },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply { if (i > 0) marginStart = dp(6) })
        }

        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }
        findViewById<View>(R.id.btnAdimGeri).setOnClickListener { geri() }
        findViewById<View>(R.id.btnAdimIleri).setOnClickListener { ileri() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = geri()
        })
        adimiGoster()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("adim", adim)
        super.onSaveInstanceState(outState)
    }

    override fun onPause() {
        super.onPause()
        CvVerisi.kaydet(this, veri)
    }

    override fun onResume() {
        super.onResume()
        if (adim == ONIZLEME) adimiGoster()  // ödeme ekranından dönünce erişim yazısı güncellenir
    }

    private fun geri() {
        if (adim == 0) finish() else { adim--; adimiGoster() }
    }

    private fun ileri() {
        if (adim == 0 && veri.ad.isBlank()) { mesaj("Adını yaz"); return }
        when (adim) {
            SON_KONTROL -> yapayZekaIleYaz()
            ONIZLEME -> finish()
            else -> { adim++; adimiGoster() }
        }
    }

    // ---------------------------------------------------------------- adımlar

    private fun adimiGoster() {
        CvVerisi.kaydet(this, veri)
        icerik.removeAllViews()
        findViewById<TextView>(R.id.txtAdim).text = when {
            adim < ADIM_SAYISI -> "Adım ${adim + 1} / $ADIM_SAYISI"
            adim == SON_KONTROL -> "Son kontrol"
            else -> "Önizleme"
        }
        val cubuk = findViewById<LinearLayout>(R.id.adimCubugu)
        for (i in 0 until ADIM_SAYISI) {
            val renk = when { i < adim -> R.color.erik; i == adim -> R.color.lime; else -> R.color.cizgi }
            cubuk.getChildAt(i).backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, renk))
        }
        findViewById<MaterialButton>(R.id.btnAdimIleri).text = when (adim) {
            ADIM_SAYISI - 1 -> "Son kontrole geç"
            SON_KONTROL -> "CV'mi yaz"
            ONIZLEME -> "Bitir"
            else -> "Devam"
        }
        findViewById<TextView>(R.id.txtAltNot).text =
            if (adim == SON_KONTROL) "İnternet yoksa CV uygulamanın kendi kurallarıyla düzenlenir."
            else "Telefonuna kaydediliyor; yarıda bırakabilirsin."
        when (adim) {
            0 -> kisisel(); 1 -> hedef(); 2 -> deneyimler(); 3 -> egitim(); 4 -> beceriler(); 5 -> ekBilgiler()
            SON_KONTROL -> sonKontrol(); else -> onizleme()
        }
        findViewById<NestedScrollView>(R.id.kaydirma).scrollTo(0, 0)
    }

    private fun kisisel() {
        CvArayuz.baslik(this, icerik, "Kişisel bilgiler", "Bu sayfadakiler telefonunda kalır, yapay zekâya gitmez.")
        if (intent.getBooleanExtra(ESKI_CVDEN, false)) CvArayuz.serit(this, icerik, "Eski CV'nden dolduruldu · kontrol et")
        val metin = InputType.TYPE_CLASS_TEXT
        CvArayuz.alan(this, icerik, "Ad soyad", veri.ad, tur = metin or InputType.TYPE_TEXT_FLAG_CAP_WORDS) { veri.ad = it }
        CvArayuz.alan(this, icerik, "Telefon", veri.telefon, tur = InputType.TYPE_CLASS_PHONE) { veri.telefon = it }
        CvArayuz.alan(this, icerik, "E-posta", veri.eposta, tur = metin or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS) { veri.eposta = it }
        CvArayuz.alan(this, icerik, "Şehir", veri.sehir, "İl / ilçe, örneğin İstanbul / Kadıköy",
            metin or InputType.TYPE_TEXT_FLAG_CAP_WORDS) { veri.sehir = it }
        CvArayuz.alan(this, icerik, "LinkedIn", veri.linkedin, "İsteğe bağlı", metin or InputType.TYPE_TEXT_VARIATION_URI) { veri.linkedin = it }
        CvArayuz.alan(this, icerik, "GitHub ya da portfolyo", veri.portfolyo, "İsteğe bağlı",
            metin or InputType.TYPE_TEXT_VARIATION_URI) { veri.portfolyo = it }
        CvArayuz.not(this, icerik, "Fotoğraf, doğum tarihi ve TC kimlik numarası eklenmez; ATS için gerekmez ve ayrımcılığa yol açabilir.")
    }

    private fun hedef() {
        CvArayuz.baslik(this, icerik, "Hedefin", "CV bu işe göre yazılır. Belirli bir ilana göre kontrolü CV hazır olunca yapabilirsin.")
        val alan = CvArayuz.alan(this, icerik, "Hedef pozisyon", veri.hedef, "CV'nin başında unvan olarak görünür") { veri.hedef = it }
        val oneriler = HEDEF_ONERILERI[Tercihler.alan(this)] ?: HEDEF_ONERILERI.values.first()
        CvArayuz.haplar(this, icerik, oneriler, emptyList(), tekli = false) { s, secildi ->
            if (secildi) alan.setText(s)
        }
        CvArayuz.altBaslik(this, icerik, "Şu an")
        CvArayuz.haplar(this, icerik, listOf("Öğrenciyim", "Çalışmıyorum", "Çalışıyorum"), listOf(veri.durum), tekli = true) { s, secildi ->
            if (secildi) veri.durum = s
        }
        CvArayuz.altBaslik(this, icerik, "Ne zaman başlayabilirsin?")
        CvArayuz.haplar(this, icerik, listOf("Hemen", "2 hafta içinde", "1 ay içinde", "Mezun olunca"), listOf(veri.baslama), tekli = true) { s, secildi ->
            if (secildi) veri.baslama = s
        }
    }

    private fun deneyimler() {
        CvArayuz.baslik(this, icerik, "Deneyim ve projeler", "Staj, yarı zamanlı iş, gönüllülük ve okul projeleri. Yeniden eskiye sırala.")
        fun liste(baslik: String, kayitlar: MutableList<Deneyim>, ekle: String, kurumEtiketi: String) {
            CvArayuz.altBaslik(this, icerik, baslik)
            if (kayitlar.isNotEmpty()) {
                val kart = CvArayuz.kart(this, icerik, 8)
                kayitlar.forEachIndexed { i, d ->
                    CvArayuz.satir(this, kart, R.drawable.ic_canta, d.baslik.ifBlank { "Başlıksız" },
                        listOf(d.kurum, d.tarih).filter { it.isNotBlank() }.joinToString(" · ")) { deneyimFormu(kayitlar, i, kurumEtiketi) }
                }
            }
            CvArayuz.ekleDugmesi(this, icerik, ekle) { deneyimFormu(kayitlar, -1, kurumEtiketi) }
        }
        liste("Deneyimler", veri.deneyimler, "Deneyim ekle", "Şirket ya da kurum")
        liste("Projeler", veri.projeler, "Proje ekle", "Kullanılan teknolojiler")
        CvArayuz.not(this, icerik, "Deneyimin yoksa boş bırak; projeler, eğitim ve beceriler öne çıkar. " +
                "\"Yaptıkların\" kısmına kısa notlar yazman yeterli, yapay zekâ maddelere çevirebilir.")
    }

    private fun deneyimFormu(liste: MutableList<Deneyim>, i: Int, kurumEtiketi: String) {
        val d = liste.getOrNull(i) ?: Deneyim("", "", "", "")
        CvArayuz.formPenceresi(this, if (i < 0) "Yeni kayıt" else "Kaydı düzenle", listOf(
            Triple("Görev ya da proje adı", d.baslik, 1), Triple(kurumEtiketi, d.kurum, 1),
            Triple("Tarih (örneğin Tem 2025 - Ağu 2025)", d.tarih, 1), Triple("Yaptıkların (her satıra bir tane)", d.yaptiklari, 4)
        ), silinebilir = i >= 0, kaydet = { y ->
            if (y[0].isBlank()) return@formPenceresi
            val yeni = Deneyim(y[0], y[1], y[2], y[3])
            if (i < 0) liste += yeni else liste[i] = yeni
            adimiGoster()
        }, sil = { liste.removeAt(i); adimiGoster() })
    }

    private fun egitim() {
        CvArayuz.baslik(this, icerik, "Eğitim", "En son okuduğun okul en üstte.")
        if (veri.okullar.isNotEmpty()) {
            val kart = CvArayuz.kart(this, icerik)
            veri.okullar.forEachIndexed { i, o ->
                CvArayuz.satir(this, kart, R.drawable.ic_okul, o.okul.ifBlank { "Okul" },
                    listOf(o.derece, o.tarih, if (o.not.isNotBlank()) "Not ${o.not}" else "").filter { it.isNotBlank() }
                        .joinToString(" · ")) { okulFormu(i) }
            }
        }
        CvArayuz.ekleDugmesi(this, icerik, "Okul ekle") { okulFormu(-1) }
        CvArayuz.not(this, icerik, "Üniversite öğrencisi ya da mezunuysan liseyi yazmana gerek yok. Not ortalaması düşükse boş bırakabilirsin.")
    }

    private fun okulFormu(i: Int) {
        val o = veri.okullar.getOrNull(i) ?: Okul("", "", "Lisans", "", "")
        CvArayuz.formPenceresi(this, if (i < 0) "Okul ekle" else "Okulu düzenle", listOf(
            Triple("Okul", o.okul, 1), Triple("Bölüm", o.bolum, 1), Triple("Derece (Lisans, Ön lisans, Lise)", o.derece, 1),
            Triple("Tarih (örneğin 2022 - devam ediyor)", o.tarih, 1), Triple("Not ortalaması (örneğin 3,20 / 4)", o.not, 1)
        ), silinebilir = i >= 0, kaydet = { y ->
            if (y[0].isBlank()) return@formPenceresi
            val yeni = Okul(y[0], y[1], y[2], y[3], y[4])
            if (i < 0) veri.okullar += yeni else veri.okullar[i] = yeni
            adimiGoster()
        }, sil = { veri.okullar.removeAt(i); adimiGoster() })
    }

    private fun beceriler() {
        CvArayuz.baslik(this, icerik, "Beceriler ve diller", "Alanına göre önerdik; dokunarak ekle ya da çıkar.")
        val alan = Tercihler.alan(this)
        val mesleki = (CvAnalizi.alanKelimeleri(alan).take(10) + veri.beceriler.filter { it !in KISISEL }).distinct()
        CvArayuz.altBaslik(this, icerik, "Mesleki beceriler")
        val degis: (String, Boolean) -> Unit = { s, secildi ->
            if (secildi) { if (s !in veri.beceriler) veri.beceriler.add(s) } else { veri.beceriler.remove(s) }
        }
        CvArayuz.haplar(this, icerik, mesleki, veri.beceriler, tekli = false, degisti = degis)
        CvArayuz.altBaslik(this, icerik, "Kişisel beceriler")
        CvArayuz.haplar(this, icerik, KISISEL, veri.beceriler, tekli = false, degisti = degis)
        var yeni = ""
        val kutu = CvArayuz.alan(this, icerik, "Başka bir beceri yaz", "") { yeni = it }
        CvArayuz.ekleDugmesi(this, icerik, "Beceriyi ekle") {
            if (yeni.isNotBlank() && yeni.trim() !in veri.beceriler) { veri.beceriler += yeni.trim(); kutu.setText(""); adimiGoster() }
        }
        CvArayuz.not(this, icerik, "8-10 beceri yeter. İlandaki kelimelerle yazmak ATS'in seni bulmasını kolaylaştırır.")

        fun seviyeliListe(baslik: String, liste: MutableList<Seviyeli>, seviyeler: List<String>, ekle: String) {
            CvArayuz.altBaslik(this, icerik, baslik)
            if (liste.isNotEmpty()) {
                val kart = CvArayuz.kart(this, icerik, 8)
                liste.forEachIndexed { i, s ->
                    CvArayuz.satir(this, kart, R.drawable.ic_kod, s.ad, s.seviye) { seviyeFormu(liste, i, seviyeler) }
                }
            }
            CvArayuz.ekleDugmesi(this, icerik, ekle) { seviyeFormu(liste, -1, seviyeler) }
        }
        seviyeliListe("Bilgisayar ve programlar", veri.programlar, listOf("Temel", "İyi", "İleri"), "Program ekle")
        seviyeliListe("Diller", veri.diller, listOf("Başlangıç", "Orta", "İleri", "Anadil"), "Dil ekle")
    }

    // Program ya da dil: ad yazılır, seviye haplardan seçilir
    private fun seviyeFormu(liste: MutableList<Seviyeli>, i: Int, seviyeler: List<String>) {
        val eski = liste.getOrNull(i) ?: Seviyeli("", seviyeler[1])
        var ad = eski.ad
        var seviye = eski.seviye
        val govde = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        CvArayuz.alan(this, govde, "Ad (örneğin Excel, İngilizce)", ad) { ad = it }
        CvArayuz.altBaslik(this, govde, "Seviye")
        CvArayuz.haplar(this, govde, seviyeler, listOf(seviye), tekli = true) { s, secildi -> if (secildi) seviye = s }
        val p = MaterialAlertDialogBuilder(this).setTitle(if (i < 0) "Ekle" else "Düzenle").setView(ScrollView(this).apply { addView(govde) })
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Kaydet") { _, _ ->
                if (ad.isBlank()) return@setPositiveButton
                val yeni = Seviyeli(ad.trim(), seviye)
                if (i < 0) liste += yeni else liste[i] = yeni
                adimiGoster()
            }
        if (i >= 0) p.setNeutralButton("Sil") { _, _ -> liste.removeAt(i); adimiGoster() }
        p.show()
    }

    private fun ekBilgiler() {
        CvArayuz.baslik(this, icerik, "Ek bilgiler", "Hepsi isteğe bağlı. Boş bıraktığın bölüm CV'de görünmez.")
        CvArayuz.altBaslik(this, icerik, "Sertifika ve belgeler", "Örneğin kurs sertifikaları, Google Analytics, SQL, Scrum, ehliyet.")
        if (veri.belgeler.isNotEmpty()) {
            val kart = CvArayuz.kart(this, icerik, 8)
            veri.belgeler.forEachIndexed { i, b ->
                CvArayuz.satir(this, kart, R.drawable.ic_artilar, b.ad, listOf(b.kurum, b.yil).filter { it.isNotBlank() }.joinToString(" · ")) {
                    belgeFormu(i)
                }
            }
        }
        CvArayuz.ekleDugmesi(this, icerik, "Belge ekle") { belgeFormu(-1) }
    }

    private fun belgeFormu(i: Int) {
        val b = veri.belgeler.getOrNull(i) ?: Belge("", "", "")
        CvArayuz.formPenceresi(this, if (i < 0) "Belge ekle" else "Belgeyi düzenle", listOf(
            Triple("Belge adı", b.ad, 1), Triple("Veren kurum", b.kurum, 1), Triple("Alış yılı", b.yil, 1)
        ), silinebilir = i >= 0, kaydet = { y ->
            if (y[0].isBlank()) return@formPenceresi
            val yeni = Belge(y[0], y[1], y[2])
            if (i < 0) veri.belgeler += yeni else veri.belgeler[i] = yeni
            adimiGoster()
        }, sil = { veri.belgeler.removeAt(i); adimiGoster() })
    }

    private fun sonKontrol() {
        CvArayuz.baslik(this, icerik, "Son kontrol", "Yazmadan önce bir göz at; dokunarak düzelt.")
        CvArayuz.altBaslik(this, icerik, "Bilgilerin")
        val kart = CvArayuz.kart(this, icerik, 8)
        fun s(ikon: Int, baslik: String, alt: String, tamam: Boolean, git: Int) = CvArayuz.satir(this, kart, ikon, baslik, alt,
            if (tamam) R.drawable.ic_tik else R.drawable.ic_uyari,
            if (tamam) R.color.durum_biliyorum else R.color.durum_bilmiyorum) { adim = git; adimiGoster() }
        val eksikIletisim = listOfNotNull("telefon yok".takeIf { veri.telefon.isBlank() }, "e-posta yok".takeIf { veri.eposta.isBlank() },
            "şehir yok".takeIf { veri.sehir.isBlank() })
        s(R.drawable.ic_kisiler, "Kişisel bilgiler", (listOf(veri.ad) + eksikIletisim).joinToString(" · "), eksikIletisim.size <= 1, 0)
        s(R.drawable.ic_hedef, "Hedefin", listOf(veri.hedef.ifBlank { "hedef yok" }, veri.durum.lowercase(), veri.baslama.lowercase())
            .joinToString(" · "), veri.hedef.isNotBlank(), 1)
        s(R.drawable.ic_canta, "Deneyim ve projeler",
            if (veri.deneyimler.isEmpty() && veri.projeler.isEmpty()) "Deneyim yok; eğitim ve beceriler öne çıkar"
            else "${veri.deneyimler.size} deneyim · ${veri.projeler.size} proje", true, 2)
        s(R.drawable.ic_okul, "Eğitim", veri.okullar.firstOrNull()?.let { "${it.derece} · ${it.okul}" + if (veri.okullar.size > 1) " · +${veri.okullar.size - 1} okul" else "" }
            ?: "Okul eklenmedi", veri.okullar.isNotEmpty(), 3)
        s(R.drawable.ic_metin, "Beceriler ve diller", "${veri.beceriler.size} beceri · ${veri.programlar.size} program · " +
                (veri.diller.joinToString { "${it.ad} (${it.seviye.lowercase()})" }.ifBlank { "dil yok" }), veri.beceriler.size >= 3, 4)
        s(R.drawable.ic_artilar, "Ek bilgiler", "${veri.belgeler.size} belge", true, 5)

        CvArayuz.altBaslik(this, icerik, "CV uzunluğu")
        CvArayuz.haplar(this, icerik, listOf("1 sayfa", "2 sayfa"), listOf("${veri.sayfa} sayfa"), tekli = true) { s, secildi ->
            if (secildi) veri.sayfa = s.first().digitToInt()
        }
        CvArayuz.alan(this, icerik, "Özet", veri.ozet, "Boş bırakırsan yapay zekâ yazar; ya da 2-3 cümleyle kendin yaz.", satir = 3) { veri.ozet = it }
        CvArayuz.ekleDugmesi(this, icerik, "Yapay zekâsız önizle") { adim = ONIZLEME; adimiGoster() }
    }

    private fun onizleme() {
        val b = veri.cvBilgi()
        onizlemeResmi = CvCizici.onizleme(b)
        CvArayuz.baslik(this, icerik, "Önizleme", "Önizleme ücretsiz. Değiştirmek istediğin yer varsa geri dönüp düzelt.")
        val kart = CvArayuz.kart(this, icerik)
        kart.addView(ImageView(this).apply { adjustViewBounds = true; setImageBitmap(onizlemeResmi); contentDescription = "CV önizlemesi" },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10); bottomMargin = dp(10) })
        val sayfa = CvCizici.sayfaSayisi(b)
        CvArayuz.not(this, icerik, when {
            sayfa > veri.sayfa -> "CV $sayfa sayfa tuttu, sen ${veri.sayfa} sayfa seçmiştin; önizlemede ilk sayfa görünüyor. Maddeleri kısaltmayı dene."
            sayfa == 1 -> "CV tek sayfa. Yeni mezun için ideal uzunluk."
            else -> "CV $sayfa sayfa; önizlemede ilk sayfa görünüyor."
        })
        val acik = Erisim.cvAcik(this)
        CvArayuz.ekleDugmesi(this, icerik, "PDF olarak kaydet") { if (erisimVar()) pdfKaydet.launch(dosyaAdi("pdf")) }
        CvArayuz.ekleDugmesi(this, icerik, "Resim (PNG) olarak kaydet") { if (erisimVar()) pngKaydet.launch(dosyaAdi("png")) }
        CvArayuz.not(this, icerik, if (acik) "Kaydetme açık. PDF'teki yazılar seçilebilir metin olduğu için ATS okuyabilir."
            else "Kaydetmek için Premium ya da tek seferlik CV hakkı (${Erisim.CV_FIYAT}) gerekir. Demo: gerçek ödeme alınmaz.")
    }

    // ---------------------------------------------------------------- yapay zekâ

    // Yapay zekâ önce denenir; ulaşılamazsa (internet yok, anahtar yok, servis dolu) CvYazici kendi kurallarıyla
    // özeti yazar ve notları maddelere çevirir. Böylece bağlantı olmasa da CV her durumda düzenlenmiş çıkar.
    private fun yapayZekaIleYaz() {
        if (!YapayZekaAsistan.hazir()) {
            CvYazici.duzenle(veri)
            mesaj("Yapay zekâ anahtarı yok; CV uygulamanın kendi kurallarıyla düzenlendi")
            adim = ONIZLEME; adimiGoster(); return
        }
        CvGizlilik.sor(this) {
            val katman = findViewById<View>(R.id.yaziliyorKatmani)
            katman.visibility = View.VISIBLE
            lifecycleScope.launch {
                // En fazla 25 saniye beklenir; cevap gelmezse kurallarla devam edilir (istek arka planda biter)
                val istek = lifecycleScope.async(Dispatchers.IO) {
                    YapayZekaAsistan.cvYaz(veri.yapayZekaMetni(), veri.deneyimler.size, veri.projeler.size, veri.sayfa)
                }
                val cevap = withTimeoutOrNull(25_000) { istek.await() }
                katman.visibility = View.GONE
                if (cevap == null || !cevabiYerlestir(cevap)) {
                    CvYazici.duzenle(veri)
                    mesaj("Yapay zekâya ulaşılamadı; CV uygulamanın kendi kurallarıyla düzenlendi")
                } else {
                    mesaj("Özet ve maddeler yazıldı; istersen geri dönüp düzenleyebilirsin")
                }
                CvVerisi.kaydet(this@CvOlusturActivity, veri)
                adim = ONIZLEME
                adimiGoster()
            }
        }
    }

    // "OZET: ...", "DENEYIM 2:", "- madde" satırlarını okuyup ilgili kayda yazar
    private fun cevabiYerlestir(cevap: String): Boolean {
        var hedefListe: MutableList<Deneyim>? = null
        var sira = -1
        var ozetBulundu = false   // cevap beklenen biçimde değilse false döner ve kurallarla düzenlenir
        val maddeler = mutableMapOf<Pair<String, Int>, MutableList<String>>()
        cevap.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { satir ->
            val buyuk = satir.uppercase(java.util.Locale.ROOT)
            when {
                buyuk.startsWith("OZET:") || buyuk.startsWith("ÖZET:") -> {
                    veri.ozet = satir.substringAfter(":").trim(); hedefListe = null; ozetBulundu = veri.ozet.isNotBlank()
                }
                Regex("^(DENEYIM|DENEYİM|PROJE) (\\d+):?$").matches(buyuk) -> {
                    val m = Regex("(\\d+)").find(buyuk)!!
                    sira = m.value.toInt() - 1
                    hedefListe = if (buyuk.startsWith("PROJE")) veri.projeler else veri.deneyimler
                }
                satir.startsWith("-") || satir.startsWith("•") -> hedefListe?.let { liste ->
                    val anahtar = (if (liste === veri.projeler) "p" else "d") to sira
                    maddeler.getOrPut(anahtar) { mutableListOf() } += satir.trimStart('-', '•').trim()
                }
            }
        }
        maddeler.forEach { (anahtar, liste) ->
            val hedef = if (anahtar.first == "p") veri.projeler else veri.deneyimler
            hedef.getOrNull(anahtar.second)?.yaptiklari = liste.joinToString("\n")
        }
        return ozetBulundu
    }

    // ---------------------------------------------------------------- kaydetme

    private fun erisimVar(): Boolean {
        if (Erisim.cvAcik(this)) return true
        MaterialAlertDialogBuilder(this)
            .setTitle("CV'yi kaydet")
            .setMessage("Önizleme ücretsiz. PDF ve PNG kaydetmek için tek seferlik ${Erisim.CV_FIYAT} ya da Premium gerekir. (Demo: gerçek ödeme alınmaz.)")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("${Erisim.CV_FIYAT} öde") { _, _ ->
                startActivity(Intent(this, OdemeActivity::class.java).putExtra(OdemeActivity.MOD, OdemeActivity.MOD_CV))
            }
            .show()
        return false
    }

    private fun dosyaAdi(uzanti: String) = "${veri.ad.trim().replace(Regex("\\s+"), "_").ifBlank { "CV" }}_CV.$uzanti"

    private fun mesaj(metin: String) = Toast.makeText(this, metin, Toast.LENGTH_SHORT).show()

    companion object {
        const val ESKI_CVDEN = "eski_cvden"
        private const val ADIM_SAYISI = 6
        private const val SON_KONTROL = 6
        private const val ONIZLEME = 7
        private val KISISEL = listOf("İletişim", "Takım çalışması", "Problem çözme", "Zaman yönetimi", "Analitik düşünme", "Sunum")
        private val HEDEF_ONERILERI = mapOf(
            "Yazılım geliştirme" to listOf("Yazılım geliştirici", "Stajyer yazılım geliştirici", "Mobil uygulama geliştirici", "Backend geliştirici", "Test uzmanı"),
            "Veri analizi" to listOf("Veri analisti", "Stajyer veri analisti", "İş zekâsı uzmanı", "Raporlama uzmanı"),
            "İş analisti / ERP" to listOf("İş analisti", "ERP danışmanı", "SAP danışmanı", "Süreç analisti"),
            "Proje yönetimi" to listOf("Proje asistanı", "Proje koordinatörü", "Ürün yöneticisi asistanı", "Scrum Master")
        )
    }
}
