package com.ayse.mulakatprova

import android.content.Context
import android.graphics.Color
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Bütün ekranlarda tekrar eden küçük yardımcılar.

val TURKCE: Locale = Locale.forLanguageTag("tr-TR")

// Ekranı kenardan kenara açar (durum çubuğu simgeleri koyu, zemin krem)
// ve içeriği sistem çubuklarının altında kalmayacak şekilde kaydırır.
// koyu = true: koyu zeminli ekranlarda (prova) sistem simgeleri açık renk olur.
fun AppCompatActivity.kenarlariAyarla(kok: View, koyu: Boolean = false) {
    val stil = if (koyu) SystemBarStyle.dark(Color.TRANSPARENT)
    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    enableEdgeToEdge(statusBarStyle = stil, navigationBarStyle = stil)
    // Tasarım dosyasındaki kendi boşluğu korunur, sistem çubuklarının payı üstüne eklenir.
    val sol = kok.paddingLeft
    val ust = kok.paddingTop
    val sag = kok.paddingRight
    val alt = kok.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(kok) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        // Klavye açıksa alt boşluk klavye kadar olur (yazı alanları klavyenin altında kalmasın)
        val klavye = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
        v.setPadding(sol + bars.left, ust + bars.top, sag + bars.right, alt + maxOf(bars.bottom, klavye))
        WindowInsetsCompat.CONSUMED
    }
}

// dp değerini piksele çevirir (kodla oluşturulan görünümler için)
fun Context.dp(deger: Int): Int = (deger * resources.displayMetrics.density).toInt()

// "17 Aralık Perşembe"
fun tarihYazisi(millis: Long): String =
    SimpleDateFormat("d MMMM EEEE", TURKCE).format(Date(millis))

// "17 Aralık 2026"
fun kisaTarih(millis: Long): String =
    SimpleDateFormat("d MMMM yyyy", TURKCE).format(Date(millis))

// Her mülakat kategorisinin simgesi ve renkleri. Sıra Alanlar.kategoriler() ile aynı:
// İK mülakatı, teknik mülakat, davranışsal mülakat, vaka çalışması.
data class KategoriRenk(
    val kisaAd: String,
    val ikon: Int,
    val zemin: Int,     // karo ve soru kartı zemini
    val yazi: Int,      // zemin üstündeki başlık rengi
    val altYazi: Int,   // zemin üstündeki ikincil yazı rengi
    val cubuk: Int      // açık zemindeki ilerleme çubuğu rengi
)

val KATEGORI_RENKLERI = listOf(
    KategoriRenk("İK mülakatı", R.drawable.ic_kisiler, R.color.erik, R.color.limon, R.color.toz_mor, R.color.erik),
    KategoriRenk("Teknik", R.drawable.ic_kod, R.color.lime, R.color.patlican, R.color.erik, R.color.lime_koyu),
    KategoriRenk("Davranışsal", R.drawable.ic_mesaj, R.color.limon, R.color.patlican, R.color.erik, R.color.patlican),
    KategoriRenk("Vaka", R.drawable.ic_ampul, R.color.toz_mor, R.color.patlican, R.color.patlican, R.color.toz_mor)
)
