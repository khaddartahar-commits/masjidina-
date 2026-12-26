package com.masjidina.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.masjidina.app.audio.AdhanAudioPlayer
import com.masjidina.app.audio.AdhanScheduler
import com.masjidina.app.data.BoardPhase
import com.masjidina.app.data.HadithBank
import com.masjidina.app.data.MasjidinaSettings
import com.masjidina.app.data.PrayerKey
import com.masjidina.app.data.PrayerSettingsStore
import com.masjidina.app.domain.PrayerEngine
import com.masjidina.app.location.GpsLocator
import com.masjidina.app.ui.PhoneHomeScreen
import com.masjidina.app.ui.SettingsScreen
import com.masjidina.app.ui.TvBoardScreen
import com.masjidina.app.ui.theme.MasjidinaColors
import com.masjidina.app.ui.theme.MasjidinaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant

private fun ComponentActivity.mountMasjidinaHost(isTv: Boolean) {
    enableEdgeToEdge()
    val store = PrayerSettingsStore(applicationContext)
    setContent {
        MasjidinaTheme {
            val loadedSettings by store.flow.collectAsState(initial = null)
            val currentSettings = loadedSettings
            if (currentSettings == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MasjidinaColors.SkyTop),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MasjidinaColors.Gold)
                }
            } else {
                MasjidinaRoot(
                    activity = this,
                    store = store,
                    settings = currentSettings,
                    isTv = isTv
                )
            }
        }
    }
}

