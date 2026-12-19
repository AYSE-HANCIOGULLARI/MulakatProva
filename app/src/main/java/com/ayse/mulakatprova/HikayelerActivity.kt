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

// STAR hikâye defteri: kayıtlı hikâyeler listelenir, dokununca düzenleme ekranı açılır.
class HikayelerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hikayeler)
        kenarlariAyarla(findViewById(R.id.main))

        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }
        findViewById<View>(R.id.btnHikayeEkle).setOnClickListener {
            startActivity(Intent(this, HikayeActivity::class.java))
        }
    }

    // Düzenleme ekranından dönünce liste yenilenir
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val hikayeler = MulakatDatabase.getir(this@HikayelerActivity).hikayeDao().tumHikayeler()
            val liste = findViewById<LinearLayout>(R.id.hikayeListesi)
            liste.removeAllViews()
            liste.visibility = if (hikayeler.isEmpty()) View.GONE else View.VISIBLE
            findViewById<View>(R.id.txtHikayeYok).visibility = if (hikayeler.isEmpty()) View.VISIBLE else View.GONE

            hikayeler.forEach { h ->
                val satir = layoutInflater.inflate(R.layout.item_bilgi, liste, false)
                satir.findViewById<ImageView>(R.id.imgBilgi).setImageResource(R.drawable.ic_mesaj)
                satir.findViewById<TextView>(R.id.txtBilgiBaslik).text = h.baslik
                satir.findViewById<TextView>(R.id.txtBilgiAlt).text = ozet(h)
                satir.setOnClickListener {
                    val ac = Intent(this@HikayelerActivity, HikayeActivity::class.java)
                    ac.putExtra(HikayeActivity.HIKAYE_ID, h.id)
                    startActivity(ac)
                }
                liste.addView(satir)
            }
        }
    }

    // Listede hikâyenin sonucu kısaca görünür; eksik bölüm varsa o hatırlatılır
    private fun ozet(h: Hikaye): String {
        val eksik = listOf("durum" to h.durum, "görev" to h.gorev, "eylem" to h.eylem, "sonuç" to h.sonuc)
            .filter { it.second.isBlank() }.map { it.first }
        if (eksik.isNotEmpty()) return "Eksik: " + eksik.joinToString(", ")
        return if (h.sonuc.length > 70) h.sonuc.take(70) + "…" else h.sonuc
    }
}
