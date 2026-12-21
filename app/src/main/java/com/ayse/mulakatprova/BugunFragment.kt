package com.ayse.mulakatprova

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch

// Ana ekran: alan ve kalan gün, bölüm seçici (Yazılım / Yönetim / CV),
// 4 kategori karosu, prova kısayolu, günlük hedef ve küçük bilgi hapları.
class BugunFragment : Fragment(R.layout.fragment_bugun) {

    companion object {
        const val GUNLUK_HEDEF = 10 // günde çalışılması önerilen kart sayısı
    }

    private var cvSecili = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cvSecili = savedInstanceState?.getBoolean("cv") ?: false
        val ana = requireActivity() as MainActivity

        view.findViewById<View>(R.id.secYazilim).setOnClickListener { bolumSec(Alanlar.YAZILIM) }
        view.findViewById<View>(R.id.secYonetim).setOnClickListener { bolumSec(Alanlar.YONETIM) }
        view.findViewById<View>(R.id.secCv).setOnClickListener {
            cvSecili = true
            yenile()
        }
        view.findViewById<View>(R.id.txtAlanSecici).setOnClickListener { alanSecimiAc() }
        view.findViewById<View>(R.id.satirProva).setOnClickListener { ana.sekmeyeGit(R.id.menu_prova) }
        view.findViewById<View>(R.id.satirHedef).setOnClickListener { ana.sekmeyeGit(R.id.menu_kartlar) }
        view.findViewById<View>(R.id.hapSeri).setOnClickListener { ana.sekmeyeGit(R.id.menu_ilerleme) }
        view.findViewById<View>(R.id.hapFavori).setOnClickListener { ana.sekmeyeGit(R.id.menu_kartlar) }
        view.findViewById<View>(R.id.hapHazirlik).setOnClickListener { ana.sekmeyeGit(R.id.menu_ajanda) }
        view.findViewById<View>(R.id.hapTarih).setOnClickListener {
            startActivity(Intent(requireContext(), TarihActivity::class.java))
        }
        view.findViewById<View>(R.id.btnCvKontrol).setOnClickListener {
            startActivity(Intent(requireContext(), CvKontrolActivity::class.java))
        }
        view.findViewById<View>(R.id.satirYeniCv).setOnClickListener {
            startActivity(Intent(requireContext(), CvOlusturActivity::class.java))
        }

