package com.masjidina.app.domain

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import com.masjidina.app.data.BoardPhase
import com.masjidina.app.data.CalculationMethodOption
import com.masjidina.app.data.MadhabOption
import com.masjidina.app.data.MasjidinaSettings
import com.masjidina.app.data.PrayerBoardState
import com.masjidina.app.data.PrayerEntry
import com.masjidina.app.data.PrayerKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant as KxInstant
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField

object PrayerEngine {

    const val PRE_ADHAN_FOCUS_SECONDS = 60L
    const val ADHAN_NOW_SECONDS = 60L

    private val arabicDays = mapOf(
        DayOfWeek.SATURDAY to "السبت",
        DayOfWeek.SUNDAY to "الأحد",
        DayOfWeek.MONDAY to "الإثنين",
        DayOfWeek.TUESDAY to "الثلاثاء",
        DayOfWeek.WEDNESDAY to "الأربعاء",
        DayOfWeek.THURSDAY to "الخميس",
        DayOfWeek.FRIDAY to "الجمعة"
    )

    private val arabicGregorianMonths = listOf(
        "جانفي", "فيفري", "مارس", "أفريل", "ماي", "جوان",
        "جويلية", "أوت", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val arabicHijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun resolveZone(zoneId: String): ZoneId =
        runCatching { ZoneId.of(zoneId) }.getOrElse { ZoneId.of("Africa/Algiers") }

    fun resolveParameters(method: CalculationMethodOption, madhabOption: MadhabOption): CalculationParameters {
        val madhab = if (madhabOption == MadhabOption.HANAFI) Madhab.HANAFI else Madhab.SHAFI
        val base = when (method) {
            CalculationMethodOption.ALGERIA ->
                CalculationMethod.OTHER.parameters.copy(fajrAngle = 18.0, ishaAngle = 17.0)
            CalculationMethodOption.MWL ->
                CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
            CalculationMethodOption.UMM_AL_QURA ->
                CalculationMethod.UMM_AL_QURA.parameters
            CalculationMethodOption.EGYPTIAN ->
                CalculationMethod.EGYPTIAN.parameters
            CalculationMethodOption.TUNISIA ->
                CalculationMethod.OTHER.parameters.copy(fajrAngle = 18.0, ishaAngle = 18.0)
            CalculationMethodOption.MOROCCO ->
                CalculationMethod.OTHER.parameters.copy(fajrAngle = 19.0, ishaAngle = 17.0)
            CalculationMethodOption.KARACHI ->
                CalculationMethod.KARACHI.parameters
            CalculationMethodOption.NORTH_AMERICA ->
                CalculationMethod.NORTH_AMERICA.parameters
            CalculationMethodOption.DUBAI ->
                CalculationMethod.DUBAI.parameters
        }
        return base.copy(madhab = madhab)
    }

    fun resolveEffectiveDate(settings: MasjidinaSettings, now: Instant): LocalDate {
        val zone = resolveZone(settings.zoneId)
        val systemToday = now.atZone(zone).toLocalDate()
        return if (settings.useSystemYear) {
            systemToday
        } else {
            val year = settings.manualYear.coerceIn(2026, 2127)
            val safeDay = systemToday.dayOfMonth.coerceAtMost(
                LocalDate.of(year, systemToday.monthValue, 1).lengthOfMonth()
            )
            LocalDate.of(year, systemToday.monthValue, safeDay)
        }
    }

    private val fmt24 = DateTimeFormatter.ofPattern("HH:mm")
    private val fmt12 = DateTimeFormatter.ofPattern("hh:mm")

    fun formatPrayerTime(instant: Instant, zone: ZoneId, use24Hour: Boolean): String {
        val base = if (use24Hour) fmt24 else fmt12
        return base.withZone(zone).format(instant)
    }

    fun formatPrayerTimeWithPeriod(instant: Instant, zone: ZoneId, use24Hour: Boolean): String {
        val zoned = instant.atZone(zone)
        if (use24Hour) {
            return fmt24.format(zoned)
        }
        val base = fmt12.format(zoned)
        val period = if (zoned.hour < 12) "ص" else "م"
        return "$base $period"
    }

    fun formatGregorianArabic(date: LocalDate): String {
        val dayName = arabicDays[date.dayOfWeek] ?: ""
        val monthName = arabicGregorianMonths[(date.monthValue - 1).coerceIn(0, 11)]
        return "$dayName ${date.dayOfMonth} $monthName ${date.year}"
    }

    fun formatHijriArabic(date: LocalDate, adjustmentDays: Int): String {
        return runCatching {
            val adjusted = date.plusDays(adjustmentDays.toLong())
            val hijri = HijrahDate.from(adjusted)
            val day = hijri.get(ChronoField.DAY_OF_MONTH)
            val month = hijri.get(ChronoField.MONTH_OF_YEAR)
            val year = hijri.get(ChronoField.YEAR)
            val monthName = arabicHijriMonths[(month - 1).coerceIn(0, 11)]
            "$day $monthName $year هـ"
        }.getOrElse { "" }
    }

    fun formatCountdown(seconds: Long, forceMinutesSeconds: Boolean = false): String {
        val safe = seconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (forceMinutesSeconds || h == 0L) {
            String.format("%02d:%02d", (safe / 60).coerceAtMost(99), s)
        } else {
            String.format("%02d:%02d", h, m)
        }
    }

    fun calculateDayEntries(
        settings: MasjidinaSettings,
        date: LocalDate
    ): Pair<List<PrayerEntry>, String> {
        val zone = resolveZone(settings.zoneId)
        val coords = Coordinates(settings.latitude, settings.longitude)
        val params = resolveParameters(settings.method, settings.madhab)
        val times = PrayerTimes(coords, DateComponents(date.year, date.monthValue, date.dayOfMonth), params)

        fun buildInstant(kx: KxInstant, offsetMin: Int): Instant =
            Instant.ofEpochMilli(kx.toEpochMilliseconds()).plusSeconds(offsetMin * 60L)

        fun makeEntry(key: PrayerKey, kx: KxInstant): PrayerEntry {
            val off = settings.offsets[key.id] ?: 0
            val delay = settings.iqamahDelays[key.id] ?: 15
            val adhan = buildInstant(kx, off)
            val iqamah = if (key.isFard) adhan.plusSeconds(delay * 60L) else null
            return PrayerEntry(
                key = key,
                adhanInstant = adhan,
                iqamahInstant = iqamah,
                adhanFormatted = formatPrayerTime(adhan, zone, settings.use24Hour),
                iqamahFormatted = iqamah?.let { formatPrayerTime(it, zone, settings.use24Hour) } ?: "--:--",
                offsetMinutes = off,
                iqamahDelayMinutes = delay
            )
        }

        val sunriseOffset = settings.offsets[PrayerKey.SUNRISE.id] ?: 0
        val sunriseInstant = buildInstant(times.sunrise, sunriseOffset)
        val sunriseText = formatPrayerTimeWithPeriod(sunriseInstant, zone, settings.use24Hour)

        val jumuahAdhan = date.atTime(LocalTime.of(settings.jumuahHour.coerceIn(10, 15), settings.jumuahMinute.coerceIn(0, 59)))
            .atZone(zone)
            .toInstant()
        val jumuahIqamah = jumuahAdhan.plusSeconds(settings.jumuahIqamahDelay.coerceIn(0, 60) * 60L)
        val jumuahEntry = PrayerEntry(
            key = PrayerKey.JUMUAH,
            adhanInstant = jumuahAdhan,
            iqamahInstant = jumuahIqamah,
            adhanFormatted = formatPrayerTime(jumuahAdhan, zone, settings.use24Hour),
            iqamahFormatted = formatPrayerTime(jumuahIqamah, zone, settings.use24Hour),
            offsetMinutes = 0,
            iqamahDelayMinutes = settings.jumuahIqamahDelay
        )

        val entries = listOf(
            makeEntry(PrayerKey.FAJR, times.fajr),
            makeEntry(PrayerKey.DHUHR, times.dhuhr),
            makeEntry(PrayerKey.ASR, times.asr),
            makeEntry(PrayerKey.MAGHRIB, times.maghrib),
            makeEntry(PrayerKey.ISHA, times.isha),
            jumuahEntry
        )

        return entries to sunriseText
    }

    fun buildBoardState(
        settings: MasjidinaSettings,
        now: Instant,
        isAdhanAudioPlaying: Boolean = false
    ): PrayerBoardState {
        val zone = resolveZone(settings.zoneId)
        val effectiveDate = resolveEffectiveDate(settings, now)
        val isFriday = effectiveDate.dayOfWeek == DayOfWeek.FRIDAY
        val (entries, sunriseText) = calculateDayEntries(settings, effectiveDate)

        // Compare using effectiveDate's time-of-day if user selected a custom manual year.
        val evalNow = if (settings.useSystemYear) {
            now
        } else {
            val clock = now.atZone(zone).toLocalTime()
            effectiveDate.atTime(clock).atZone(zone).toInstant()
        }

        // On Friday, Jumu'ah replaces Dhuhr for active countdown/focus.
        val activeSchedule = if (isFriday) {
            entries.filter { it.key != PrayerKey.DHUHR }
        } else {
            entries.filter { it.key != PrayerKey.JUMUAH }
        }

        // 1) PRE_ADHAN_FOCUS: final 60 seconds before Adhan
        val preAdhanEntry = activeSchedule.firstOrNull { entry ->
            val secs = Duration.between(evalNow, entry.adhanInstant).seconds
            secs in 1..PRE_ADHAN_FOCUS_SECONDS
        }
        if (preAdhanEntry != null) {
            val secs = Duration.between(evalNow, preAdhanEntry.adhanInstant).seconds.coerceAtLeast(1L)
            return PrayerBoardState(
                entries = entries,
                sunriseText = sunriseText,
                focusedKey = preAdhanEntry.key,
                phase = BoardPhase.PRE_ADHAN_FOCUS,
                countdownSeconds = secs,
                countdownFormatted = formatCountdown(secs, forceMinutesSeconds = true),
                progressFraction = ((PRE_ADHAN_FOCUS_SECONDS - secs).toFloat() / PRE_ADHAN_FOCUS_SECONDS).coerceIn(0f, 1f),
                headlineText = "يقترب أذان صلاة ${preAdhanEntry.key.nameAr}",
                subText = "استعد للصلاة — التركيز على الصلاة التي ستقام",
                gregorianDateText = formatGregorianArabic(effectiveDate),
                hijriDateText = formatHijriArabic(effectiveDate, settings.hijriAdjustment),
                activeYear = effectiveDate.year,
                isFriday = isFriday
            )
        }

        // 2) ADHAN_NOW: first 60 seconds at Adhan time
        val adhanNowEntry = activeSchedule.firstOrNull { entry ->
            val elapsed = Duration.between(entry.adhanInstant, evalNow).seconds
            elapsed in 0 until ADHAN_NOW_SECONDS
        }
        if (adhanNowEntry != null) {
            val iqamahTarget = adhanNowEntry.iqamahInstant ?: adhanNowEntry.adhanInstant.plusSeconds(60)
            val secs = Duration.between(evalNow, iqamahTarget).seconds.coerceAtLeast(0L)
            val soundOn = settings.isPrayerSoundEnabled(adhanNowEntry.key)
            val statusSub = when {
                isAdhanAudioPlaying -> "جاري تشغيل الأذان الآن"
                !soundOn -> "الصوت مكتوم — حان وقت الصلاة"
                else -> "يُرجى إغلاق الهواتف وتسوية الصفوف"
            }
            return PrayerBoardState(
                entries = entries,
                sunriseText = sunriseText,
                focusedKey = adhanNowEntry.key,
                phase = BoardPhase.ADHAN_NOW,
                countdownSeconds = secs,
                countdownFormatted = formatCountdown(secs, forceMinutesSeconds = true),
                progressFraction = 1f,
                headlineText = "حان الآن وقت أذان صلاة ${adhanNowEntry.key.nameAr}",
                subText = statusSub,
                gregorianDateText = formatGregorianArabic(effectiveDate),
                hijriDateText = formatHijriArabic(effectiveDate, settings.hijriAdjustment),
                activeYear = effectiveDate.year,
                isFriday = isFriday
            )
        }

        // 3) IQAMAH_COUNTDOWN: after Adhan window and before Iqamah
        val iqamahEntry = activeSchedule.firstOrNull { entry ->
            val iq = entry.iqamahInstant ?: return@firstOrNull false
            evalNow.isAfter(entry.adhanInstant) && evalNow.isBefore(iq)
        }
        if (iqamahEntry != null) {
            val iq = iqamahEntry.iqamahInstant!!
            val totalSecs = Duration.between(iqamahEntry.adhanInstant, iq).seconds.coerceAtLeast(1L)
            val secs = Duration.between(evalNow, iq).seconds.coerceAtLeast(1L)
            return PrayerBoardState(
                entries = entries,
                sunriseText = sunriseText,
                focusedKey = iqamahEntry.key,
                phase = BoardPhase.IQAMAH_COUNTDOWN,
                countdownSeconds = secs,
                countdownFormatted = formatCountdown(secs, forceMinutesSeconds = true),
                progressFraction = ((totalSecs - secs).toFloat() / totalSecs).coerceIn(0f, 1f),
                headlineText = "تبقى على إقامة صلاة ${iqamahEntry.key.nameAr}",
                subText = "يُرجى إغلاق الهواتف وتسوية الصفوف",
                gregorianDateText = formatGregorianArabic(effectiveDate),
                hijriDateText = formatHijriArabic(effectiveDate, settings.hijriAdjustment),
                activeYear = effectiveDate.year,
                isFriday = isFriday
            )
        }

        // 4) NORMAL: count down to next prayer (or tomorrow's Fajr)
        val nextToday = activeSchedule.firstOrNull { it.adhanInstant.isAfter(evalNow) }
        val (nextEntry, prevInstant) = if (nextToday != null) {
            val idx = activeSchedule.indexOf(nextToday)
            val prev = if (idx > 0) activeSchedule[idx - 1].adhanInstant else {
                val yesterday = calculateDayEntries(settings, effectiveDate.minusDays(1)).first
                yesterday.firstOrNull { it.key == PrayerKey.ISHA }?.adhanInstant
                    ?: evalNow.minusSeconds(3600)
            }
            nextToday to prev
        } else {
            val tomorrow = calculateDayEntries(settings, effectiveDate.plusDays(1)).first
            val tomorrowFajr = tomorrow.first { it.key == PrayerKey.FAJR }
            val lastIsha = activeSchedule.firstOrNull { it.key == PrayerKey.ISHA }?.adhanInstant
                ?: evalNow.minusSeconds(3600)
            tomorrowFajr to lastIsha
        }

        val totalSecs = Duration.between(prevInstant, nextEntry.adhanInstant).seconds.coerceAtLeast(1L)
        val secs = Duration.between(evalNow, nextEntry.adhanInstant).seconds.coerceAtLeast(0L)

        return PrayerBoardState(
            entries = entries,
            sunriseText = sunriseText,
            focusedKey = nextEntry.key,
            phase = BoardPhase.NORMAL,
            countdownSeconds = secs,
            countdownFormatted = formatCountdown(secs),
            progressFraction = ((totalSecs - secs).toFloat() / totalSecs).coerceIn(0f, 1f),
            headlineText = "الصلاة القادمة: ${nextEntry.key.nameAr}",
            subText = "يعمل التطبيق محلياً بدون إنترنت",
            gregorianDateText = formatGregorianArabic(effectiveDate),
            hijriDateText = formatHijriArabic(effectiveDate, settings.hijriAdjustment),
            activeYear = effectiveDate.year,
            isFriday = isFriday,
            isNightIdle = nextEntry.key == PrayerKey.FAJR
        )
    }

    /**
     * يبني معاينة مؤقتة لوضع التركيز قبل الأذان بدقيقة للاختبار من الإعدادات.
     */
    fun buildPreviewFocusState(
        base: PrayerBoardState,
        remainingSeconds: Long
    ): PrayerBoardState {
        val secs = remainingSeconds.coerceIn(1L, PRE_ADHAN_FOCUS_SECONDS)
        return base.copy(
            phase = BoardPhase.PRE_ADHAN_FOCUS,
            countdownSeconds = secs,
            countdownFormatted = formatCountdown(secs, forceMinutesSeconds = true),
            progressFraction = ((PRE_ADHAN_FOCUS_SECONDS - secs).toFloat() / PRE_ADHAN_FOCUS_SECONDS).coerceIn(0f, 1f),
            headlineText = "معاينة: يقترب أذان صلاة ${base.focusedKey.nameAr}",
            subText = "هكذا تبرز الصلاة تلقائياً قبل الأذان بدقيقة"
        )
    }

    /**
     * بحث اختياري عن اسم أقرب مسجد عبر الإنترنت عند طلب المستخدم فقط.
     */
    suspend fun fetchNearbyMosqueName(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val query = "[out:json][timeout:5];" +
                "(node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:1500,$lat,$lon);" +
                "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:1500,$lat,$lon););" +
                "out center 1;"
            val url = URL("https://overpass-api.de/api/interpreter?data=" + URLEncoder.encode(query, "UTF-8"))
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4500
                readTimeout = 4500
                setRequestProperty("User-Agent", "Masjidina-Android/2.0")
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val elements = JSONObject(body).optJSONArray("elements") ?: return@withContext null
            if (elements.length() == 0) return@withContext null
            val tags = elements.getJSONObject(0).optJSONObject("tags") ?: return@withContext null
            tags.optString("name:ar").ifBlank { tags.optString("name").ifBlank { null } }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
