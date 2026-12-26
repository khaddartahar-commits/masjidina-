package com.masjidina.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.masjidina.app.data.CalculationMethodOption
import com.masjidina.app.data.CitiesCatalog
import com.masjidina.app.data.CityEntry
import com.masjidina.app.data.MadhabOption
import com.masjidina.app.data.MasjidinaSettings
import com.masjidina.app.data.PrayerKey
import com.masjidina.app.data.SoundMode
import com.masjidina.app.ui.theme.MasjidinaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: MasjidinaSettings,
    statusMessage: String,
    isAudioPlaying: Boolean,
    hasBundledAdhan: Boolean,
    isTv: Boolean,
    onClose: () -> Unit,
    onSaveManualLocation: (Double, Double, String, String) -> Unit,
    onSelectCity: (CityEntry) -> Unit,
    onRequestGps: () -> Unit,
    onSelectMethod: (CalculationMethodOption) -> Unit,
    onSelectMadhab: (MadhabOption) -> Unit,
    onSaveYearMode: (Boolean, Int) -> Unit,
    onAdjustHijri: (Int) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onTogglePixelShift: (Boolean) -> Unit,
    onToggleAutoDimming: (Boolean) -> Unit,
    onToggleTvEcoHideSeconds: (Boolean) -> Unit,
    onToggleMasterMuted: (Boolean) -> Unit,
    onPickAdhanFile: () -> Unit,
    onClearCustomAdhan: () -> Unit,
    onTestAdhanAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onAdjustOffset: (PrayerKey, Int) -> Unit,
    onResetOffsets: () -> Unit,
    onAdjustIqamah: (PrayerKey, Int) -> Unit,
    onTogglePrayerSound: (PrayerKey, SoundMode) -> Unit,
    onSaveJumuah: (Int, Int, Int) -> Unit,
    onPreviewFocus: () -> Unit
) {
    var mosqueInput by remember(settings.mosqueName) { mutableStateOf(settings.mosqueName) }
    var latInput by remember(settings.latitude) { mutableStateOf(settings.latitude.toString()) }
    var lonInput by remember(settings.longitude) { mutableStateOf(settings.longitude.toString()) }
    var zoneInput by remember(settings.zoneId) { mutableStateOf(settings.zoneId) }
    var yearInput by remember(settings.manualYear) { mutableStateOf(settings.manualYear.toString()) }
    var jumuahHourInput by remember(settings.jumuahHour) { mutableStateOf(settings.jumuahHour.toString()) }
    var jumuahMinInput by remember(settings.jumuahMinute) { mutableStateOf(settings.jumuahMinute.toString()) }
    var jumuahIqInput by remember(settings.jumuahIqamahDelay) { mutableStateOf(settings.jumuahIqamahDelay.toString()) }
    var showCityPicker by remember { mutableStateOf(false) }

    val hasAnyAudio = settings.customAdhanUri.isNotBlank() || hasBundledAdhan

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MasjidinaColors.SkyTop.copy(alpha = 0.98f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // رأس شاشة الإعدادات
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MasjidinaColors.FooterBar)
                    .padding(horizontal = if (isTv) 28.dp else 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "إعدادات مسجدنا",
                        color = MasjidinaColors.Gold,
                        fontSize = if (isTv) 24.sp else 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (statusMessage.isNotBlank()) {
                        Text(
                            text = statusMessage,
                            color = MasjidinaColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                OutlinedButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("العودة للشاشة")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isTv) 28.dp else 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1) الأذان الصوتي والكتم
                SettingsSectionCard(title = "صوت الأذان والكتم") {
                    Text(
                        text = "الأذان بالصوت فقط بدون أي نغمات بديلة مدمجة. جميع التنبيهات الأخرى تظهر كتابةً على الشاشة.",
                        color = MasjidinaColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                if (settings.masterMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (settings.masterMuted) MasjidinaColors.DangerRed else MasjidinaColors.Emerald
                            )
                            Text(
                                text = if (settings.masterMuted) "الصوت مكتوم بالكامل" else "صوت الأذان مفعّل",
                                color = MasjidinaColors.TextPrimary,
                                fontSize = 15.sp
                            )
                        }
                        Switch(
                            checked = !settings.masterMuted,
                            onCheckedChange = { enabled -> onToggleMasterMuted(!enabled) },
                            colors = SwitchDefaults.colors(checkedTrackColor = MasjidinaColors.Emerald)
                        )
                    }

                    val audioLabel = when {
                        settings.customAdhanUri.isNotBlank() ->
                            "ملف الأذان المختار: ${settings.customAdhanName.ifBlank { "ملف صوتي محلي" }}"
                        hasBundledAdhan -> "ملف الأذان المرفق داخل الحزمة (raw/adhan)"
                        else -> "لم يتم اختيار ملف أذان صوتي بعد"
                    }
                    Text(
                        text = audioLabel,
                        color = if (hasAnyAudio) MasjidinaColors.Gold else MasjidinaColors.TextMuted,
                        fontSize = 13.sp
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPickAdhanFile,
                            colors = ButtonDefaults.buttonColors(containerColor = MasjidinaColors.Gold)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("اختيار ملف الأذان")
                        }
                        if (settings.customAdhanUri.isNotBlank()) {
                            OutlinedButton(onClick = onClearCustomAdhan) {
                                Text("إزالة الملف")
                            }
                        }
                        if (hasAnyAudio && !isAudioPlaying) {
                            OutlinedButton(onClick = onTestAdhanAudio) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تجربة الأذان")
                            }
                        }
                        if (isAudioPlaying) {
                            OutlinedButton(onClick = onStopAudio) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إيقاف الصوت")
                            }
                        }
                        OutlinedButton(onClick = onPreviewFocus) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("معاينة التركيز (قبل الأذان بدقيقة)")
                        }
                    }
                }

                // 2) الموقع والمسجد (بدون إنترنت + GPS اختياري)
                SettingsSectionCard(title = "الموقع والمسجد (بدون إنترنت)") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { showCityPicker = true }) {
                            Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("اختيار ولاية / مدينة")
                        }
                        OutlinedButton(onClick = onRequestGps) {
                            Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تحديد الموقع عبر GPS (اختياري)")
                        }
                    }

                    OutlinedTextField(
                        value = mosqueInput,
                        onValueChange = { mosqueInput = it },
                        label = { Text("اسم المسجد") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = latInput,
                            onValueChange = { latInput = it },
                            label = { Text("Lat") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lonInput,
                            onValueChange = { lonInput = it },
                            label = { Text("Lon") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = zoneInput,
                            onValueChange = { zoneInput = it },
                            label = { Text("المنطقة الزمنية") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val lat = latInput.toDoubleOrNull() ?: settings.latitude
                                val lon = lonInput.toDoubleOrNull() ?: settings.longitude
                                onSaveManualLocation(lat, lon, mosqueInput, zoneInput)
                            }
                        ) {
                            Text("حفظ يدوي")
                        }
                    }
                }

                // 3) طريقة الحساب والمذهب والتقويم
                SettingsSectionCard(title = "طريقة الحساب والتقويم الهجري") {
                    Text("طريقة الحساب:", color = MasjidinaColors.TextSecondary, fontSize = 13.sp)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CalculationMethodOption.entries.forEach { method ->
                            FilterChip(
                                selected = settings.method == method,
                                onClick = { onSelectMethod(method) },
                                label = { Text(method.labelAr, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MasjidinaColors.Gold,
                                    selectedLabelColor = Color(0xFF0E1726)
                                )
                            )
                        }
                    }

                    Text("المذهب الفقهي للعصر:", color = MasjidinaColors.TextSecondary, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MadhabOption.entries.forEach { madhab ->
                            FilterChip(
                                selected = settings.madhab == madhab,
                                onClick = { onSelectMadhab(madhab) },
                                label = { Text(madhab.labelAr, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MasjidinaColors.Gold,
                                    selectedLabelColor = Color(0xFF0E1726)
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = MasjidinaColors.DividerSubtle)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("استخدام سنة الجهاز تلقائياً", color = MasjidinaColors.TextPrimary, fontSize = 14.sp)
                        Switch(
                            checked = settings.useSystemYear,
                            onCheckedChange = { useSys ->
                                onSaveYearMode(useSys, yearInput.toIntOrNull() ?: settings.manualYear)
                            }
                        )
                    }

                    if (!settings.useSystemYear) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = yearInput,
                                onValueChange = { yearInput = it },
                                label = { Text("السنة (2026 - 2127)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                val yr = (yearInput.toIntOrNull() ?: settings.manualYear).coerceIn(2026, 2127)
                                onSaveYearMode(false, yr)
                            }) {
                                Text("تطبيق")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تعديل التاريخ الهجري: ${if (settings.hijriAdjustment >= 0) "+${settings.hijriAdjustment}" else "${settings.hijriAdjustment}"} يوم", color = MasjidinaColors.TextPrimary, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onAdjustHijri(-1) }) { Text("-1") }
                            OutlinedButton(onClick = { onAdjustHijri(1) }) { Text("+1") }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("عرض الساعة بنظام 24 ساعة", color = MasjidinaColors.TextPrimary, fontSize = 14.sp)
                        Switch(checked = settings.use24Hour, onCheckedChange = onToggle24Hour)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إبقاء الشاشة مضاءة دائماً", color = MasjidinaColors.TextPrimary, fontSize = 14.sp)
                        Switch(checked = settings.keepScreenOn, onCheckedChange = onToggleKeepScreenOn)
                    }
                }

                // 3.5) حماية التلفاز والبطاقة الأم (24/7)
                SettingsSectionCard(title = "حماية التلفاز والبطاقة الأم (تشغيل طويل)") {
                    Text(
                        text = "إعدادات مصممة لتقليل حرارة المعالج ومنع تطبيع/حرق شاشة التلفاز عند التشغيل المستمر.",
                        color = MasjidinaColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إزاحة البكسلات الدورية (حماية الشاشة)", color = MasjidinaColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Switch(checked = settings.enablePixelShift, onCheckedChange = onTogglePixelShift)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("خفت الإضاءة الذكي بين الصلوات وليلاً", color = MasjidinaColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Switch(checked = settings.enableAutoDimming, onCheckedChange = onToggleAutoDimming)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الوضع الاقتصادي (إخفاء الثواني خارج الأذان)", color = MasjidinaColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Switch(checked = settings.tvEcoModeHideSeconds, onCheckedChange = onToggleTvEcoHideSeconds)
                    }
                }

                // 4) تعديل الدقائق والإقامة والصوت لكل صلاة
                SettingsSectionCard(title = "الأذان والإقامة والصوت لكل صلاة") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تعديل دقائق الأذان (±) ومدة الإقامة بعد الأذان",
                            color = MasjidinaColors.TextSecondary,
                            fontSize = 12.sp
                        )
                        OutlinedButton(onClick = onResetOffsets) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("تصفير", fontSize = 12.sp)
                        }
                    }

                    PrayerKey.mainFive.forEach { key ->
                        val off = settings.offsets[key.id] ?: 0
                        val iq = settings.iqamahDelays[key.id] ?: 15
                        val snd = settings.sounds[key.id] ?: SoundMode.ADHAN
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = key.nameAr,
                                    color = MasjidinaColors.Gold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                FilterChip(
                                    selected = snd == SoundMode.ADHAN,
                                    onClick = { onTogglePrayerSound(key, snd) },
                                    label = { Text(if (snd == SoundMode.ADHAN) "أذان" else "مكتوم", fontSize = 12.sp) },
                                    leadingIcon = {
                                        Icon(
                                            if (snd == SoundMode.ADHAN) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StepperControl(
                                    label = "فرق الأذان: ${if (off >= 0) "+$off" else "$off"} د",
                                    onMinus = { onAdjustOffset(key, -1) },
                                    onPlus = { onAdjustOffset(key, 1) }
                                )
                                StepperControl(
                                    label = "الإقامة بعد: $iq د",
                                    onMinus = { onAdjustIqamah(key, -1) },
                                    onPlus = { onAdjustIqamah(key, 1) }
                                )
                            }
                        }
                    }

                    // إعداد وقت صلاة الجمعة
                    HorizontalDivider(color = MasjidinaColors.DividerSubtle)
                    Text("صلاة الجمعة:", color = MasjidinaColors.Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = jumuahHourInput,
                            onValueChange = { jumuahHourInput = it },
                            label = { Text("الساعة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jumuahMinInput,
                            onValueChange = { jumuahMinInput = it },
                            label = { Text("الدقيقة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jumuahIqInput,
                            onValueChange = { jumuahIqInput = it },
                            label = { Text("إقامة بعد (د)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                    Button(onClick = {
                        onSaveJumuah(
                            jumuahHourInput.toIntOrNull() ?: settings.jumuahHour,
                            jumuahMinInput.toIntOrNull() ?: settings.jumuahMinute,
                            jumuahIqInput.toIntOrNull() ?: settings.jumuahIqamahDelay
                        )
                    }) {
                        Text("حفظ وقت الجمعة")
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            onDismiss = { showCityPicker = false },
            onSelect = { city ->
                showCityPicker = false
                onSelectCity(city)
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MasjidinaColors.SurfaceCard)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            color = MasjidinaColors.Gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun StepperControl(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(onClick = onMinus) { Text("-") }
        Text(text = label, color = MasjidinaColors.TextPrimary, fontSize = 13.sp)
        OutlinedButton(onClick = onPlus) { Text("+") }
    }
}

@Composable
private fun CityPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (CityEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) { CitiesCatalog.search(query) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MasjidinaColors.SkyLow)
                .border(1.dp, MasjidinaColors.GoldSoft, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "اختر الولاية أو المدينة",
                    color = MasjidinaColors.Gold,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = MasjidinaColors.TextPrimary)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("ابحث بالاسم (مثال: سطيف، وهران، مكة)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { "${it.nameAr}_${it.regionAr}" }) { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable { onSelect(city) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(city.nameAr, color = MasjidinaColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(city.regionAr, color = MasjidinaColors.TextMuted, fontSize = 12.sp)
                        }
                        Text(city.zoneId, color = MasjidinaColors.TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
