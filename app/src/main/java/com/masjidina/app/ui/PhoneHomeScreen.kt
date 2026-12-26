package com.masjidina.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidina.app.data.BoardPhase
import com.masjidina.app.data.MasjidinaSettings
import com.masjidina.app.data.PrayerBoardState
import com.masjidina.app.data.PrayerEntry
import com.masjidina.app.data.PrayerKey
import com.masjidina.app.ui.components.CountdownRing
import com.masjidina.app.ui.components.MasjidinaEmblem
import com.masjidina.app.ui.components.NightMosqueBackdrop
import com.masjidina.app.ui.components.NoPhoneBadge
import com.masjidina.app.ui.theme.MasjidinaColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val PhoneFmt24 = DateTimeFormatter.ofPattern("HH:mm")
private val PhoneFmt12 = DateTimeFormatter.ofPattern("hh:mm")
private val PhoneFmtSec = DateTimeFormatter.ofPattern("ss")

/**
 * واجهة الهاتف العمودية بنفس الهوية الليلية الهادئة والذهبية.
 * تعرض الأذان والإقامة والعد التنازلي والتركيز قبل الأذان بدقيقة بدون ازدحام.
 */
@Composable
fun PhoneHomeScreen(
    settings: MasjidinaSettings,
    state: PrayerBoardState,
    now: Instant,
    zone: ZoneId,
    hadithText: String,
    isAudioPlaying: Boolean,
    hasAdhanSource: Boolean,
    onToggleMute: () -> Unit,
    onStopAudio: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isPreAdhanFocus = state.phase == BoardPhase.PRE_ADHAN_FOCUS
    val isUrgentFocus = isPreAdhanFocus ||
        state.phase == BoardPhase.ADHAN_NOW ||
        state.phase == BoardPhase.IQAMAH_COUNTDOWN

    val zonedNow = now.atZone(zone)
    val mainClock = (if (settings.use24Hour) PhoneFmt24 else PhoneFmt12).format(zonedNow)
    val secClock = PhoneFmtSec.format(zonedNow)
    val periodText = if (settings.use24Hour) "" else if (zonedNow.hour < 12) "ص" else "م"

    val ringLabel = when (state.phase) {
        BoardPhase.PRE_ADHAN_FOCUS -> "قبل الأذان"
        BoardPhase.ADHAN_NOW -> "الآن الأذان"
        BoardPhase.IQAMAH_COUNTDOWN -> "الإقامة"
        BoardPhase.NORMAL -> "الصلاة القادمة"
    }

    val borderGlowAlpha = if (isPreAdhanFocus) {
        val focusPulse = rememberInfiniteTransition(label = "phone_focus_pulse")
        val anim by focusPulse.animateFloat(
            initialValue = 0.50f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phone_border_alpha"
        )
        anim
    } else if (isUrgentFocus) {
        0.75f
    } else {
        0.48f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NightMosqueBackdrop(isFocusActive = isPreAdhanFocus)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // الشريط العلوي
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MasjidinaEmblem(sizeDp = 36.dp, highlightGold = isPreAdhanFocus)
                    Column {
                        Text(
                            text = settings.mosqueName,
                            color = MasjidinaColors.TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.gregorianDateText} • ${state.hijriDateText}",
                            color = MasjidinaColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            imageVector = if (settings.masterMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = "كتم الصوت",
                            tint = if (settings.masterMuted) MasjidinaColors.DangerRed else MasjidinaColors.Emerald
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "الإعدادات",
                            tint = MasjidinaColors.TextPrimary
                        )
                    }
                }
            }

            // زر إيقاف الأذان يظهر فقط أثناء تشغيل الصوت
            if (isAudioPlaying) {
                OutlinedButton(
                    onClick = onStopAudio,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MasjidinaColors.Gold)
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("جاري تشغيل الأذان — اضغط للإيقاف")
                }
            }

            // بطاقة الساعة الحية ودائرة العد التنازلي
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MasjidinaColors.SurfaceCard)
                    .border(
                        width = if (isPreAdhanFocus) 2.dp else 1.dp,
                        color = if (isPreAdhanFocus) {
                            MasjidinaColors.Gold.copy(alpha = borderGlowAlpha)
                        } else {
                            Color.White.copy(alpha = 0.12f)
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = mainClock,
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (isPreAdhanFocus) MasjidinaColors.Gold else MasjidinaColors.TextPrimary
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                    Text(
                                        text = secClock,
                                        fontSize = 18.sp,
                                        color = if (isPreAdhanFocus) MasjidinaColors.Gold else MasjidinaColors.TextSecondary
                                    )
                                    if (periodText.isNotEmpty()) {
                                        Text(
                                            text = periodText,
                                            fontSize = 14.sp,
                                            color = MasjidinaColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "الشروق: ${state.sunriseText}",
                            color = MasjidinaColors.TextMuted,
                            fontSize = 13.sp
                        )
                    }

                    CountdownRing(
                        timeText = state.countdownFormatted,
                        label = ringLabel,
                        progress = state.progressFraction,
                        isUrgentFocus = isUrgentFocus,
                        pulseWhenUrgent = isPreAdhanFocus,
                        sizeDp = 112.dp,
                        numberSize = 24.sp,
                        labelSize = 11.sp
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MasjidinaColors.DividerSubtle)
                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (state.phase == BoardPhase.NORMAL) "﴿ $hadithText ﴾" else "﴿ ${state.headlineText} ﴾",
                    color = if (isUrgentFocus) MasjidinaColors.Gold else MasjidinaColors.TextPrimary,
                    fontSize = if (isUrgentFocus) 17.sp else 16.sp,
                    fontWeight = if (isUrgentFocus) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                if (isUrgentFocus) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.subText,
                        color = MasjidinaColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // جدول الصلوات الست (الأذان + الإقامة)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MasjidinaColors.SurfaceCard)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الصلاة",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1.3f)
                    )
                    Text(
                        text = "الأذان",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "الإقامة",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "الصوت",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(42.dp)
                    )
                }

                state.entries.forEach { entry ->
                    val isFocused = entry.key == state.focusedKey
                    val soundKey = if (entry.key == PrayerKey.JUMUAH) PrayerKey.DHUHR else entry.key
                    val muted = !settings.isPrayerSoundEnabled(soundKey)

                    val dimAlpha by animateFloatAsState(
                        targetValue = if (isPreAdhanFocus && !isFocused) 0.38f else 1f,
                        animationSpec = tween(350),
                        label = "row_dim_${entry.key.id}"
                    )
                    val rowScale by animateFloatAsState(
                        targetValue = if (isPreAdhanFocus && isFocused) 1.03f else 1f,
                        animationSpec = tween(350),
                        label = "row_scale_${entry.key.id}"
                    )
                    val rowBg by animateColorAsState(
                        targetValue = when {
                            isPreAdhanFocus && isFocused -> Color(0x66405D80)
                            isFocused -> MasjidinaColors.HighlightColumn
                            else -> Color.Transparent
                        },
                        animationSpec = tween(350),
                        label = "row_bg_${entry.key.id}"
                    )

                    PhonePrayerRow(
                        entry = entry,
                        isFocused = isFocused,
                        isPreAdhanFocus = isPreAdhanFocus && isFocused,
                        isMuted = muted,
                        bgColor = rowBg,
                        borderAlpha = borderGlowAlpha,
                        modifier = Modifier
                            .alpha(dimAlpha)
                            .scale(rowScale)
                    )
                }
            }

            // تذييل المعلومات النصية فقط
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "بدون إنترنت • ${settings.method.labelAr} • ${state.activeYear}",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 11.sp
                    )
                    if (!hasAdhanSource && !settings.masterMuted) {
                        Text(
                            text = "اختر ملف أذان صوتي من الإعدادات لتشغيل الأذان",
                            color = MasjidinaColors.Gold.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                }
                NoPhoneBadge(sizeDp = 24.dp)
            }
        }
    }
}

