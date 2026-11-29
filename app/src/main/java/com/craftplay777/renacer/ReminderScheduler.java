package com.craftplay777.renacer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.util.Calendar;

public class ReminderScheduler {
    static int getHour(Context c, String key) {
        return c.getSharedPreferences("renacer", 0).getInt(key + "_hour", key.equals("morning") ? 8 : 17);
    }
    static int getMinute(Context c, String key) {
        return c.getSharedPreferences("renacer", 0).getInt(key + "_minute", 0);
    }
    static void setTime(Context c, String key, int hour, int minute) {
        c.getSharedPreferences("renacer", 0).edit()
                .putInt(key + "_hour", hour).putInt(key + "_minute", minute).apply();
        schedule(c, key, hour, minute);
    }
    static void schedule(Context c, String key, int hour, int minute) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(c, ReminderReceiver.class);
        i.putExtra("type", key);
        int request = key.equals("morning") ? 1 : 2;
        PendingIntent pi = PendingIntent.getBroadcast(c, request, i,
                PendingIntent.FLAG_UPDATE_CURRENT | (android.os.Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
    }
    static void scheduleBoth(Context c) {
        schedule(c, "morning", getHour(c, "morning"), getMinute(c, "morning"));
        schedule(c, "afternoon", getHour(c, "afternoon"), getMinute(c, "afternoon"));
    }
}
