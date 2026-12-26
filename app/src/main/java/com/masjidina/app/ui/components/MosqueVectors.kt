package com.masjidina.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masjidina.app.ui.theme.MasjidinaColors

private val StaticStars = listOf(
    0.08f to 0.12f, 0.16f to 0.24f, 0.24f to 0.09f, 0.34f to 0.18f,
    0.42f to 0.06f, 0.58f to 0.08f, 0.67f to 0.19f, 0.76f to 0.11f,
    0.84f to 0.23f, 0.92f to 0.14f, 0.12f to 0.38f, 0.89f to 0.36f,
    0.29f to 0.31f, 0.72f to 0.29f
)

/**
 * خلفية ليلية زرقاء متدرجة مع نجوم خفيفة وظل مسجد ومآذن.
 * مُحسّنة لحماية البطاقة الأم للتلفاز: لا تشغّل أي حركة مستمرة إلا خلال وضع التركيز فقط!
 */
@Composable
fun NightMosqueBackdrop(
    isFocusActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val glowAlpha = if (isFocusActive) {
        val pulseTransition = rememberInfiniteTransition(label = "bg_focus_pulse")
        val anim by pulseTransition.animateFloat(
            initialValue = 0.16f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(1300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_alpha"
        )
        anim
    } else {
        0.10f // ثابت بدون أي استهلاك للمعالج الرسومي
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to MasjidinaColors.SkyTop,
                    0.38f to MasjidinaColors.SkyMid,
                    0.78f to MasjidinaColors.SkyLow,
                    1.0f to MasjidinaColors.SkyDeep
                )
            )
        )

        val glowColor = if (isFocusActive) MasjidinaColors.Gold else Color(0xFF5D92C6)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.34f),
                radius = maxOf(w, h) * 0.44f
            ),
            center = Offset(w * 0.5f, h * 0.34f),
            radius = maxOf(w, h) * 0.44f
        )

        StaticStars.forEachIndexed { idx, (fx, fy) ->
            val r = if (idx % 3 == 0) 2.2f else 1.4f
            val a = if (idx % 2 == 0) 0.36f else 0.18f
            drawCircle(
                color = Color.White.copy(alpha = a),
                radius = r,
                center = Offset(w * fx, h * fy)
            )
        }

        val silhouetteColor = Color(0xFF040B15).copy(alpha = 0.65f)
        val baseY = h * 0.96f
        val mosquePath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY - h * 0.08f)
            lineTo(w * 0.08f, baseY - h * 0.08f)
            cubicTo(w * 0.10f, baseY - h * 0.16f, w * 0.15f, baseY - h * 0.16f, w * 0.17f, baseY - h * 0.08f)
            lineTo(w * 0.22f, baseY - h * 0.08f)
            lineTo(w * 0.225f, baseY - h * 0.27f)
            lineTo(w * 0.238f, baseY - h * 0.34f)
            lineTo(w * 0.251f, baseY - h * 0.27f)
            lineTo(w * 0.256f, baseY - h * 0.09f)
            lineTo(w * 0.31f, baseY - h * 0.09f)
            cubicTo(w * 0.32f, baseY - h * 0.25f, w * 0.41f, baseY - h * 0.30f, w * 0.43f, baseY - h * 0.30f)
            cubicTo(w * 0.45f, baseY - h * 0.30f, w * 0.54f, baseY - h * 0.25f, w * 0.55f, baseY - h * 0.09f)
            lineTo(w * 0.61f, baseY - h * 0.09f)
            lineTo(w * 0.615f, baseY - h * 0.36f)
            lineTo(w * 0.630f, baseY - h * 0.45f)
            lineTo(w * 0.645f, baseY - h * 0.36f)
            lineTo(w * 0.650f, baseY - h * 0.09f)
            lineTo(w * 0.72f, baseY - h * 0.09f)
            cubicTo(w * 0.74f, baseY - h * 0.21f, w * 0.84f, baseY - h * 0.21f, w * 0.86f, baseY - h * 0.09f)
            lineTo(w * 0.90f, baseY - h * 0.09f)
            lineTo(w * 0.905f, baseY - h * 0.25f)
            lineTo(w * 0.918f, baseY - h * 0.31f)
            lineTo(w * 0.931f, baseY - h * 0.25f)
            lineTo(w * 0.936f, baseY - h * 0.08f)
            lineTo(w, baseY - h * 0.08f)
            lineTo(w, h)
            close()
        }
        drawPath(path = mosquePath, color = silhouetteColor)
    }
}

