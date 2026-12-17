package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

// Açılış ekranı: "Mülakat Prova" yazısını kısa bir süre gösterip ana ekrana geçer.
// (Alan henüz seçilmediyse MainActivity kullanıcıyı alan seçimine yönlendirir.)
class GirisActivity : AppCompatActivity() {

    private val bekleme = Handler(Looper.getMainLooper())
    private val devamEt = Runnable {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_giris)
        kenarlariAyarla(findViewById(R.id.main))
        bekleme.postDelayed(devamEt, 1500)
    }

    // Kullanıcı açılış ekranında geri tuşuna basarsa ana ekran sonradan açılmasın
    override fun onDestroy() {
        bekleme.removeCallbacks(devamEt)
        super.onDestroy()
    }
}
