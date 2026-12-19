package com.ayse.mulakatprova

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar

// İlerleme ekranı: seri ve bilinen kart karoları, son 7 günün grafiği, kategoriler,
// kart durumlarının dağılımı ve konulara göre bilinen kart oranı.
class IlerlemeFragment : Fragment(R.layout.fragment_ilerleme) {

    override fun onResume() {
        super.onResume()
        yenile()
    }

    private fun yenile() {
        val v = view ?: return
        val ctx = requireContext()
        val alan = Tercihler.alan(ctx) ?: return
        val kalan = Tercihler.kalanGun(ctx)
        v.findViewById<TextView>(R.id.txtAlt).text =
            "$alan · " + if (kalan == null || kalan < 0) "tarih belli değil" else "mülakata $kalan gün"

        haftayiGoster(v)

        viewLifecycleOwner.lifecycleScope.launch {
            val sorular = MulakatDatabase.getir(ctx).soruDao().alanSorulari(alan)
            v.findViewById<TextView>(R.id.txtBilinen).text =
                "${sorular.count { it.durum == KartDurumu.BILIYORUM }}"
            kategorileriGoster(v, alan, sorular)
            dagilimiGoster(v, sorular)
            konulariGoster(v, alan, sorular)
            provalariGoster(v, MulakatDatabase.getir(ctx).provaDao().tumProvalar())
        }
    }

    // Son 7 provanın puanı çubuk grafikle; 70 ve üstü lime, altı toz mor, en yenisi erik
    private fun provalariGoster(v: View, tumProvalar: List<ProvaSonucu>) {
        val ctx = context ?: return
        val provalar = tumProvalar.filter { it.puan >= 0 }.take(7).reversed() // en eski solda; puansızlar hariç
        val grafik = v.findViewById<LinearLayout>(R.id.provaGrafigi)
        grafik.removeAllViews()
        v.findViewById<View>(R.id.txtProvaGrafikYok).visibility = if (provalar.isEmpty()) View.VISIBLE else View.GONE
        v.findViewById<TextView>(R.id.txtProvaOrtalama).text =
            if (provalar.isEmpty()) "" else "Ortalama ${provalar.sumOf { it.puan } / provalar.size}"

        val enYuksek = ctx.dp(80)
        val gun = SimpleDateFormat("d/M", TURKCE)
        provalar.forEachIndexed { i, p ->
            val sutun = LinearLayout(ctx)
            sutun.orientation = LinearLayout.VERTICAL
            sutun.gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
            sutun.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            val deger = TextView(ctx)
            deger.text = "${p.puan}"
            deger.textSize = 11f
            deger.setTextColor(ContextCompat.getColor(ctx, R.color.gri))
            sutun.addView(deger)

            val cubuk = View(ctx)
            val cp = LinearLayout.LayoutParams(ctx.dp(20), maxOf(ctx.dp(8), enYuksek * p.puan / 100))
            cp.topMargin = ctx.dp(2)
            cubuk.layoutParams = cp
            cubuk.setBackgroundResource(R.drawable.bg_ikon_kutu)
            val renk = when {
                i == provalar.size - 1 -> R.color.erik
                p.puan >= 70 -> R.color.lime
                else -> R.color.toz_mor
            }
            cubuk.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, renk))
            sutun.addView(cubuk)

