package com.masjidina.app.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.masjidina.app.data.PrayerKey
import com.masjidina.app.data.PrayerSettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val prayerId = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_ID)
        val stamp = intent.getStringExtra(AdhanScheduler.EXTRA_TRIGGER_STAMP)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = PrayerSettingsStore(context.applicationContext)
                val settings = store.flow.first()
                val rawKey = prayerId?.let { PrayerKey.fromId(it) }
                val soundKey = if (rawKey == PrayerKey.JUMUAH) PrayerKey.DHUHR else rawKey
                val enabled = soundKey == null || settings.isPrayerSoundEnabled(soundKey)

                if (enabled && !settings.masterMuted) {
                    AdhanAudioPlayer.playAdhan(
                        context = context.applicationContext,
                        settings = settings,
                        triggerStamp = stamp
                    )
                }
                AdhanScheduler.scheduleNextAdhan(context.applicationContext, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
