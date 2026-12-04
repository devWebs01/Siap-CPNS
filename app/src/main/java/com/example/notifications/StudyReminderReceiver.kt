package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class StudyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_REMINDER_KIND) ?: KIND_DAILY_BLOCK
        ensureChannels(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DEEP_LINK_TAB, if (kind == KIND_MICRO_RETRIEVAL) "micro_quiz" else "daily_block")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            if (kind == KIND_MICRO_RETRIEVAL) 202 else 101,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (channelId, title, body, notifId) = if (kind == KIND_MICRO_RETRIEVAL) {
            Quadruple(
                CHANNEL_MICRO_ID,
                "Micro-Retrieval Acak CPNS 2026 (60–120 detik)",
                "1 soal kilat kisi-kisi baru (Penalaran Induktif / 3-Data / TIK Etis) siap menguji ingatan Anda!",
                20262
            )
        } else {
            Quadruple(
                CHANNEL_SCHEDULE_ID,
                "Waktunya Blok Latihan Terstruktur (20 Menit)",
                "Ketuk untuk langsung memulai blok silang A-B-C hari ini tanpa menunda.",
                20261
            )
        }

        val quickAnswerIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DEEP_LINK_TAB, "micro_quiz")
        }
        val quickAnswerPending = PendingIntent.getActivity(
            context,
            203,
            quickAnswerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (kind == KIND_MICRO_RETRIEVAL) {
            builder.addAction(
                0,
                "Jawab Cepat (60d)",
                quickAnswerPending
            )
        } else {
            builder.addAction(
                0,
                "Mulai Blok 20 Mnt",
                pendingIntent
            )
        }

        NotificationManagerCompat.from(context).notify(notifId, builder.build())
    }

    private data class Quadruple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    companion object {
        const val CHANNEL_SCHEDULE_ID = "cpns_study_schedule"
        const val CHANNEL_MICRO_ID = "cpns_micro_retrieval"
        const val EXTRA_REMINDER_KIND = "extra_reminder_kind"
        const val EXTRA_DEEP_LINK_TAB = "extra_deep_link_tab"
        const val KIND_DAILY_BLOCK = "daily_block"
        const val KIND_MICRO_RETRIEVAL = "micro_retrieval"

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val scheduleChannel = NotificationChannel(
                    CHANNEL_SCHEDULE_ID,
                    "Jadwal Belajar Terstruktur",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pengingat harian blok latihan 20 menit mode Sprint 60 Hari / Jangka Panjang"
                }
                val microChannel = NotificationChannel(
                    CHANNEL_MICRO_ID,
                    "Latihan Soal Acak (Micro-Retrieval)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Kuis acak 1 butir soal lintas subtes 1-3x sehari"
                }
                manager.createNotificationChannel(scheduleChannel)
                manager.createNotificationChannel(microChannel)
            }
        }
    }
}
