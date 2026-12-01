package com.aido.app

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat

@SuppressLint("MissingPermission")
object EmergencyAlertManager {
    private const val CHANNEL_ID = "emergency_alert_channel_v3"
    private const val NOTIFICATION_ID = 999

    const val ACTION_MUTE = "com.aido.app.ACTION_MUTE_ALERT"
    const val ACTION_CHECK = "com.aido.app.ACTION_CHECK_ALERT"

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    @Synchronized
    fun triggerEmergencyAlert(context: Context, title: String, message: String) {
        val appContext = context.applicationContext

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // 1. Set Alarm Stream Volume to 60%
        try {
            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, (maxVol * 0.60).toInt().coerceAtLeast(1), 0)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Notification Channel & Notification (Set sound = null so notification doesn't overlap with MediaPlayer)
        val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Emergency SOS Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical emergency alerts from AIDO device"
                enableVibration(true)
                setSound(null, null) // Silent channel so only MediaPlayer plays the single audio stream
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Action Intents for CHECK and MUTE
        val checkIntent = Intent(appContext, EmergencyAlertReceiver::class.java).apply {
            action = ACTION_CHECK
        }
        val checkPendingIntent = PendingIntent.getBroadcast(
            appContext, 101, checkIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val muteIntent = Intent(appContext, EmergencyAlertReceiver::class.java).apply {
            action = ACTION_MUTE
        }
        val mutePendingIntent = PendingIntent.getBroadcast(
            appContext, 102, muteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Main Tap Intent
        val mainIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            appContext, 100, mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo_transparent)
            .setLargeIcon(android.graphics.BitmapFactory.decodeResource(appContext.resources, R.drawable.ic_sos_siren))
            .setContentTitle(if (title.isNotBlank()) title else "EMERGENCY HELP ALERT")
            .setContentText(message)
            .setSubText("Location: Colombo, Sri Lanka")
            .setSound(null) // Prevent system notification sound from overlapping
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(mainPendingIntent)
            .addAction(R.drawable.ic_app_logo_transparent, "CHECK", checkPendingIntent)
            .addAction(R.drawable.ic_app_logo_transparent, "MUTE", mutePendingIntent)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)

        // 3. Play Single Audio Loop via MediaPlayer (Guaranteed No Overlapping)
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(audioAttributes)
                    val afd = appContext.resources.openRawResourceFd(R.raw.alert_sound)
                    if (afd != null) {
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        isLooping = true
                        setVolume(0.60f, 0.60f)
                        prepare()
                        start()
                    }
                }
            } else if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.setVolume(0.60f, 0.60f)
                mediaPlayer?.start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. Continuous Waveform Vibration
        try {
            if (vibrator == null) {
                vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vibratorManager.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }

                val pattern = longArrayOf(0, 800, 400, 800, 400)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun stopAlert(context: Context) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (ignored: Exception) {}

        try {
            vibrator?.cancel()
            vibrator = null
        } catch (ignored: Exception) {}

        try {
            val notificationManager = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID)
        } catch (ignored: Exception) {}
    }
}
