package com.ayse.mulakatprova

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch

// Kartlar ekranı: tekrar, favoriler ve mülakat akışına göre kategoriler
// (İK mülakatı → teknik mülakat → davranışsal mülakat → vaka çalışması).
class KartlarFragment : Fragment(R.layout.fragment_kartlar) {

    override fun onResume() {
        super.onResume()
        yenile()
    }

    private fun yenile() {
        val v = view ?: return
        val ctx = requireContext()
        val alan = Tercihler.alan(ctx) ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val dao = MulakatDatabase.getir(ctx).soruDao()
            val sorular = dao.alanSorulari(alan)
            val tekrar = dao.tekrarSorulari(alan)
            val favoriler = sorular.count { it.favori }
            val kategoriler = Alanlar.kategoriler(alan)

            v.findViewById<TextView>(R.id.txtAlt).text = "$alan · ${sorular.size} kart"
            v.findViewById<TextView>(R.id.txtErisim).text = Erisim.durumYazisi(ctx)

            // Tekrar karosu: önce emin olunmayan kartlar, yoksa sıradaki yeni konu
            val txtTekrarBaslik = v.findViewById<TextView>(R.id.txtTekrarBaslik)
            val txtTekrar = v.findViewById<TextView>(R.id.txtTekrar)
            val kutuTekrar = v.findViewById<View>(R.id.kutuTekrar)
            if (tekrar.isNotEmpty()) {
                txtTekrarBaslik.text = "Tekrar"
                txtTekrar.text = "${tekrar.size} kart bekliyor"
                kutuTekrar.setOnClickListener { ozelListeAc(KartActivity.MOD_TEKRAR, alan) }
            } else {
                val tumKonular = kategoriler.flatMap { it.konular }
                val (kayitAlani, konu) = tumKonular.firstOrNull { (a, k) ->
                    sorular.any { it.alan == a && it.konu == k && it.durum == KartDurumu.GORULMEDI }
                } ?: tumKonular.first()
                txtTekrarBaslik.text = "Yeni kartlar"
                txtTekrar.text = konu
                kutuTekrar.setOnClickListener { konuAc(kayitAlani, konu) }
            }

            // Favori sorular karosu
            v.findViewById<TextView>(R.id.txtFavori).text =
                if (favoriler == 0) "Yıldızla, burada topla" else "$favoriler soru · tekrar incele"
            v.findViewById<View>(R.id.kutuFavori).setOnClickListener {
                if (favoriler == 0) {
                    Toast.makeText(ctx, "Henüz favori soru yok. Bir kartın üstündeki yıldıza dokun.", Toast.LENGTH_SHORT).show()
                } else {
                    ozelListeAc(KartActivity.MOD_FAVORI, alan)
                }
            }

            // Kategoriler
            val alanKutu = v.findViewById<LinearLayout>(R.id.kategoriAlani)
            alanKutu.removeAllViews()
            kategoriler.forEachIndexed { sira, kategori ->
                val kartlar = sorular.filter { s -> kategori.konular.any { (a, k) -> s.alan == a && s.konu == k } }
                val baslik = layoutInflater.inflate(R.layout.item_kategori_baslik, alanKutu, false)
                baslik.findViewById<TextView>(R.id.txtKategoriAdi).text = kategori.ad
                baslik.findViewById<View>(R.id.renkIsareti).backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, KATEGORI_RENKLERI[sira].zemin))
                baslik.findViewById<TextView>(R.id.txtKategoriAciklama).text = kategori.aciklama
                baslik.findViewById<TextView>(R.id.txtKategoriSayi).text =
                    "${kartlar.count { it.durum == KartDurumu.BILIYORUM }} / ${kartlar.size}"
                alanKutu.addView(baslik)

                val liste = LinearLayout(ctx)
                liste.orientation = LinearLayout.VERTICAL
                liste.setBackgroundResource(R.drawable.bg_kart)
                liste.setPadding(0, ctx.dp(4), 0, ctx.dp(4))
                listeDoldur(liste, kategori.konular, sorular, KATEGORI_RENKLERI[sira].cubuk)
                alanKutu.addView(liste)
            }
        }
    }

    private fun listeDoldur(liste: LinearLayout, konular: List<Pair<String, String>>, sorular: List<Soru>, renk: Int) {
        val ctx = context ?: return
        val kilitVar = !Erisim.denemede(ctx) && !Tercihler.tumKartlarAlindi(ctx)
        for ((kayitAlani, konu) in konular) {
            val kartlar = sorular.filter { it.alan == kayitAlani && it.konu == konu }
            val bilinen = kartlar.count { it.durum == KartDurumu.BILIYORUM }
            val satir = layoutInflater.inflate(R.layout.item_konu, liste, false)
            satir.findViewById<TextView>(R.id.txtKonuAdi).text = konu
            satir.findViewById<TextView>(R.id.txtKonuSayi).text = "$bilinen / ${kartlar.size}"
            satir.findViewById<View>(R.id.imgKilit).visibility =
                if (kilitVar && kartlar.size > Erisim.UCRETSIZ_KART) View.VISIBLE else View.GONE
            val oran = if (kartlar.isEmpty()) 0 else bilinen * 100 / kartlar.size
            satir.findViewById<LinearProgressIndicator>(R.id.ilerlemeKonu).apply {
                setIndicatorColor(ContextCompat.getColor(ctx, renk))
                setProgressCompat(oran, false)
            }
            satir.setOnClickListener { konuAc(kayitAlani, konu) }
            liste.addView(satir)
        }
    }

    private fun konuAc(kayitAlani: String, konu: String) {
        val i = Intent(requireContext(), KartActivity::class.java)
        i.putExtra(KartActivity.ALAN, kayitAlani)
        i.putExtra(KartActivity.KONU, konu)
        startActivity(i)
    }

    // Tekrar ya da favori kartlarını açar
    private fun ozelListeAc(mod: String, alan: String) {
        val i = Intent(requireContext(), KartActivity::class.java)
        i.putExtra(KartActivity.MOD, mod)
        i.putExtra(KartActivity.SECILI_ALAN, alan)
        startActivity(i)
    }
}
