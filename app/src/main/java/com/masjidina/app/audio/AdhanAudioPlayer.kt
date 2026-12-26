package com.masjidina.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.PowerManager
import com.masjidina.app.data.MasjidinaSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * مشغل الأذان الصوتي فقط (بدون أي نغمة بديلة مدمجة).
 * يعمل فقط إذا اختار المستخدم ملف أذان محلي من الجهاز أو وضع ملفاً باسم adhan.mp3
 * داخل app/src/main/res/raw/.
 */
object AdhanAudioPlayer {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    @Volatile
    private var wakeLock: PowerManager.WakeLock? = null

    @Volatile
    private var lastTriggerStamp: String = ""

    fun hasBundledRawAdhan(context: Context): Boolean {
        val resId = context.resources.getIdentifier("adhan", "raw", context.packageName)
        return resId != 0
    }

    fun hasAnyAdhanSource(context: Context, settings: MasjidinaSettings): Boolean =
        settings.customAdhanUri.isNotBlank() || hasBundledRawAdhan(context)

    @Synchronized
    fun playAdhan(
        context: Context,
        settings: MasjidinaSettings,
        triggerStamp: String? = null,
        bypassMute: Boolean = false
    ): Boolean {
        if (!bypassMute && settings.masterMuted) return false
        if (triggerStamp != null && triggerStamp == lastTriggerStamp) return false

        val appCtx = context.applicationContext
        val customUri = settings.customAdhanUri.trim()
        val rawResId = appCtx.resources.getIdentifier("adhan", "raw", appCtx.packageName)
        if (customUri.isBlank() && rawResId == 0) {
            return false
        }

        stop()

        return runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                if (customUri.isNotBlank()) {
                    setDataSource(appCtx, Uri.parse(customUri))
                } else {
                    val afd = appCtx.resources.openRawResourceFd(rawResId)
                        ?: error("Missing raw adhan resource")
                    afd.use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                }
                setOnCompletionListener {
                    stop()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepare()
                start()
            }

            acquireWakeLock(appCtx)
            mediaPlayer = player
            if (triggerStamp != null) {
                lastTriggerStamp = triggerStamp
            }
            _isPlaying.value = true
            true
        }.getOrElse {
            stop()
            false
        }
    }

    @Synchronized
    fun stop() {
        runCatching {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            }
        }
        mediaPlayer = null
        releaseWakeLock()
        _isPlaying.value = false
    }

    private fun acquireWakeLock(context: Context) {
        releaseWakeLock()
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "masjidina:adhan_audio").apply {
            setReferenceCounted(false)
            acquire(5 * 60 * 1000L) // حد أقصى 5 دقائق لحماية البطارية
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }
}
