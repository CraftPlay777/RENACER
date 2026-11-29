package com.craftplay777.renacer;
import android.app.AlarmManager; import android.app.PendingIntent; import android.content.Context; import android.content.Intent; import java.util.Calendar;
public class ReminderScheduler {
 static int getHour(Context c,String k){return c.getSharedPreferences("renacer",0).getInt(k+"_hour",k.equals("morning")?8:17);}
 static int getMinute(Context c,String k){return c.getSharedPreferences("renacer",0).getInt(k+"_minute",0);}
 static void setTime(Context c,String k,int h,int m){c.getSharedPreferences("renacer",0).edit().putInt(k+"_hour",h).putInt(k+"_minute",m).apply();schedule(c,k,h,m);}
 static void schedule(Context c,String k,int h,int m){
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); Intent i=new Intent(c,ReminderReceiver.class); i.putExtra("type",k);
  int req=k.equals("morning")?1:2; PendingIntent pi=PendingIntent.getBroadcast(c,req,i,PendingIntent.FLAG_UPDATE_CURRENT|(android.os.Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
  Calendar cal=Calendar.getInstance();cal.set(Calendar.HOUR_OF_DAY,h);cal.set(Calendar.MINUTE,m);cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);
  if(cal.getTimeInMillis()<=System.currentTimeMillis())cal.add(Calendar.DAY_OF_YEAR,1);am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
 }
 static void scheduleBoth(Context c){schedule(c,"morning",getHour(c,"morning"),getMinute(c,"morning"));schedule(c,"afternoon",getHour(c,"afternoon"),getMinute(c,"afternoon"));}
}
