package com.ayse.mulakatprova

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

// Prova ekranı. Bu sürümde provanın neleri ölçeceğini tanıtır;
// sesli ve kameralı prova bir sonraki commit'te eklenecek.
class ProvaFragment : Fragment(R.layout.fragment_prova) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val alan = Tercihler.alan(requireContext()) ?: ""

        view.findViewById<TextView>(R.id.txtProvaAlt).text = "$alan · 4 soru · yaklaşık 10 dakika"
        view.findViewById<View>(R.id.btnProva).setOnClickListener {
            Toast.makeText(requireContext(), "Sesli ve kameralı prova bir sonraki sürümde açılacak.", Toast.LENGTH_SHORT).show()
        }

        val liste = view.findViewById<LinearLayout>(R.id.olcumListesi)
        listOf(
            Triple(R.drawable.ic_ajanda, "Soru sırası", "Tanışma, alan sorusu, \"bir zamanı anlat\" ve zor soru"),
            Triple(R.drawable.ic_takvim, "Süre sayacı", "Her cevap için önerilen süre 1-2 dakika"),
            Triple(R.drawable.ic_prova, "Konuşma analizi", "Konuşma hızı, \"şey, yani, ııı\" gibi dolgu kelimeler, cevap uzunluğu"),
            Triple(R.drawable.ic_arama, "Kamera analizi", "Başın kameraya dönük olması, gülümseme ve baş hareketi"),
            Triple(R.drawable.ic_ilerleme, "Geri bildirim", "Her cevaba puan ve ne yapabileceğine dair öneri")
        ).forEach { (ikon, baslik, alt) ->
            val satir = layoutInflater.inflate(R.layout.item_bilgi, liste, false)
            satir.findViewById<ImageView>(R.id.imgBilgi).setImageResource(ikon)
            satir.findViewById<TextView>(R.id.txtBilgiBaslik).text = baslik
            satir.findViewById<TextView>(R.id.txtBilgiAlt).text = alt
            liste.addView(satir)
        }
    }
}
