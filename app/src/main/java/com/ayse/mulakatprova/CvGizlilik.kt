package com.ayse.mulakatprova

import android.app.Activity
import android.widget.LinearLayout
import android.widget.ScrollView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// CV'yi yapay zekâya yazdırmadan önce her seferinde gösterilen izin penceresi.
// Neyin gidip neyin gitmediğini açıkça yazar; kullanıcı kabul etmezse hiçbir şey gönderilmez.
object CvGizlilik {

    fun sor(a: Activity, kabul: () -> Unit) {
        val govde = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setPadding(a.dp(20), 0, a.dp(20), a.dp(4)) }
        CvArayuz.not(a, govde, "CV bilgilerin Groq üzerinden yapay zekâya gönderilir. Göndermeden önce iznini istiyoruz.")
        val kart = CvArayuz.kart(a, govde, 12)
        CvArayuz.satir(a, kart, R.drawable.ic_belge, "Ne gönderilir",
            "Hedef pozisyonun, deneyimlerin, projelerin, eğitimin, becerilerin, dillerin ve belgelerin.", null, tikla = null)
        CvArayuz.satir(a, kart, R.drawable.ic_kilit, "Ne gönderilmez",
            "Adın, telefonun, e-postan, şehrin ve bağlantıların. Bunlar CV'ye telefonunda eklenir.", null, tikla = null)
        CvArayuz.satir(a, kart, R.drawable.ic_hedef, "Kime gönderilir",
            "Uygulamanın kendi sunucusu yok; bilgiler doğrudan Groq'un yapay zekâ servisine gider. Yapay zekâ özetini yazar, yaptıklarını maddelere çevirir.",
            null, tikla = null)
        CvArayuz.satir(a, kart, R.drawable.ic_bilgi, "Saklama",
            "CV'n yalnızca bu telefonda durur. Serbest metinlere TC kimlik numarası gibi bilgiler yazma.", null, tikla = null)
        MaterialAlertDialogBuilder(a)
            .setTitle("CV'ni yapay zekâ yazsın mı?")
            .setView(ScrollView(a).apply { addView(govde) })
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Kabul ediyorum, devam et") { _, _ -> kabul() }
            .show()
    }
}
