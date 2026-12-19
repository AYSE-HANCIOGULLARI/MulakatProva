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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// Üyelik ekranı (DEMO): deneme durumu, Premium'a dahil olanlar ve fiyatlar.
// Duruma göre düğmeler değişir: denemeyi başlat, iptal et ya da Premium'u satın al.
class UyelikActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_uyelik)
        kenarlariAyarla(findViewById(R.id.main))
        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }

        val liste = findViewById<LinearLayout>(R.id.dahilListesi)
        listOf(
            Triple(R.drawable.ic_kartlar, "Soru kartları", "Her zaman ücretsiz"),
            Triple(R.drawable.ic_prova, "Kameralı prova ve puan", "Premium"),
            Triple(R.drawable.ic_mesaj, "Ayşe ile sesli mülakat", "Premium"),
            Triple(R.drawable.ic_ampul, "Yapay zekâ geri bildirimi ve örnek cevaplar", "Premium"),
            Triple(R.drawable.ic_kalem, "CV oluşturma (PDF)", "Premium'a dahil ya da tek başına ${Erisim.CV_FIYAT}")
        ).forEach { (ikon, baslik, alt) ->
            val satir = layoutInflater.inflate(R.layout.item_bilgi, liste, false)
            satir.findViewById<ImageView>(R.id.imgBilgi).setImageResource(ikon)
            satir.findViewById<TextView>(R.id.txtBilgiBaslik).text = baslik
            satir.findViewById<TextView>(R.id.txtBilgiAlt).text = alt
            liste.addView(satir)
        }

        // Sunum için: 7 gün geçmiş gibi göster ya da sıfırla
        findViewById<View>(R.id.btnDemoBitir).setOnClickListener {
            if (Erisim.durum(this) != Erisim.Durum.DENEMEDE) {
                Toast.makeText(this, "Önce denemeyi başlat.", Toast.LENGTH_SHORT).show()
            } else {
                Tercihler.denemeyiBaslat(this, System.currentTimeMillis() - (Erisim.DENEME_GUN + 1) * 24L * 60 * 60 * 1000)
                Toast.makeText(this, "Deneme bitmiş gibi gösteriliyor.", Toast.LENGTH_SHORT).show()
                goster()
            }
        }
        findViewById<View>(R.id.btnDemoSifirla).setOnClickListener {
            Tercihler.uyeligiSifirla(this)
            goster()
        }
        // Testlerde işaretlenen kartlar, bugünkü hedef ve seri sıfırlanır; sunuma temiz başlanır
        findViewById<View>(R.id.btnDemoKartSifirla).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Kartlar sıfırlansın mı?")
                .setMessage("Tüm kartlar \"görülmedi\" olur, bugünkü hedef ve seri 0'dan başlar. Favoriler ve provalar silinmez.")
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Sıfırla") { _, _ ->
                    lifecycleScope.launch {
                        MulakatDatabase.getir(this@UyelikActivity).soruDao().ilerlemeyiSifirla()
                        Tercihler.calismaGecmisiniSil(this@UyelikActivity)
                        Toast.makeText(this@UyelikActivity, "Kartlar ve bugünkü hedef sıfırlandı", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }
    }

    // Ödeme ekranından dönünce durum yenilenir
    override fun onResume() {
        super.onResume()
        goster()
    }

    private fun goster() {
        val txtDurum = findViewById<TextView>(R.id.txtUyelikDurum)
        val txtAciklama = findViewById<TextView>(R.id.txtUyelikAciklama)
        val btnAna = findViewById<Button>(R.id.btnUyelikAna)
        val btnIkinci = findViewById<Button>(R.id.btnUyelikIkinci)
        btnAna.visibility = View.VISIBLE
        btnIkinci.visibility = View.VISIBLE

        when (Erisim.durum(this)) {
            Erisim.Durum.BASLAMADI -> {
                txtDurum.text = "${Erisim.DENEME_GUN} gün ücretsiz dene"
                txtAciklama.text = "Deneme boyunca Premium'un tamamı açık. ${Erisim.DENEME_GUN} gün içinde iptal edersen " +
                        "ücret alınmaz; iptal etmezsen deneme sonunda ${Erisim.PREMIUM_FIYAT} çekilir."
                btnAna.text = "Denemeyi başlat"
                btnAna.setOnClickListener { denemeOnayi() }
                btnIkinci.text = "Denemesiz satın al · ${Erisim.PREMIUM_FIYAT}"
                btnIkinci.setOnClickListener { odemeyeGit(OdemeActivity.MOD_PREMIUM) }
            }
            Erisim.Durum.DENEMEDE -> {
                txtDurum.text = "Deneme: ${Erisim.denemeKalanGun(this)} gün kaldı"
                txtAciklama.text = "Deneme bitmeden iptal edersen kartından ücret çekilmez. " +
                        "İptal etmezsen deneme sonunda ${Erisim.PREMIUM_FIYAT} çekilir ve Premium devam eder."
                btnAna.text = "Hemen Premium'a geç · ${Erisim.PREMIUM_FIYAT}"
                btnAna.setOnClickListener { odemeyeGit(OdemeActivity.MOD_PREMIUM) }
                btnIkinci.text = "Denemeyi iptal et"
                btnIkinci.setOnClickListener { iptalOnayi() }
            }
            Erisim.Durum.IPTAL -> {
                txtDurum.text = "Ücretsiz sürüm"
                txtAciklama.text = "Soru kartları ücretsiz. Prova, sesli mülakat ve yapay zekâ için Premium gerekir."
                btnAna.text = "Premium'u satın al · ${Erisim.PREMIUM_FIYAT}"
                btnAna.setOnClickListener { odemeyeGit(OdemeActivity.MOD_PREMIUM) }
                btnIkinci.visibility = View.GONE
            }
            Erisim.Durum.PREMIUM -> {
                txtDurum.text = "Premium üyesin"
                txtAciklama.text = "Bütün özellikler açık. İyi çalışmalar!"
                btnAna.visibility = View.GONE
                btnIkinci.visibility = View.GONE
            }
        }
    }

    private fun denemeOnayi() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Deneme sürümünü kabul ediyor musun?")
            .setMessage(
                "${Erisim.DENEME_GUN} gün boyunca Premium ücretsiz.\n\n" +
                        "Kart bilgini gireceksin ama bugün ücret çekilmez. ${Erisim.DENEME_GUN} gün içinde iptal edersen " +
                        "hiç ücret alınmaz; iptal etmezsen deneme sonunda ${Erisim.PREMIUM_FIYAT} çekilir.\n\n" +
                        "Demo: gerçek ödeme alınmaz."
            )
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Kabul ediyorum") { _, _ -> odemeyeGit(OdemeActivity.MOD_DENEME) }
            .show()
    }

    private fun iptalOnayi() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Deneme iptal edilsin mi?")
            .setMessage("Kartından ücret çekilmeyecek. Soru kartları ücretsiz kalır; prova, sesli mülakat ve yapay zekâ kapanır.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("İptal et") { _, _ ->
                Tercihler.denemeyiIptalEt(this)
                Toast.makeText(this, "Deneme iptal edildi, ücret alınmadı.", Toast.LENGTH_SHORT).show()
                goster()
            }
            .show()
    }

    private fun odemeyeGit(mod: String) {
        val ac = Intent(this, OdemeActivity::class.java)
        ac.putExtra(OdemeActivity.MOD, mod)
        startActivity(ac)
    }
}
