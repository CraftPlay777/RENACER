package com.craftplay777.renacer;
import android.app.NotificationChannel; import android.app.NotificationManager; import android.app.PendingIntent;
import android.content.BroadcastReceiver; import android.content.Context; import android.content.Intent; import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  String type=i.getStringExtra("type"); if(type==null)type="morning";
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  String channel="renacer_reminders";
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(channel,"Recordatorios RENACER",NotificationManager.IMPORTANCE_DEFAULT));
  Intent open=new Intent(c,MainActivity.class);
  PendingIntent pi=PendingIntent.getActivity(c,50,open,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
  boolean morning=type.equals("morning");
  android.app.Notification.Builder b=Build.VERSION.SDK_INT>=26?new android.app.Notification.Builder(c,channel):new android.app.Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(morning?"¡Buen día, explorador!":"Tu misión de la tarde")
   .setContentText(morning?"Elegí una misión pequeña para hoy. Avanzá a tu ritmo.":"Hacé una pausa: ¿cómo te sentís y qué necesitás ahora?")
   .setAutoCancel(true).setContentIntent(pi);
  nm.notify(morning?101:102,b.build());
  ReminderScheduler.schedule(c,type,ReminderScheduler.getHour(c,type),ReminderScheduler.getMinute(c,type));
 }
}