            val ad = TextView(ctx)
            ad.text = gun.format(java.util.Date(p.tarih))
            ad.textSize = 11f
            ad.setPadding(0, ctx.dp(4), 0, 0)
            ad.setTextColor(ContextCompat.getColor(ctx, R.color.gri))
            sutun.addView(ad)
            grafik.addView(sutun)
        }
    }

    // Son 7 gün: her gün kaç kart işaretlendiği çubuk grafikle; bugün erik, diğer günler lime
    private fun haftayiGoster(v: View) {
        val ctx = requireContext()
        v.findViewById<TextView>(R.id.txtSeri).text = "${Tercihler.seri(ctx)} gün"

        val grafik = v.findViewById<LinearLayout>(R.id.haftaGrafigi)
        grafik.removeAllViews()
        val gunAdi = SimpleDateFormat("EEE", TURKCE)
        val takvim = Calendar.getInstance()
        takvim.add(Calendar.DAY_OF_YEAR, -6)

        val gunler = (0 until 7).map {
            val gun = takvim.time
            takvim.add(Calendar.DAY_OF_YEAR, 1)
            gun to Tercihler.gunlukKartSayisi(ctx, gun)
        }
        val enCok = maxOf(1, gunler.maxOf { it.second })
        val enYuksek = ctx.dp(80)
        v.findViewById<TextView>(R.id.txtHaftaToplam).text = "${gunler.sumOf { it.second }} kart"

        gunler.forEachIndexed { i, (gun, sayi) ->
            val bugunMu = i == 6
            val sutun = LinearLayout(ctx)
            sutun.orientation = LinearLayout.VERTICAL
            sutun.gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
            sutun.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            val deger = TextView(ctx)
            deger.text = if (sayi > 0) "$sayi" else ""
            deger.textSize = 11f
            deger.setTextColor(ContextCompat.getColor(ctx, R.color.gri))
            sutun.addView(deger)

            // Çubuk: sayı sıfırsa ince bir gri çizgi
            val cubuk = View(ctx)
            val yukseklik = if (sayi == 0) ctx.dp(6) else maxOf(ctx.dp(10), enYuksek * sayi / enCok)
            val cp = LinearLayout.LayoutParams(ctx.dp(20), yukseklik)
            cp.topMargin = ctx.dp(2)
            cubuk.layoutParams = cp
            cubuk.setBackgroundResource(R.drawable.bg_ikon_kutu)
            val renk = when {
                sayi == 0 -> R.color.cizgi
                bugunMu -> R.color.erik
                else -> R.color.lime
            }
            cubuk.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, renk))
            sutun.addView(cubuk)

            val ad = TextView(ctx)
            ad.text = gunAdi.format(gun).take(2)
            ad.textSize = 12f
            ad.setPadding(0, ctx.dp(4), 0, 0)
            ad.setTextColor(ContextCompat.getColor(ctx, if (bugunMu) R.color.erik else R.color.gri))
            sutun.addView(ad)
            grafik.addView(sutun)
        }
    }

    // Her kategoride bilinen kartların oranı, kategorinin kendi renginde
    private fun kategorileriGoster(v: View, alan: String, sorular: List<Soru>) {
        val ctx = context ?: return
        val kutu = v.findViewById<LinearLayout>(R.id.kategoriCubuklari)
        while (kutu.childCount > 1) kutu.removeViewAt(1) // başlık kalsın
        Alanlar.kategoriler(alan).forEachIndexed { i, kategori ->
            val kartlar = sorular.filter { s -> kategori.konular.any { (a, k) -> s.alan == a && s.konu == k } }
            val oran = if (kartlar.isEmpty()) 0 else kartlar.count { it.durum == KartDurumu.BILIYORUM } * 100 / kartlar.size

            val satir = LinearLayout(ctx)
            satir.orientation = LinearLayout.HORIZONTAL
            satir.gravity = Gravity.CENTER_VERTICAL
            satir.setPadding(0, ctx.dp(6), 0, ctx.dp(6))

            val ad = TextView(ctx)
            ad.text = KATEGORI_RENKLERI[i].kisaAd
            ad.textSize = 14f
            ad.setTextColor(ContextCompat.getColor(ctx, R.color.patlican))
            ad.layoutParams = LinearLayout.LayoutParams(ctx.dp(96), LinearLayout.LayoutParams.WRAP_CONTENT)
            satir.addView(ad)

            val cubuk = LinearProgressIndicator(ctx)
            cubuk.max = 100
            cubuk.trackThickness = ctx.dp(10)
            cubuk.trackCornerRadius = ctx.dp(5)
            cubuk.setIndicatorColor(ContextCompat.getColor(ctx, KATEGORI_RENKLERI[i].cubuk))
            cubuk.trackColor = ContextCompat.getColor(ctx, R.color.lime_acik)
            cubuk.setProgressCompat(oran, false)
            cubuk.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            satir.addView(cubuk)

            val yuzde = TextView(ctx)
            yuzde.text = "%$oran"
            yuzde.textSize = 14f
            yuzde.gravity = Gravity.END
            yuzde.setTextColor(ContextCompat.getColor(ctx, R.color.erik))
            yuzde.layoutParams = LinearLayout.LayoutParams(ctx.dp(48), LinearLayout.LayoutParams.WRAP_CONTENT)
            satir.addView(yuzde)
            kutu.addView(satir)
        }
    }

    // Biliyorum / emin değilim / bilmiyorum / görülmedi dağılımı
    private fun dagilimiGoster(v: View, sorular: List<Soru>) {
        val ctx = context ?: return
        v.findViewById<TextView>(R.id.txtKartToplam).text = "${sorular.size} kart"
        val gruplar = listOf(
            Triple("Biliyorum", KartDurumu.BILIYORUM, R.color.durum_biliyorum),
            Triple("Emin değilim", KartDurumu.EMIN_DEGILIM, R.color.durum_emin_degil),
            Triple("Bilmiyorum", KartDurumu.BILMIYORUM, R.color.durum_bilmiyorum),
            Triple("Görülmedi", KartDurumu.GORULMEDI, R.color.durum_gorulmedi)
        )

        val cubuk = v.findViewById<LinearLayout>(R.id.dagilimCubugu)
        cubuk.removeAllViews()
        cubuk.clipToOutline = true
        for ((_, durum, renk) in gruplar) {
            val adet = sorular.count { it.durum == durum }
            if (adet == 0) continue
            val parca = View(ctx)
            parca.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, adet.toFloat())
            parca.setBackgroundColor(ContextCompat.getColor(ctx, renk))
            cubuk.addView(parca)
        }

        val satir1 = v.findViewById<LinearLayout>(R.id.aciklamaSatiri1)
        val satir2 = v.findViewById<LinearLayout>(R.id.aciklamaSatiri2)
        satir1.removeAllViews()
        satir2.removeAllViews()
        gruplar.forEachIndexed { i, (ad, durum, renk) ->
            val adet = sorular.count { it.durum == durum }
            val etiket = TextView(ctx)
            etiket.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            etiket.text = "●  $ad  $adet"
            etiket.textSize = 15f
            etiket.setTextColor(ContextCompat.getColor(ctx, R.color.patlican))
            // Noktayı durumun renginde boya
            val metin = android.text.SpannableString(etiket.text)
            metin.setSpan(
                android.text.style.ForegroundColorSpan(ContextCompat.getColor(ctx, renk)),
                0, 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            etiket.text = metin
            (if (i < 2) satir1 else satir2).addView(etiket)
        }
    }

    // Her konu için bilinen kart oranı; dokununca o konunun kartları açılır
    private fun konulariGoster(v: View, alan: String, sorular: List<Soru>) {
        val ctx = context ?: return
        val liste = v.findViewById<LinearLayout>(R.id.listeKonular)
        liste.removeAllViews()
        // Konular mülakat akışı sırasıyla: İK, teknik, davranışsal, vaka
        val konular = Alanlar.kategoriler(alan).flatMap { it.konular }
        for ((kayitAlani, konu) in konular) {
            val kartlar = sorular.filter { it.alan == kayitAlani && it.konu == konu }
            val bilinen = kartlar.count { it.durum == KartDurumu.BILIYORUM }
            val oran = if (kartlar.isEmpty()) 0 else bilinen * 100 / kartlar.size
            val satir = layoutInflater.inflate(R.layout.item_konu, liste, false)
            satir.findViewById<TextView>(R.id.txtKonuAdi).text = konu
            satir.findViewById<TextView>(R.id.txtKonuSayi).text = "%$oran"
            satir.findViewById<LinearProgressIndicator>(R.id.ilerlemeKonu).setProgressCompat(oran, false)
            satir.setOnClickListener {
                val i = Intent(ctx, KartActivity::class.java)
                i.putExtra(KartActivity.ALAN, kayitAlani)
                i.putExtra(KartActivity.KONU, konu)
                startActivity(i)
            }
            liste.addView(satir)
        }
    }
}