@Composable
private fun MasjidinaRoot(
    activity: ComponentActivity,
    store: PrayerSettingsStore,
    settings: MasjidinaSettings,
    isTv: Boolean
) {
    val ctx = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val isAudioPlaying by AdhanAudioPlayer.isPlaying.collectAsState()
    val hasBundledAdhan = remember { AdhanAudioPlayer.hasBundledRawAdhan(ctx) }
    val hasAnyAdhanSource = settings.hasAudioSource(hasBundledAdhan)

    var showSettings by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("يعمل محلياً بدون إنترنت") }
    var now by remember { mutableStateOf(Instant.now()) }
    var previewSecondsLeft by remember { mutableStateOf<Long?>(null) }
    var lastForegroundAdhanStamp by remember { mutableStateOf("") }

    // إبقاء الشاشة مضاءة حسب الإعداد (مفيد لشاشات المسجد والتلفاز)
    DisposableEffect(settings.keepScreenOn, isTv) {
        if (settings.keepScreenOn || isTv) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { }
    }

    // إعادة جدولة منبه الأذان المحلي عند أي تغيير في الإعدادات
    LaunchedEffect(settings) {
        AdhanScheduler.scheduleNextAdhan(ctx, settings)
    }

    val zone = remember(settings.zoneId) { PrayerEngine.resolveZone(settings.zoneId) }
    val baseState = remember(settings, now, isAudioPlaying) {
        PrayerEngine.buildBoardState(settings, now, isAudioPlaying)
    }
    val boardState = remember(baseState, previewSecondsLeft) {
        val p = previewSecondsLeft
        if (p != null) PrayerEngine.buildPreviewFocusState(baseState, p) else baseState
    }

    // خفض إضاءة الجهاز فعلياً على التلفاز في الأوقات العادية وليلاً لحماية الإضاءة الخلفية والبطاقة الأم
    DisposableEffect(isTv, settings.enableAutoDimming, boardState.phase, boardState.isNightIdle, showSettings) {
        if (isTv) {
            val attrs = activity.window.attributes
            val isUrgent = boardState.phase != BoardPhase.NORMAL
            attrs.screenBrightness = when {
                !settings.enableAutoDimming || showSettings || isUrgent ->
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                boardState.isNightIdle -> 0.35f
                else -> 0.65f
            }
            activity.window.attributes = attrs
        }
        onDispose { }
    }

    // مؤقت ذكي لحماية البطاقة الأم للتلفاز:
    // - في الوضع الاقتصادي على التلفاز وخارج أوقات الأذان: يوقظ المعالج مرة واحدة كل دقيقة فقط!
    // - قبل الأذان بدقيقة وأثناء الأذان والإقامة أو المعاينة: يحدّث كل ثانية بدقة.
    LaunchedEffect(isTv, settings.tvEcoModeHideSeconds, boardState.phase, boardState.countdownSeconds, previewSecondsLeft != null) {
        while (true) {
            val currentInstant = Instant.now()
            now = currentInstant
            val p = previewSecondsLeft
            if (p != null) {
                previewSecondsLeft = if (p <= 1L) null else p - 1L
                delay(1000L)
                continue
            }

            val useMinuteSleep = isTv &&
                settings.tvEcoModeHideSeconds &&
                boardState.phase == BoardPhase.NORMAL &&
                boardState.countdownSeconds > PrayerEngine.PRE_ADHAN_FOCUS_SECONDS + 5L

            if (useMinuteSleep) {
                val secsIntoMinute = currentInstant.atZone(zone).second
                val millisToNextMinute = ((60 - secsIntoMinute) * 1000L).coerceIn(1000L, 60_000L)
                val millisUntilFocus = ((boardState.countdownSeconds - PrayerEngine.PRE_ADHAN_FOCUS_SECONDS) * 1000L)
                    .coerceAtLeast(1000L)
                delay(minOf(millisToNextMinute, millisUntilFocus))
            } else {
                delay(1000L)
            }
        }
    }

    // تشغيل الأذان الصوتي مباشرة داخل التطبيق لحظة دخول الوقت (بدون تكرار)
    LaunchedEffect(now, settings, baseState.entries) {
        if (settings.masterMuted || !hasAnyAdhanSource) return@LaunchedEffect
        val effectiveDate = PrayerEngine.resolveEffectiveDate(settings, now)
        val evalNow = if (settings.useSystemYear) {
            now
        } else {
            effectiveDate.atTime(now.atZone(zone).toLocalTime()).atZone(zone).toInstant()
        }
        val match = baseState.entries.firstOrNull { entry ->
            val activeForDay = if (baseState.isFriday) {
                entry.key != PrayerKey.DHUHR
            } else {
                entry.key != PrayerKey.JUMUAH
            }
            val elapsed = Duration.between(entry.adhanInstant, evalNow).seconds
            activeForDay && elapsed in 0..2
        } ?: return@LaunchedEffect

        val soundKey = if (match.key == PrayerKey.JUMUAH) PrayerKey.DHUHR else match.key
        val stamp = "${effectiveDate}_${match.key.id}"
        if (settings.isPrayerSoundEnabled(soundKey) && stamp != lastForegroundAdhanStamp) {
            lastForegroundAdhanStamp = stamp
            AdhanAudioPlayer.playAdhan(ctx, settings, triggerStamp = stamp)
        }
    }

    // تدوير الحديث الشريف كل دقيقتين (مناسب للتلفاز الهادئ بدون إكثار إعادة الرسم)
    val hadithIndex = ((now.epochSecond / 120L) % HadithBank.entries.size).toInt().coerceAtLeast(0)
    val hadithText = HadithBank.entries[hadithIndex]

    fun runOptionalGpsUpdate() {
        scope.launch {
            statusMessage = "جاري تحديد الموقع..."
            val loc = GpsLocator.fetchFreshOrLastLocation(ctx)
            if (loc == null) {
                statusMessage = "تعذر الحصول على الموقع — يمكنك اختيار المدينة يدوياً بدون إنترنت"
                return@launch
            }
            val nearbyName = PrayerEngine.fetchNearbyMosqueName(loc.latitude, loc.longitude)
            val finalName = nearbyName ?: settings.mosqueName
            store.saveLocation(loc.latitude, loc.longitude, finalName, settings.zoneId)
            statusMessage = if (nearbyName != null) {
                "تم تحديث الموقع واسم المسجد: $nearbyName"
            } else {
                "تم تحديث الإحداثيات (اسم المسجد بقي كما هو)"
            }
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grantedMap ->
        val granted = grantedMap[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grantedMap[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            runOptionalGpsUpdate()
        } else {
            statusMessage = "لم يُمنح إذن الموقع — اختر الولاية أو المدينة يدوياً"
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            ctx.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val name = queryDisplayName(ctx, uri) ?: "ملف أذان محلي"
        scope.launch {
            store.saveCustomAdhan(uri.toString(), name)
            statusMessage = "تم حفظ ملف الأذان: $name"
        }
    }

    if (showSettings) {
        SettingsScreen(
            settings = settings,
            statusMessage = statusMessage,
            isAudioPlaying = isAudioPlaying,
            hasBundledAdhan = hasBundledAdhan,
            isTv = isTv,
            onClose = { showSettings = false },
            onSaveManualLocation = { lat, lon, mosque, zoneId ->
                scope.launch {
                    val safeZone = PrayerEngine.resolveZone(zoneId).id
                    store.saveLocation(lat, lon, mosque, safeZone)
                    statusMessage = "تم حفظ الموقع اليدوي بنجاح"
                }
            },
            onSelectCity = { city ->
                scope.launch {
                    store.saveLocation(
                        lat = city.latitude,
                        lon = city.longitude,
                        mosque = "مسجد ${city.nameAr}",
                        zoneId = city.zoneId
                    )
                    statusMessage = "تم اختيار ${city.nameAr} (${city.zoneId})"
                }
            },
            onRequestGps = {
                if (GpsLocator.hasPermission(ctx)) {
                    runOptionalGpsUpdate()
                } else {
                    gpsPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            onSelectMethod = { method ->
                scope.launch { store.saveMethod(method) }
            },
            onSelectMadhab = { madhab ->
                scope.launch { store.saveMadhab(madhab) }
            },
            onSaveYearMode = { useSystem, manualYear ->
                scope.launch {
                    store.saveYearMode(useSystem, manualYear)
                    statusMessage = if (useSystem) {
                        "تم تفعيل سنة الجهاز التلقائية"
                    } else {
                        "تم ضبط الحساب على سنة $manualYear"
                    }
                }
            },
            onAdjustHijri = { delta ->
                scope.launch { store.saveHijriAdjustment(delta) }
            },
            onToggle24Hour = { enabled ->
                scope.launch { store.setUse24Hour(enabled) }
            },
            onToggleKeepScreenOn = { enabled ->
                scope.launch { store.setKeepScreenOn(enabled) }
            },
            onTogglePixelShift = { enabled ->
                scope.launch { store.setPixelShift(enabled) }
            },
            onToggleAutoDimming = { enabled ->
                scope.launch { store.setAutoDimming(enabled) }
            },
            onToggleTvEcoHideSeconds = { enabled ->
                scope.launch { store.setTvEcoModeHideSeconds(enabled) }
            },
            onToggleMasterMuted = { muted ->
                scope.launch {
                    store.setMasterMuted(muted)
                    if (muted) AdhanAudioPlayer.stop()
                    statusMessage = if (muted) "تم كتم الصوت" else "تم تفعيل صوت الأذان"
                }
            },
            onPickAdhanFile = {
                audioPickerLauncher.launch(arrayOf("audio/*"))
            },
            onClearCustomAdhan = {
                scope.launch {
                    AdhanAudioPlayer.stop()
                    store.saveCustomAdhan("", "")
                    statusMessage = "تمت إزالة ملف الأذان المختار"
                }
            },
            onTestAdhanAudio = {
                val ok = AdhanAudioPlayer.playAdhan(ctx, settings, bypassMute = true)
                statusMessage = if (ok) "جاري تجربة ملف الأذان..." else "تعذر تشغيل ملف الأذان"
            },
            onStopAudio = {
                AdhanAudioPlayer.stop()
                statusMessage = "تم إيقاف الصوت"
            },
            onAdjustOffset = { key, delta ->
                scope.launch { store.adjustOffset(key, delta) }
            },
            onResetOffsets = {
                scope.launch {
                    store.resetOffsets()
                    statusMessage = "تم تصفير جميع تعديلات الأذان"
                }
            },
            onAdjustIqamah = { key, delta ->
                scope.launch { store.adjustIqamahDelay(key, delta) }
            },
            onTogglePrayerSound = { key, cur ->
                scope.launch { store.togglePrayerSound(key, cur) }
            },
            onSaveJumuah = { h, m, iq ->
                scope.launch {
                    store.saveJumuah(h, m, iq)
                    statusMessage = "تم حفظ وقت صلاة الجمعة"
                }
            },
            onPreviewFocus = {
                previewSecondsLeft = 60L
                showSettings = false
            }
        )
    } else if (isTv) {
        TvBoardScreen(
            settings = settings,
            state = boardState,
            now = now,
            zone = zone,
            hadithText = hadithText,
            isAudioPlaying = isAudioPlaying,
            hasAdhanSource = hasAnyAdhanSource,
            onToggleMute = {
                scope.launch {
                    val next = !settings.masterMuted
                    store.setMasterMuted(next)
                    if (next) AdhanAudioPlayer.stop()
                }
            },
            onStopAudio = { AdhanAudioPlayer.stop() },
            onOpenSettings = { showSettings = true }
        )
    } else {
        PhoneHomeScreen(
            settings = settings,
            state = boardState,
            now = now,
            zone = zone,
            hadithText = hadithText,
            isAudioPlaying = isAudioPlaying,
            hasAdhanSource = hasAnyAdhanSource,
            onToggleMute = {
                scope.launch {
                    val next = !settings.masterMuted
                    store.setMasterMuted(next)
                    if (next) AdhanAudioPlayer.stop()
                }
            },
            onStopAudio = { AdhanAudioPlayer.stop() },
            onOpenSettings = { showSettings = true }
        )
    }
}

private fun queryDisplayName(ctx: android.content.Context, uri: Uri): String? {
    return runCatching {
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }.getOrNull()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mountMasjidinaHost(isTv = false)
    }
}

class TvActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mountMasjidinaHost(isTv = true)
    }
}
