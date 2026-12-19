package com.ayse.mulakatprova

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// Bir STAR hikâyesini yazma ya da düzenleme ekranı.
// HIKAYE_ID gelmezse yeni hikâye açılır.
class HikayeActivity : AppCompatActivity() {

    companion object {
        const val HIKAYE_ID = "hikaye_id"
    }

    private var mevcut: Hikaye? = null

    private lateinit var edtBaslik: EditText
    private lateinit var edtDurum: EditText
    private lateinit var edtGorev: EditText
    private lateinit var edtEylem: EditText
    private lateinit var edtSonuc: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hikaye)
        kenarlariAyarla(findViewById(R.id.main))

        edtBaslik = findViewById(R.id.edtBaslik)
        edtDurum = findViewById(R.id.edtDurum)
        edtGorev = findViewById(R.id.edtGorev)
        edtEylem = findViewById(R.id.edtEylem)
        edtSonuc = findViewById(R.id.edtSonuc)
        val btnSil = findViewById<View>(R.id.btnHikayeSil)

        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }
        findViewById<View>(R.id.btnHikayeKaydet).setOnClickListener { kaydet() }
        btnSil.setOnClickListener { silmeyiSor() }

        // Düzenleme: kayıtlı hikâye alanlara yazılır.
        // Ekran dönünce yazılanlar EditText'lerde kendiliğinden korunur, tekrar yüklenmez.
        val id = intent.getIntExtra(HIKAYE_ID, -1)
        if (id != -1) {
            findViewById<TextView>(R.id.txtHikayeUst).text = "Hikâyeyi düzenle"
            btnSil.visibility = View.VISIBLE
            lifecycleScope.launch {
                val h = MulakatDatabase.getir(this@HikayeActivity).hikayeDao().hikaye(id) ?: return@launch
                mevcut = h
                if (savedInstanceState == null) {
                    edtBaslik.setText(h.baslik)
                    edtDurum.setText(h.durum)
                    edtGorev.setText(h.gorev)
                    edtEylem.setText(h.eylem)
                    edtSonuc.setText(h.sonuc)
                }
            }
        }
    }

    private fun kaydet() {
        val baslik = edtBaslik.text.toString().trim()
        if (baslik.isEmpty()) {
            edtBaslik.error = "Hikâyeye kısa bir başlık ver"
            edtBaslik.requestFocus()
            return
        }
        val hikaye = Hikaye(
            id = mevcut?.id ?: 0,
            baslik = baslik,
            durum = edtDurum.text.toString().trim(),
            gorev = edtGorev.text.toString().trim(),
            eylem = edtEylem.text.toString().trim(),
            sonuc = edtSonuc.text.toString().trim(),
            guncellenme = System.currentTimeMillis()
        )
        lifecycleScope.launch {
            MulakatDatabase.getir(this@HikayeActivity).hikayeDao().kaydet(hikaye)
            Toast.makeText(this@HikayeActivity, "Hikâye kaydedildi", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun silmeyiSor() {
        val h = mevcut ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Hikâye silinsin mi?")
            .setMessage("\"${h.baslik}\" kalıcı olarak silinecek.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Sil") { _, _ ->
                lifecycleScope.launch {
                    MulakatDatabase.getir(this@HikayeActivity).hikayeDao().sil(h)
                    finish()
                }
            }
            .show()
    }
}
