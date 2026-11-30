package com.mymemo.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Map;

public class Alarms {
    static PendingIntent pi(Context c, String id, String title) {
        Intent i = new Intent(c, AlarmReceiver.class).putExtra("id", id).putExtra("title", title);
        return PendingIntent.getBroadcast(c, id.hashCode(), i,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void schedule(Context c, String id, long t, String title) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent show = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(t, show), pi(c, id, title));
    }

    // t가 지났거나 0이면 알림 취소
    static void set(Context c, String id, long t, String title) {
        title = title == null ? "" : title.replace("\n", " ");
        SharedPreferences p = c.getSharedPreferences("al", 0);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi(c, id, ""));
        if (t <= System.currentTimeMillis()) { p.edit().remove(id).apply(); return; }
        p.edit().putString(id, t + "\n" + title).apply();
        schedule(c, id, t, title);
    }

    static void restore(Context c) {
        SharedPreferences p = c.getSharedPreferences("al", 0);
        for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
            try {
                String[] v = String.valueOf(e.getValue()).split("\n", 2);
                long t = Long.parseLong(v[0]);
                if (t > System.currentTimeMillis()) schedule(c, e.getKey(), t, v.length > 1 ? v[1] : "");
                else p.edit().remove(e.getKey()).apply();
            } catch (Exception ex) { }
        }
    }
}
