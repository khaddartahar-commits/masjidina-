package com.masjidina.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.masjidinaStore by preferencesDataStore(name = "masjidina_offline_v2")

class PrayerSettingsStore(private val context: Context) {

    private object K {
        val LAT = doublePreferencesKey("lat")
        val LON = doublePreferencesKey("lon")
        val MOSQUE = stringPreferencesKey("mosque")
        val ZONE = stringPreferencesKey("zone")
        val METHOD = stringPreferencesKey("method")
        val MADHAB = stringPreferencesKey("madhab")
        val USE_SYS_YEAR = booleanPreferencesKey("use_sys_year")
        val MANUAL_YEAR = intPreferencesKey("manual_year")
        val HIJRI_ADJ = intPreferencesKey("hijri_adj")
        val USE_24H = booleanPreferencesKey("use_24h")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val PIXEL_SHIFT = booleanPreferencesKey("pixel_shift")
        val AUTO_DIMMING = booleanPreferencesKey("auto_dimming")
        val TV_ECO_HIDE_SEC = booleanPreferencesKey("tv_eco_hide_sec")
        val MASTER_MUTED = booleanPreferencesKey("master_muted")
        val CUSTOM_ADHAN_URI = stringPreferencesKey("custom_adhan_uri")
        val CUSTOM_ADHAN_NAME = stringPreferencesKey("custom_adhan_name")
        val JUMUAH_HOUR = intPreferencesKey("jumuah_hour")
        val JUMUAH_MINUTE = intPreferencesKey("jumuah_minute")
        val JUMUAH_IQAMAH = intPreferencesKey("jumuah_iqamah")
        fun off(id: String) = intPreferencesKey("off_$id")
        fun iq(id: String) = intPreferencesKey("iq_$id")
        fun snd(id: String) = stringPreferencesKey("snd_$id")
    }

    val flow: Flow<MasjidinaSettings> = context.masjidinaStore.data.map { p ->
        val method = p[K.METHOD]?.let { saved ->
            CalculationMethodOption.entries.firstOrNull { it.name == saved }
        } ?: CalculationMethodOption.ALGERIA

        val madhab = if (p[K.MADHAB] == MadhabOption.HANAFI.name) {
            MadhabOption.HANAFI
        } else {
            MadhabOption.SHAFI
        }

        val defaultOffsets = MasjidinaSettings().offsets
        val defaultIqamah = MasjidinaSettings().iqamahDelays

        MasjidinaSettings(
            latitude = p[K.LAT] ?: 36.1911,
            longitude = p[K.LON] ?: 5.4137,
            mosqueName = p[K.MOSQUE] ?: "مسجدنا — سطيف",
            zoneId = p[K.ZONE] ?: "Africa/Algiers",
            method = method,
            madhab = madhab,
            useSystemYear = p[K.USE_SYS_YEAR] ?: true,
            manualYear = (p[K.MANUAL_YEAR] ?: 2027).coerceIn(2026, 2127),
            hijriAdjustment = (p[K.HIJRI_ADJ] ?: 0).coerceIn(-2, 2),
            use24Hour = p[K.USE_24H] ?: false,
            keepScreenOn = p[K.KEEP_SCREEN_ON] ?: true,
            enablePixelShift = p[K.PIXEL_SHIFT] ?: true,
            enableAutoDimming = p[K.AUTO_DIMMING] ?: true,
            tvEcoModeHideSeconds = p[K.TV_ECO_HIDE_SEC] ?: true,
            masterMuted = p[K.MASTER_MUTED] ?: false,
            customAdhanUri = p[K.CUSTOM_ADHAN_URI] ?: "",
            customAdhanName = p[K.CUSTOM_ADHAN_NAME] ?: "",
            jumuahHour = (p[K.JUMUAH_HOUR] ?: 12).coerceIn(10, 15),
            jumuahMinute = (p[K.JUMUAH_MINUTE] ?: 45).coerceIn(0, 59),
            jumuahIqamahDelay = (p[K.JUMUAH_IQAMAH] ?: 30).coerceIn(0, 60),
            offsets = PrayerKey.adjustable.associate { key ->
                key.id to (p[K.off(key.id)] ?: defaultOffsets[key.id] ?: 0).coerceIn(-60, 60)
            },
            iqamahDelays = PrayerKey.mainFive.associate { key ->
                key.id to (p[K.iq(key.id)] ?: defaultIqamah[key.id] ?: 15).coerceIn(0, 90)
            },
            sounds = PrayerKey.mainFive.associate { key ->
                val raw = p[K.snd(key.id)]
                key.id to if (raw == SoundMode.MUTED.name || raw == "SILENT") {
                    SoundMode.MUTED
                } else {
                    SoundMode.ADHAN
                }
            }
        )
    }

