package com.ayse.mulakatprova

import android.Manifest
import android.annotation.SuppressLint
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
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.materialswitch.MaterialSwitch

// Ajanda: hazırlık listesi, mülakat günü adımları, görüşmeciye sorulacak sorular
// ve mülakat hatırlatması.
// Uygulama yalnızca Türkçe olduğu için ekran yazıları strings.xml'e taşınmadı;
// Android Studio'nun "çeviri için kaynak kullan" uyarısı (SetTextI18n) bu yüzden bu sınıfta kapatıldı.
@SuppressLint("SetTextI18n")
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
            R.id.btnSonrasi -> mulakatSonrasi(alan)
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
                kart.addView(numaraliSatir(kart, no++, madde.baslik, madde.aciklama, R.color.beyaz, R.drawable.bg_daire_lime))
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

    // Mülakat sonrası: teşekkür ve takip maili rehberi. Şablon, CV'deki ad ve hedef pozisyonla doldurulur;
    // görüşmecinin adı ve konuşulan konu yazılınca maile eklenir, kopyalanabilir ya da e-posta uygulamasında açılır.
    private fun mulakatSonrasi(alan: LinearLayout) {
        val ctx = requireContext()
        fun bolum(baslik: String, sayac: String = "") {
            val b = layoutInflater.inflate(R.layout.item_bolum_baslik, alan, false)
            b.findViewById<TextView>(R.id.txtBolumAdi).text = baslik
            b.findViewById<TextView>(R.id.txtBolumSayac).text = sayac
            alan.addView(b)
        }
        fun kart(satirlar: List<Pair<String, String>>, renk: Int, daire: Int) {
            val k = LinearLayout(ctx)
            k.orientation = LinearLayout.VERTICAL
            k.setBackgroundResource(R.drawable.bg_kart)
            k.setPadding(0, ctx.dp(4), 0, ctx.dp(4))
            satirlar.forEachIndexed { i, (b, a) -> k.addView(numaraliSatir(k, i + 1, b, a, renk, daire)) }
            alan.addView(k)
        }

        val giris = TextView(ctx)
        giris.text = "Görüşme bitti. Kısa bir teşekkür maili seni akılda tutar ve ilgini gösterir."
        giris.setTextColor(ContextCompat.getColor(ctx, R.color.gri))
        giris.textSize = 14f
        giris.setPadding(0, ctx.dp(16), 0, 0)
        alan.addView(giris)

        bolum("Ne zaman gönder?")
        kart(listOf(
            "Ertesi gün sabah" to "09.30 ile 11.00 arası en uygun zaman; mesai saati içinde gönder.",
            "En geç 2 gün içinde" to "Görüşmeden hemen sonra yazmak aceleci, iki günden sonra yazmak geç kalmış görünür."
        ), R.color.beyaz, R.drawable.bg_daire_lime)

        bolum("Mailde 4 parça", "kısa tut")
        kart(listOf(
            "Hitap ve teşekkür" to "Görüşmecinin adıyla başla, zaman ayırdığı için teşekkür et.",
            "Görüşmeden bir ayrıntı" to "Konuştuğunuz bir konuyu an; kopyala-yapıştır gibi durmaz, akılda kalırsın.",
            "İlgini tekrar söyle" to "Bu role neden uygun olduğunu tek cümleyle hatırlat.",
            "Kısa kapanış" to "Geri dönüşlerini beklediğini yaz; adını ve telefonunu ekle."
        ), R.color.erik, R.drawable.bg_daire_erik)

        // Şablon: ad ve pozisyon uygulamadan gelir, görüşmeci adı ve konu yazılır
        bolum("Hazır şablon", "doldur ve gönder")
        val cv = CvVerisi.yukle(ctx)
        val pozisyon = cv.hedef.ifBlank { Tercihler.alan(ctx) ?: "[Pozisyon]" }
        val adSoyad = cv.ad.ifBlank { "[Adın Soyadın]" }
        var gorusmeci = ""
        var konu = ""
        val sablonKart = LinearLayout(ctx)
        sablonKart.orientation = LinearLayout.VERTICAL
        sablonKart.setBackgroundResource(R.drawable.bg_kart)
        sablonKart.setPadding(ctx.dp(16), ctx.dp(4), ctx.dp(16), ctx.dp(16))
        alan.addView(sablonKart)
        val onizleme = TextView(ctx)
        fun konuSatiri() = "Teşekkürler · $pozisyon görüşmesi · $adSoyad"
        fun govde() = "Sayın ${gorusmeci.ifBlank { "[Görüşmecinin adı]" }} Hanım/Bey,\n\n" +
                "Bugün gerçekleştirdiğimiz $pozisyon görüşmesi ve ayırdığınız zaman için teşekkür ederim. " +
                "Özellikle ${konu.ifBlank { "[konuştuğumuz konu]" }} üzerine konuşmak, rolü daha iyi anlamamı sağladı.\n\n" +
                "Görüşmeden sonra bu pozisyonda ekibe katkı sağlayabileceğime daha çok inanıyorum. " +
                "Süreçle ilgili dönüşünüzü bekliyorum.\n\nSaygılarımla,\n$adSoyad" +
                (if (cv.telefon.isNotBlank()) "\n${cv.telefon}" else "")
        fun yenile() { onizleme.text = "Konu: ${konuSatiri()}\n\n${govde()}" }
        CvArayuz.alan(requireActivity(), sablonKart, "Görüşmecinin adı", "") { gorusmeci = it.trim(); yenile() }
        CvArayuz.alan(requireActivity(), sablonKart, "Görüşmede konuştuğunuz bir konu", "",
            "Örneğin: ekibin kullandığı veri tabanı yapısı") { konu = it.trim(); yenile() }
        onizleme.setTextColor(ContextCompat.getColor(ctx, R.color.patlican))
        onizleme.textSize = 14f
        onizleme.setLineSpacing(ctx.dp(3).toFloat(), 1f)
        onizleme.setBackgroundResource(R.drawable.bg_yuvarlak)
        onizleme.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.lime_acik))
        onizleme.setPadding(ctx.dp(14), ctx.dp(12), ctx.dp(14), ctx.dp(12))
        sablonKart.addView(onizleme, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = ctx.dp(14) })
        yenile()
        CvArayuz.ekleDugmesi(requireActivity(), sablonKart, "Metni kopyala") {
            val pano = ctx.getSystemService(android.content.ClipboardManager::class.java)
            pano.setPrimaryClip(android.content.ClipData.newPlainText("Takip maili", "${konuSatiri()}\n\n${govde()}"))
            Toast.makeText(ctx, "Mail metni kopyalandı", Toast.LENGTH_SHORT).show()
        }
        CvArayuz.ekleDugmesi(requireActivity(), sablonKart, "E-posta uygulamasında aç") {
            val mail = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
                .putExtra(Intent.EXTRA_SUBJECT, konuSatiri())
                .putExtra(Intent.EXTRA_TEXT, govde())
            runCatching { startActivity(mail) }.onFailure {
                Toast.makeText(ctx, "E-posta uygulaması bulunamadı; metni kopyalayıp gönder", Toast.LENGTH_LONG).show()
            }
        }

        bolum("Yapma")
        val uyari = TextView(ctx)
        uyari.text = listOf(
            "Her gün yazıp \"Hâlâ dönmediniz mi?\" diye sormak",
            "Uzun, tekrar eden paragraflar yazmak",
            "WhatsApp'tan ya da telefonla ısrarla aramak",
            "Görüşmecinin adını ya da şirketin adını yanlış yazmak"
        ).joinToString("\n") { "• $it" }
        uyari.setBackgroundResource(R.drawable.bg_uyari)
        uyari.setTextColor(ContextCompat.getColor(ctx, R.color.patlican))
        uyari.textSize = 14f
        uyari.setLineSpacing(ctx.dp(4).toFloat(), 1f)
        uyari.setPadding(ctx.dp(16), ctx.dp(14), ctx.dp(16), ctx.dp(14))
        alan.addView(uyari)

        val not = TextView(ctx)
        not.text = "Cevap gelmezse sabırlı ol; işe alım süreçleri genelde 1-2 hafta sürer. Bir hafta sonra tek bir kısa hatırlatma yeterli."
        not.setTextColor(ContextCompat.getColor(ctx, R.color.gri))
        not.textSize = 13f
        not.setPadding(0, ctx.dp(12), 0, 0)
        alan.addView(not)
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
