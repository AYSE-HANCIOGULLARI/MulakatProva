package com.ayse.mulakatprova

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.OutputStream

// Formda yazılan CV bilgileri
data class CvBilgi(
    val ad: String,
    val unvan: String,
    val eposta: String,
    val telefon: String,
    val sehir: String,
    val baglanti: String,
    val ozet: String,
    val egitim: String,
    val deneyim: String,
    val projeler: String,
    val beceriler: String,
    val diller: String
)

// CV'yi A4 sayfaya çizer. Aynı çizim hem ekrandaki önizlemede (Bitmap) hem PDF'te kullanılır.
// PDF'e yazılar gerçek metin olarak çizildiği için ATS (şirketlerin CV okuyan sistemleri) metni okuyabilir;
// bu yüzden tek sütun, sade yazı tipi ve resimsiz bir düzen seçildi.
object CvCizici {

    const val GENISLIK = 595   // A4, nokta (1/72 inç)
    const val YUKSEKLIK = 842
    private const val KENAR = 48f
    private const val ALT_SINIR = YUKSEKLIK - 48f

    private val MUREKKEP = Color.parseColor("#2B1B2E")
    private val VURGU = Color.parseColor("#543A55")
    private val GRI = Color.parseColor("#6F5E72")

    // Sayfaya yerleştirilecek tek bir parça: önceden ölçülmüş metin ve üstündeki boşluk
    private class Parca(val yerlesim: StaticLayout, val ustBosluk: Float, val bolumBasligi: Boolean = false)

    private fun kalem(boyut: Float, renk: Int, kalin: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = boyut
        color = renk
        typeface = Typeface.create(Typeface.SANS_SERIF, if (kalin) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun olc(metin: String, kalem: TextPaint): StaticLayout {
        val genislik = (GENISLIK - 2 * KENAR).toInt()
        return StaticLayout.Builder.obtain(metin, 0, metin.length, kalem, genislik)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(1.5f, 1f)
            .build()
    }

    // Formdaki bilgileri sırayla çizilecek parçalara çevirir. Boş bırakılan bölümler CV'ye girmez.
    private fun parcalar(b: CvBilgi): List<Parca> {
        val liste = mutableListOf<Parca>()
        val govde = kalem(10f, MUREKKEP)
        val kalinGovde = kalem(10.5f, MUREKKEP, kalin = true)

        liste += Parca(olc(b.ad.ifBlank { "Ad Soyad" }, kalem(22f, MUREKKEP, kalin = true)), 0f)
        if (b.unvan.isNotBlank()) liste += Parca(olc(b.unvan, kalem(12f, VURGU)), 2f)
        val iletisim = listOf(b.eposta, b.telefon, b.sehir, b.baglanti).filter { it.isNotBlank() }
        if (iletisim.isNotEmpty()) liste += Parca(olc(iletisim.joinToString("  |  "), kalem(9.5f, GRI)), 6f)

        fun bolum(baslik: String, icerik: String, maddeli: Boolean) {
            if (icerik.isBlank()) return
            liste += Parca(olc(baslik, kalem(11f, VURGU, kalin = true)), 16f, bolumBasligi = true)
            if (!maddeli) {
                liste += Parca(olc(icerik.trim(), govde), 4f)
                return
            }
            // Boş satırla ayrılan her blok bir kayıt: ilk satır başlık, kalan satırlar madde
            icerik.trim().split(Regex("\\n\\s*\\n")).forEachIndexed { i, blok ->
                val satirlar = blok.lines().map { it.trim().trimStart('-', '•', '*').trim() }.filter { it.isNotEmpty() }
                if (satirlar.isEmpty()) return@forEachIndexed
                liste += Parca(olc(satirlar.first(), kalinGovde), if (i == 0) 4f else 8f)
                satirlar.drop(1).forEach { liste += Parca(olc("•  $it", govde), 1f) }
            }
        }

        bolum("ÖZET", b.ozet, maddeli = false)
        bolum("EĞİTİM", b.egitim, maddeli = true)
        bolum("DENEYİM", b.deneyim, maddeli = true)
        bolum("PROJELER", b.projeler, maddeli = true)
        val beceriler = b.beceriler.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
        bolum("BECERİLER", beceriler.joinToString(" · "), maddeli = false)
        bolum("DİLLER VE SERTİFİKALAR", b.diller, maddeli = true)
        return liste
    }

    // Parçaları sayfalara böler. Bölüm başlığı sayfanın en altında tek başına kalmaz, sonraki sayfaya geçer.
    private fun sayfalar(b: CvBilgi): List<List<Parca>> {
        val tum = parcalar(b)
        val sonuc = mutableListOf(mutableListOf<Parca>())
        var y = KENAR
        tum.forEachIndexed { i, p ->
            var gereken = p.ustBosluk + p.yerlesim.height
            if (p.bolumBasligi && i + 1 < tum.size) gereken += tum[i + 1].ustBosluk + tum[i + 1].yerlesim.height
            if (y + gereken > ALT_SINIR && sonuc.last().isNotEmpty()) {
                sonuc += mutableListOf<Parca>()
                y = KENAR
            }
            sonuc.last() += p
            y += p.ustBosluk + p.yerlesim.height
        }
        return sonuc
    }

    private fun sayfayiCiz(canvas: Canvas, parcalar: List<Parca>) {
        canvas.drawColor(Color.WHITE)
        val cizgi = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = VURGU; strokeWidth = 0.8f }
        var y = KENAR
        parcalar.forEach { p ->
            y += p.ustBosluk
            canvas.save()
            canvas.translate(KENAR, y)
            p.yerlesim.draw(canvas)
            canvas.restore()
            y += p.yerlesim.height
            if (p.bolumBasligi) {  // bölüm başlığının altına ince çizgi
                canvas.drawLine(KENAR, y + 2f, GENISLIK - KENAR, y + 2f, cizgi)
                y += 4f
            }
        }
    }

    fun sayfaSayisi(b: CvBilgi): Int = sayfalar(b).size

    // Önizleme: ilk sayfanın 2 kat çözünürlüklü resmi
    fun onizleme(b: CvBilgi): Bitmap {
        val bitmap = Bitmap.createBitmap(GENISLIK * 2, YUKSEKLIK * 2, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(2f, 2f)
        sayfayiCiz(canvas, sayfalar(b).first())
        return bitmap
    }

    // PDF: her sayfa ayrı çizilir, yazılar seçilebilir ve aranabilir metin olarak kalır
    fun pdfYaz(b: CvBilgi, cikis: OutputStream) {
        val belge = PdfDocument()
        sayfalar(b).forEachIndexed { i, parcalar ->
            val sayfa = belge.startPage(PdfDocument.PageInfo.Builder(GENISLIK, YUKSEKLIK, i + 1).create())
            sayfayiCiz(sayfa.canvas, parcalar)
            belge.finishPage(sayfa)
        }
        belge.writeTo(cikis)
        belge.close()
    }
}