    suspend fun saveLocation(lat: Double, lon: Double, mosque: String, zoneId: String) {
        context.masjidinaStore.edit {
            it[K.LAT] = lat.coerceIn(-90.0, 90.0)
            it[K.LON] = lon.coerceIn(-180.0, 180.0)
            it[K.MOSQUE] = mosque.trim().ifBlank { "مسجدنا" }
            it[K.ZONE] = zoneId.trim().ifBlank { "Africa/Algiers" }
        }
    }

    suspend fun saveYearMode(useSystemYear: Boolean, manualYear: Int) {
        context.masjidinaStore.edit {
            it[K.USE_SYS_YEAR] = useSystemYear
            it[K.MANUAL_YEAR] = manualYear.coerceIn(2026, 2127)
        }
    }

    suspend fun saveMethod(method: CalculationMethodOption) {
        context.masjidinaStore.edit { it[K.METHOD] = method.name }
    }

    suspend fun saveMadhab(madhab: MadhabOption) {
        context.masjidinaStore.edit { it[K.MADHAB] = madhab.name }
    }

    suspend fun saveHijriAdjustment(delta: Int) {
        context.masjidinaStore.edit {
            val cur = it[K.HIJRI_ADJ] ?: 0
            it[K.HIJRI_ADJ] = (cur + delta).coerceIn(-2, 2)
        }
    }

    suspend fun setUse24Hour(use24Hour: Boolean) {
        context.masjidinaStore.edit { it[K.USE_24H] = use24Hour }
    }

    suspend fun setKeepScreenOn(keep: Boolean) {
        context.masjidinaStore.edit { it[K.KEEP_SCREEN_ON] = keep }
    }

    suspend fun setPixelShift(enabled: Boolean) {
        context.masjidinaStore.edit { it[K.PIXEL_SHIFT] = enabled }
    }

    suspend fun setAutoDimming(enabled: Boolean) {
        context.masjidinaStore.edit { it[K.AUTO_DIMMING] = enabled }
    }

    suspend fun setTvEcoModeHideSeconds(enabled: Boolean) {
        context.masjidinaStore.edit { it[K.TV_ECO_HIDE_SEC] = enabled }
    }

    suspend fun setMasterMuted(muted: Boolean) {
        context.masjidinaStore.edit { it[K.MASTER_MUTED] = muted }
    }

    suspend fun saveCustomAdhan(uri: String, displayName: String) {
        context.masjidinaStore.edit {
            it[K.CUSTOM_ADHAN_URI] = uri
            it[K.CUSTOM_ADHAN_NAME] = displayName
        }
    }

    suspend fun saveJumuah(hour: Int, minute: Int, iqamahDelay: Int) {
        context.masjidinaStore.edit {
            it[K.JUMUAH_HOUR] = hour.coerceIn(10, 15)
            it[K.JUMUAH_MINUTE] = minute.coerceIn(0, 59)
            it[K.JUMUAH_IQAMAH] = iqamahDelay.coerceIn(0, 60)
        }
    }

    suspend fun adjustOffset(key: PrayerKey, delta: Int) {
        context.masjidinaStore.edit {
            val cur = it[K.off(key.id)] ?: 0
            it[K.off(key.id)] = (cur + delta).coerceIn(-60, 60)
        }
    }

    suspend fun resetOffsets() {
        context.masjidinaStore.edit { prefs ->
            PrayerKey.adjustable.forEach { prefs[K.off(it.id)] = 0 }
        }
    }

    suspend fun adjustIqamahDelay(key: PrayerKey, delta: Int) {
        context.masjidinaStore.edit {
            val defaultDelay = MasjidinaSettings().iqamahDelays[key.id] ?: 15
            val cur = it[K.iq(key.id)] ?: defaultDelay
            it[K.iq(key.id)] = (cur + delta).coerceIn(0, 90)
        }
    }

    suspend fun togglePrayerSound(key: PrayerKey, current: SoundMode) {
        context.masjidinaStore.edit {
            it[K.snd(key.id)] = if (current == SoundMode.ADHAN) {
                SoundMode.MUTED.name
            } else {
                SoundMode.ADHAN.name
            }
        }
    }
}
