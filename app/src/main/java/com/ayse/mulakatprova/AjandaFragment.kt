package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButtonToggleGroup

// Ajanda: işaretlenebilir hazırlık listesi ve mülakat günü adımları.
class AjandaFragment : Fragment(R.layout.fragment_ajanda) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sekmeler = view.findViewById<MaterialButtonToggleGroup>(R.id.sekmeler)
        sekmeler.addOnButtonCheckedListener { _, _, _ -> listeyiGoster() }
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
        val hazirlikSecili = v.findViewById<MaterialButtonToggleGroup>(R.id.sekmeler).checkedButtonId == R.id.btnHazirlik
        alan.removeAllViews()
        if (hazirlikSecili) hazirlikListesi(alan) else mulakatGunu(alan)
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

        AjandaIcerik.mulakatGunu.forEachIndexed { i, adim ->
            val satir = layoutInflater.inflate(R.layout.item_yol, kart, false)
            val no = satir.findViewById<TextView>(R.id.txtNo)
            no.text = "${i + 1}"
            no.setBackgroundResource(R.drawable.bg_daire_erik)
            no.setTextColor(ContextCompat.getColor(ctx, R.color.erik))
            satir.findViewById<TextView>(R.id.txtYolBaslik).text = adim.baslik
            satir.findViewById<TextView>(R.id.txtYolAlt).text = adim.aciklama
            // Bu satırlar tıklanmaz; sağdaki ok gizlenir
            (satir as LinearLayout).getChildAt(2).visibility = View.GONE
            satir.isClickable = false
            satir.background = null
            kart.addView(satir)
        }
        alan.addView(kart)
    }
}
