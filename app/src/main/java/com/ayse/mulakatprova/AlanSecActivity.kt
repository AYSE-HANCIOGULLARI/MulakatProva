package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// İlk açılış, 1. adım: mülakat alanını seç
class AlanSecActivity : AppCompatActivity() {

    private var secilenAlan: String? = null
    private val kartlar = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alan_sec)
        kenarlariAyarla(findViewById(R.id.main))

        // Soru bankası kullanıcı seçim yaparken arka planda yüklensin
        lifecycleScope.launch { MulakatDatabase.bankayiYukle(this@AlanSecActivity) }

        val kutuYazilim = findViewById<LinearLayout>(R.id.kutuYazilim)
        val kutuYonetim = findViewById<LinearLayout>(R.id.kutuYonetim)
        val btnDevam = findViewById<Button>(R.id.btnDevam)

        secilenAlan = savedInstanceState?.getString("alan")

        fun alanKartiEkle(kutu: LinearLayout, alan: String) {
            val kart = layoutInflater.inflate(R.layout.item_alan, kutu, false)
            kart.findViewById<TextView>(R.id.txtAlanAdi).text = alan
            kart.findViewById<TextView>(R.id.txtAlanAciklama).text = Alanlar.alanAciklamalari[alan]
            kart.tag = alan
            kart.isSelected = alan == secilenAlan
            kart.setOnClickListener {
                secilenAlan = alan
                kartlar.forEach { it.isSelected = it.tag == alan }
                btnDevam.isEnabled = true
            }
            kartlar.add(kart)
            kutu.addView(kart)
        }

        Alanlar.bolumAlanlari(Alanlar.YAZILIM).forEach { alanKartiEkle(kutuYazilim, it) }
        Alanlar.bolumAlanlari(Alanlar.YONETIM).forEach { alanKartiEkle(kutuYonetim, it) }
        btnDevam.isEnabled = secilenAlan != null

        btnDevam.setOnClickListener {
            val alan = secilenAlan ?: return@setOnClickListener
            Tercihler.alanKaydet(this, alan)
            val intent = Intent(this, TarihActivity::class.java)
            intent.putExtra(TarihActivity.ILK_KURULUM, true)
            startActivity(intent)
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("alan", secilenAlan)
        super.onSaveInstanceState(outState)
    }
}
