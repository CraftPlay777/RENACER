package com.craftplay777.renacer;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("type");
        if (type == null) type = "daily";
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channel = "renacer_reminders";
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(channel, "Recordatorios RENACER",
                    NotificationManager.IMPORTANCE_DEFAULT));
        }
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 50, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        String title = type.equals("morning") ? "¡Buen día, explorador!" : "Tu misión de la tarde";
        String body = type.equals("morning")
                ? "Elegí una misión pequeña para hoy. No hace falta hacerlo todo perfecto."
                : "¿Cómo viene tu día? Un poco de movimiento y un momento para vos ya cuentan.";
        android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new android.app.Notification.Builder(context, channel)
                : new android.app.Notification.Builder(context);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(body).setAutoCancel(true).setContentIntent(pi);
        nm.notify(type.equals("morning") ? 101 : 102, b.build());
        ReminderScheduler.schedule(context, type.equals("morning") ? "morning" : "afternoon",
                ReminderScheduler.getHour(context, type.equals("morning") ? "morning" : "afternoon"),
                ReminderScheduler.getMinute(context, type.equals("morning") ? "morning" : "afternoon"));
    }
}
