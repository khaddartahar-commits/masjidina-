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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.IntOffset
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

private val TvFmt24 = DateTimeFormatter.ofPattern("HH:mm")
private val TvFmt12 = DateTimeFormatter.ofPattern("hh:mm")
private val TvFmtSec = DateTimeFormatter.ofPattern("ss")
private val PixelShiftOrbit = listOf(
    0 to 0, 5 to 2, 6 to -2, 2 to -4, -3 to -3, -6 to 0, -5 to 3, -1 to 4, 4 to 3
)

/**
 * شاشة المسجد الأفقية (لأجهزة التلفاز والشاشات الكبيرة والأجهزة اللوحية).
 * مُحسّنة للعمل المستمر 24/7 لحماية الشاشة (من التطبيع/الحرق) والبطاقة الأم (من الحرارة).
 */
@Composable
fun TvBoardScreen(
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
    val isAdhanOrIqamah = state.phase == BoardPhase.ADHAN_NOW || state.phase == BoardPhase.IQAMAH_COUNTDOWN
    val isUrgentFocus = isPreAdhanFocus || isAdhanOrIqamah
    val showSeconds = !settings.tvEcoModeHideSeconds || isUrgentFocus

    val zonedNow = now.atZone(zone)
    val mainClock = (if (settings.use24Hour) TvFmt24 else TvFmt12).format(zonedNow)
    val secClock = TvFmtSec.format(zonedNow)
    val periodText = if (settings.use24Hour) "" else if (zonedNow.hour < 12) "ص" else "م"

    val ringLabel = when (state.phase) {
        BoardPhase.PRE_ADHAN_FOCUS -> "قبل الأذان"
        BoardPhase.ADHAN_NOW -> "الآن الأذان"
        BoardPhase.IQAMAH_COUNTDOWN -> "الإقامة"
        BoardPhase.NORMAL -> "الصلاة القادمة"
    }

    val bannerText = when (state.phase) {
        BoardPhase.NORMAL -> "﴿ $hadithText ﴾"
        else -> "﴿ ${state.headlineText} ﴾"
    }

    // نبض ذهبي فقط خلال آخر 60 ثانية قبل الأذان — ثابت باقي اليوم لحماية البطاقة الأم!
    val borderGlowAlpha = if (isPreAdhanFocus) {
        val focusPulse = rememberInfiniteTransition(label = "tv_focus_pulse")
        val anim by focusPulse.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tv_border_alpha"
        )
        anim
    } else if (isAdhanOrIqamah) {
        0.75f
    } else {
        0.48f
    }

    // إزاحة بكسلات لطيفة كل دقيقتين لمنع التطبيع على شاشات التلفاز
    val (shiftX, shiftY) = remember(settings.enablePixelShift, isPreAdhanFocus, now.epochSecond / 120L) {
        if (!settings.enablePixelShift || isPreAdhanFocus) {
            0 to 0
        } else {
            val idx = ((now.epochSecond / 120L) % PixelShiftOrbit.size).toInt().coerceAtLeast(0)
            PixelShiftOrbit[idx]
        }
    }

    // خفت إضاءة ذكي في الأوقات العادية وليلاً (يرجع للسطوع الكامل تلقائياً قبل الأذان بدقيقة!)
    val dimOverlayAlpha by animateFloatAsState(
        targetValue = when {
            !settings.enableAutoDimming || isUrgentFocus -> 0f
            state.isNightIdle -> 0.40f
            else -> 0.20f
        },
        animationSpec = tween(600),
        label = "tv_dim_overlay"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        NightMosqueBackdrop(isFocusActive = isPreAdhanFocus)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .offset { IntOffset(shiftX.dp.roundToPx(), shiftY.dp.roundToPx()) },
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // الشريط العلوي: التاريخ الميلادي | اسم المسجد | التاريخ الهجري
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.gregorianDateText,
                    color = MasjidinaColors.TextPrimary.copy(alpha = 0.92f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
                Text(
                    text = settings.mosqueName,
                    color = MasjidinaColors.TextSecondary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1.4f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = state.hijriDateText,
                    color = MasjidinaColors.TextPrimary.copy(alpha = 0.92f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }

            // الوسط: الشعار الأخضر | الساعة العملاقة | دائرة العد التنازلي
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.weight(0.9f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    MasjidinaEmblem(
                        sizeDp = 128.dp,
                        highlightGold = isPreAdhanFocus
                    )
                }

                // الساعة الحية مع إبقاء الأرقام من اليسار لليمين
                Box(
                    modifier = Modifier.weight(2f),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = mainClock,
                                fontSize = if (showSeconds) 98.sp else 112.sp,
                                fontWeight = FontWeight.Normal,
                                color = if (isPreAdhanFocus) MasjidinaColors.Gold else MasjidinaColors.TextPrimary,
                                letterSpacing = 2.sp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (showSeconds) {
                                    Text(
                                        text = secClock,
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Light,
                                        color = if (isPreAdhanFocus) MasjidinaColors.Gold else MasjidinaColors.TextSecondary
                                    )
                                }
                                if (periodText.isNotEmpty()) {
                                    Text(
                                        text = periodText,
                                        fontSize = if (showSeconds) 26.sp else 32.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MasjidinaColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(0.9f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    CountdownRing(
                        timeText = state.countdownFormatted,
                        label = ringLabel,
                        progress = state.progressFraction,
                        isUrgentFocus = isUrgentFocus,
                        pulseWhenUrgent = isPreAdhanFocus,
                        sizeDp = 148.dp,
                        numberSize = 34.sp,
                        labelSize = 14.sp
                    )
                }
            }

            // شريط النص المركزي (حديث شريف أو رسالة كتابية لوضع التركيز / الإقامة)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = bannerText,
                    fontSize = if (isUrgentFocus) 28.sp else 25.sp,
                    fontWeight = if (isUrgentFocus) FontWeight.Bold else FontWeight.Medium,
                    color = if (isUrgentFocus) MasjidinaColors.Gold else MasjidinaColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (isUrgentFocus) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.subText,
                        fontSize = 17.sp,
                        color = MasjidinaColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                } else if (!hasAdhanSource && !settings.masterMuted) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "ملاحظة: اختر ملف الأذان الصوتي من الإعدادات لتشغيل الأذان",
                        fontSize = 13.sp,
                        color = MasjidinaColors.TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // جدول الصلوات الست السفلي (الفجر -> الظهر -> العصر -> المغرب -> العشاء -> الجمعة)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                // عنوان توضيحي صغير للصفين
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "السطر الأول: الأذان  •  السطر الثاني: الإقامة",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "الشروق: ${state.sunriseText}",
                        color = MasjidinaColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.entries.forEachIndexed { idx, entry ->
                        val isFocused = entry.key == state.focusedKey
                        val dimFactor by animateFloatAsState(
                            targetValue = if (isPreAdhanFocus && !isFocused) 0.36f else 1f,
                            animationSpec = tween(400),
                            label = "col_dim_${entry.key.id}"
                        )
                        val scaleFactor by animateFloatAsState(
                            targetValue = if (isPreAdhanFocus && isFocused) 1.07f else 1f,
                            animationSpec = tween(400),
                            label = "col_scale_${entry.key.id}"
                        )
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isPreAdhanFocus && isFocused -> Color(0x66405D80)
                                isFocused -> MasjidinaColors.HighlightColumn
                                else -> Color.Transparent
                            },
                            animationSpec = tween(400),
                            label = "col_bg_${entry.key.id}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .alpha(dimFactor)
                                .scale(scaleFactor)
                                .padding(horizontal = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .then(
                                    if (isFocused) {
                                        Modifier.border(
                                            width = if (isPreAdhanFocus) 2.5.dp else 1.dp,
                                            color = MasjidinaColors.Gold.copy(alpha = borderGlowAlpha),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            TvPrayerColumn(
                                entry = entry,
                                isFocused = isFocused,
                                isPreAdhanFocus = isPreAdhanFocus && isFocused,
                                isMuted = !settings.isPrayerSoundEnabled(
                                    if (entry.key == PrayerKey.JUMUAH) PrayerKey.DHUHR else entry.key
                                )
                            )
                        }

                        if (idx < state.entries.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(92.dp)
                                    .alpha(if (isPreAdhanFocus) 0.20f else 0.55f)
                                    .background(MasjidinaColors.DividerSubtle)
                            )
                        }
                    }
                }
            }

            // الشريط السفلي الهادئ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MasjidinaColors.FooterBar)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MasjidinaEmblem(sizeDp = 26.dp)
                    Text(
                        text = "مسجدنا",
                        color = MasjidinaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• بدون إنترنت • ${state.activeYear}",
                        color = MasjidinaColors.TextMuted,
                        fontSize = 12.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isAudioPlaying) {
                        FooterChipButton(
                            label = "إيقاف الأذان",
                            tint = MasjidinaColors.Gold,
                            icon = {
                                Icon(
                                    Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = MasjidinaColors.Gold,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            onClick = onStopAudio
                        )
                    }

                    FooterChipButton(
                        label = if (settings.masterMuted) "مكتوم" else "الصوت مفعل",
                        tint = if (settings.masterMuted) MasjidinaColors.DangerRed else MasjidinaColors.Emerald,
                        icon = {
                            Icon(
                                if (settings.masterMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (settings.masterMuted) MasjidinaColors.DangerRed else MasjidinaColors.Emerald,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = onToggleMute
                    )

                    FooterChipButton(
                        label = "الإعدادات",
                        tint = MasjidinaColors.TextSecondary,
                        icon = {
                            Icon(
                                Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = MasjidinaColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = onOpenSettings
                    )

                    NoPhoneBadge(sizeDp = 26.dp)
                }
            }
        }

        if (dimOverlayAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimOverlayAlpha))
            )
        }
    }
}

@Composable
private fun TvPrayerColumn(
    entry: PrayerEntry,
    isFocused: Boolean,
    isPreAdhanFocus: Boolean,
    isMuted: Boolean
) {
    val valueColor = if (isFocused) MasjidinaColors.Gold else MasjidinaColors.TextPrimary
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        if (isPreAdhanFocus) {
            Surface(
                color = MasjidinaColors.Gold,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "تُقام الآن",
                    color = Color(0xFF0E1726),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = entry.key.nameAr,
                color = if (isFocused) MasjidinaColors.TextPrimary else MasjidinaColors.TextSecondary,
                fontSize = if (isPreAdhanFocus) 22.sp else 20.sp,
                fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium
            )
            if (isMuted) {
                Icon(
                    imageVector = Icons.Rounded.VolumeOff,
                    contentDescription = "مكتوم",
                    tint = MasjidinaColors.TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = entry.adhanFormatted,
                    color = valueColor,
                    fontSize = if (isPreAdhanFocus) 38.sp else 35.sp,
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                    letterSpacing = 1.sp
                )
                Text(
                    text = entry.iqamahFormatted,
                    color = valueColor.copy(alpha = if (isFocused) 1f else 0.90f),
                    fontSize = if (isPreAdhanFocus) 36.sp else 33.sp,
                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun FooterChipButton(
    label: String,
    tint: Color,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, tint.copy(alpha = 0.40f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        icon()
        Text(
            text = label,
            color = MasjidinaColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
