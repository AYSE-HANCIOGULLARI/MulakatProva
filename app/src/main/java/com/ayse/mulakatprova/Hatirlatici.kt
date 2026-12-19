package com.ayse.mulakatprova

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// Mülakat hatırlatmaları: mülakattan bir gün önce saat 20.00'de ve mülakat sabahı 08.00'de bildirim.
// Zamanı AlarmManager tutar; zamanı gelince HatirlatmaAlici bildirimi gösterir.
object Hatirlatici {

    const val TUR_AKSAM = 1
    const val TUR_SABAH = 2
    const val TUR_DENEME = 3
    const val EK_TUR = "tur"
    private const val KANAL = "mulakat_hatirlatma"
    private const val SAAT = 60 * 60 * 1000L

    // Android 13 ve üstünde bildirim için kullanıcı izni gerekir
    fun izinGerekli(context: Context): Boolean =
        Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED

    // Tarih değişince, anahtar açılıp kapanınca ve telefon yeniden başlayınca çağrılır.
    fun kur(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        alarm.cancel(bekleyen(context, TUR_AKSAM))
        alarm.cancel(bekleyen(context, TUR_SABAH))

        val tarih = Tercihler.mulakatTarihi(context) // mülakat gününün 00.00'ı
        if (!Tercihler.hatirlatmaAcik(context) || tarih == Tercihler.TARIH_YOK) return

        val simdi = System.currentTimeMillis()
        val aksam = tarih - 4 * SAAT  // önceki gün 20.00
        val sabah = tarih + 8 * SAAT  // mülakat günü 08.00
        if (aksam > simdi) alarm.set(AlarmManager.RTC_WAKEUP, aksam, bekleyen(context, TUR_AKSAM))
        if (sabah > simdi) alarm.set(AlarmManager.RTC_WAKEUP, sabah, bekleyen(context, TUR_SABAH))
    }

    private fun bekleyen(context: Context, tur: Int): PendingIntent {
        val niyet = Intent(context, HatirlatmaAlici::class.java)
        niyet.putExtra(EK_TUR, tur)
        return PendingIntent.getBroadcast(
            context, tur, niyet,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    // İzin yoksa bildirim gösterilmez (izinGerekli ile kontrol ediliyor)
    @SuppressLint("MissingPermission")
    fun bildirimGoster(context: Context, tur: Int) {
        if (izinGerekli(context)) return
        kanalOlustur(context)

        val (baslik, metin) = when (tur) {
            TUR_AKSAM -> "Yarın mülakatın var" to
                    "Kısa bir prova yap, kıyafetini ve belgelerini hazırla. Erken uyumayı unutma."
            TUR_SABAH -> "Bugün mülakat günü" to
                    "Kendine güven. Ajanda'daki mülakat günü planına bir göz at."
            else -> "Hatırlatma çalışıyor" to
                    "Mülakattan bir gün önce akşam ve mülakat sabahı böyle bir bildirim alacaksın."
        }

        val ac = Intent(context, MainActivity::class.java)
        ac.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        val dokununca = PendingIntent.getActivity(context, 0, ac, PendingIntent.FLAG_IMMUTABLE)

        val bildirim = NotificationCompat.Builder(context, KANAL)
            .setSmallIcon(R.drawable.ic_launcher_on)
            .setColor(ContextCompat.getColor(context, R.color.erik))
            .setContentTitle(baslik)
            .setContentText(metin)
            .setStyle(NotificationCompat.BigTextStyle().bigText(metin))
            .setContentIntent(dokununca)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(tur, bildirim)
    }

    // Android 8 ve üstünde bildirimler bir kanala bağlı olmalı
    private fun kanalOlustur(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val kanal = NotificationChannel(KANAL, "Mülakat hatırlatmaları", NotificationManager.IMPORTANCE_DEFAULT)
        kanal.description = "Mülakattan bir gün önce ve mülakat sabahı gelen hatırlatmalar"
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(kanal)
    }
}