@Composable
private fun PhonePrayerRow(
    entry: PrayerEntry,
    isFocused: Boolean,
    isPreAdhanFocus: Boolean,
    isMuted: Boolean,
    bgColor: Color,
    borderAlpha: Float,
    modifier: Modifier = Modifier
) {
    val valueColor = if (isFocused) MasjidinaColors.Gold else MasjidinaColors.TextPrimary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(
                if (isFocused) {
                    Modifier.border(
                        width = if (isPreAdhanFocus) 2.dp else 1.dp,
                        color = MasjidinaColors.Gold.copy(alpha = borderAlpha),
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.3f)) {
            Text(
                text = entry.key.nameAr,
                color = if (isFocused) MasjidinaColors.TextPrimary else MasjidinaColors.TextSecondary,
                fontSize = 18.sp,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
            )
            if (isPreAdhanFocus) {
                Surface(
                    color = MasjidinaColors.Gold,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "ستُقام الآن",
                        color = Color(0xFF0E1726),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = entry.adhanFormatted,
                color = valueColor,
                fontSize = 21.sp,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = entry.iqamahFormatted,
                color = valueColor.copy(alpha = if (isFocused) 1f else 0.88f),
                fontSize = 20.sp,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }

        Box(modifier = Modifier.width(42.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                contentDescription = if (isMuted) "مكتوم" else "مفعل",
                tint = if (isMuted) MasjidinaColors.TextMuted else MasjidinaColors.Emerald,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
