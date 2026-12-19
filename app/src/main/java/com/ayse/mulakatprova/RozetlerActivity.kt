package com.ayse.mulakatprova

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// Rozetler ızgarası: kazanılanlar lime zeminde, kazanılmayanlar kilitli ve soluk.
class RozetlerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rozetler)
        kenarlariAyarla(findViewById(R.id.main))
        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }

        lifecycleScope.launch {
            val rozetler = Rozetler.hesapla(this@RozetlerActivity)
            val kazanilan = rozetler.count { it.kazanildi }
            findViewById<TextView>(R.id.txtRozetOzet).text =
                "${rozetler.size} rozetten $kazanilan tanesini kazandın. Kilitli olanların altında nasıl kazanılacağı yazıyor."

            val izgara = findViewById<GridLayout>(R.id.rozetIzgarasi)
            val bosluk = dp(5)
            // Kazanılanlar önce gösterilir
            rozetler.sortedByDescending { it.kazanildi }.forEach { r ->
                val karo = layoutInflater.inflate(R.layout.item_rozet, izgara, false)
                val ikon = karo.findViewById<ImageView>(R.id.imgRozet)
                karo.findViewById<TextView>(R.id.txtRozetAd).text = r.ad
                karo.findViewById<TextView>(R.id.txtRozetAciklama).text = r.aciklama

                if (r.kazanildi) {
                    karo.backgroundTintList = renk(R.color.lime_acik)
                    ikon.setImageResource(r.ikon)
                    ikon.imageTintList = renk(R.color.patlican)
                } else {
                    karo.backgroundTintList = renk(R.color.beyaz)
                    ikon.setImageResource(R.drawable.ic_kilit)
                    ikon.backgroundTintList = renk(R.color.cizgi)
                    ikon.imageTintList = renk(R.color.gri)
                    karo.alpha = 0.7f
                }

                val parametre = GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
                )
                parametre.width = 0
                parametre.setGravity(Gravity.FILL) // aynı satırdaki karolar eşit yükseklikte
                parametre.setMargins(bosluk, bosluk, bosluk, bosluk)
                karo.layoutParams = parametre
                izgara.addView(karo)
            }
        }
    }

    private fun renk(id: Int) = ColorStateList.valueOf(ContextCompat.getColor(this, id))
}
