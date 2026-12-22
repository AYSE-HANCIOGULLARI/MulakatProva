package com.ayse.mulakatprova

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

// DEMO ödeme ekranı. Gerçek ödeme alınmaz; kart bilgisi hiçbir yere gönderilmez ve kaydedilmez.
// Sadece biçim kontrolü yapılır, sonra üyelik durumu güncellenir.
class OdemeActivity : AppCompatActivity() {

    // Son kullanma tarihi yazılırken "/" kendiliğinden eklenir: 1230 yazılınca 12/30 olur
    private fun sktBicimle() {
        edtSkt.addTextChangedListener(object : TextWatcher {
            private var duzenleniyor = false
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (duzenleniyor || s == null) return
                val rakamlar = s.filter { it.isDigit() }.take(4).toString()
                val yeni = if (rakamlar.length > 2) rakamlar.substring(0, 2) + "/" + rakamlar.substring(2) else rakamlar
                if (yeni != s.toString()) {
                    duzenleniyor = true
                    edtSkt.setText(yeni)
                    edtSkt.setSelection(yeni.length)
                    duzenleniyor = false
                }
            }
        })
    }

    companion object {
        const val MOD = "mod"
        const val MOD_DENEME = "deneme"     // bugün 0 TL, deneme başlar
        const val MOD_PREMIUM = "premium"   // 159,99 TL
        const val MOD_CV = "cv"             // 59,99 TL
    }

    private lateinit var edtIsim: EditText
    private lateinit var edtNo: EditText
    private lateinit var edtSkt: EditText
    private lateinit var edtCvv: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_odeme)
        kenarlariAyarla(findViewById(R.id.main))
        findViewById<View>(R.id.btnGeri).setOnClickListener { finish() }

        edtIsim = findViewById(R.id.edtKartIsim)
        edtNo = findViewById(R.id.edtKartNo)
        edtSkt = findViewById(R.id.edtSkt)
        edtCvv = findViewById(R.id.edtCvv)
        sktBicimle()
        val btnOde = findViewById<Button>(R.id.btnOde)

        val mod = intent.getStringExtra(MOD) ?: MOD_PREMIUM
        val (urun, tutar, not) = when (mod) {
            MOD_DENEME -> Triple(
                "Premium · ${Erisim.DENEME_GUN} gün ücretsiz deneme", "Bugün: 0 TL",
                "${Erisim.DENEME_GUN} gün sonra ${Erisim.PREMIUM_FIYAT}. Bu süre içinde iptal edersen ücret alınmaz."
            )
            MOD_CV -> Triple("CV oluşturma (PDF)", Erisim.CV_FIYAT, "Tek seferlik ödeme.")
            else -> Triple("Mülakat Prova Premium", Erisim.PREMIUM_FIYAT, "Tek seferlik ödeme; bütün özellikler açılır.")
        }
        findViewById<TextView>(R.id.txtOdemeUrun).text = urun
        findViewById<TextView>(R.id.txtOdemeTutar).text = tutar
        findViewById<TextView>(R.id.txtOdemeNot).text = not
        btnOde.text = when (mod) {
            MOD_DENEME -> "Denemeyi başlat"
            MOD_CV -> "${Erisim.CV_FIYAT} öde"
            else -> "${Erisim.PREMIUM_FIYAT} öde"
        }

        // Sunumda gerçek kart girmemek için sahte bir test kartı doldurur
        findViewById<View>(R.id.btnDemoKart).setOnClickListener {
            edtIsim.setText("Demo Kullanıcı")
            edtNo.setText("4242424242424242")
            edtSkt.setText("12/30")
            edtCvv.setText("123")
        }

        btnOde.setOnClickListener {
            if (!gecerliMi()) return@setOnClickListener
            btnOde.isEnabled = false
            btnOde.text = "İşleniyor…"
            // Gerçek bir ödeme yok; kısa bir bekleme sonrası sonuç gösterilir
            Handler(Looper.getMainLooper()).postDelayed({ tamamla(mod) }, 1200)
        }
    }

    // Sadece biçim kontrolü: kart bilgisi saklanmaz
    private fun gecerliMi(): Boolean {
        var tamam = true
        if (edtIsim.text.isNullOrBlank()) {
            edtIsim.error = "Kart üzerindeki ismi yaz"; tamam = false
        }
        val no = edtNo.text.toString().filter { it.isDigit() }
        if (no.length != 16) {
            edtNo.error = "Kart numarası 16 haneli olmalı"; tamam = false
        }
        val skt = Regex("^(0[1-9]|1[0-2])/(\\d{2})$").find(edtSkt.text.toString().trim())
        if (skt == null) {
            edtSkt.error = "AA/YY biçiminde yaz"; tamam = false
        } else {
            val ay = skt.groupValues[1].toInt()
            val yil = 2000 + skt.groupValues[2].toInt()
            val simdi = Calendar.getInstance()
            val gecmis = yil < simdi.get(Calendar.YEAR) ||
                    (yil == simdi.get(Calendar.YEAR) && ay < simdi.get(Calendar.MONTH) + 1)
            if (gecmis) {
                edtSkt.error = "Kartın süresi geçmiş"; tamam = false
            }
        }
        if (edtCvv.text.toString().length != 3) {
            edtCvv.error = "3 haneli olmalı"; tamam = false
        }
        return tamam
    }

    private fun tamamla(mod: String) {
        val mesaj = when (mod) {
            MOD_DENEME -> {
                Tercihler.denemeyiBaslat(this)
                "Denemen başladı. ${Erisim.DENEME_GUN} gün boyunca Premium açık; bu sürede iptal edersen ücret alınmaz."
            }
            MOD_CV -> {
                Tercihler.cvKaydet(this)
                "CV PDF hakkın açıldı."
            }
            else -> {
                Tercihler.premiumKaydet(this)
                "Premium açıldı. Bütün özellikler kullanılabilir."
            }
        }
        // Kart bilgileri ekrandan da silinir
        listOf(edtIsim, edtNo, edtSkt, edtCvv).forEach { it.text?.clear() }
        MaterialAlertDialogBuilder(this)
            .setTitle("Tamamlandı (demo)")
            .setMessage("$mesaj\n\nGerçek ödeme alınmadı.")
            .setCancelable(false)
            .setPositiveButton("Tamam") { _, _ -> finish() }
            .show()
    }
}
