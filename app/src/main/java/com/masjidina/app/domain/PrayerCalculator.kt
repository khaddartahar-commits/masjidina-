package com.masjidina.app.domain

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import com.masjidina.app.data.MadhabOption
import com.masjidina.app.data.PrayerSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class PrayerRow(
    val key: String,
    val labelAr: String,
    val timeText: String
)

object PrayerCalculator {
    fun calculateOffline(
        settings: PrayerSettings,
        date: LocalDate = LocalDate.now(ZoneId.of(settings.zoneId))
    ): List<PrayerRow> {
        val zone = ZoneId.of(settings.zoneId)
        val coords = Coordinates(settings.latitude, settings.longitude)
        val madhab = if (settings.madhab == MadhabOption.HANAFI) Madhab.HANAFI else Madhab.SHAFI
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.copy(madhab = madhab)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val times = PrayerTimes(coords, dateComponents, params)
        val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)

        fun fmt(key: String, label: String, instant: Instant): PrayerRow {
            val adjusted = instant.plusSeconds((settings.offsets[key] ?: 0) * 60L)
            return PrayerRow(key, label, formatter.format(adjusted))
        }

        return listOf(
            fmt("Fajr", "الفجر", times.fajr),
            fmt("Sunrise", "الشروق", times.sunrise),
            fmt("Dhuhr", "الظهر", times.dhuhr),
            fmt("Asr", "العصر", times.asr),
            fmt("Maghrib", "المغرب", times.maghrib),
            fmt("Isha", "العشاء", times.isha)
        )
    }

    // مزامنة اختيارية عبر الإنترنت (AlAdhan API) مع الرجوع التلقائي للحساب الفلكي المحلي
    suspend fun fetchOnlineTimingsOrFallback(
        settings: PrayerSettings,
        date: LocalDate = LocalDate.now(ZoneId.of(settings.zoneId))
    ): Pair<List<PrayerRow>, String> = withContext(Dispatchers.IO) {
        if (!settings.onlineSyncEnabled) {
            return@withContext calculateOffline(settings, date) to "بدون إنترنت (Adhan2)"
        }
        return@withContext try {
            val school = if (settings.madhab == MadhabOption.HANAFI) 1 else 0
            val url = URL(
                "https://api.aladhan.com/v1/timings/${date.dayOfMonth}-${date.monthValue}-${date.year}" +
                    "?latitude=${settings.latitude}&longitude=${settings.longitude}&method=3&school=$school"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val timings = JSONObject(body).getJSONObject("data").getJSONObject("timings")
            val zone = ZoneId.of(settings.zoneId)
            val fmt = DateTimeFormatter.ofPattern("HH:mm")

            fun applyOffset(key: String, raw: String): String {
                val clean = raw.substringBefore(" ").trim()
                val parsed = java.time.LocalTime.parse(clean, fmt)
                val adjusted = parsed.plusMinutes((settings.offsets[key] ?: 0).toLong())
                return adjusted.atDate(date).atZone(zone).format(fmt)
            }

            val rows = listOf(
                PrayerRow("Fajr", "الفجر", applyOffset("Fajr", timings.getString("Fajr"))),
                PrayerRow("Sunrise", "الشروق", applyOffset("Sunrise", timings.getString("Sunrise"))),
                PrayerRow("Dhuhr", "الظهر", applyOffset("Dhuhr", timings.getString("Dhuhr"))),
                PrayerRow("Asr", "العصر", applyOffset("Asr", timings.getString("Asr"))),
                PrayerRow("Maghrib", "المغرب", applyOffset("Maghrib", timings.getString("Maghrib"))),
                PrayerRow("Isha", "العشاء", applyOffset("Isha", timings.getString("Isha")))
            )
            rows to "متصل بالإنترنت (متزامن)"
        } catch (_: Exception) {
            calculateOffline(settings, date) to "بدون إنترنت (Adhan2)"
        }
    }
}
