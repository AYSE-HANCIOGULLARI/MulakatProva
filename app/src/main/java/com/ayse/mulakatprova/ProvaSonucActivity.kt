package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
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
            goster(prova, dao.cevaplar(id))
        }
    }

    private fun goster(p: ProvaSonucu, cevaplar: List<ProvaCevap>) {
        findViewById<TextView>(R.id.txtPuan).text = "${p.puan}"
        findViewById<TextView>(R.id.txtPuanYorum).text = MulakatAi.puanYorumu(p.puan)
        findViewById<TextView>(R.id.txtProvaTarih).text =
            SimpleDateFormat("d MMMM yyyy, HH:mm", TURKCE).format(Date(p.tarih)) + " · ${p.alan}"

        // Ölçümler (kamera ölçülemediyse "ölçülemedi" yazar)
        fun oran(deger: Int) = if (deger < 0) "Ölçülemedi" else "Yüzde $deger"
        val olcumler = findViewById<LinearLayout>(R.id.olcumler)
        listOf(
            Triple(R.drawable.ic_takvim, "Toplam süre", "${p.toplamSure / 60} dk ${p.toplamSure % 60} sn · ${p.soruSayisi} soru"),
            Triple(R.drawable.ic_prova, "Konuşma hızı", "${p.dakikadaKelime} kelime/dk · önerilen 70-150"),
            Triple(R.drawable.ic_mesaj, "Dolgu kelimeler", "${p.dolguSayisi} tane (şey, yani, ııı...) · ${p.kelimeSayisi} kelimede"),
            Triple(R.drawable.ic_arama, "Kameraya bakış", oran(p.kameraOrani)),
            Triple(R.drawable.ic_kisiler, "Gülümseme", oran(p.gulumsemeOrani)),
            Triple(R.drawable.ic_ilerleme, "Baş hareketi", oran(p.hareketOrani) + if (p.hareketOrani >= 0) " · az olması iyi" else "")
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
