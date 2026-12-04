package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationsHelper {
    private const val CHANNEL_ID = "stratos_new_codes"
    private const val CHANNEL_NAME = "Nouveaux codes & cadeaux"
    private const val CHANNEL_DESC = "Alertes lorsque de nouveaux codes sont ajoutés pour vos jeux suivis"
    private const val NOTIFICATION_ID = 4042

    fun hasSystemNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = CHANNEL_DESC
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun postNewCodesAlert(
        context: Context,
        unreadCount: Int,
        gameNames: List<String>,
    ) {
        if (unreadCount <= 0 || !hasSystemNotificationPermission(context)) return
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (unreadCount == 1) {
            "1 nouveau code disponible"
        } else {
            "$unreadCount nouveaux codes disponibles"
        }
        val gamesSummary = gameNames.distinct().take(3).joinToString(", ")
        val body = if (gamesSummary.isNotBlank()) {
            "Nouveaux ajouts pour : $gamesSummary"
        } else {
            "Découvrez les derniers codes ajoutés dans Stratos AI."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun postExpirationAlert(
        context: Context,
        expiredCount: Int,
        expiringSoonCount: Int,
        gameNames: List<String>,
    ) {
        if ((expiredCount <= 0 && expiringSoonCount <= 0) || !hasSystemNotificationPermission(context)) {
            return
        }
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = when {
            expiredCount > 0 && expiringSoonCount > 0 ->
                "$expiredCount code(s) expiré(s) • $expiringSoonCount expirent bientôt"
            expiredCount == 1 -> "Alerte : 1 code de triche a expiré"
            expiredCount > 1 -> "Alerte : $expiredCount codes ont expiré"
            expiringSoonCount == 1 -> "1 code expire bientôt"
            else -> "$expiringSoonCount codes expirent bientôt"
        }

        val gamesSummary = gameNames.distinct().take(3).joinToString(", ")
        val body = if (gamesSummary.isNotBlank()) {
            "Vérifiez vos codes pour : $gamesSummary"
        } else {
            "Consultez l'onglet Alertes dans Stratos AI."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID + 1, notification)
    }
}
