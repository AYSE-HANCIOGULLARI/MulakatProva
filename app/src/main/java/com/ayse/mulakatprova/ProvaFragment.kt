package com.ayse.mulakatprova

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date

// Prova sekmesi: provaya giriş, son provaların listesi ve provada neyin ölçüldüğü.
class ProvaFragment : Fragment(R.layout.fragment_prova) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val alan = Tercihler.alan(requireContext()) ?: ""

        view.findViewById<TextView>(R.id.txtProvaAlt).text = "$alan · 4 soru · yaklaşık 10 dakika"
        view.findViewById<View>(R.id.btnProva).setOnClickListener {
            startActivity(Intent(requireContext(), ProvaActivity::class.java))
        }

        val liste = view.findViewById<LinearLayout>(R.id.olcumListesi)
        listOf(
            Triple(R.drawable.ic_ajanda, "Soru sırası", "İK, teknik, \"bir zamanı anlat\" ve vaka sorusu"),
            Triple(R.drawable.ic_takvim, "Süre sayacı", "Her cevap için en fazla 2 dakika"),
            Triple(R.drawable.ic_prova, "Konuşma analizi", "Konuşma hızı, \"şey, yani, ııı\" gibi dolgu kelimeler, cevap uzunluğu"),
            Triple(R.drawable.ic_arama, "Kamera analizi", "Başın kameraya dönük olması, gülümseme ve baş hareketi"),
            Triple(R.drawable.ic_ilerleme, "Geri bildirim", "Mülakat asistanı puan verir ve her cevap için öneri yazar")
        ).forEach { (ikon, baslik, alt) ->
            liste.addView(satirOlustur(liste, ikon, baslik, alt))
        }
    }

    override fun onResume() {
        super.onResume()
        provalariGoster()
    }

    private fun satirOlustur(kap: LinearLayout, ikon: Int, baslik: String, alt: String): View {
        val satir = layoutInflater.inflate(R.layout.item_bilgi, kap, false)
        satir.findViewById<ImageView>(R.id.imgBilgi).setImageResource(ikon)
        satir.findViewById<TextView>(R.id.txtBilgiBaslik).text = baslik
        satir.findViewById<TextView>(R.id.txtBilgiAlt).text = alt
        return satir
    }

    // En yeni 5 prova; dokununca sonuç ekranı açılır
    private fun provalariGoster() {
        val v = view ?: return
        val ctx = requireContext()
        viewLifecycleOwner.lifecycleScope.launch {
            val provalar = MulakatDatabase.getir(ctx).provaDao().tumProvalar().take(5)
            val liste = v.findViewById<LinearLayout>(R.id.provaListesi)
            liste.removeAllViews()
            liste.visibility = if (provalar.isEmpty()) View.GONE else View.VISIBLE
            v.findViewById<View>(R.id.txtProvaYok).visibility = if (provalar.isEmpty()) View.VISIBLE else View.GONE

            val bicim = SimpleDateFormat("d MMM, HH:mm", TURKCE)
            provalar.forEach { p ->
                val satir = satirOlustur(
                    liste, R.drawable.ic_ilerleme,
                    "${p.puan} puan · ${bicim.format(Date(p.tarih))}",
                    MulakatAi.puanYorumu(p.puan)
                )
                satir.setOnClickListener {
                    val ac = Intent(ctx, ProvaSonucActivity::class.java)
                    ac.putExtra(ProvaSonucActivity.PROVA_ID, p.id)
                    startActivity(ac)
                }
                liste.addView(satir)
            }
        }
    }
}
