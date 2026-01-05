package com.Srenitics.projectpab.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.Srenitics.projectpab.R
import com.Srenitics.projectpab.SereniticsApp

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, SereniticsApp.BEDTIME_CHANNEL_ID)
            .setSmallIcon(R.drawable.icon_bulan) // Ensure this icon exists
            .setContentTitle("Time to Prepare for Sleep")
            .setContentText("It's time to relax and get ready for a deep sleep.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(BEDTIME_NOTIFICATION_ID, notification)
    }

    companion object {
        const val BEDTIME_NOTIFICATION_ID = 1
    }
}
