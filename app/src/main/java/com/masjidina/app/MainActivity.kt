package com.masjidina.app

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.masjidina.app.data.MadhabOption
import com.masjidina.app.data.PrayerSettings
import com.masjidina.app.data.PrayerSettingsStore
import com.masjidina.app.domain.PrayerCalculator
import com.masjidina.app.domain.PrayerRow
import com.masjidina.app.location.GpsHelper
import com.masjidina.app.ui.MasjidinaScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = PrayerSettingsStore(applicationContext)

        setContent {
            val settings by store.settingsFlow.collectAsState(initial = PrayerSettings())
            var rows by remember { mutableStateOf<List<PrayerRow>>(emptyList()) }
            var statusText by remember { mutableStateOf("بدون إنترنت (Adhan2)") }
            val scope = rememberCoroutineScope()

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) {
                val loc = GpsHelper.getLastKnownLocation(applicationContext)
                if (loc != null) {
                    scope.launch {
                        store.updateLocation(loc.latitude, loc.longitude, "GPS محدث")
                    }
                }
            }

            LaunchedEffect(settings) {
                rows = PrayerCalculator.calculateOffline(settings)
                val (updated, status) = PrayerCalculator.fetchOnlineTimingsOrFallback(settings)
                rows = updated
                statusText = status
            }

            MasjidinaScreen(
                settings = settings,
                rows = rows,
                statusText = statusText,
                isTv = false,
                onRequestGps = {
                    if (GpsHelper.hasLocationPermission(applicationContext)) {
                        val loc = GpsHelper.getLastKnownLocation(applicationContext)
                        if (loc != null) {
                            scope.launch { store.updateLocation(loc.latitude, loc.longitude, "GPS محدث") }
                        }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                },
                onToggleOnlineSync = { enabled -> scope.launch { store.updateOnlineSync(enabled) } },
                onToggleMadhab = {
                    val next = if (settings.madhab == MadhabOption.SHAFI) MadhabOption.HANAFI else MadhabOption.SHAFI
                    scope.launch { store.updateMadhab(next) }
                },
                onAdjustOffset = { key, delta ->
                    val current = settings.offsets[key] ?: 0
                    scope.launch { store.updateOffset(key, current + delta) }
                },
                onToggleSound = { key, mode -> scope.launch { store.toggleSoundMode(key, mode) } }
            )
        }
    }
}
