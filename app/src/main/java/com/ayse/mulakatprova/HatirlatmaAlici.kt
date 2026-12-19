package com.ayse.mulakatprova

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Alarm zamanı gelince bildirimi gösterir.
// Telefon yeniden başlayınca alarmlar silinir; BOOT_COMPLETED ile yeniden kurulur.
class HatirlatmaAlici : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Hatirlatici.kur(context)
        } else {
            Hatirlatici.bildirimGoster(context, intent.getIntExtra(Hatirlatici.EK_TUR, Hatirlatici.TUR_SABAH))
        }
    }
}
