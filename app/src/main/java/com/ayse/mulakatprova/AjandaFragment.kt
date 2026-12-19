package com.ayse.mulakatprova

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.materialswitch.MaterialSwitch

// Ajanda: hazırlık listesi, mülakat günü adımları, görüşmeciye sorulacak sorular
// ve mülakat hatırlatması.
class AjandaFragment : Fragment(R.layout.fragment_ajanda) {

    companion object {
        // Başka bir ekrandan Ajanda açılırken hangi sekmenin seçileceği (ör. R.id.btnSorular)
        var acilacakSekme: Int? = null
    }

    private var denemeBekliyor = false

    // Android 13+ bildirim izni. Verilmezse hatırlatma kapatılır.
    private val bildirimIzni = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { verildi ->
        val ctx = context ?: return@registerForActivityResult
        if (verildi) {
            if (denemeBekliyor) Hatirlatici.bildirimGoster(ctx, Hatirlatici.TUR_DENEME)
        } else {
            Tercihler.hatirlatmaKaydet(ctx, false)
            view?.findViewById<MaterialSwitch>(R.id.swHatirlat)?.isChecked = false
            Toast.makeText(ctx, "Bildirim izni verilmedi; hatırlatma kapalı.", Toast.LENGTH_SHORT).show()
        }
        denemeBekliyor = false
        Hatirlatici.kur(ctx)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        val sekmeler = view.findViewById<MaterialButtonToggleGroup>(R.id.sekmeler)
        acilacakSekme?.let {
            sekmeler.check(it)
            acilacakSekme = null
        }
        sekmeler.addOnButtonCheckedListener { _, _, _ -> listeyiGoster() }

        // Hatırlatma anahtarı: önce kayıtlı durum yazılır, sonra dinleyici bağlanır
        val sw = view.findViewById<MaterialSwitch>(R.id.swHatirlat)
        sw.isChecked = Tercihler.hatirlatmaAcik(ctx)
        sw.setOnCheckedChangeListener { _, acik ->
            Tercihler.hatirlatmaKaydet(ctx, acik)
            if (acik && Hatirlatici.izinGerekli(ctx)) {
                bildirimIzni.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                Hatirlatici.kur(ctx)
            }
        }
        view.findViewById<View>(R.id.btnBildirimDene).setOnClickListener {
            if (Hatirlatici.izinGerekli(ctx)) {
                denemeBekliyor = true
                bildirimIzni.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                Hatirlatici.bildirimGoster(ctx, Hatirlatici.TUR_DENEME)
            }
        }
        view.findViewById<View>(R.id.btnTarih).setOnClickListener {
            startActivity(Intent(requireContext(), TarihActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val v = view ?: return
        val kalan = Tercihler.kalanGun(requireContext())
        v.findViewById<TextView>(R.id.txtTarihDurumu).text = when {
            kalan == null -> "Mülakat tarihin henüz belli değil"
            kalan < 0 -> "Mülakat tarihin geçti"
            kalan == 0 -> "Mülakatın bugün"
            else -> "Mülakatına $kalan gün var · ${kisaTarih(Tercihler.mulakatTarihi(requireContext()))}"
        }
        v.findViewById<Button>(R.id.btnTarih).text = if (kalan == null) "Tarih ekle" else "Değiştir"
        listeyiGoster()
    }

    private fun listeyiGoster() {
        val v = view ?: return
        val alan = v.findViewById<LinearLayout>(R.id.listeAlani)
        val secili = v.findViewById<MaterialButtonToggleGroup>(R.id.sekmeler).checkedButtonId
        alan.removeAllViews()
        when (secili) {
            R.id.btnGun -> mulakatGunu(alan)
            R.id.btnSorular -> sorular(alan)
            else -> hazirlikListesi(alan)
        }
    }

    // "Sizin bir sorunuz var mı?" için önerilen sorular ve kaçınılacaklar
    private fun sorular(alan: LinearLayout) {
        val ctx = requireContext()
        val aciklama = TextView(ctx)
        aciklama.text = "Mülakatın sonunda soru sormak ilgini gösterir. Her bölümden bir soru seçip yanında götür."
        aciklama.setTextColor(ContextCompat.getColor(ctx, R.color.gri))
        aciklama.textSize = 14f
        aciklama.setPadding(0, ctx.dp(16), 0, 0)
        alan.addView(aciklama)

        var no = 1
        for (bolum in AjandaIcerik.gorusmeciyeSorular) {
            val baslik = layoutInflater.inflate(R.layout.item_bolum_baslik, alan, false)
            baslik.findViewById<TextView>(R.id.txtBolumAdi).text = bolum.baslik
            baslik.findViewById<TextView>(R.id.txtBolumSayac).text = "${bolum.maddeler.size} soru"
            alan.addView(baslik)

            val kart = LinearLayout(ctx)
            kart.orientation = LinearLayout.VERTICAL
            kart.setBackgroundResource(R.drawable.bg_kart)
            kart.setPadding(0, ctx.dp(4), 0, ctx.dp(4))
            for (madde in bolum.maddeler) {
                kart.addView(numaraliSatir(kart, no++, madde.baslik, madde.aciklama, R.color.lime_koyu, R.drawable.bg_daire_lime))
            }
            alan.addView(kart)
        }

        val kacin = layoutInflater.inflate(R.layout.item_bolum_baslik, alan, false)
        kacin.findViewById<TextView>(R.id.txtBolumAdi).text = "Sormaktan kaçın"
        kacin.findViewById<TextView>(R.id.txtBolumSayac).text = ""
        alan.addView(kacin)
        val uyari = TextView(ctx)
        uyari.text = AjandaIcerik.sormaktanKacin.joinToString("\n") { "• $it" }
        uyari.setBackgroundResource(R.drawable.bg_uyari)
        uyari.setTextColor(ContextCompat.getColor(ctx, R.color.patlican))
        uyari.textSize = 14f
        uyari.setLineSpacing(ctx.dp(4).toFloat(), 1f)
        uyari.setPadding(ctx.dp(16), ctx.dp(14), ctx.dp(16), ctx.dp(14))
        alan.addView(uyari)
    }

    // Numaralı, tıklanmayan satır (mülakat günü ve sorular sekmesinde kullanılır)
    private fun numaraliSatir(kap: LinearLayout, no: Int, baslik: String, alt: String, renk: Int, daire: Int): View {
        val ctx = requireContext()
        val satir = layoutInflater.inflate(R.layout.item_yol, kap, false)
        val txtNo = satir.findViewById<TextView>(R.id.txtNo)
        txtNo.text = "$no"
        txtNo.setBackgroundResource(daire)
        txtNo.setTextColor(ContextCompat.getColor(ctx, renk))
        satir.findViewById<TextView>(R.id.txtYolBaslik).text = baslik
        satir.findViewById<TextView>(R.id.txtYolAlt).text = alt
        (satir as LinearLayout).getChildAt(2).visibility = View.GONE
        satir.isClickable = false
        satir.background = null
        return satir
    }

    private fun hazirlikListesi(alan: LinearLayout) {
        val ctx = requireContext()
        for (bolum in AjandaIcerik.hazirlikListesi) {
            val baslik = layoutInflater.inflate(R.layout.item_bolum_baslik, alan, false)
            val txtSayac = baslik.findViewById<TextView>(R.id.txtBolumSayac)
            baslik.findViewById<TextView>(R.id.txtBolumAdi).text = bolum.baslik
            alan.addView(baslik)

            fun sayaciGuncelle() {
                val isaretli = bolum.maddeler.count { Tercihler.ajandaIsaretli(ctx, it.anahtar) }
                txtSayac.text = "$isaretli / ${bolum.maddeler.size}"
            }
            sayaciGuncelle()

            val kart = LinearLayout(ctx)
            kart.orientation = LinearLayout.VERTICAL
            kart.setBackgroundResource(R.drawable.bg_kart)
            kart.setPadding(0, ctx.dp(4), 0, ctx.dp(4))
            for (madde in bolum.maddeler) {
                val satir = layoutInflater.inflate(R.layout.item_ajanda, kart, false)
                val kutu = satir.findViewById<CheckBox>(R.id.kutu)
                satir.findViewById<TextView>(R.id.txtMaddeBaslik).text = madde.baslik
                satir.findViewById<TextView>(R.id.txtMaddeAlt).text = madde.aciklama
                kutu.isChecked = Tercihler.ajandaIsaretli(ctx, madde.anahtar)
                satir.setOnClickListener {
                    kutu.isChecked = !kutu.isChecked
                    Tercihler.ajandaKaydet(ctx, madde.anahtar, kutu.isChecked)
                    sayaciGuncelle()
                }
                kart.addView(satir)
            }
            alan.addView(kart)
        }
    }

    private fun mulakatGunu(alan: LinearLayout) {
        val ctx = requireContext()
        val kart = LinearLayout(ctx)
        kart.orientation = LinearLayout.VERTICAL
        kart.setBackgroundResource(R.drawable.bg_kart)
        val ust = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        ust.topMargin = ctx.dp(18)
        kart.layoutParams = ust
        kart.setPadding(0, ctx.dp(6), 0, ctx.dp(6))

        // Heyecanlanınca: 1 dakikalık nefes egzersizi
        val nefes = layoutInflater.inflate(R.layout.item_bilgi, alan, false)
        nefes.findViewById<ImageView>(R.id.imgBilgi).setImageResource(R.drawable.ic_ampul)
        nefes.findViewById<TextView>(R.id.txtBilgiBaslik).text = "Heyecanlandın mı? 1 dakika nefes al"
        nefes.findViewById<TextView>(R.id.txtBilgiAlt).text = "Görüşmeden önce yavaş nefes almak sakinleştirir. Dokun ve başla."
        nefes.setBackgroundResource(R.drawable.bg_kart)
        nefes.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.lime_acik))
        val np = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        np.topMargin = ctx.dp(18)
        nefes.layoutParams = np
        nefes.setOnClickListener { startActivity(Intent(ctx, NefesActivity::class.java)) }
        alan.addView(nefes)

        AjandaIcerik.mulakatGunu.forEachIndexed { i, adim ->
            kart.addView(numaraliSatir(kart, i + 1, adim.baslik, adim.aciklama, R.color.erik, R.drawable.bg_daire_erik))
        }
        alan.addView(kart)
    }
}
