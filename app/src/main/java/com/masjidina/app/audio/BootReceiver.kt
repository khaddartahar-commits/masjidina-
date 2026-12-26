package com.masjidina.app.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.masjidina.app.data.PrayerSettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val allowed = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED
        )
        if (action !in allowed) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = PrayerSettingsStore(context.applicationContext).flow.first()
                AdhanScheduler.scheduleNextAdhan(context.applicationContext, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