        // CV özellik listesi
        val ozellikler = view.findViewById<LinearLayout>(R.id.cvOzellikler)
        listOf(
            "Tek sütun, ATS sistemlerinin okuyabildiği düzen",
            "İş ilanına göre eksik anahtar kelimeleri bulma",
            "PDF'teki yazıyı okuyup puan veren kontrol"
        ).forEach { metin ->
            val satir = TextView(requireContext())
            satir.text = "✓  $metin"
            satir.textSize = 15f
            satir.setTextColor(ContextCompat.getColor(requireContext(), R.color.patlican))
            satir.setPadding(0, requireContext().dp(6), 0, requireContext().dp(6))
            ozellikler.addView(satir)
        }
    }

    // Başka ekrandan dönünce (kart çalışıldı, tarih değişti) ekranı güncelle
    override fun onResume() {
        super.onResume()
        yenile()
    }

    private fun bolumSec(bolum: String) {
        cvSecili = false
        val alan = Tercihler.alan(requireContext()) ?: return
        if (Alanlar.alaninBolumu(alan) != bolum) {
            // Bölüm değişince o bölümün ilk alanına geç
            Tercihler.alanKaydet(requireContext(), Alanlar.bolumAlanlari(bolum).first())
        }
        yenile()
    }

    private fun alanSecimiAc() {
        val alan = Tercihler.alan(requireContext()) ?: return
        val secenekler = Alanlar.bolumAlanlari(Alanlar.alaninBolumu(alan))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Mülakat alanı")
            .setSingleChoiceItems(secenekler.toTypedArray(), secenekler.indexOf(alan)) { dialog, i ->
                Tercihler.alanKaydet(requireContext(), secenekler[i])
                dialog.dismiss()
                yenile()
            }
            .show()
    }

    private fun yenile() {
        val v = view ?: return
        val ctx = requireContext()
        val alan = Tercihler.alan(ctx) ?: return
        val bolum = Alanlar.alaninBolumu(alan)

        // Bölüm seçici: seçili olan erik dolgulu, diğerleri çerçeveli
        fun secimGorunumu(id: Int, secili: Boolean) {
            val t = v.findViewById<TextView>(id)
            t.setBackgroundResource(if (secili) R.drawable.bg_secim_dolu else R.drawable.bg_secim_bos)
            t.setTextColor(ContextCompat.getColor(ctx, if (secili) R.color.limon else R.color.erik))
        }
        secimGorunumu(R.id.secYazilim, !cvSecili && bolum == Alanlar.YAZILIM)
        secimGorunumu(R.id.secYonetim, !cvSecili && bolum == Alanlar.YONETIM)
        secimGorunumu(R.id.secCv, cvSecili)

        v.findViewById<TextView>(R.id.txtAlanSecici).text = "$alan ▾"
        // Deneme / Premium hapı: dokununca üyelik ekranı açılır
        v.findViewById<TextView>(R.id.txtErisim).apply {
            text = Erisim.durumYazisi(ctx)
            setOnClickListener { startActivity(Intent(ctx, UyelikActivity::class.java)) }
        }
        v.findViewById<View>(R.id.icerikMulakat).visibility = if (cvSecili) View.GONE else View.VISIBLE
        v.findViewById<View>(R.id.icerikCv).visibility = if (cvSecili) View.VISIBLE else View.GONE

        // Mülakata kalan gün
        val kalan = Tercihler.kalanGun(ctx)
        v.findViewById<TextView>(R.id.txtKalanGun).text = when {
            kalan == null -> "· tarih belli değil"
            kalan < 0 -> "· mülakat tarihi geçti"
            kalan == 0 -> "· mülakat bugün"
            else -> "· $kalan gün kaldı"
        }
        v.findViewById<TextView>(R.id.hapTarih).text =
            if (kalan == null || kalan < 0) "Tarih seç" else java.text.SimpleDateFormat("d MMM", TURKCE).format(java.util.Date(Tercihler.mulakatTarihi(ctx)))

        // Seri ve hazırlık listesi hapları
        v.findViewById<TextView>(R.id.hapSeri).text = "Seri ${Tercihler.seri(ctx)} gün"
        val toplamMadde = AjandaIcerik.hazirlikListesi.sumOf { it.maddeler.size }
        val isaretli = AjandaIcerik.hazirlikListesi.sumOf { b ->
            b.maddeler.count { Tercihler.ajandaIsaretli(ctx, it.anahtar) }
        }
        v.findViewById<TextView>(R.id.hapHazirlik).text = "Hazırlık $isaretli / $toplamMadde"

        // Karolar ve günlük hedef veri tabanından hesaplanır
        viewLifecycleOwner.lifecycleScope.launch {
            val sorular = MulakatDatabase.getir(ctx).soruDao().alanSorulari(alan)
            karolariGoster(v, alan, sorular)

            val bugun = sorular.count { it.guncellenme >= Tercihler.bugununBaslangici() }
            v.findViewById<TextView>(R.id.txtHedef).text = "$bugun / $GUNLUK_HEDEF"
            v.findViewById<LinearProgressIndicator>(R.id.ilerlemeHedef)
                .setProgressCompat(minOf(100, bugun * 100 / GUNLUK_HEDEF), false)
            v.findViewById<TextView>(R.id.txtHedefAlt).text =
                if (bugun >= GUNLUK_HEDEF) "Bugünün hedefi tamam. Yarın yeni kartlarla devam."
                else "Hedefe ${GUNLUK_HEDEF - bugun} kart kaldı. Bir karoya dokunarak başla."
            v.findViewById<TextView>(R.id.hapFavori).text = "${sorular.count { it.favori }} favori"

            araclariGoster(v)
        }
    }

    // Hazırlık araçları kartı: sayılar her açılışta veri tabanından hesaplanır
    private suspend fun araclariGoster(v: View) {
        val ctx = context ?: return
        val hikaye = MulakatDatabase.getir(ctx).hikayeDao().hikayeSayisi()
        val rozetler = Rozetler.hesapla(ctx)
        val liste = v.findViewById<LinearLayout>(R.id.araclarListesi)
        liste.removeAllViews()

        fun satir(ikon: Int, baslik: String, alt: String, tiklaninca: () -> Unit) {
            val s = layoutInflater.inflate(R.layout.item_bilgi, liste, false)
            s.findViewById<ImageView>(R.id.imgBilgi).setImageResource(ikon)
            s.findViewById<TextView>(R.id.txtBilgiBaslik).text = baslik
            s.findViewById<TextView>(R.id.txtBilgiAlt).text = alt
            s.setOnClickListener { tiklaninca() }
            liste.addView(s)
        }

        satir(R.drawable.ic_mesaj, "STAR hikâye defterim",
            if (hikaye == 0) "Davranışsal sorular için kendi hikâyelerini yaz" else "$hikaye hikâye yazdın") {
            startActivity(Intent(ctx, HikayelerActivity::class.java))
        }
        satir(R.drawable.ic_yildiz, "Rozetlerim",
            "${rozetler.size} rozetten ${rozetler.count { it.kazanildi }} tanesi kazanıldı") {
            startActivity(Intent(ctx, RozetlerActivity::class.java))
        }
        satir(R.drawable.ic_arama, "Görüşmeciye sorulacak sorular",
            "\"Sizin bir sorunuz var mı?\" kısmına hazırlık") {
            AjandaFragment.acilacakSekme = R.id.btnSorular
            (activity as? MainActivity)?.sekmeyeGit(R.id.menu_ajanda)
        }
    }

    // 4 kategori karosu: her karo o kategorinin sıradaki konusunu açar
    private fun karolariGoster(v: View, alan: String, sorular: List<Soru>) {
        val ctx = context ?: return
        val izgara = v.findViewById<GridLayout>(R.id.karoIzgarasi)
        izgara.removeAllViews()
        val bosluk = ctx.dp(5)

        Alanlar.kategoriler(alan).forEachIndexed { i, kategori ->
            val gorunum = KATEGORI_RENKLERI[i]
            val kartlar = sorular.filter { s -> kategori.konular.any { (a, k) -> s.alan == a && s.konu == k } }
            val bilinen = kartlar.count { it.durum == KartDurumu.BILIYORUM }

            val karo = layoutInflater.inflate(R.layout.item_karo, izgara, false)
            karo.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, gorunum.zemin))
            karo.findViewById<ImageView>(R.id.imgKaro).apply {
                setImageResource(gorunum.ikon)
                imageTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, gorunum.yazi))
            }
            karo.findViewById<TextView>(R.id.txtKaroAdi).apply {
                text = gorunum.kisaAd
                setTextColor(ContextCompat.getColor(ctx, gorunum.yazi))
            }
            karo.findViewById<TextView>(R.id.txtKaroSayi).apply {
                text = "$bilinen / ${kartlar.size} kart"
                setTextColor(ContextCompat.getColor(ctx, gorunum.altYazi))
            }

            // Eşit genişlikte sütunlar
            val parametre = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            )
            parametre.width = 0
            parametre.height = ctx.dp(128)
            parametre.setMargins(bosluk, bosluk, bosluk, bosluk)
            karo.layoutParams = parametre

            karo.setOnClickListener {
                // Görülmemiş kartı olan ilk konu; hepsi görüldüyse ilk konu
                val hedef = kategori.konular.firstOrNull { (a, k) ->
                    sorular.any { it.alan == a && it.konu == k && it.durum == KartDurumu.GORULMEDI }
                } ?: kategori.konular.firstOrNull() ?: return@setOnClickListener
                val intent = Intent(ctx, KartActivity::class.java)
                intent.putExtra(KartActivity.ALAN, hedef.first)
                intent.putExtra(KartActivity.KONU, hedef.second)
                startActivity(intent)
            }
            izgara.addView(karo)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("cv", cvSecili)
        super.onSaveInstanceState(outState)
    }
}
