package com.masjidina.app.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "masjidina_settings")

enum class MadhabOption { SHAFI, HANAFI }
enum class SoundMode { SILENT, ALOUD }

data class PrayerSettings(
    val latitude: Double = 36.1911,      // افتراضي: سطيف
    val longitude: Double = 5.4137,
    val cityName: String = "الجزائر (يدوي)",
    val zoneId: String = "Africa/Algiers",
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val onlineSyncEnabled: Boolean = true,
    val offsets: Map<String, Int> = mapOf(
        "Fajr" to 0,
        "Sunrise" to 0,
        "Dhuhr" to 0,
        "Asr" to 0,
        "Maghrib" to 0,
        "Isha" to 0
    ),
    val soundModes: Map<String, SoundMode> = mapOf(
        "Fajr" to SoundMode.ALOUD,
        "Dhuhr" to SoundMode.SILENT,
        "Asr" to SoundMode.SILENT,
        "Maghrib" to SoundMode.ALOUD,
        "Isha" to SoundMode.ALOUD
    )
)

class PrayerSettingsStore(private val context: Context) {
    private object Keys {
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val CITY = stringPreferencesKey("city_name")
        val ZONE = stringPreferencesKey("zone_id")
        val MADHAB = stringPreferencesKey("madhab")
        val ONLINE_SYNC = booleanPreferencesKey("online_sync")

        fun offsetKey(prayer: String): Preferences.Key<Int> = intPreferencesKey("offset_$prayer")
        fun soundKey(prayer: String): Preferences.Key<String> = stringPreferencesKey("sound_$prayer")
    }

    val settingsFlow: Flow<PrayerSettings> = context.dataStore.data.map { prefs ->
        val prayers = listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
        val offsets = prayers.associateWith { prefs[Keys.offsetKey(it)] ?: 0 }
        val sounds = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").associateWith { name ->
            when (prefs[Keys.soundKey(name)]) {
                SoundMode.SILENT.name -> SoundMode.SILENT
                else -> SoundMode.ALOUD
            }
        }
        PrayerSettings(
            latitude = prefs[Keys.LAT] ?: 36.1911,
            longitude = prefs[Keys.LON] ?: 5.4137,
            cityName = prefs[Keys.CITY] ?: "الموقع المحفوظ",
            zoneId = prefs[Keys.ZONE] ?: "Africa/Algiers",
            madhab = if (prefs[Keys.MADHAB] == MadhabOption.HANAFI.name) MadhabOption.HANAFI else MadhabOption.SHAFI,
            onlineSyncEnabled = prefs[Keys.ONLINE_SYNC] ?: true,
            offsets = offsets,
            soundModes = sounds
        )
    }

    suspend fun updateLocation(lat: Double, lon: Double, city: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAT] = lat
            prefs[Keys.LON] = lon
            prefs[Keys.CITY] = city
        }
    }

    suspend fun updateMadhab(madhab: MadhabOption) {
        context.dataStore.edit { it[Keys.MADHAB] = madhab.name }
    }

    suspend fun updateOnlineSync(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ONLINE_SYNC] = enabled }
    }

    suspend fun updateOffset(prayer: String, deltaMinutes: Int) {
        context.dataStore.edit { it[Keys.offsetKey(prayer)] = deltaMinutes }
    }

    suspend fun toggleSoundMode(prayer: String, current: SoundMode) {
        val next = if (current == SoundMode.ALOUD) SoundMode.SILENT else SoundMode.ALOUD
        context.dataStore.edit { it[Keys.soundKey(prayer)] = next.name }
    }
}