/**
 * شعار «مسجدنا» الهندسي الأخضر (قبة مزدوجة وهلال).
 */
@Composable
fun MasjidinaEmblem(
    sizeDp: Dp = 112.dp,
    highlightGold: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val strokeOuter = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        val strokeInner = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
        val accent = if (highlightGold) MasjidinaColors.Gold else MasjidinaColors.Emerald

        val outerDome = Path().apply {
            moveTo(w * 0.18f, h * 0.84f)
            lineTo(w * 0.18f, h * 0.54f)
            cubicTo(w * 0.18f, h * 0.34f, w * 0.36f, h * 0.24f, w * 0.50f, h * 0.12f)
            cubicTo(w * 0.64f, h * 0.24f, w * 0.82f, h * 0.34f, w * 0.82f, h * 0.54f)
            lineTo(w * 0.82f, h * 0.84f)
        }
        drawPath(outerDome, color = accent, style = strokeOuter)

        val innerDome = Path().apply {
            moveTo(w * 0.30f, h * 0.84f)
            lineTo(w * 0.30f, h * 0.58f)
            cubicTo(w * 0.30f, h * 0.43f, w * 0.41f, h * 0.34f, w * 0.50f, h * 0.24f)
            cubicTo(w * 0.59f, h * 0.34f, w * 0.70f, h * 0.43f, w * 0.70f, h * 0.58f)
            lineTo(w * 0.70f, h * 0.84f)
        }
        drawPath(innerDome, color = accent.copy(alpha = 0.85f), style = strokeInner)

        drawLine(
            color = accent,
            start = Offset(w * 0.14f, h * 0.84f),
            end = Offset(w * 0.86f, h * 0.84f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )

        drawCircle(
            color = MasjidinaColors.Gold,
            radius = w * 0.105f,
            center = Offset(w * 0.50f, h * 0.58f)
        )
        drawCircle(
            color = MasjidinaColors.SkyMid,
            radius = w * 0.082f,
            center = Offset(w * 0.53f, h * 0.55f)
        )
    }
}

/**
 * دائرة العد التنازلي — لا تتحرك باستمرار في الأوقات العادية،
 * وتنبض فقط خلال التركيز قبل الأذان بدقيقة لتوفير طاقة وحرارة التلفاز.
 */
@Composable
fun CountdownRing(
    timeText: String,
    label: String,
    progress: Float,
    isUrgentFocus: Boolean,
    pulseWhenUrgent: Boolean = isUrgentFocus,
    sizeDp: Dp = 148.dp,
    numberSize: TextUnit = 32.sp,
    labelSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier
) {
    val strokeWidthDp = if (pulseWhenUrgent) {
        val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
        val anim by pulseTransition.animateFloat(
            initialValue = 5f,
            targetValue = 9f,
            animationSpec = infiniteRepeatable(
                animation = tween(780, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_stroke"
        )
        anim
    } else if (isUrgentFocus) {
        5.5f
    } else {
        3.5f
    }

    val activeColor = if (isUrgentFocus) MasjidinaColors.Gold else MasjidinaColors.TextSecondary

    Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 8.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            drawArc(
                color = Color.White.copy(alpha = 0.18f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 3.dp.toPx())
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = (progress.coerceIn(0f, 1f)) * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidthDp.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = timeText,
                fontSize = numberSize,
                fontWeight = FontWeight.Bold,
                color = if (isUrgentFocus) MasjidinaColors.Gold else MasjidinaColors.TextPrimary,
                letterSpacing = 1.sp
            )
            Text(
                text = label,
                fontSize = labelSize,
                fontWeight = if (isUrgentFocus) FontWeight.Bold else FontWeight.Medium,
                color = if (isUrgentFocus) MasjidinaColors.Gold else MasjidinaColors.TextSecondary
            )
        }
    }
}

/**
 * رمز منع استخدام الهاتف في المسجد.
 */
@Composable
fun NoPhoneBadge(
    sizeDp: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.31f, h * 0.18f),
            size = Size(w * 0.38f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = w * 0.065f)
        )
        drawCircle(
            color = MasjidinaColors.DangerRed,
            radius = w * 0.44f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.095f)
        )
        drawLine(
            color = MasjidinaColors.DangerRed,
            start = Offset(w * 0.20f, h * 0.20f),
            end = Offset(w * 0.80f, h * 0.80f),
            strokeWidth = w * 0.095f,
            cap = StrokeCap.Round
        )
    }
}
