package com.ayse.mulakatprova

import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// 1 dakikalık nefes egzersizi (4 saniye al, 4 saniye tut, 6 saniye ver).
// Daire büyürken nefes alınır, dururken tutulur, küçülürken verilir.
class NefesActivity : AppCompatActivity() {

    companion object {
        private const val AL = 4000L
        private const val TUT = 4000L
        private const val VER = 6000L
        private const val TOPLAM = 60_000L
        private const val BUYUK = 1f
        private const val KUCUK = 0.55f
    }

    private lateinit var daire: View
    private lateinit var txtYonerge: TextView
    private lateinit var txtSure: TextView
    private lateinit var btn: Button
    private val zamanlayici = Handler(Looper.getMainLooper())
    private var sayac: CountDownTimer? = null
    private var calisiyor = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nefes)
        kenarlariAyarla(findViewById(R.id.main), koyu = true)

        daire = findViewById(R.id.nefesDaire)
        txtYonerge = findViewById(R.id.txtNefesYonerge)
        txtSure = findViewById(R.id.txtNefesSure)
        btn = findViewById(R.id.btnNefes)
        findViewById<View>(R.id.btnKapat).setOnClickListener { finish() }
        btn.setOnClickListener { if (calisiyor) durdur("Hazır mısın?") else basla() }
    }

    private fun basla() {
        calisiyor = true
        btn.text = "Durdur"
        sayac = object : CountDownTimer(TOPLAM, 1000) {
            override fun onTick(kalan: Long) {
                val sn = ((kalan + 999) / 1000).toInt()
                txtSure.text = "%d:%02d".format(sn / 60, sn % 60)
            }

            override fun onFinish() {
                txtSure.text = "0:00"
                durdur("Hazırsın")
            }
        }.start()
        nefesAl()
    }

    private fun nefesAl() {
        if (!calisiyor) return
        txtYonerge.text = "Nefes al"
        daire.animate().scaleX(BUYUK).scaleY(BUYUK).setDuration(AL).start()
        zamanlayici.postDelayed({ tut() }, AL)
    }

    private fun tut() {
        if (!calisiyor) return
        txtYonerge.text = "Tut"
        zamanlayici.postDelayed({ ver() }, TUT)
    }

    private fun ver() {
        if (!calisiyor) return
        txtYonerge.text = "Yavaşça ver"
        daire.animate().scaleX(KUCUK).scaleY(KUCUK).setDuration(VER).start()
        zamanlayici.postDelayed({ nefesAl() }, VER)
    }

    private fun durdur(yazi: String) {
        calisiyor = false
        zamanlayici.removeCallbacksAndMessages(null)
        sayac?.cancel()
        daire.animate().cancel()
        daire.animate().scaleX(KUCUK).scaleY(KUCUK).setDuration(400).start()
        txtYonerge.text = yazi
        btn.text = if (yazi == "Hazırsın") "Bir dakika daha" else "Başla"
        if (yazi != "Hazırsın") txtSure.text = "1:00"
    }

    override fun onDestroy() {
        super.onDestroy()
        zamanlayici.removeCallbacksAndMessages(null)
        sayac?.cancel()
    }
}
