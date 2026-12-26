package com.masjidina.app.data

import java.time.Instant

enum class MadhabOption(val labelAr: String) {
    SHAFI("شافعي / مالكي / حنبلي"),
    HANAFI("حنفي")
}

enum class CalculationMethodOption(val labelAr: String) {
    ALGERIA("الجزائر (وزارة الشؤون الدينية)"),
    MWL("رابطة العالم الإسلامي"),
    UMM_AL_QURA("أم القرى — مكة المكرمة"),
    EGYPTIAN("الهيئة المصرية العامة للمساحة"),
    TUNISIA("تونس"),
    MOROCCO("المغرب"),
    KARACHI("جامعة العلوم الإسلامية — كراتشي"),
    NORTH_AMERICA("أمريكا الشمالية (ISNA)"),
    DUBAI("دبي")
}

enum class SoundMode(val labelAr: String) {
    ADHAN("أذان"),
    MUTED("مكتوم")
}

enum class PrayerKey(val id: String, val nameAr: String, val isFard: Boolean) {
    FAJR("Fajr", "الفجر", true),
    SUNRISE("Sunrise", "الشروق", false),
    DHUHR("Dhuhr", "الظهر", true),
    ASR("Asr", "العصر", true),
    MAGHRIB("Maghrib", "المغرب", true),
    ISHA("Isha", "العشاء", true),
    JUMUAH("Jumuah", "الجمعة", false);

    companion object {
        val mainFive: List<PrayerKey> = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
        val boardColumns: List<PrayerKey> = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA, JUMUAH)
        val adjustable: List<PrayerKey> = listOf(FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA)

        fun fromId(id: String): PrayerKey? = entries.firstOrNull { it.id == id }
    }
}

data class CityEntry(
    val nameAr: String,
    val regionAr: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String
)

data class MasjidinaSettings(
    val latitude: Double = 36.1911,
    val longitude: Double = 5.4137,
    val mosqueName: String = "مسجدنا — سطيف",
    val zoneId: String = "Africa/Algiers",
    val method: CalculationMethodOption = CalculationMethodOption.ALGERIA,
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val useSystemYear: Boolean = true,
    val manualYear: Int = 2027,
    val hijriAdjustment: Int = 0,
    val use24Hour: Boolean = false,
    val keepScreenOn: Boolean = true,
    val enablePixelShift: Boolean = true,
    val enableAutoDimming: Boolean = true,
    val tvEcoModeHideSeconds: Boolean = true,
    val masterMuted: Boolean = false,
    val customAdhanUri: String = "",
    val customAdhanName: String = "",
    val jumuahHour: Int = 12,
    val jumuahMinute: Int = 45,
    val jumuahIqamahDelay: Int = 30,
    val offsets: Map<String, Int> = mapOf(
        "Fajr" to 0,
        "Sunrise" to 0,
        "Dhuhr" to 0,
        "Asr" to 0,
        "Maghrib" to 0,
        "Isha" to 0
    ),
    val iqamahDelays: Map<String, Int> = mapOf(
        "Fajr" to 20,
        "Dhuhr" to 15,
        "Asr" to 15,
        "Maghrib" to 5,
        "Isha" to 15
    ),
    val sounds: Map<String, SoundMode> = mapOf(
        "Fajr" to SoundMode.ADHAN,
        "Dhuhr" to SoundMode.ADHAN,
        "Asr" to SoundMode.ADHAN,
        "Maghrib" to SoundMode.ADHAN,
        "Isha" to SoundMode.ADHAN
    )
) {
    fun isPrayerSoundEnabled(key: PrayerKey): Boolean {
        if (masterMuted) return false
        return (sounds[key.id] ?: SoundMode.ADHAN) == SoundMode.ADHAN
    }

    fun hasAudioSource(hasBundledRawAdhan: Boolean): Boolean =
        customAdhanUri.isNotBlank() || hasBundledRawAdhan
}

data class PrayerEntry(
    val key: PrayerKey,
    val adhanInstant: Instant,
    val iqamahInstant: Instant?,
    val adhanFormatted: String,
    val iqamahFormatted: String,
    val offsetMinutes: Int,
    val iqamahDelayMinutes: Int
)

enum class BoardPhase {
    NORMAL,
    PRE_ADHAN_FOCUS,
    ADHAN_NOW,
    IQAMAH_COUNTDOWN
}

data class PrayerBoardState(
    val entries: List<PrayerEntry>,
    val sunriseText: String,
    val focusedKey: PrayerKey,
    val phase: BoardPhase,
    val countdownSeconds: Long,
    val countdownFormatted: String,
    val progressFraction: Float,
    val headlineText: String,
    val subText: String,
    val gregorianDateText: String,
    val hijriDateText: String,
    val activeYear: Int,
    val isFriday: Boolean,
    val isNightIdle: Boolean = false
)
