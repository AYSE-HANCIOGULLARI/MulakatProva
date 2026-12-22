package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date

// Kaydedilmiş bir provanın sonucu: puan, ölçümler, asistanın yorumu ve cevaplar.
class ProvaSonucActivity : AppCompatActivity() {

    companion object {
        const val PROVA_ID = "prova_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prova_sonuc)
        kenarlariAyarla(findViewById(R.id.main))

        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }
        findViewById<View>(R.id.btnYeniProva).setOnClickListener {
            startActivity(Intent(this, ProvaActivity::class.java))
            finish()
        }

        val id = intent.getIntExtra(PROVA_ID, -1)
        lifecycleScope.launch {
            val dao = MulakatDatabase.getir(this@ProvaSonucActivity).provaDao()
            val prova = dao.prova(id)
            if (prova == null) {
                finish()
                return@launch
            }
            val cevaplar = dao.cevaplar(id)
            goster(prova, cevaplar)
            duygulariGoster(prova.id)
            puanDokumuGoster(prova, cevaplar)
            karsilastir(prova, dao.oncekiProva(prova.tarih))
            findViewById<View>(R.id.btnYapayZeka).setOnClickListener { yapayZekaOnayi(prova, cevaplar) }
            findViewById<View>(R.id.btnProvaSil).setOnClickListener { silmeyiSor(prova) }
        }
    }

    private fun silmeyiSor(p: ProvaSonucu) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Prova silinsin mi?")
            .setMessage("Bu prova ve cevapları kalıcı olarak silinecek.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ ->
                lifecycleScope.launch {
                    val dao = MulakatDatabase.getir(this@ProvaSonucActivity).provaDao()
                    dao.cevaplariSil(p.id)
                    dao.provaSil(p.id)
                    Toast.makeText(this@ProvaSonucActivity, "Prova silindi", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .show()
    }

    // Yapay zekâya ilk kez gönderilmeden önce ne gönderileceği söylenir ve onay alınır
    private fun yapayZekaOnayi(p: ProvaSonucu, cevaplar: List<ProvaCevap>) {
        // Yapay zekâ geri bildirimi Premium'a dahil
        if (!Erisim.premiumAcik(this)) {
            startActivity(Intent(this, UyelikActivity::class.java))
            return
        }
        if (Tercihler.yapayZekaOnayli(this)) {
            yapayZekayaSor(p, cevaplar)
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Yapay zekâya gönderilsin mi?")
            .setMessage(
                "Soruların, yazıya dökülmüş cevapların ve ölçüm sayıların Groq yapay zekâ " +
                        "servisine gönderilecek. Kamera görüntün ve ses kaydın gönderilmez.\n\n" +
                        "Bu onayı bir kez veriyorsun."
            )
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Gönder") { _, _ ->
                Tercihler.yapayZekaOnayKaydet(this, true)
                yapayZekayaSor(p, cevaplar)
            }
            .show()
    }

    private fun yapayZekayaSor(p: ProvaSonucu, cevaplar: List<ProvaCevap>) {
        val txt = findViewById<TextView>(R.id.txtYapayZeka)
        val btn = findViewById<Button>(R.id.btnYapayZeka)
        // Cevaplar boş olsa da gönderilir; yapay zekâ o zaman soruların nasıl cevaplanacağını anlatır
        btn.isEnabled = false
        btn.text = "Gönderiliyor…"
        txt.text = "Yapay zekâ cevaplarını okuyor…"
        Toast.makeText(this, "Gönderildi, birkaç saniye sürebilir", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val yanit = YapayZekaAsistan.degerlendir(p, cevaplar)
            txt.text = when {
                yanit != null -> yanit
                !YapayZekaAsistan.hazir() ->
                    "Yapay zekâ anahtarı bu kurulumda tanımlı değil. Yukarıdaki değerlendirme MulakatAi'den geliyor ve internetsiz çalışır."
                else ->
                    "Yapay zekâ şu an yanıt veremedi (internet yok ya da günlük ücretsiz sınır doldu). Biraz sonra tekrar dene; yukarıdaki değerlendirme internetsiz de geçerli."
            }
            btn.isEnabled = true
            btn.text = if (yanit != null) "Tekrar sor" else "Tekrar dene"
        }
    }

    // Puan 100'den başlar; her sorun için düşülen puan satır satır gösterilir
    private fun puanDokumuGoster(p: ProvaSonucu, cevaplar: List<ProvaCevap>) {
        val kap = findViewById<LinearLayout>(R.id.puanDokumu)
        kap.removeAllViews()
        fun satir(sol: String, sag: String, kalin: Boolean = false, renk: Int = R.color.patlican) {
            val s = LinearLayout(this)
            s.orientation = LinearLayout.HORIZONTAL
            s.setPadding(0, dp(4), 0, dp(4))
            val a = TextView(this)
            a.text = sol
            a.textSize = 15f
            a.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.patlican))
            a.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            val b = TextView(this)
            b.text = sag
            b.textSize = 15f
            b.setTextColor(androidx.core.content.ContextCompat.getColor(this, renk))
            if (kalin) {
                a.setTypeface(a.typeface, android.graphics.Typeface.BOLD)
                b.setTypeface(b.typeface, android.graphics.Typeface.BOLD)
            }
            s.addView(a)
            s.addView(b)
            kap.addView(s)
        }
        if (p.puan < 0) {
            satir("Cevapların okunamadı", "puan yok", kalin = true)
            return
        }
        val d = MulakatAi.degerlendir(
            p.kelimeSayisi, p.toplamSure, p.dolguSayisi, p.kameraOrani, p.gulumsemeOrani, p.hareketOrani,
            cevaplar.map { it.kelimeSayisi }
        )
        satir("Başlangıç", "100")
        if (d.kesintiler.isEmpty()) satir("Hiç puan kırılmadı", "0", renk = R.color.lime_koyu)
        d.kesintiler.forEach { (neden, miktar) -> satir(neden, "-$miktar", renk = R.color.durum_bilmiyorum) }
        satir("Sonuç", "${p.puan}", kalin = true, renk = R.color.erik)
    }

    // Önceki provaya göre puan, dolgu kelime ve kameraya bakış farkı
    private fun karsilastir(p: ProvaSonucu, onceki: ProvaSonucu?) {
        val txt = findViewById<TextView>(R.id.txtKarsilastirma)
        if (p.puan < 0) {
            txt.text = "Cevaplar okunamadığı için karşılaştırma yapılmadı."
            return
        }
        if (onceki == null) {
            txt.text = "Bu ilk provan. Bir sonrakinde gelişimini burada göreceksin."
            return
        }
        val satirlar = mutableListOf<String>()
        val fark = p.puan - onceki.puan
        satirlar.add(
            when {
                fark > 0 -> "Önceki provana göre +$fark puan"
                fark < 0 -> "Önceki provana göre $fark puan"
                else -> "Önceki provanla aynı puan"
            }
        )
        val dolgu = onceki.dolguSayisi - p.dolguSayisi
        if (dolgu > 0) satirlar.add("$dolgu daha az dolgu kelime")
        if (dolgu < 0) satirlar.add("${-dolgu} daha fazla dolgu kelime")
        if (p.kameraOrani >= 0 && onceki.kameraOrani >= 0 && p.kameraOrani != onceki.kameraOrani) {
            satirlar.add("Kameraya bakış yüzde ${onceki.kameraOrani} → ${p.kameraOrani}")
        }
        txt.text = satirlar.joinToString("\n")
    }

    // Provada saniyede bir kare duygu modeline verildi; burada en sık görülen duygular çubukla gösterilir.
    // Model Görüntü İşleme dersindeki Duygu Analizi projesinden geliyor; sonuç puanı etkilemez.
    private fun duygulariGoster(provaId: Int) {
        val liste = findViewById<LinearLayout>(R.id.duyguListesi)
        val sayilar = Tercihler.duygular(this, provaId)
        if (sayilar == null || sayilar.sum() == 0) {
            // Sonuç yoksa nedeni gösterilir (model yüklenemedi, yüz görülmedi gibi)
            val neden = Tercihler.duyguSorunu(this, provaId) ?: return
            liste.removeAllViews()
            liste.addView(TextView(this).apply {
                text = "Bu provada duygu analizi yapılamadı.\nNeden: $neden"
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@ProvaSonucActivity, R.color.gri))
            })
            findViewById<View>(R.id.duyguKutusu).visibility = View.VISIBLE
            return
        }
        val toplam = sayilar.sum()
        liste.removeAllViews()
        if (sayilar.size != DuyguAnalizci.DURUMLAR.size) return
        val sirali = sayilar.indices.sortedByDescending { sayilar[it] }
        sirali.forEach { i ->
            val oran = sayilar[i] * 100 / toplam
            val satir = LinearLayout(this)
            satir.orientation = LinearLayout.HORIZONTAL
            satir.gravity = android.view.Gravity.CENTER_VERTICAL
            satir.setPadding(0, dp(5), 0, dp(5))
            val ad = TextView(this)
            ad.text = DuyguAnalizci.DURUMLAR[i]
            ad.textSize = 14f
            ad.setTextColor(ContextCompat.getColor(this, R.color.patlican))
            satir.addView(ad, LinearLayout.LayoutParams(dp(74), LinearLayout.LayoutParams.WRAP_CONTENT))
            val cubuk = com.google.android.material.progressindicator.LinearProgressIndicator(this)
            cubuk.max = 100
            cubuk.progress = oran
            cubuk.trackThickness = dp(10)
            cubuk.trackCornerRadius = dp(5)
            cubuk.setIndicatorColor(ContextCompat.getColor(this, when (i) { DuyguAnalizci.MUTLU -> R.color.lime_koyu; DuyguAnalizci.NOTR -> R.color.toz_mor; else -> R.color.erik }))
            cubuk.trackColor = ContextCompat.getColor(this, R.color.cizgi)
            satir.addView(cubuk, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val yuzde = TextView(this)
            yuzde.text = "%$oran"
            yuzde.textSize = 14f
            yuzde.gravity = android.view.Gravity.END
            yuzde.setTextColor(ContextCompat.getColor(this, R.color.gri))
            satir.addView(yuzde, LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.WRAP_CONTENT))
            liste.addView(satir)
        }
        val gergin = sayilar[DuyguAnalizci.GERGIN] * 100 / toplam
        val yorum = when {
            gergin >= 30 -> "Gergin görünen anlar çok. Cevaptan önce bir nefes almak ve omuzları gevşetmek yardımcı olur."
            sirali.first() == DuyguAnalizci.MUTLU -> "Çoğunlukla rahat ve sıcak görünüyorsun; bu görüşmecide olumlu bir izlenim bırakır."
            else -> "Çoğunlukla sakin ve nötr görünüyorsun. Kendini tanıtırken ve teşekkür ederken gülümsemek sıcaklık katar."
        }
        val not = TextView(this)
        not.text = "$yorum\n\n$toplam kare incelendi (konuşmadığın kısa anlarda). Gülümseme ML Kit ile, gerginlik Görüntü İşleme dersinde eğittiğim " +
                "duygu modeliyle (MobileNetV2, test doğruluğu %65) ölçüldü. Model yanılabilir; sonuç puanı etkilemez."
        not.textSize = 13f
        not.setLineSpacing(dp(2).toFloat(), 1f)
        not.setTextColor(ContextCompat.getColor(this, R.color.gri))
        not.setPadding(0, dp(10), 0, 0)
        liste.addView(not)
        findViewById<View>(R.id.duyguKutusu).visibility = View.VISIBLE
    }

    private fun goster(p: ProvaSonucu, cevaplar: List<ProvaCevap>) {
        findViewById<TextView>(R.id.txtPuan).text = if (p.puan < 0) "–" else "${p.puan}"
        findViewById<TextView>(R.id.txtPuanYorum).text = MulakatAi.puanYorumu(p.puan)
        findViewById<TextView>(R.id.txtProvaTarih).text =
            SimpleDateFormat("d MMMM yyyy, HH:mm", TURKCE).format(Date(p.tarih)) + " · ${p.alan}"

        // Ölçümler (kamera ölçülemediyse "ölçülemedi" yazar)
        fun oran(deger: Int) = if (deger < 0) "Ölçülemedi" else "Yüzde $deger"
        val olcumler = findViewById<LinearLayout>(R.id.olcumler)
        listOf(
            Triple(R.drawable.ic_takvim, "Toplam süre", "${p.toplamSure / 60} dk ${p.toplamSure % 60} sn · ${p.soruSayisi} soru"),
            Triple(R.drawable.ic_prova, "Konuşma hızı", "${p.dakikadaKelime} kelime/dk · " + when {
                p.kelimeSayisi == 0 -> "ölçülemedi"
                p.dakikadaKelime < 70 -> "yavaş"
                p.dakikadaKelime > 150 -> "çok hızlı"
                else -> "iyi"
            } + " (önerilen 70-150)"),
            Triple(R.drawable.ic_mesaj, "Dolgu kelimeler", "${p.dolguSayisi} tane (şey, yani, ııı...) · " + run {
                val o = if (p.kelimeSayisi == 0) -1 else p.dolguSayisi * 100 / p.kelimeSayisi
                when {
                    o < 0 -> "ölçülemedi"
                    o >= 8 -> "çok sık"
                    o >= 4 -> "biraz fazla"
                    else -> "iyi"
                }
            }),
            Triple(R.drawable.ic_arama, "Kameraya bakış", oran(p.kameraOrani) + when {
                p.kameraOrani < 0 -> ""
                p.kameraOrani >= 70 -> " · iyi"
                p.kameraOrani >= 40 -> " · orta (hedef yüzde 70)"
                else -> " · az (hedef yüzde 70)"
            }),
            Triple(R.drawable.ic_kisiler, "Gülümseme", oran(p.gulumsemeOrani) + when {
                p.gulumsemeOrani < 0 -> ""
                p.gulumsemeOrani >= 15 -> " · iyi"
                p.gulumsemeOrani < 5 -> " · az"
                else -> " · normal"
            }),
            Triple(R.drawable.ic_ilerleme, "Baş hareketi", oran(p.hareketOrani) + when {
                p.hareketOrani < 0 -> ""
                p.hareketOrani > 35 -> " · fazla (yüzde 35'in altı iyi)"
                else -> " · sakin"
            })
        ).forEach { (ikon, baslik, alt) ->
            val satir = layoutInflater.inflate(R.layout.item_bilgi, olcumler, false)
            satir.findViewById<ImageView>(R.id.imgBilgi).setImageResource(ikon)
            satir.findViewById<TextView>(R.id.txtBilgiBaslik).text = baslik
            satir.findViewById<TextView>(R.id.txtBilgiAlt).text = alt
            olcumler.addView(satir)
        }

        fun maddeler(yazi: String, bos: String) =
            if (yazi.isBlank()) bos else yazi.lines().joinToString("\n") { "• $it" }
        findViewById<TextView>(R.id.txtGuclu).text = maddeler(p.gucluYonler, "Bir sonraki provada daha fazlasını göreceğiz.")
        findViewById<TextView>(R.id.txtGelistir).text = maddeler(p.gelistirilecekler, "Önemli bir eksik bulunmadı.")

        val liste = findViewById<LinearLayout>(R.id.cevapListesi)
        cevaplar.forEach { c ->
            val satir = layoutInflater.inflate(R.layout.item_cevap, liste, false)
            satir.findViewById<TextView>(R.id.txtCevapKategori).text = c.kategori
            satir.findViewById<TextView>(R.id.txtCevapSoru).text = c.soru
            satir.findViewById<TextView>(R.id.txtCevapMetin).text =
                c.cevap.ifBlank { "Cevap yazıya dökülemedi." }
            satir.findViewById<TextView>(R.id.txtCevapOlcum).text =
                "${c.sure} sn · ${c.kelimeSayisi} kelime · ${c.dolguSayisi} dolgu"
            satir.findViewById<TextView>(R.id.txtCevapYorum).text = c.yorum
            liste.addView(satir)
        }
    }
}
