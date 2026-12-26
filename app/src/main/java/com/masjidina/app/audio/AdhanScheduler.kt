package com.masjidina.app.audio

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.masjidina.app.data.MasjidinaSettings
import com.masjidina.app.data.PrayerKey
import com.masjidina.app.domain.PrayerEngine
import java.time.DayOfWeek
import java.time.Instant

/**
 * جدولة الأذان القادم محلياً عبر AlarmManager بدون إنترنت.
 * لا يُنشئ أي إشعارات أو تنبيهات للأمور الأخرى — الأذان الصوتي فقط.
 */
object AdhanScheduler {

    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_TRIGGER_STAMP = "extra_trigger_stamp"
    private const val REQUEST_CODE = 202701

    fun scheduleNextAdhan(context: Context, settings: MasjidinaSettings, now: Instant = Instant.now()) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // إذا كان الكتم العام مفعلاً أو لا يوجد ملف أذان صوتي، نلغي المنبه الحالي.
        if (settings.masterMuted || !AdhanAudioPlayer.hasAnyAdhanSource(context, settings)) {
            cancel(context)
            return
        }

        val zone = PrayerEngine.resolveZone(settings.zoneId)
        val today = now.atZone(zone).toLocalDate()
        val candidates = listOf(today, today.plusDays(1)).flatMap { date ->
            val isFriday = date.dayOfWeek == DayOfWeek.FRIDAY
            val entries = PrayerEngine.calculateDayEntries(settings, date).first
            entries.filter { entry ->
                val activeForDay = if (isFriday) {
                    entry.key != PrayerKey.DHUHR
                } else {
                    entry.key != PrayerKey.JUMUAH
                }
                val soundKey = if (entry.key == PrayerKey.JUMUAH) PrayerKey.DHUHR else entry.key
                activeForDay &&
                    entry.adhanInstant.isAfter(now.plusSeconds(2)) &&
                    settings.isPrayerSoundEnabled(soundKey)
            }.map { date to it }
        }

        val (targetDate, nextEntry) = candidates.minByOrNull { it.second.adhanInstant } ?: run {
            cancel(context)
            return
        }

        val stamp = "${targetDate}_${nextEntry.key.id}"
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, nextEntry.key.id)
            putExtra(EXTRA_TRIGGER_STAMP, stamp)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = nextEntry.adhanInstant.toEpochMilli()
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        runCatching {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdhanReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching { alarmManager.cancel(pi) }
        pi.cancel()
    }
}
