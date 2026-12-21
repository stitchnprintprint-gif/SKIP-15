package com.richie.skip15

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon

/** The always-there notification with the -15 and +15 buttons. Visible on the lock screen. */
object SkipNotification {

    /** Change this to skip by a different amount. */
    const val SKIP_MS = 15_000L

    private const val CHANNEL_ID = "skip15"
    private const val NOTIFICATION_ID = 15

    fun show(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return

        val channel = NotificationChannel(
            CHANNEL_ID, "Skip buttons", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)

        val back = action(ctx, R.drawable.ic_rewind, "-15s", -SKIP_MS, 1)
        val forward = action(ctx, R.drawable.ic_forward, "+15s", SKIP_MS, 2)

        val openApp = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )

        val notification = Notification.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Skip 15")
            .setContentText("Jump back or forward 15 seconds")
            .setContentIntent(openApp)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_TRANSPORT)
            .addAction(back)
            .addAction(forward)
            // Media style keeps both buttons visible even when the notification is collapsed.
            .setStyle(Notification.MediaStyle().setShowActionsInCompactView(0, 1))
            .build()

        nm.notify(NOTIFICATION_ID, notification)
    }

    private fun action(ctx: Context, icon: Int, label: String, deltaMs: Long, requestCode: Int): Notification.Action {
        val intent = Intent(ctx, SkipReceiver::class.java)
            .putExtra(SkipReceiver.EXTRA_DELTA_MS, deltaMs)
        val pending = PendingIntent.getBroadcast(
            ctx, requestCode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return Notification.Action.Builder(Icon.createWithResource(ctx, icon), label, pending).build()
    }
}
