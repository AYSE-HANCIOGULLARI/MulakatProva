package com.ayse.mulakatprova

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import java.util.Calendar
import java.util.TimeZone

// Mülakat tarihini seçme ya da "henüz belli değil" deme ekranı.
// İlk kurulumda 2. adım olarak, sonra Bugün ve Ajanda ekranlarından açılır.
class TarihActivity : AppCompatActivity() {

    companion object {
        const val ILK_KURULUM = "ilk_kurulum"
    }

    private var secilenTarih: Long? = null
    private var belliDegil = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tarih)
        kenarlariAyarla(findViewById(R.id.main))

        val ilkKurulum = intent.getBooleanExtra(ILK_KURULUM, false)
        val secenekTarih = findViewById<View>(R.id.secenekTarih)
        val secenekBelliDegil = findViewById<View>(R.id.secenekBelliDegil)
        val txtSecilenTarih = findViewById<TextView>(R.id.txtSecilenTarih)
        val btnBasla = findViewById<Button>(R.id.btnBasla)

        findViewById<View>(R.id.txtAdim).visibility = if (ilkKurulum) View.VISIBLE else View.GONE
        btnBasla.text = if (ilkKurulum) "Hazırlığa başla" else "Kaydet"

        fun guncelle() {
            secenekTarih.isSelected = secilenTarih != null
            secenekBelliDegil.isSelected = belliDegil
            txtSecilenTarih.text = secilenTarih?.let { kisaTarih(it) } ?: "Takvimden mülakat gününü işaretle"
            btnBasla.isEnabled = secilenTarih != null || belliDegil
        }

        // Daha önce kaydedilmiş tarih varsa göster
        val kayitli = Tercihler.mulakatTarihi(this)
        if (kayitli != Tercihler.TARIH_YOK) secilenTarih = kayitli
        else if (Tercihler.tarihSoruldu(this)) belliDegil = true
        guncelle()

        secenekTarih.setOnClickListener {
            // Geçmiş günler seçilemesin; bugün seçilebilsin
            val bugun = MaterialDatePicker.todayInUtcMilliseconds()
            val sinirlar = CalendarConstraints.Builder()
                .setStart(bugun)
                .setValidator(DateValidatorPointForward.from(bugun))
                .build()
            // Daha önce seçilen gün takvimde işaretli açılsın
            val onceki = secilenTarih?.let { utcGunBasina(it) }
            val secici = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Mülakat tarihi")
                .setCalendarConstraints(sinirlar)
                .setSelection(if (onceki != null && onceki >= bugun) onceki else bugun)
                .build()
            secici.addOnPositiveButtonClickListener { utcMillis ->
                secilenTarih = yerelGunBasina(utcMillis)
                belliDegil = false
                guncelle()
            }
            secici.show(supportFragmentManager, "tarih")
        }

        secenekBelliDegil.setOnClickListener {
            secilenTarih = null
            belliDegil = true
            guncelle()
        }

        btnBasla.setOnClickListener {
            Tercihler.mulakatTarihiKaydet(this, secilenTarih ?: Tercihler.TARIH_YOK)
            // Tarih seçildiyse ve bildirim izni yoksa önce izin istenir, sonra ekran kapanır
            if (secilenTarih != null && Tercihler.hatirlatmaAcik(this) && Hatirlatici.izinGerekli(this)) {
                bildirimIzni.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                bitir()
            }
        }
    }

    private val bildirimIzni = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { bitir() }

    private fun bitir() {
        Hatirlatici.kur(this)
        if (intent.getBooleanExtra(ILK_KURULUM, false)) {
            val ana = Intent(this, MainActivity::class.java)
            ana.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(ana)
        }
        finish()
    }

    // Kaydedilen yerel günü, tarih seçicinin beklediği UTC gece yarısına çevirir.
    private fun utcGunBasina(yerelMillis: Long): Long {
        val yerel = Calendar.getInstance()
        yerel.timeInMillis = yerelMillis
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.clear()
        utc.set(yerel.get(Calendar.YEAR), yerel.get(Calendar.MONTH), yerel.get(Calendar.DAY_OF_MONTH))
        return utc.timeInMillis
    }

    // Tarih seçici günü UTC gece yarısı olarak verir; bunu telefonun saat diliminde
    // aynı günün 00:00'ına çeviririz (yoksa Türkiye saatinde bir gün kayabilir).
    private fun yerelGunBasina(utcMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.timeInMillis = utcMillis
        val yerel = Calendar.getInstance()
        yerel.clear()
        yerel.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
        return yerel.timeInMillis
    }
}
