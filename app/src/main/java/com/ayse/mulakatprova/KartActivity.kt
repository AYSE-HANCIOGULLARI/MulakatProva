package com.ayse.mulakatprova

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch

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
    }

    private var sorular = mutableListOf<Soru>()
    private var sira = 0
    private var ipucuAcik = false
    private val sonuclar = IntArray(4) // durumlara göre sayaç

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
        val btnIpucu = findViewById<Button>(R.id.btnIpucu)
        val kilitKutusu = findViewById<View>(R.id.kilitKutusu)
        val txtKilitAciklama = findViewById<TextView>(R.id.txtKilitAciklama)
        val btnSatinAl = findViewById<Button>(R.id.btnSatinAl)
        val dugmeler = findViewById<View>(R.id.dugmeler)
        val btnFavori = findViewById<ImageButton>(R.id.btnFavori)

        txtKonu.text = when {
            tekrarModu -> "Tekrar"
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
                bitir()
                return
            }
            val soru = sorular[sira]
            txtSayac.text = "${sira + 1} / ${sorular.size}"
            ilerleme.setProgressCompat((sira * 100) / sorular.size, true)

            // Deneme bittiyse ve kart ücretsiz sınırın dışındaysa kilit göster
            val acik = tekrarModu || favoriModu || Erisim.kartAcik(this, soru.sira)
            kart.visibility = if (acik) View.VISIBLE else View.GONE
            dugmeler.visibility = if (acik) View.VISIBLE else View.GONE
            kilitKutusu.visibility = if (acik) View.GONE else View.VISIBLE
            if (!acik) {
                txtKilitAciklama.text = "Deneme süren bitti. Her konunun ilk ${Erisim.UCRETSIZ_KART} kartı " +
                        "ücretsiz; geri kalanı için tüm kartları açabilirsin."
                return
            }

            // Kart, sorunun kategorisinin renginde (İK erik, teknik lime, davranışsal limon, vaka toz moru)
            val renk = KATEGORI_RENKLERI[Alanlar.kategoriSirasi(seciliAlan, soru)]
            kart.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, renk.zemin))
            txtSoru.setTextColor(ContextCompat.getColor(this, renk.yazi))
            txtDokun.setTextColor(ContextCompat.getColor(this, renk.altYazi))

            ipucuAcik = false
            txtEtiket.text = "${renk.kisaAd} · ${soru.konu}"
            txtSoru.text = soru.soru
            txtIpucu.text = soru.ipucu
            ipucuKutusu.visibility = View.GONE
            txtDokun.visibility = View.VISIBLE
            btnIpucu.text = "İpucunu göster"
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

        // İpucu: düğmeye ya da karta dokununca açılır / kapanır
        fun ipucuDegistir() {
            ipucuAcik = !ipucuAcik
            ipucuKutusu.visibility = if (ipucuAcik) View.VISIBLE else View.GONE
            txtDokun.visibility = if (ipucuAcik) View.GONE else View.VISIBLE
            btnIpucu.text = if (ipucuAcik) "İpucunu gizle" else "İpucunu göster"
        }
        btnIpucu.setOnClickListener { ipucuDegistir() }
        kart.setOnClickListener { ipucuDegistir() }

        fun isaretle(durum: Int) {
            if (sira >= sorular.size) return
            val guncel = sorular[sira].copy(durum = durum, guncellenme = System.currentTimeMillis())
            sonuclar[durum]++
            lifecycleScope.launch { dao.soruGuncelle(guncel) }
            Tercihler.bugunuCalisildiYap(this)
            sira++
            goster()
        }

        findViewById<View>(R.id.btnBilmiyorum).setOnClickListener { isaretle(KartDurumu.BILMIYORUM) }
        findViewById<View>(R.id.btnEminDegilim).setOnClickListener { isaretle(KartDurumu.EMIN_DEGILIM) }
        findViewById<View>(R.id.btnBiliyorum).setOnClickListener { isaretle(KartDurumu.BILIYORUM) }

        btnSatinAl.text = "Tüm kartları aç · ${Erisim.TUM_KARTLAR_FIYAT}"
        btnSatinAl.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Demo satın alma")
                .setMessage("Bu bir öğrenci projesidir; gerçek ödeme alınmaz. Tüm kartlar açılsın mı?")
                .setPositiveButton("Aç") { _, _ ->
                    Tercihler.tumKartlarKaydet(this)
                    goster()
                }
                .setNegativeButton("Vazgeç", null)
                .show()
        }

        // Kartları veri tabanından yükle
        lifecycleScope.launch {
            sorular = when {
                tekrarModu -> dao.tekrarSorulari(seciliAlan)
                favoriModu -> dao.favoriSorulari(seciliAlan)
                else -> dao.konuSorulari(alan, konu!!)
            }.toMutableList()
            if (sorular.isEmpty()) {
                txtSoru.text = "Bu bölümde kart yok."
                dugmeler.visibility = View.GONE
                btnFavori.visibility = View.GONE
            } else {
                goster()
            }
        }
    }

    // Tur bitince kısa bir özet göster
    private fun bitir() {
        val mesaj = "Biliyorum: ${sonuclar[KartDurumu.BILIYORUM]}\n" +
                "Emin değilim: ${sonuclar[KartDurumu.EMIN_DEGILIM]}\n" +
                "Bilmiyorum: ${sonuclar[KartDurumu.BILMIYORUM]}\n\n" +
                "Emin olmadığın ve bilmediğin kartlar Kartlar ekranındaki tekrara eklendi."
        AlertDialog.Builder(this)
            .setTitle("Tur bitti")
            .setMessage(mesaj)
            .setCancelable(false)
            .setPositiveButton("Tamam") { _, _ -> finish() }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("sira", sira)
        super.onSaveInstanceState(outState)
    }
}
